package com.example.pearos.ui.apps

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.R
import com.example.pearos.PearUiState
import com.example.pearos.model.PearBuiltInApp
import com.example.pearos.model.PearWallpapers
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PearBlue
import com.example.ui.theme.PearCrimson
import com.example.ui.theme.PearEmerald
import com.example.ui.theme.PearLightOnSurface
import com.example.ui.theme.PearLightSecondaryText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TerminalAppContent(
    state: PearUiState,
    onLaunchByName: (String) -> String?
) {
    val history = remember {
        mutableStateListOf(
            "PearOS 1.0 Android Launcher Shell",
            "Type 'help' for available commands."
        )
    }
    var command by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0A0A0C),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                items(history) { line ->
                    Text(
                        text = line,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        color = Color(0xFF33FF66)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                placeholder = { Text("help | ls | apps | open <app>") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val raw = command.trim()
                    if (raw.isEmpty()) return@Button
                    history.add("$ $raw")
                    command = ""
                    val lc = raw.lowercase()
                    when {
                        lc == "help" -> history.add("Commands: help, about, ls, apps, files, open <app>, date, uname, clear")
                        lc == "about" -> history.add("PearOS Android Home Launcher • ${state.installedApps.size} Android apps indexed")
                        lc == "ls" -> history.add(state.homeBuiltInApps.joinToString(" ") { it.id })
                        lc == "apps" -> history.add(
                            if (state.installedApps.isEmpty()) "(none)"
                            else state.installedApps.take(20).joinToString(", ") { it.label }
                        )
                        lc == "files" -> history.add(state.persisted.filesMap.keys.joinToString(" "))
                        lc == "date" -> history.add(SimpleDateFormat("EEE MMM d HH:mm:ss z yyyy", Locale.getDefault()).format(Date()))
                        lc == "uname" -> history.add("PearOS pearboard android-${Build.VERSION.SDK_INT}")
                        lc == "clear" -> {
                            history.clear()
                            history.add("PearOS 1.0")
                        }
                        lc.startsWith("open ") -> {
                            val target = raw.substring(5).trim()
                            val launched = onLaunchByName(target)
                            history.add(if (launched != null) "Launching $launched…" else "App not found: $target")
                        }
                        else -> history.add("Unknown command: $raw")
                    }
                    scope.launch {
                        listState.animateScrollToItem((history.size - 1).coerceAtLeast(0))
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                modifier = Modifier.height(52.dp)
            ) {
                Text("Run")
            }
        }
    }
}

private data class ChatBubble(val isMe: Boolean, val text: String)

@Composable
fun MessagesAppContent(
    onOpenSystemSms: () -> Unit
) {
    val messages = remember {
        mutableStateListOf(
            ChatBubble(false, "Hey! Welcome to PearOS Messages."),
            ChatBubble(false, "Tap the SMS button above anytime to open your Android messaging app.")
        )
    }
    var draft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenSystemSms,
                shape = RoundedCornerShape(999.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Open Android SMS")
            }
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(messages) { msg ->
                Box(
                    contentAlignment = if (msg.isMe) Alignment.CenterEnd else Alignment.CenterStart,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (msg.isMe) PearBlue else Color(0xFFE5E5EA),
                        modifier = Modifier.padding(
                            start = if (msg.isMe) 48.dp else 0.dp,
                            end = if (msg.isMe) 0.dp else 48.dp
                        )
                    ) {
                        Text(
                            text = msg.text,
                            color = if (msg.isMe) Color.White else PearLightOnSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("PearMessage") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val t = draft.trim()
                    if (t.isNotEmpty()) {
                        messages.add(ChatBubble(true, t))
                        draft = ""
                        val replies = listOf("Sounds great!", "PearOS Launcher running smoothly.", "Got it!", "Nice!")
                        messages.add(ChatBubble(false, replies.random()))
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                modifier = Modifier.size(50.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
fun MusicAppContent() {
    val scope = rememberCoroutineScope()
    var playing by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFC3C44))
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Pear Tones Chime", style = MaterialTheme.typography.titleMedium)
                        Text("Native PCM synth chord", style = MaterialTheme.typography.bodyMedium, color = PearLightSecondaryText)
                    }
                }
                Button(
                    onClick = {
                        if (!playing) {
                            playing = true
                            scope.launch(Dispatchers.IO) {
                                playSynthArpeggio()
                                playing = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC3C44))
                ) {
                    Text(if (playing) "Playing…" else "Play")
                }
            }
        }
    }
}

private fun playSynthArpeggio() {
    val sampleRate = 22050
    val notes = listOf(523.25, 659.25, 783.99, 1046.50)
    val noteSamples = (sampleRate * 0.22).toInt()
    val totalSamples = noteSamples * notes.size
    val pcm = ShortArray(totalSamples)

    notes.forEachIndexed { nIdx, freq ->
        val offset = nIdx * noteSamples
        for (i in 0 until noteSamples) {
            val env = 1.0 - (i.toDouble() / noteSamples)
            val sample = sin(2.0 * PI * freq * i / sampleRate) * env * 0.35
            pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
    }

    runCatching {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        Thread.sleep(950L)
        track.stop()
        track.release()
    }
}

@Composable
fun MemosAppContent() {
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionDeniedNote = !granted
    }

    val memoDir = remember { File(context.filesDir, "pear_memos").apply { mkdirs() } }
    var memoFiles by remember { mutableStateOf(memoDir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()) }
    var recording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingPath by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { recorder?.stop() }
            runCatching { recorder?.release() }
            runCatching { player?.release() }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!hasMicPermission) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.mic_permission_needed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearLightOnSurface
                    )
                    if (permissionDeniedNote) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Microphone access was denied. Enable it in Android Settings or grant below.",
                            style = MaterialTheme.typography.labelMedium,
                            color = PearCrimson
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PearBlue)
                    ) {
                        Text(stringResource(R.string.grant_permission))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Button(
            onClick = {
                if (!hasMicPermission) {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    return@Button
                }
                if (!recording) {
                    val outFile = File(memoDir, "memo_${System.currentTimeMillis()}.m4a")
                    val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        MediaRecorder(context)
                    } else {
                        @Suppress("DEPRECATION")
                        MediaRecorder()
                    }
                    runCatching {
                        mr.setAudioSource(MediaRecorder.AudioSource.MIC)
                        mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                        mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                        mr.setOutputFile(outFile.absolutePath)
                        mr.prepare()
                        mr.start()
                        recorder = mr
                        recording = true
                    }.onFailure {
                        mr.release()
                    }
                } else {
                    runCatching {
                        recorder?.stop()
                        recorder?.release()
                    }
                    recorder = null
                    recording = false
                    memoFiles = memoDir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (recording) PearCrimson else Color(0xFFFF2D55)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(if (recording) Icons.Rounded.Stop else Icons.Rounded.Mic, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (recording) "Stop Recording" else "Record Voice Memo")
        }

        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(memoFiles, key = { it.absolutePath }) { file ->
                val isPlayingThis = playingPath == file.absolutePath
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.name, style = MaterialTheme.typography.titleMedium)
                            Text("${file.length() / 1024} KB", style = MaterialTheme.typography.labelMedium, color = PearLightSecondaryText)
                        }
                        Button(
                            onClick = {
                                runCatching { player?.release() }
                                if (isPlayingThis) {
                                    playingPath = null
                                } else {
                                    val mp = MediaPlayer().apply {
                                        setDataSource(file.absolutePath)
                                        prepare()
                                        setOnCompletionListener { playingPath = null }
                                        start()
                                    }
                                    player = mp
                                    playingPath = file.absolutePath
                                }
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPlayingThis) "Stop" else "Play")
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserAppContent(
    onOpenExternal: (String) -> Unit
) {
    var urlInput by remember { mutableStateOf("https://example.com") }
    var activeUrl by remember { mutableStateOf("https://example.com") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val u = urlInput.trim().let {
                        if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
                    }
                    urlInput = u
                    activeUrl = u
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                modifier = Modifier.height(52.dp)
            ) {
                Text("Go")
            }
            OutlinedButton(
                onClick = { onOpenExternal(activeUrl) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open external")
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        webViewClient = WebViewClient()
                        loadUrl(activeUrl)
                    }
                },
                update = { webView ->
                    if (webView.url != activeUrl) {
                        webView.loadUrl(activeUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun StoreAppContent(
    installedExtras: Set<String>,
    onInstallExtra: (String) -> Unit,
    onOpenApp: (PearBuiltInApp) -> Unit
) {
    val storeItems = listOf(
        Triple(PearBuiltInApp.SNAKE, "Classic arcade Snake with swipe & D-pad controls.", "Arcade"),
        Triple(PearBuiltInApp.PAINT, "Draw artwork and save directly to PearOS Photos.", "Creativity")
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        storeItems.forEach { (app, desc, category) ->
            val installed = installedExtras.contains(app.id)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(app.containerColor)
                            .border(0.5.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    ) {
                        Icon(app.icon, contentDescription = app.label, tint = app.iconTint, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.label, style = MaterialTheme.typography.titleMedium)
                        Text(category, style = MaterialTheme.typography.labelSmall, color = PearBlue)
                        Text(desc, style = MaterialTheme.typography.bodyMedium, color = PearLightSecondaryText)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (!installed) onInstallExtra(app.id)
                            onOpenApp(app)
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PearBlue)
                    ) {
                        Text(if (installed) "Open" else "Get")
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsAppContent(
    state: PearUiState,
    onOpenDefaultHomeSettings: () -> Unit,
    onSelectWallpaper: (Int) -> Unit,
    onChangePasscode: () -> Unit,
    onRemovePasscode: () -> Unit,
    onUnhideAllApps: () -> Unit,
    onRerunSetup: () -> Unit,
    onResetAll: () -> Unit
) {
    var confirmErase by remember { mutableStateOf(false) }

    if (confirmErase) {
        AlertDialog(
            onDismissRequest = { confirmErase = false },
            title = { Text("Reset PearOS Data?") },
            text = { Text("This clears saved notes, files, events, reminders, drawings, and passcode settings.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmErase = false
                    onResetAll()
                }) {
                    Text("Erase", color = PearCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmErase = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Default Android Home Launcher", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (state.isDefaultHome) stringResource(R.string.default_launcher_active)
                        else "Tap to set PearOS as your Android Home app",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.isDefaultHome) PearEmerald else PearLightSecondaryText
                    )
                }
                Button(
                    onClick = onOpenDefaultHomeSettings,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PearBlue)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.isDefaultHome) "Active" else "Set")
                }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Wallpaper", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PearWallpapers.forEach { preset ->
                        val selected = preset.index == state.persisted.wallpaperIndex
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.verticalGradient(preset.colors))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) PearBlue else Color.LightGray,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectWallpaper(preset.index) }
                        )
                    }
                }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(16.dp)
            ) {
                Column {
                    Text("Passcode Lock", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (state.persisted.passcode != null) "4-digit passcode enabled" else "Not set",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearLightSecondaryText
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.persisted.passcode != null) {
                        OutlinedButton(onClick = onRemovePasscode) { Text("Remove") }
                    }
                    Button(
                        onClick = onChangePasscode,
                        colors = ButtonDefaults.buttonColors(containerColor = PearBlue)
                    ) {
                        Text(if (state.persisted.passcode != null) "Change" else "Set")
                    }
                }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(16.dp)
            ) {
                Column {
                    Text("Hidden Android Apps", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${state.persisted.hiddenPackages.size} hidden • ${state.installedApps.size} total installed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearLightSecondaryText
                    )
                }
                if (state.persisted.hiddenPackages.isNotEmpty()) {
                    OutlinedButton(onClick = onUnhideAllApps) { Text("Restore All") }
                }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(16.dp)
            ) {
                Column {
                    Text("Boot & Setup Wizard", style = MaterialTheme.typography.titleMedium)
                    Text("Replay the PearOS welcome flow", style = MaterialTheme.typography.bodyMedium, color = PearLightSecondaryText)
                }
                OutlinedButton(onClick = onRerunSetup) { Text("Replay") }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(16.dp)
            ) {
                Column {
                    Text("Reset PearOS", style = MaterialTheme.typography.titleMedium)
                    Text("Wipe local PearOS data", style = MaterialTheme.typography.bodyMedium, color = PearLightSecondaryText)
                }
                Button(
                    onClick = { confirmErase = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PearCrimson)
                ) {
                    Text("Erase")
                }
            }
        }
    }
}

@Composable
fun WeatherAppContent(region: String) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF0A84FF), Color(0xFF38BDF8))))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            Icon(Icons.Rounded.WbSunny, contentDescription = "Sunny", tint = Color(0xFFFFD60A), modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(10.dp))
            Text("72°", fontSize = 54.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("$region • Sunny", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text("High 75° • Low 62° (demo forecast)", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun TipsAppContent() {
    val tips = listOf(
        "Set as Default Home" to "Tap the Default Home banner or open Settings → Default Android Home Launcher to replace your system home screen.",
        "Dynamic Island & Control Center" to "Tap the Dynamic Island pill or the right status cluster for Wi-Fi, Flashlight, Brightness Dimmer, and Lock.",
        "Notifications & App Switcher" to "Tap the top-left clock for Notifications. Double-tap the bottom home pill (or tap the layers icon) for Recent Apps.",
        "Customize Dock & Hide Apps" to "Long-press any Android or PearOS app icon to Pin/Unpin it on your Dock, view App Info, or hide it."
    )
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        items(tips) { (title, desc) ->
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = PearLightOnSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = PearLightSecondaryText)
                }
            }
        }
    }
}

@Composable
fun PhoneFallbackAppContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Icon(Icons.Rounded.Phone, contentDescription = null, tint = PearEmerald, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text("Phone Dialer", style = MaterialTheme.typography.titleLarge)
        Text(
            "No phone dialer app detected on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = PearLightSecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
fun BuiltInSummaryAppContent(app: PearBuiltInApp) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(18.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(app.containerColor)
            ) {
                Icon(app.icon, contentDescription = app.label, tint = app.iconTint)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(app.label, style = MaterialTheme.typography.titleLarge)
                Text(
                    "Included utility tile in PearOS Launcher",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearLightSecondaryText
                )
            }
        }
    }
}
