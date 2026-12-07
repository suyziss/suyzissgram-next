package com.suyzissgram.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suyzissgram.BuildConfig
import com.suyzissgram.core.telegram.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuyzissGramApp() {
    val context = LocalContext.current
    val client = remember { TdLibClient(context, BuildConfig.TELEGRAM_API_ID, BuildConfig.TELEGRAM_API_HASH) }
    val auth by client.authState.collectAsStateWithLifecycle()
    val chats by client.chats.collectAsStateWithLifecycle()
    val messages by client.messages.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var selectedChat by remember { mutableStateOf<TelegramChat?>(null) }
    var search by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var composer by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(client) { client.start() }
    DisposableEffect(client) { onDispose { client.close() } }

    if (auth !is TelegramAuthState.Ready) {
        AuthScreen(auth, phone, { phone = it }, code, { code = it },
            password, { password = it }, busy) {
            busy = true
            scope.launch {
                runCatching {
                    when (auth) {
                        TelegramAuthState.WaitingForPhoneNumber -> client.submitPhoneNumber(phone)
                        TelegramAuthState.WaitingForCode -> client.submitCode(code)
                        TelegramAuthState.WaitingForPassword -> client.submitPassword(password)
                        else -> Unit
                    }
                }
                busy = false
            }
        }
        return
    }

    if (selectedChat != null) {
        val chat = selectedChat!!
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text(chat.title, fontWeight = FontWeight.SemiBold); Text("Telegram", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } },
                    navigationIcon = { IconButton(onClick = { client.closeChat(chat.id); selectedChat = null }) { Icon(Icons.Default.ArrowBack, "Back") } }
                )
            },
            bottomBar = {
                Row(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(composer, { composer = it }, Modifier.weight(1f), placeholder = { Text("Message") }, shape = RoundedCornerShape(28.dp), maxLines = 4)
                    IconButton(onClick = { val text = composer; composer = ""; scope.launch { client.sendText(chat.id, text) } }) { Icon(Icons.Default.Send, "Send", tint = MaterialTheme.colorScheme.primary) }
                }
            }
        ) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp), reverseLayout = false, contentPadding = PaddingValues(vertical = 12.dp)) {
                items(messages.filter { it.chatId == chat.id }, key = { it.id }) { message ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.outgoing) Arrangement.End else Arrangement.Start) {
                        Surface(color = if (message.outgoing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(18.dp), modifier = Modifier.widthIn(max = 300.dp).padding(vertical = 3.dp)) {
                            Text(message.text, Modifier.padding(horizontal = 14.dp, vertical = 10.dp), color = if (message.outgoing) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (tab == 2) "Settings" else "SuyzissGram", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { tab = 2 }) { Icon(Icons.Default.Menu, "Menu") } },
                actions = {
                    if (tab == 0) {
                        IconButton(onClick = { /* search field is shown below */ }) { Icon(Icons.Default.Search, "Search") }
                        IconButton(onClick = { scope.launch { client.loadChats() } }) { Icon(Icons.Default.Edit, "Refresh chats") }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("Chats") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Contacts") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") })
            }
        },
        floatingActionButton = { if (tab == 0) FloatingActionButton(onClick = { tab = 1 }) { Icon(Icons.Default.Edit, "New message") } }
    ) { padding ->
        when (tab) {
            0 -> Column(Modifier.fillMaxSize().padding(padding)) {
                OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search chats") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(28.dp))
                if (chats.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No chats yet", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                LazyColumn {
                    items(chats.filter { it.title.contains(search, true) || it.lastMessage.contains(search, true) }, key = { it.id }) { chat ->
                        Row(Modifier.fillMaxWidth().clickable { selectedChat = chat; scope.launch { client.openChat(chat.id) } }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(52.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                                Text(chat.title.take(1).uppercase(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(chat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(chat.lastMessage.ifBlank { " " }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            if (chat.unreadCount > 0) Badge { Text(chat.unreadCount.toString()) }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f))
                    }
                }
            }
            1 -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text("Contacts are loaded from Telegram in the next update.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            else -> LazyColumn(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                item { Text("Appearance", style = MaterialTheme.typography.titleLarge); Text("AMOLED dark theme · Material 3", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                item { Spacer(Modifier.height(24.dp)); Text("Telegram session", style = MaterialTheme.typography.titleMedium); Text("Your session is stored in the app's private TDLib database.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                item { Spacer(Modifier.height(24.dp)); Text("SuyzissGram 0.2.0-alpha01", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@Composable
private fun AuthScreen(
    state: TelegramAuthState, phone: String, onPhone: (String) -> Unit,
    code: String, onCode: (String) -> Unit, password: String, onPassword: (String) -> Unit,
    busy: Boolean, onSubmit: () -> Unit
) {
    val missing = (state as? TelegramAuthState.Error)?.message
    val waitingPhone = state == TelegramAuthState.WaitingForPhoneNumber
    val waitingCode = state == TelegramAuthState.WaitingForCode
    val waitingPassword = state == TelegramAuthState.WaitingForPassword
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center) {
        Text("SuyzissGram", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Private Telegram client", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        when {
            waitingPhone -> {
                Text("Your phone number", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(phone, onPhone, Modifier.fillMaxWidth(), label = { Text("Phone number") }, placeholder = { Text("+1 234 567 890") }, singleLine = true)
            }
            waitingCode -> {
                Text("Verification code", style = MaterialTheme.typography.titleLarge)
                Text("Enter the code Telegram sent you.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(code, onCode, Modifier.fillMaxWidth(), label = { Text("Code") }, singleLine = true)
            }
            waitingPassword -> {
                Text("Two-step verification", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(password, onPassword, Modifier.fillMaxWidth(), label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
            }
            else -> {
                Text("Setup required", style = MaterialTheme.typography.titleLarge)
                Text(missing ?: "Connecting to TDLib…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Do not share login codes or passwords. API credentials belong in your private GitHub Actions secrets.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (waitingPhone || waitingCode || waitingPassword) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onSubmit, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Please wait…" else "Continue") }
        }
        if (state is TelegramAuthState.Error) {
            Spacer(Modifier.height(12.dp))
            Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
