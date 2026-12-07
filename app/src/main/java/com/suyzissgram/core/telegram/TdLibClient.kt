package com.suyzissgram.core.telegram

import android.content.Context
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.JsonClient
import org.json.JSONArray
import org.json.JSONObject

class TdLibClient(context: Context, private val apiId: Int, private val apiHash: String) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _authState = MutableStateFlow<TelegramAuthState>(TelegramAuthState.WaitingForTdLibParameters)
    val authState: StateFlow<TelegramAuthState> = _authState.asStateFlow()
    private val _chats = MutableStateFlow<List<TelegramChat>>(emptyList())
    val chats: StateFlow<List<TelegramChat>> = _chats.asStateFlow()
    private val _messages = MutableStateFlow<List<TelegramMessage>>(emptyList())
    val messages: StateFlow<List<TelegramMessage>> = _messages.asStateFlow()
    private var clientId: Int? = null
    private var receiveJob: Job? = null
    private var activeChatId: Long? = null

    fun start() {
        if (receiveJob?.isActive == true) return
        if (apiId <= 0 || apiHash.isBlank()) {
            _authState.value = TelegramAuthState.Error("Add your own Telegram API ID and API hash to the GitHub Actions secrets: TELEGRAM_API_ID and TELEGRAM_API_HASH.")
            return
        }
        receiveJob = scope.launch {
            try {
                clientId = JsonClient.createClientId()
                while (isActive) {
                    val raw = JsonClient.receive(1.0) ?: continue
                    handleUpdate(JSONObject(raw))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: UnsatisfiedLinkError) {
                _authState.value = TelegramAuthState.Error("TDLib native runtime is unavailable for this device.")
                Log.e(TAG, "TDLib JNI unavailable", error)
            } catch (error: Exception) {
                _authState.value = TelegramAuthState.Error(error.message ?: "TDLib initialization failed")
                Log.e(TAG, "TDLib client failed", error)
            }
        }
    }

    suspend fun submitPhoneNumber(phone: String) = sendRequest(
        JSONObject().put("@type", "setAuthenticationPhoneNumber").put("phone_number", phone.trim())
    )
    suspend fun submitCode(code: String) = sendRequest(
        JSONObject().put("@type", "checkAuthenticationCode").put("code", code.trim())
    )
    suspend fun submitPassword(password: String) = sendRequest(
        JSONObject().put("@type", "checkAuthenticationPassword").put("password", password)
    )

    suspend fun loadChats() = sendRequest(
        JSONObject().put("@type", "loadChats").put("chat_list", JSONObject().put("@type", "chatListMain")).put("limit", 100)
    )

    suspend fun openChat(chatId: Long) {
        activeChatId = chatId
        _messages.value = emptyList()
        sendRequest(JSONObject().put("@type", "openChat").put("chat_id", chatId))
        sendRequest(JSONObject().put("@type", "getChatHistory")
            .put("chat_id", chatId).put("from_message_id", 0).put("offset", 0)
            .put("limit", 50).put("only_local", false))
    }

    suspend fun sendText(chatId: Long, text: String) {
        if (text.isBlank()) return
        val content = JSONObject().put("@type", "inputMessageText")
            .put("text", JSONObject().put("@type", "formattedText").put("text", text))
        sendRequest(JSONObject().put("@type", "sendMessage").put("chat_id", chatId)
            .put("input_message_content", content))
    }

    fun closeChat(chatId: Long) {
        scope.launch { sendRequest(JSONObject().put("@type", "closeChat").put("chat_id", chatId)) }
        activeChatId = null
    }

    fun close() {
        receiveJob?.cancel()
        receiveJob = null
        clientId = null
        scope.coroutineContext[Job]?.cancel()
    }

    private suspend fun sendRequest(request: JSONObject) = withContext(Dispatchers.IO) {
        val id = clientId ?: error("TDLib has not started")
        JsonClient.send(id, request.toString())
    }

    private fun handleUpdate(update: JSONObject) {
        when (update.optString("@type")) {
            "updateAuthorizationState" -> handleAuthorizationState(update.getJSONObject("authorization_state"))
            "updateNewChat" -> upsertChat(update.getJSONObject("chat"))
            "updateChatTitle" -> updateChat(update.optLong("chat_id")) { it.copy(title = update.optString("title")) }
            "updateChatLastMessage" -> updateChat(update.optLong("chat_id")) { it.copy(lastMessage = messageText(update.optJSONObject("last_message"))) }
            "updateChatUnreadMessageCount" -> updateChat(update.optLong("chat_id")) { it.copy(unreadCount = update.optInt("unread_count")) }
            "updateNewMessage" -> addMessage(update.getJSONObject("message"))
            "messages" -> {
                val arr = update.optJSONArray("messages") ?: JSONArray()
                for (i in 0 until arr.length()) addMessage(arr.getJSONObject(i))
            }
            "error" -> _authState.value = TelegramAuthState.Error(update.optString("message", "Telegram request failed"))
        }
    }

    private fun handleAuthorizationState(state: JSONObject) {
        when (state.optString("@type")) {
            "authorizationStateWaitTdlibParameters" -> configureTdLib()
            "authorizationStateWaitPhoneNumber" -> _authState.value = TelegramAuthState.WaitingForPhoneNumber
            "authorizationStateWaitCode" -> _authState.value = TelegramAuthState.WaitingForCode
            "authorizationStateWaitPassword" -> _authState.value = TelegramAuthState.WaitingForPassword
            "authorizationStateReady" -> {
                _authState.value = TelegramAuthState.Ready
                scope.launch { loadChats() }
            }
            "authorizationStateClosed" -> _authState.value = TelegramAuthState.Error("Telegram session is closed")
        }
    }

    private fun upsertChat(chat: JSONObject) {
        val id = chat.optLong("id")
        if (id == 0L) return
        val last = chat.optJSONObject("last_message")
        val position = chat.optJSONArray("positions")?.optJSONObject(0)
        val item = TelegramChat(id, chat.optString("title", "Chat"),
            messageText(last), chat.optInt("unread_count"),
            position?.optJSONObject("source")?.optString("@type") == "chatSourceMtprotoProxy")
        updateChat(id) { item }
        if (_chats.value.none { it.id == id }) _chats.value = _chats.value + item
    }

    private fun updateChat(id: Long, transform: (TelegramChat) -> TelegramChat) {
        _chats.value = _chats.value.map { if (it.id == id) transform(it) else it }
    }

    private fun addMessage(message: JSONObject) {
        val chatId = message.optLong("chat_id")
        val content = message.optJSONObject("content")
        val text = content?.optJSONObject("text")?.optString("text")
            ?: content?.optString("caption").orEmpty()
        if (chatId == 0L || text.isNullOrBlank()) return
        val item = TelegramMessage(message.optLong("id"), chatId, text,
            message.optJSONObject("sender_id")?.optString("@type") == "messageSenderUser" &&
                message.optBoolean("is_outgoing"), message.optInt("date"))
        if (activeChatId == chatId) {
            _messages.value = (_messages.value.filterNot { it.id == item.id } + item).sortedBy { it.date }
        }
        updateChat(chatId) { it.copy(lastMessage = text) }
    }

    private fun messageText(message: JSONObject?): String {
        val content = message?.optJSONObject("content") ?: return ""
        return content.optJSONObject("text")?.optString("text")
            ?: content.optJSONObject("caption")?.optString("text").orEmpty()
    }

    private fun configureTdLib() {
        val base = appContext.filesDir.resolve("tdlib")
        base.resolve("database").mkdirs()
        base.resolve("files").mkdirs()
        val params = JSONObject()
            .put("@type", "setTdlibParameters")
            .put("database_directory", base.resolve("database").absolutePath)
            .put("files_directory", base.resolve("files").absolutePath)
            .put("database_encryption_key", "")
            .put("use_file_database", true).put("use_chat_info_database", true)
            .put("use_message_database", true).put("use_secret_chats", false)
            .put("api_id", apiId).put("api_hash", apiHash)
            .put("system_language_code", appContext.resources.configuration.locales[0].language.ifBlank { "en" })
            .put("device_model", Build.MODEL ?: "Android")
            .put("system_version", Build.VERSION.RELEASE ?: "Android")
            .put("application_version", "0.2.0-alpha01")
            .put("enable_storage_optimizer", true)
        clientId?.let { JsonClient.send(it, params.toString()) }
    }

    private companion object { const val TAG = "SuyzissGram-TDLib" }
}
