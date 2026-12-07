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
import org.json.JSONObject

/** Owns one TDLib client instance. Call close() when the owning process is shutting down. */
class TdLibClient(
    context: Context,
    private val apiId: Int,
    private val apiHash: String
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _authState = MutableStateFlow<TelegramAuthState>(TelegramAuthState.WaitingForTdLibParameters)
    val authState: StateFlow<TelegramAuthState> = _authState.asStateFlow()

    private var clientId: Int? = null
    private var receiveJob: Job? = null

    fun start() {
        if (receiveJob?.isActive == true) return
        if (apiId <= 0 || apiHash.isBlank()) {
            _authState.value = TelegramAuthState.Error("Telegram API credentials are missing")
            return
        }
        receiveJob = scope.launch {
            try {
                val id = JsonClient.createClientId()
                clientId = id
                while (isActive) {
                    val update = JsonClient.receive(1.0) ?: continue
                    handleUpdate(JSONObject(update))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: UnsatisfiedLinkError) {
                _authState.value = TelegramAuthState.Error("TDLib native runtime is not packaged for this device")
                Log.e(TAG, "TDLib JNI library is unavailable", error)
            } catch (error: Exception) {
                _authState.value = TelegramAuthState.Error(error.message ?: "TDLib initialization failed")
                Log.e(TAG, "TDLib client failed", error)
            }
        }
    }

    suspend fun submitPhoneNumber(phoneNumber: String) = sendRequest(
        JSONObject().put("@type", "setAuthenticationPhoneNumber")
            .put("phone_number", phoneNumber.trim())
    )

    suspend fun submitCode(code: String) = sendRequest(
        JSONObject().put("@type", "checkAuthenticationCode").put("code", code.trim())
    )

    suspend fun submitPassword(password: String) = sendRequest(
        JSONObject().put("@type", "checkAuthenticationPassword").put("password", password)
    )

    fun close() {
        receiveJob?.cancel()
        receiveJob = null
        clientId = null
        scope.coroutineContext[Job]?.cancel()
    }

    private suspend fun sendRequest(request: JSONObject) = withContext(Dispatchers.IO) {
        val id = clientId ?: error("TDLib client has not started")
        JsonClient.send(id, request.toString())
    }

    private fun handleUpdate(update: JSONObject) {
        when (update.optString("@type")) {
            "updateAuthorizationState" -> handleAuthorizationState(update.getJSONObject("authorization_state"))
            "error" -> _authState.value = TelegramAuthState.Error(update.optString("message", "Telegram request failed"))
        }
    }

    private fun handleAuthorizationState(state: JSONObject) {
        when (state.optString("@type")) {
            "authorizationStateWaitTdlibParameters" -> configureTdLib()
            "authorizationStateWaitPhoneNumber" -> _authState.value = TelegramAuthState.WaitingForPhoneNumber
            "authorizationStateWaitCode" -> _authState.value = TelegramAuthState.WaitingForCode
            "authorizationStateWaitPassword" -> _authState.value = TelegramAuthState.WaitingForPassword
            "authorizationStateReady" -> _authState.value = TelegramAuthState.Ready
            "authorizationStateLoggingOut", "authorizationStateClosing" -> Unit
            "authorizationStateClosed" -> _authState.value = TelegramAuthState.Error("Telegram session is closed")
        }
    }

    private fun configureTdLib() {
        val parameters = JSONObject()
            .put("@type", "setTdlibParameters")
            .put("database_directory", appContext.filesDir.resolve("tdlib/database").absolutePath)
            .put("files_directory", appContext.filesDir.resolve("tdlib/files").absolutePath)
            .put("database_encryption_key", "")
            .put("use_file_database", true)
            .put("use_chat_info_database", true)
            .put("use_message_database", true)
            .put("use_secret_chats", false)
            .put("api_id", apiId)
            .put("api_hash", apiHash)
            .put("system_language_code", appContext.resources.configuration.locales[0].language.ifBlank { "en" })
            .put("device_model", Build.MODEL ?: "Android")
            .put("system_version", Build.VERSION.RELEASE ?: "Android")
            .put("application_version", "0.1.0-alpha01")
            .put("enable_storage_optimizer", true)
        clientId?.let { JsonClient.send(it, parameters.toString()) }
    }

    private companion object { const val TAG = "SuyzissGram-TDLib" }
}
