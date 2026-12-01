package com.example.pearos

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pearos.data.InstalledAppsRepository
import com.example.pearos.data.PearOsPreferences
import com.example.pearos.data.PearPersistedState
import com.example.pearos.model.InstalledAndroidApp
import com.example.pearos.model.LauncherItem
import com.example.pearos.model.PasscodeMode
import com.example.pearos.model.PearBuiltInApp
import com.example.pearos.model.PearNotification
import com.example.pearos.model.PearScreen
import com.example.pearos.model.RecentAppEntry
import com.example.pearos.model.ReminderItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PearUiState(
    val isInitialized: Boolean = false,
    val currentScreen: PearScreen = PearScreen.BOOT,
    val activeBuiltInApp: PearBuiltInApp? = null,
    val showControlCenter: Boolean = false,
    val showNotifications: Boolean = false,
    val showAppSwitcher: Boolean = false,
    val contextMenuTarget: LauncherItem? = null,
    val spotlightQuery: String = "",
    val installedApps: List<InstalledAndroidApp> = emptyList(),
    val isDefaultHome: Boolean = false,
    val isWifiConnected: Boolean = true,
    val flashlightOn: Boolean = false,
    val screenFlashFallback: Boolean = false,
    val dimAmount: Float = 0f,
    val passcodeMode: PasscodeMode = PasscodeMode.CREATE,
    val passcodeFirstEntry: String = "",
    val passcodeBuffer: String = "",
    val passcodeSubtitle: String = "Enter 4 digits for this device",
    val passcodeError: Boolean = false,
    val passcodeReturnToSettings: Boolean = false,
    val recentApps: List<RecentAppEntry> = emptyList(),
    val persisted: PearPersistedState = PearPersistedState(),
    val currentTimeText: String = "9:41",
    val currentDateText: String = "",
    val batteryPercent: Int = 100,
    val homePageResetTrigger: Int = 0
) {
    val homeBuiltInApps: List<PearBuiltInApp>
        get() = PearBuiltInApp.entries.filter { app ->
            !app.storeExtra || persisted.installedExtras.contains(app.id)
        }

    val visibleInstalledApps: List<InstalledAndroidApp>
        get() = installedApps.filterNot { persisted.hiddenPackages.contains(it.packageName) }

    val allSearchableItems: List<LauncherItem>
        get() {
            val builtIns = homeBuiltInApps.map { LauncherItem.BuiltIn(it) }
            val androids = installedApps.map { LauncherItem.AndroidApp(it) }
            return builtIns + androids
        }

    val dockItems: List<LauncherItem>
        get() = persisted.dockKeys.mapNotNull { key ->
            when {
                key.startsWith("builtin:") -> {
                    PearBuiltInApp.fromId(key.removePrefix("builtin:"))?.let { LauncherItem.BuiltIn(it) }
                }
                key.startsWith("pkg:") -> {
                    val pkg = key.removePrefix("pkg:")
                    installedApps.find { it.packageName == pkg }?.let { LauncherItem.AndroidApp(it) }
                }
                else -> null
            }
        }
}

class PearOsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PearOsPreferences(application)
    private val appsRepo = InstalledAppsRepository(application)

    private val _uiState = MutableStateFlow(PearUiState())
    val uiState: StateFlow<PearUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val initial = prefs.stateFlow.first()
            val initialScreen = when {
                !initial.setupCompleted -> PearScreen.BOOT
                initial.isLocked && initial.passcode != null -> PearScreen.PASSCODE
                else -> PearScreen.HOME
            }
            _uiState.update {
                it.copy(
                    isInitialized = true,
                    currentScreen = initialScreen,
                    passcodeMode = if (initialScreen == PearScreen.PASSCODE) PasscodeMode.ENTER else PasscodeMode.CREATE,
                    passcodeSubtitle = if (initialScreen == PearScreen.PASSCODE) "Enter device passcode" else "Enter 4 digits for this device",
                    persisted = initial
                )
            }
            if (initialScreen == PearScreen.HOME && !initial.welcomed) {
                sendWelcomeNotification()
            }
        }

        viewModelScope.launch {
            prefs.stateFlow.collect { saved ->
                _uiState.update { it.copy(persisted = saved) }
            }
        }

        refreshInstalledApps()
        refreshSystemStatus()

        viewModelScope.launch {
            appsRepo.observePackageChanges().collect {
                refreshInstalledApps()
            }
        }

        viewModelScope.launch {
            while (true) {
                updateClockAndBattery()
                delay(15_000L)
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = appsRepo.loadInstalledApps()
            _uiState.update { it.copy(installedApps = apps) }
        }
    }

    fun refreshSystemStatus() {
        _uiState.update {
            it.copy(
                isDefaultHome = appsRepo.isDefaultHomeLauncher(),
                isWifiConnected = appsRepo.isWifiConnected()
            )
        }
        updateClockAndBattery()
    }

    private fun updateClockAndBattery() {
        val now = Date()
        val timeFmt = SimpleDateFormat("h:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        val bm = getApplication<Application>().getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val battery = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 1..100 } ?: 100
        _uiState.update {
            it.copy(
                currentTimeText = timeFmt.format(now),
                currentDateText = dateFmt.format(now),
                batteryPercent = battery
            )
        }
    }

    fun onHomeButtonPressed() {
        val state = _uiState.value
        if (!state.isInitialized) return
        if (state.currentScreen == PearScreen.HOME) {
            _uiState.update {
                it.copy(
                    activeBuiltInApp = null,
                    showControlCenter = false,
                    showNotifications = false,
                    showAppSwitcher = false,
                    contextMenuTarget = null,
                    spotlightQuery = "",
                    homePageResetTrigger = it.homePageResetTrigger + 1
                )
            }
        }
    }

    fun navigateTo(screen: PearScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun selectLanguage(lang: String) {
        viewModelScope.launch { prefs.setLanguage(lang) }
    }

    fun selectRegion(region: String) {
        viewModelScope.launch { prefs.setRegion(region) }
    }

    fun startPasscodeFlow(create: Boolean, returnToSettings: Boolean = false) {
        _uiState.update {
            it.copy(
                currentScreen = PearScreen.PASSCODE,
                activeBuiltInApp = if (returnToSettings) null else it.activeBuiltInApp,
                passcodeMode = if (create) PasscodeMode.CREATE else PasscodeMode.ENTER,
                passcodeFirstEntry = "",
                passcodeBuffer = "",
                passcodeError = false,
                passcodeReturnToSettings = returnToSettings,
                passcodeSubtitle = if (create) "Enter 4 digits for this device" else "Enter device passcode"
            )
        }
    }

    fun onPasscodeDigit(digit: String) {
        val state = _uiState.value
        if (state.passcodeBuffer.length >= 4) return
        val updated = state.passcodeBuffer + digit
        _uiState.update { it.copy(passcodeBuffer = updated, passcodeError = false) }
        if (updated.length < 4) return

        when (state.passcodeMode) {
            PasscodeMode.CREATE -> {
                _uiState.update {
                    it.copy(
                        passcodeFirstEntry = updated,
                        passcodeBuffer = "",
                        passcodeMode = PasscodeMode.CONFIRM,
                        passcodeSubtitle = "Re-enter passcode to confirm"
                    )
                }
            }
            PasscodeMode.CONFIRM -> {
                if (updated == state.passcodeFirstEntry) {
                    viewModelScope.launch {
                        prefs.setPasscode(updated)
                        prefs.setSetupCompleted(true)
                        prefs.setLocked(false)
                    }
                    completePasscodeToHome(openSettingsAfter = state.passcodeReturnToSettings)
                } else {
                    _uiState.update {
                        it.copy(
                            passcodeFirstEntry = "",
                            passcodeBuffer = "",
                            passcodeMode = PasscodeMode.CREATE,
                            passcodeError = true,
                            passcodeSubtitle = "Mismatch — enter new passcode"
                        )
                    }
                }
            }
            PasscodeMode.ENTER -> {
                val saved = state.persisted.passcode
                if (saved == null || updated == saved) {
                    viewModelScope.launch { prefs.setLocked(false) }
                    completePasscodeToHome(openSettingsAfter = false)
                } else {
                    _uiState.update {
                        it.copy(
                            passcodeBuffer = "",
                            passcodeError = true,
                            passcodeSubtitle = "Wrong passcode — try again"
                        )
                    }
                }
            }
        }
    }

    fun onPasscodeDelete() {
        _uiState.update {
            if (it.passcodeBuffer.isEmpty()) it
            else it.copy(passcodeBuffer = it.passcodeBuffer.dropLast(1), passcodeError = false)
        }
    }

    fun skipPasscode() {
        val returnToSettings = _uiState.value.passcodeReturnToSettings
        viewModelScope.launch {
            prefs.setSetupCompleted(true)
            prefs.setLocked(false)
        }
        completePasscodeToHome(openSettingsAfter = returnToSettings)
    }

    fun removePasscode() {
        viewModelScope.launch { prefs.setPasscode(null) }
    }

    private fun completePasscodeToHome(openSettingsAfter: Boolean) {
        val wasWelcomed = _uiState.value.persisted.welcomed
        _uiState.update {
            it.copy(
                currentScreen = PearScreen.HOME,
                passcodeBuffer = "",
                passcodeFirstEntry = "",
                passcodeError = false,
                activeBuiltInApp = if (openSettingsAfter) PearBuiltInApp.SETTINGS else null,
                passcodeReturnToSettings = false
            )
        }
        if (!wasWelcomed) {
            sendWelcomeNotification()
        }
        refreshSystemStatus()
    }

    private fun sendWelcomeNotification() {
        viewModelScope.launch {
            prefs.setWelcomed(true)
            pushNotification(
                title = "Welcome to PearOS",
                body = "Tap Dynamic Island for Control Center, search any installed Android app in Spotlight, or set PearOS as your Default Home."
            )
        }
    }

    fun pushNotification(title: String, body: String) {
        val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        val entry = PearNotification(
            id = "n_${System.currentTimeMillis()}",
            title = title,
            body = body,
            timestampLabel = timeFmt.format(Date())
        )
        val updated = listOf(entry) + _uiState.value.persisted.notifications
        viewModelScope.launch { prefs.setNotifications(updated.take(12)) }
    }

    fun clearNotifications() {
        viewModelScope.launch { prefs.setNotifications(emptyList()) }
    }

    fun updateSpotlightQuery(query: String) {
        _uiState.update { it.copy(spotlightQuery = query) }
    }

    fun openLauncherItem(item: LauncherItem) {
        when (item) {
            is LauncherItem.BuiltIn -> openBuiltInApp(item.app)
            is LauncherItem.AndroidApp -> openAndroidApp(item.app)
        }
    }

    fun openBuiltInApp(app: PearBuiltInApp) {
        if (app == PearBuiltInApp.PHONE) {
            // Try opening system dialer directly, or fallback to Phone mini-app
            if (appsRepo.openDialer()) {
                recordRecent(
                    RecentAppEntry(
                        key = "builtin:${app.id}",
                        label = app.label,
                        isBuiltIn = true,
                        builtInApp = app
                    )
                )
                return
            }
        }
        recordRecent(
            RecentAppEntry(
                key = "builtin:${app.id}",
                label = app.label,
                isBuiltIn = true,
                builtInApp = app
            )
        )
        _uiState.update {
            it.copy(
                activeBuiltInApp = app,
                showControlCenter = false,
                showNotifications = false,
                showAppSwitcher = false
            )
        }
    }

    fun openAndroidApp(app: InstalledAndroidApp) {
        recordRecent(
            RecentAppEntry(
                key = "pkg:${app.packageName}",
                label = app.label,
                isBuiltIn = false,
                androidApp = app
            )
        )
        _uiState.update {
            it.copy(
                showControlCenter = false,
                showNotifications = false,
                showAppSwitcher = false
            )
        }
        appsRepo.launchApp(app)
    }

    fun launchByNameFromTerminal(query: String): String? {
        val q = query.trim().lowercase()
        val builtIn = _uiState.value.homeBuiltInApps.find { it.label.lowercase() == q || it.id == q }
        if (builtIn != null) {
            openBuiltInApp(builtIn)
            return builtIn.label
        }
        val android = _uiState.value.installedApps.find { it.label.lowercase().contains(q) }
        if (android != null) {
            openAndroidApp(android)
            return android.label
        }
        return null
    }

    private fun recordRecent(entry: RecentAppEntry) {
        _uiState.update { state ->
            val updated = (listOf(entry) + state.recentApps.filterNot { it.key == entry.key }).take(8)
            state.copy(recentApps = updated)
        }
    }

    fun closeBuiltInApp() {
        _uiState.update { it.copy(activeBuiltInApp = null) }
    }

    fun toggleControlCenter(show: Boolean? = null) {
        refreshSystemStatus()
        _uiState.update { state ->
            val next = show ?: !state.showControlCenter
            state.copy(
                showControlCenter = next,
                showNotifications = if (next) false else state.showNotifications,
                showAppSwitcher = if (next) false else state.showAppSwitcher
            )
        }
    }

    fun toggleNotifications(show: Boolean? = null) {
        _uiState.update { state ->
            val next = show ?: !state.showNotifications
            state.copy(
                showNotifications = next,
                showControlCenter = if (next) false else state.showControlCenter,
                showAppSwitcher = if (next) false else state.showAppSwitcher
            )
        }
    }

    fun toggleAppSwitcher(show: Boolean? = null) {
        _uiState.update { state ->
            val next = show ?: !state.showAppSwitcher
            state.copy(
                showAppSwitcher = next,
                showControlCenter = if (next) false else state.showControlCenter,
                showNotifications = if (next) false else state.showNotifications
            )
        }
    }

    fun clearRecents() {
        _uiState.update { it.copy(recentApps = emptyList()) }
    }

    fun toggleFlashlight() {
        val next = !_uiState.value.flashlightOn
        val hardwareWorked = appsRepo.setHardwareFlashlight(next)
        _uiState.update {
            it.copy(
                flashlightOn = next,
                screenFlashFallback = if (next && !hardwareWorked) true else false
            )
        }
    }

    fun setDimAmount(dim: Float) {
        _uiState.update { it.copy(dimAmount = dim.coerceIn(0f, 0.65f)) }
    }

    fun lockDevice() {
        val hasPasscode = _uiState.value.persisted.passcode != null
        _uiState.update {
            it.copy(
                showControlCenter = false,
                activeBuiltInApp = null
            )
        }
        if (hasPasscode) {
            viewModelScope.launch { prefs.setLocked(true) }
            startPasscodeFlow(create = false)
        } else {
            _uiState.update { it.copy(currentScreen = PearScreen.HELLO) }
        }
    }

    fun showContextMenu(item: LauncherItem?) {
        _uiState.update { it.copy(contextMenuTarget = item) }
    }

    fun toggleDockPin(item: LauncherItem) {
        val currentDock = _uiState.value.persisted.dockKeys.toMutableList()
        if (currentDock.contains(item.key)) {
            if (currentDock.size > 1) {
                currentDock.remove(item.key)
            }
        } else {
            if (currentDock.size >= 4) {
                currentDock.removeAt(currentDock.lastIndex)
            }
            currentDock.add(item.key)
        }
        viewModelScope.launch { prefs.setDockKeys(currentDock) }
        _uiState.update { it.copy(contextMenuTarget = null) }
    }

    fun toggleHideAndroidApp(packageName: String) {
        val hidden = _uiState.value.persisted.hiddenPackages.toMutableSet()
        if (hidden.contains(packageName)) hidden.remove(packageName) else hidden.add(packageName)
        viewModelScope.launch { prefs.setHiddenPackages(hidden) }
        _uiState.update { it.copy(contextMenuTarget = null) }
    }

    fun unhideAllApps() {
        viewModelScope.launch { prefs.setHiddenPackages(emptySet()) }
    }

    fun setWallpaper(index: Int) {
        viewModelScope.launch { prefs.setWallpaperIndex(index) }
    }

    fun dismissDefaultHomeBanner() {
        viewModelScope.launch { prefs.setBannerDismissed(true) }
    }

    fun openHomeLauncherSettings() {
        appsRepo.openHomeLauncherSettings()
    }

    fun openWifiSettings() {
        appsRepo.openWifiSettings()
    }

    fun openAppInfo(packageName: String) {
        _uiState.update { it.copy(contextMenuTarget = null) }
        appsRepo.openAppInfo(packageName)
    }

    fun openSystemSms() {
        appsRepo.openSystemSms()
    }

    fun openExternalUrl(url: String) {
        appsRepo.openExternalUrl(url)
    }

    // Mini-app data mutations
    fun saveNotes(content: String) {
        viewModelScope.launch { prefs.setNotesContent(content) }
    }

    fun saveFiles(files: Map<String, String>) {
        viewModelScope.launch { prefs.setFilesMap(files) }
    }

    fun addCalendarEvent(dateKey: String, eventText: String) {
        val current = _uiState.value.persisted.calendarEvents.toMutableMap()
        val list = (current[dateKey] ?: emptyList()) + eventText
        current[dateKey] = list
        viewModelScope.launch { prefs.setCalendarEvents(current) }
    }

    fun removeCalendarEvent(dateKey: String, index: Int) {
        val current = _uiState.value.persisted.calendarEvents.toMutableMap()
        val list = current[dateKey]?.toMutableList() ?: return
        if (index in list.indices) {
            list.removeAt(index)
            if (list.isEmpty()) current.remove(dateKey) else current[dateKey] = list
            viewModelScope.launch { prefs.setCalendarEvents(current) }
        }
    }

    fun addReminder(text: String) {
        val current = _uiState.value.persisted.reminders
        val updated = current + ReminderItem("rem_${System.currentTimeMillis()}", text, false)
        viewModelScope.launch { prefs.setReminders(updated) }
    }

    fun toggleReminder(id: String) {
        val updated = _uiState.value.persisted.reminders.map {
            if (it.id == id) it.copy(done = !it.done) else it
        }
        viewModelScope.launch { prefs.setReminders(updated) }
    }

    fun deleteReminder(id: String) {
        val updated = _uiState.value.persisted.reminders.filterNot { it.id == id }
        viewModelScope.launch { prefs.setReminders(updated) }
    }

    fun installExtraApp(appId: String) {
        val current = _uiState.value.persisted.installedExtras.toMutableSet()
        if (current.add(appId)) {
            viewModelScope.launch { prefs.setInstalledExtras(current) }
            val appName = PearBuiltInApp.fromId(appId)?.label ?: appId
            pushNotification("Pear Store", "$appName has been added to your PearOS Home Screen.")
        }
    }

    fun savePaintingBitmap(bitmap: Bitmap, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val path = prefs.saveDrawingBitmap(bitmap)
            if (path != null) {
                prefs.addSavedPhotoPath(path)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun addImportedPhotoUri(uriString: String) {
        viewModelScope.launch {
            prefs.addSavedPhotoPath(uriString)
        }
    }

    fun removeSavedPhoto(path: String) {
        viewModelScope.launch {
            prefs.removeSavedPhotoPath(path)
        }
    }

    fun updateSnakeHighScore(score: Int) {
        if (score > _uiState.value.persisted.snakeHighScore) {
            viewModelScope.launch { prefs.setSnakeHighScore(score) }
        }
    }

    fun rerunSetupWizard() {
        _uiState.update {
            it.copy(
                activeBuiltInApp = null,
                showControlCenter = false,
                currentScreen = PearScreen.BOOT
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            prefs.clearAll()
            _uiState.update {
                it.copy(
                    activeBuiltInApp = null,
                    showControlCenter = false,
                    showNotifications = false,
                    showAppSwitcher = false,
                    recentApps = emptyList(),
                    currentScreen = PearScreen.BOOT
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (_uiState.value.flashlightOn) {
            appsRepo.setHardwareFlashlight(false)
        }
    }
}
