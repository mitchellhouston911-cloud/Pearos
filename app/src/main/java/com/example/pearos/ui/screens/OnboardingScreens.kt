package com.example.pearos.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.pearos.PearUiState
import com.example.pearos.model.PasscodeMode
import com.example.pearos.model.PearScreen
import com.example.pearos.ui.components.PearLogoEmblem
import com.example.pearos.ui.components.PearStatusBar
import com.example.pearos.ui.components.pearTopInsetPadding
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PearBlue
import com.example.ui.theme.PearEmerald
import com.example.ui.theme.PearLightBackground
import com.example.ui.theme.PearLightOnSurface
import com.example.ui.theme.PearLightSecondaryText
import kotlinx.coroutines.delay

@Composable
fun BootScreen(onBootComplete: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (progress < 1f) {
            delay(260L)
            progress = (progress + 0.25f).coerceAtMost(1f)
        }
        delay(200L)
        onBootComplete()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pearTopInsetPadding()
            .navigationBarsPadding()
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PearLogoEmblem(size = 86.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.boot_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(22.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = Color.White,
                trackColor = Color(0xFF333338),
                modifier = Modifier
                    .width(170.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
fun HelloScreen(
    state: PearUiState,
    onStartSetup: () -> Unit
) {
    val greetings = remember {
        listOf(
            "Hello", "Hola", "Bonjour", "Hallo", "Ciao", "Olá",
            "こんにちは", "你好", "안녕하세요", "مرحبا", "Привет", "नमस्ते"
        )
    }
    var index by remember { mutableIntStateOf(0) }
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1800L)
            index = (index + 1) % greetings.size
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(PearLightBackground)
            .pearTopInsetPadding()
            .navigationBarsPadding()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = { dragAccumulated = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                        if (dragAccumulated < -120f) {
                            dragAccumulated = 0f
                            onStartSetup()
                        }
                    }
                )
            }
    ) {
        PearStatusBar(
            timeText = state.currentTimeText,
            batteryPercent = state.batteryPercent,
            isLightContent = false,
            isWifiConnected = state.isWifiConnected,
            flashlightOn = false,
            notificationCount = 0
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedContent(
                    targetState = greetings[index],
                    transitionSpec = {
                        (fadeIn(tween(320)) + slideInVertically { it / 3 })
                            .togetherWith(fadeOut(tween(240)))
                    },
                    label = "helloGreeting"
                ) { word ->
                    Text(
                        text = word,
                        style = MaterialTheme.typography.displayLarge,
                        color = PearLightOnSurface,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.hello_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearLightSecondaryText
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 28.dp)
        ) {
            Button(
                onClick = onStartSetup,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PearLightOnSurface,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("hello_start_button")
            ) {
                Text(
                    text = stringResource(R.string.swipe_to_start),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "PearOS Launcher • Clean-room Android experience",
                style = MaterialTheme.typography.labelMedium,
                color = PearLightSecondaryText
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .width(134.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(PearLightOnSurface.copy(alpha = 0.85f))
            )
        }
    }
}

@Composable
fun SetupChoiceScreen(
    state: PearUiState,
    title: String,
    subtitle: String,
    options: List<String>,
    selectedOption: String,
    onSelectOption: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PearLightBackground)
            .pearTopInsetPadding()
            .navigationBarsPadding()
    ) {
        PearStatusBar(
            timeText = state.currentTimeText,
            batteryPercent = state.batteryPercent,
            isLightContent = false,
            isWifiConnected = state.isWifiConnected,
            flashlightOn = false,
            notificationCount = 0
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = PearLightOnSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = PearLightSecondaryText
            )
            Spacer(Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    options.forEachIndexed { idx, opt ->
                        val isSelected = opt == selectedOption
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectOption(opt) }
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                                .testTag("setup_option_${opt.lowercase().replace(" ", "_")}")
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PearLightOnSurface,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = PearBlue
                                )
                            }
                        }
                        if (idx < options.lastIndex) {
                            HorizontalDivider(color = Color(0xFFE8E8EA))
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("setup_continue_button")
            ) {
                Text("Continue", style = MaterialTheme.typography.titleMedium)
            }
            if (onBack != null) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Back", color = PearBlue)
                }
            }
        }
    }
}

@Composable
fun WifiSetupScreen(
    state: PearUiState,
    onOpenSystemWifi: () -> Unit,
    onActivated: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val networks = remember { listOf("Device Wi-Fi / Active Network", "HomeFiber-5G", "StudioMesh-6E") }
    var selected by remember { mutableStateOf(networks.first()) }
    var activating by remember { mutableStateOf(false) }

    LaunchedEffect(activating) {
        if (activating) {
            delay(1400L)
            activating = false
            onActivated()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PearLightBackground)
            .pearTopInsetPadding()
            .navigationBarsPadding()
    ) {
        PearStatusBar(
            timeText = state.currentTimeText,
            batteryPercent = state.batteryPercent,
            isLightContent = false,
            isWifiConnected = state.isWifiConnected,
            flashlightOn = false,
            notificationCount = 0
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Choose Wi-Fi",
                style = MaterialTheme.typography.headlineLarge,
                color = PearLightOnSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (state.isWifiConnected) "Connected to Android Wi-Fi. Ready to activate PearOS Launcher."
                else "Select a network or configure Wi-Fi in Android Settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = PearLightSecondaryText
            )
            Spacer(Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    networks.forEachIndexed { idx, net ->
                        val isSelected = net == selected
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected = net }
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Wifi,
                                    contentDescription = null,
                                    tint = if (isSelected) PearBlue else PearLightSecondaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = net,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PearLightOnSurface
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = PearBlue)
                            }
                        }
                        if (idx < networks.lastIndex) {
                            HorizontalDivider(color = Color(0xFFE8E8EA))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            TextButton(
                onClick = onOpenSystemWifi,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Open Android Wi-Fi Settings", color = PearBlue)
            }

            if (activating) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        CircularProgressIndicator(
                            color = PearBlue,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Configuring PearOS Launcher…",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearLightOnSurface
                            )
                            Text(
                                text = "Indexing installed Android apps",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PearLightSecondaryText
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Button(
                onClick = { activating = true },
                enabled = !activating,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("wifi_activate_button")
            ) {
                Text(if (activating) "Activating…" else "Activate", style = MaterialTheme.typography.titleMedium)
            }
            TextButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Back", color = PearBlue)
            }
        }
    }
}

@Composable
fun SetupLockScreen(
    state: PearUiState,
    onInstallToHome: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var pearId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PearLightBackground)
            .pearTopInsetPadding()
            .navigationBarsPadding()
    ) {
        PearStatusBar(
            timeText = state.currentTimeText,
            batteryPercent = state.batteryPercent,
            isLightContent = false,
            isWifiConnected = state.isWifiConnected,
            flashlightOn = false,
            notificationCount = 0
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "PearOS Launcher Setup",
                style = MaterialTheme.typography.headlineLarge,
                color = PearLightOnSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Optional demo profile, or boot straight into your PearOS Android Home Launcher.",
                style = MaterialTheme.typography.bodyMedium,
                color = PearLightSecondaryText
            )
            Spacer(Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    OutlinedTextField(
                        value = pearId,
                        onValueChange = { pearId = it; errorMsg = null },
                        label = { Text("Pear ID (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMsg = null },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = errorMsg!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (pearId.isBlank() || password.isBlank()) {
                                errorMsg = "Demo sign-in skipped — tap Install PearOS → Home below."
                            } else {
                                onInstallToHome()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Continue with Pear ID", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onInstallToHome,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PearLightOnSurface,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("install_pearos_home_button")
                    ) {
                        Text("Install PearOS → Home", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Clean-room Android Home Launcher. Discovers your installed Android apps automatically.",
                        style = MaterialTheme.typography.labelSmall,
                        color = PearLightSecondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 22.dp, vertical = 14.dp)
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Back", color = PearBlue)
            }
        }
    }
}

@Composable
fun InstallerLogScreen(
    state: PearUiState,
    onFinished: () -> Unit
) {
    val lines = remember(state.installedApps.size) {
        listOf(
            "[*] initializing PearOS launcher runtime…",
            "[*] indexing ${state.installedApps.size} installed Android apps… ok",
            "[*] configuring Dynamic Island & Control Center…",
            "[*] seeding built-in PearOS utilities… ok",
            "[*] starting PearBoard home service…",
            "[✓] SUCCESS — ready for passcode setup"
        )
    }
    val shown = remember { mutableStateListOf<String>() }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        lines.forEach { line ->
            delay(280L)
            shown.add(line)
            listState.animateScrollToItem((shown.size - 1).coerceAtLeast(0))
        }
        delay(450L)
        onFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pearTopInsetPadding()
            .navigationBarsPadding()
    ) {
        PearStatusBar(
            timeText = state.currentTimeText,
            batteryPercent = state.batteryPercent,
            isLightContent = true,
            isWifiConnected = state.isWifiConnected,
            flashlightOn = false,
            notificationCount = 0
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Text(
                    text = "// PearOS launcher installer log",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E93)
                )
            }
            items(shown) { line ->
                Text(
                    text = line,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp,
                    color = if (line.startsWith("[✓]")) PearEmerald else Color(0xFFD6F5D6)
                )
            }
        }

        LinearProgressIndicator(
            progress = { shown.size / lines.size.toFloat() },
            color = PearEmerald,
            trackColor = Color(0xFF222226),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text(
            text = "Installing PearOS Launcher…",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF8E8E93),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 24.dp)
        )
    }
}

@Composable
fun PasscodeScreen(
    state: PearUiState,
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101014))
            .pearTopInsetPadding()
            .navigationBarsPadding()
    ) {
        PearStatusBar(
            timeText = state.currentTimeText,
            batteryPercent = state.batteryPercent,
            isLightContent = true,
            isWifiConnected = state.isWifiConnected,
            flashlightOn = false,
            notificationCount = 0
        )

        Spacer(Modifier.weight(0.5f))

        Text(
            text = when (state.passcodeMode) {
                PasscodeMode.CREATE -> "Create Passcode"
                PasscodeMode.CONFIRM -> "Confirm Passcode"
                PasscodeMode.ENTER -> "Enter Passcode"
            },
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = state.passcodeSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = if (state.passcodeError) Color(0xFFFF453A) else Color(0xFFAEAEB2)
        )

        Spacer(Modifier.height(22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) { idx ->
                val filled = idx < state.passcodeBuffer.length
                Box(
                    modifier = Modifier
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(if (filled) Color.White else Color.Transparent)
                        .then(
                            if (!filled) {
                                Modifier.background(Color.White.copy(alpha = 0.14f))
                            } else Modifier
                        )
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "DEL")
        )
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    row.forEach { key ->
                        when (key) {
                            "" -> Spacer(Modifier.size(76.dp))
                            "DEL" -> Surface(
                                onClick = onDelete,
                                shape = CircleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .size(76.dp)
                                    .testTag("passcode_delete_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Delete digit",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            else -> Surface(
                                onClick = { onDigit(key) },
                                shape = CircleShape,
                                color = Color(0xFF2C2C32),
                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier
                                    .size(76.dp)
                                    .testTag("passcode_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(0.5f))

        if (state.passcodeMode != PasscodeMode.ENTER) {
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .padding(bottom = 20.dp)
                    .height(48.dp)
                    .testTag("passcode_skip_button")
            ) {
                Text(
                    text = "Skip Passcode",
                    color = Color(0xFF64D2FF),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        } else {
            Spacer(Modifier.height(28.dp))
        }
    }
}
