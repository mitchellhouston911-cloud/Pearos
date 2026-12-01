package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pearos.PearOsViewModel
import com.example.pearos.PearUiState
import com.example.pearos.model.LauncherItem
import com.example.pearos.model.PearBuiltInApp
import com.example.pearos.model.PearScreen
import com.example.pearos.ui.apps.BrowserAppContent
import com.example.pearos.ui.apps.BuiltInSummaryAppContent
import com.example.pearos.ui.apps.CalculatorAppContent
import com.example.pearos.ui.apps.CalendarAppContent
import com.example.pearos.ui.apps.ClockAppContent
import com.example.pearos.ui.apps.FilesAppContent
import com.example.pearos.ui.apps.MemosAppContent
import com.example.pearos.ui.apps.MessagesAppContent
import com.example.pearos.ui.apps.MusicAppContent
import com.example.pearos.ui.apps.NotesAppContent
import com.example.pearos.ui.apps.PaintAppContent
import com.example.pearos.ui.apps.PearAppScaffold
import com.example.pearos.ui.apps.PhoneFallbackAppContent
import com.example.pearos.ui.apps.PhotosAppContent
import com.example.pearos.ui.apps.RemindersAppContent
import com.example.pearos.ui.apps.SettingsAppContent
import com.example.pearos.ui.apps.SnakeGameAppContent
import com.example.pearos.ui.apps.StoreAppContent
import com.example.pearos.ui.apps.TerminalAppContent
import com.example.pearos.ui.apps.TipsAppContent
import com.example.pearos.ui.apps.WeatherAppContent
import com.example.pearos.ui.screens.AppContextMenuDialog
import com.example.pearos.ui.screens.AppSwitcherOverlay
import com.example.pearos.ui.screens.BootScreen
import com.example.pearos.ui.screens.ControlCenterOverlay
import com.example.pearos.ui.screens.HelloScreen
import com.example.pearos.ui.screens.HomeLauncherScreen
import com.example.pearos.ui.screens.InstallerLogScreen
import com.example.pearos.ui.screens.NotificationsOverlay
import com.example.pearos.ui.screens.PasscodeScreen
import com.example.pearos.ui.screens.SetupChoiceScreen
import com.example.pearos.ui.screens.SetupLockScreen
import com.example.pearos.ui.screens.WifiSetupScreen
import com.example.ui.theme.PearOsTheme

class MainActivity : ComponentActivity() {

    private val viewModel: PearOsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemStatusBar()
        setContent {
            PearOsTheme(dynamicColor = false) {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                PearOsLauncherRoot(state = state, viewModel = viewModel)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemStatusBar()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME) || intent.action == Intent.ACTION_MAIN) {
            viewModel.onHomeButtonPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemStatusBar()
        viewModel.refreshSystemStatus()
        viewModel.refreshInstalledApps()
    }

    private fun hideSystemStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }
}

@Composable
private fun PearOsLauncherRoot(
    state: PearUiState,
    viewModel: PearOsViewModel
) {
    if (!state.isInitialized) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black))
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.currentScreen) {
            PearScreen.BOOT -> BootScreen(
                onBootComplete = { viewModel.navigateTo(PearScreen.HELLO) }
            )

            PearScreen.HELLO -> HelloScreen(
                state = state,
                onStartSetup = {
                    if (state.persisted.setupCompleted) {
                        if (state.persisted.passcode != null) {
                            viewModel.startPasscodeFlow(create = false)
                        } else {
                            viewModel.navigateTo(PearScreen.HOME)
                        }
                    } else {
                        viewModel.navigateTo(PearScreen.LANGUAGE)
                    }
                }
            )

            PearScreen.LANGUAGE -> SetupChoiceScreen(
                state = state,
                title = "Welcome to PearOS",
                subtitle = "Select language for PearOS Launcher.",
                options = listOf("English", "Español", "Français", "日本語", "中文"),
                selectedOption = state.persisted.selectedLanguage,
                onSelectOption = viewModel::selectLanguage,
                onContinue = { viewModel.navigateTo(PearScreen.REGION) },
                onBack = { viewModel.navigateTo(PearScreen.HELLO) }
            )

            PearScreen.REGION -> SetupChoiceScreen(
                state = state,
                title = "Select Region",
                subtitle = "Choose your region for Clock and Weather widgets.",
                options = listOf("United States", "United Kingdom", "Canada", "Australia", "Japan"),
                selectedOption = state.persisted.selectedRegion,
                onSelectOption = viewModel::selectRegion,
                onContinue = { viewModel.navigateTo(PearScreen.WIFI) },
                onBack = { viewModel.navigateTo(PearScreen.LANGUAGE) }
            )

            PearScreen.WIFI -> WifiSetupScreen(
                state = state,
                onOpenSystemWifi = viewModel::openWifiSettings,
                onActivated = { viewModel.navigateTo(PearScreen.SETUP_LOCK) },
                onBack = { viewModel.navigateTo(PearScreen.REGION) }
            )

            PearScreen.SETUP_LOCK -> SetupLockScreen(
                state = state,
                onInstallToHome = { viewModel.navigateTo(PearScreen.INSTALLER) },
                onBack = { viewModel.navigateTo(PearScreen.WIFI) }
            )

            PearScreen.INSTALLER -> InstallerLogScreen(
                state = state,
                onFinished = { viewModel.startPasscodeFlow(create = true) }
            )

            PearScreen.PASSCODE -> PasscodeScreen(
                state = state,
                onDigit = viewModel::onPasscodeDigit,
                onDelete = viewModel::onPasscodeDelete,
                onSkip = viewModel::skipPasscode
            )

            PearScreen.HOME -> {
                HomeLauncherScreen(
                    state = state,
                    onSpotlightChange = viewModel::updateSpotlightQuery,
                    onOpenItem = viewModel::openLauncherItem,
                    onLongPressItem = viewModel::showContextMenu,
                    onOpenClockWidget = { viewModel.openBuiltInApp(PearBuiltInApp.CLOCK) },
                    onOpenWeatherWidget = { viewModel.openBuiltInApp(PearBuiltInApp.WEATHER) },
                    onToggleControlCenter = { viewModel.toggleControlCenter() },
                    onToggleNotifications = { viewModel.toggleNotifications() },
                    onToggleAppSwitcher = { viewModel.toggleAppSwitcher() },
                    onOpenDefaultHomeSettings = viewModel::openHomeLauncherSettings,
                    onDismissBanner = viewModel::dismissDefaultHomeBanner
                )

                AnimatedVisibility(
                    visible = state.activeBuiltInApp != null,
                    enter = fadeIn() + slideInVertically { it / 6 },
                    exit = fadeOut() + slideOutVertically { it / 6 }
                ) {
                    val activeApp = state.activeBuiltInApp
                    if (activeApp != null) {
                        PearAppScaffold(
                            title = activeApp.label,
                            state = state,
                            onClose = viewModel::closeBuiltInApp,
                            onOpenControlCenter = { viewModel.toggleControlCenter(true) },
                            onOpenNotifications = { viewModel.toggleNotifications(true) }
                        ) {
                            BuiltInAppRouter(app = activeApp, state = state, viewModel = viewModel)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.showControlCenter,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ControlCenterOverlay(
                state = state,
                onDismiss = { viewModel.toggleControlCenter(false) },
                onOpenWifiSettings = viewModel::openWifiSettings,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onDimChange = viewModel::setDimAmount,
                onLockDevice = viewModel::lockDevice,
                onOpenSettingsApp = {
                    viewModel.toggleControlCenter(false)
                    viewModel.openBuiltInApp(PearBuiltInApp.SETTINGS)
                },
                onOpenDefaultHome = viewModel::openHomeLauncherSettings
            )
        }

        AnimatedVisibility(
            visible = state.showNotifications,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NotificationsOverlay(
                state = state,
                onClearAll = viewModel::clearNotifications,
                onDismiss = { viewModel.toggleNotifications(false) }
            )
        }

        AnimatedVisibility(
            visible = state.showAppSwitcher,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            AppSwitcherOverlay(
                recents = state.recentApps,
                onOpenRecent = { entry ->
                    viewModel.toggleAppSwitcher(false)
                    if (entry.builtInApp != null) {
                        viewModel.openBuiltInApp(entry.builtInApp)
                    } else if (entry.androidApp != null) {
                        viewModel.openAndroidApp(entry.androidApp)
                    }
                },
                onClearRecents = viewModel::clearRecents,
                onDismiss = { viewModel.toggleAppSwitcher(false) }
            )
        }

        state.contextMenuTarget?.let { target ->
            AppContextMenuDialog(
                item = target,
                isPinnedToDock = state.persisted.dockKeys.contains(target.key),
                onToggleDockPin = { viewModel.toggleDockPin(target) },
                onOpenAppInfo = if (target is LauncherItem.AndroidApp) viewModel::openAppInfo else null,
                onHideApp = if (target is LauncherItem.AndroidApp) viewModel::toggleHideAndroidApp else null,
                onDismiss = { viewModel.showContextMenu(null) }
            )
        }

        // Visual Screen Flash Fallback (when device lacks camera flash hardware)
        if (state.screenFlashFallback) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.85f))
            )
        }

        // Visual Display Dimmer Overlay from Control Center
        if (state.dimAmount > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = state.dimAmount))
            )
        }
    }
}

@Composable
private fun BuiltInAppRouter(
    app: PearBuiltInApp,
    state: PearUiState,
    viewModel: PearOsViewModel
) {
    when (app) {
        PearBuiltInApp.NOTES -> NotesAppContent(
            initialNotes = state.persisted.notesContent,
            onSaveNotes = viewModel::saveNotes
        )
        PearBuiltInApp.FILES -> FilesAppContent(
            files = state.persisted.filesMap,
            onSaveFiles = viewModel::saveFiles
        )
        PearBuiltInApp.CALENDAR -> CalendarAppContent(
            events = state.persisted.calendarEvents,
            onAddEvent = viewModel::addCalendarEvent,
            onRemoveEvent = viewModel::removeCalendarEvent
        )
        PearBuiltInApp.REMINDERS -> RemindersAppContent(
            reminders = state.persisted.reminders,
            onAdd = viewModel::addReminder,
            onToggle = viewModel::toggleReminder,
            onDelete = viewModel::deleteReminder
        )
        PearBuiltInApp.CALC -> CalculatorAppContent()
        PearBuiltInApp.PAINT -> PaintAppContent(
            onSaveBitmap = viewModel::savePaintingBitmap
        )
        PearBuiltInApp.PHOTOS -> PhotosAppContent(
            savedPhotoPaths = state.persisted.savedPhotoPaths,
            onSaveImportedBitmap = viewModel::savePaintingBitmap,
            onDeletePhoto = viewModel::removeSavedPhoto
        )
        PearBuiltInApp.SNAKE -> SnakeGameAppContent(
            highScore = state.persisted.snakeHighScore,
            onNewHighScore = viewModel::updateSnakeHighScore
        )
        PearBuiltInApp.CLOCK -> ClockAppContent(
            currentTimeText = state.currentTimeText,
            region = state.persisted.selectedRegion
        )
        PearBuiltInApp.TERMINAL -> TerminalAppContent(
            state = state,
            onLaunchByName = viewModel::launchByNameFromTerminal
        )
        PearBuiltInApp.MESSAGES -> MessagesAppContent(
            onOpenSystemSms = viewModel::openSystemSms
        )
        PearBuiltInApp.MUSIC -> MusicAppContent()
        PearBuiltInApp.MEMOS -> MemosAppContent()
        PearBuiltInApp.BROWSER -> BrowserAppContent(
            onOpenExternal = viewModel::openExternalUrl
        )
        PearBuiltInApp.STORE -> StoreAppContent(
            installedExtras = state.persisted.installedExtras,
            onInstallExtra = viewModel::installExtraApp,
            onOpenApp = viewModel::openBuiltInApp
        )
        PearBuiltInApp.SETTINGS -> SettingsAppContent(
            state = state,
            onOpenDefaultHomeSettings = viewModel::openHomeLauncherSettings,
            onSelectWallpaper = viewModel::setWallpaper,
            onChangePasscode = { viewModel.startPasscodeFlow(create = true, returnToSettings = true) },
            onRemovePasscode = viewModel::removePasscode,
            onUnhideAllApps = viewModel::unhideAllApps,
            onRerunSetup = viewModel::rerunSetupWizard,
            onResetAll = viewModel::resetAllData
        )
        PearBuiltInApp.WEATHER -> WeatherAppContent(region = state.persisted.selectedRegion)
        PearBuiltInApp.TIPS -> TipsAppContent()
        PearBuiltInApp.PHONE -> PhoneFallbackAppContent()
        else -> BuiltInSummaryAppContent(app = app)
    }
}
