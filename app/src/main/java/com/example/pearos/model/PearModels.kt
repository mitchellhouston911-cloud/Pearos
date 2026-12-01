package com.example.pearos.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector

enum class PearScreen {
    BOOT,
    HELLO,
    LANGUAGE,
    REGION,
    WIFI,
    SETUP_LOCK,
    INSTALLER,
    PASSCODE,
    HOME
}

enum class PasscodeMode {
    CREATE,
    CONFIRM,
    ENTER
}

enum class PearBuiltInApp(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val containerColor: Color,
    val iconTint: Color = Color.White,
    val storeExtra: Boolean = false
) {
    MESSAGES("messages", "Messages", Icons.AutoMirrored.Rounded.Chat, Color(0xFF34C759)),
    CALENDAR("calendar", "Calendar", Icons.Rounded.CalendarMonth, Color(0xFFFFFFFF), Color(0xFFFF3B30)),
    PHOTOS("photos", "Photos", Icons.Rounded.PhotoLibrary, Color(0xFFFFFFFF), Color(0xFF0A84FF)),
    WEATHER("weather", "Weather", Icons.Rounded.WbSunny, Color(0xFF0A84FF)),
    CLOCK("clock", "Clock", Icons.Rounded.Schedule, Color(0xFF1C1C1E)),
    MAPS("maps", "Maps", Icons.Rounded.Map, Color(0xFF30D158)),
    NOTES("notes", "Notes", Icons.Rounded.Description, Color(0xFFFFCC00), Color(0xFF1C1C1E)),
    REMINDERS("reminders", "Reminders", Icons.Rounded.CheckCircle, Color(0xFFFF9500)),
    STOCKS("stocks", "Stocks", Icons.Rounded.TrendingUp, Color(0xFF141418)),
    MUSIC("music", "Music", Icons.Rounded.MusicNote, Color(0xFFFC3C44)),
    STORE("store", "Store", Icons.Rounded.Storefront, Color(0xFF0A84FF)),
    HEALTH("health", "Health", Icons.Rounded.Favorite, Color(0xFFFF2D55)),
    WALLET("wallet", "Wallet", Icons.Rounded.AccountBalanceWallet, Color(0xFF1C1C1E)),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings, Color(0xFF636366)),
    BROWSER("browser", "Browser", Icons.Rounded.Explore, Color(0xFF0071E3)),
    FILES("files", "Files", Icons.Rounded.Folder, Color(0xFF0A84FF)),
    TERMINAL("terminal", "Terminal", Icons.Rounded.Terminal, Color(0xFF111114), Color(0xFF30D158)),
    FITNESS("fitness", "Fitness", Icons.Rounded.DirectionsRun, Color(0xFF30D158)),
    WATCH("watch", "Watch", Icons.Rounded.Watch, Color(0xFF1C1C1E)),
    TIPS("tips", "Tips", Icons.Rounded.Lightbulb, Color(0xFFFF9500)),
    CALC("calc", "Calc", Icons.Rounded.Calculate, Color(0xFF1C1C1E)),
    COMPASS("compass", "Compass", Icons.Rounded.CompassCalibration, Color(0xFF1C1C1E)),
    MEMOS("memos", "Memos", Icons.Rounded.GraphicEq, Color(0xFFFF2D55)),
    PHONE("phone", "Phone", Icons.Rounded.Phone, Color(0xFF34C759)),
    SNAKE("snake", "Snake", Icons.Rounded.SportsEsports, Color(0xFF30D158), storeExtra = true),
    PAINT("paint", "Paint", Icons.Rounded.Palette, Color(0xFFFFFFFF), Color(0xFFAF52DE), storeExtra = true);

    companion object {
        fun fromId(id: String): PearBuiltInApp? = entries.find { it.id == id }
    }
}

data class InstalledAndroidApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?
)

sealed interface LauncherItem {
    val key: String
    val label: String

    data class BuiltIn(val app: PearBuiltInApp) : LauncherItem {
        override val key: String = "builtin:${app.id}"
        override val label: String = app.label
    }

    data class AndroidApp(val app: InstalledAndroidApp) : LauncherItem {
        override val key: String = "pkg:${app.packageName}"
        override val label: String = app.label
    }
}

data class ReminderItem(
    val id: String,
    val text: String,
    val done: Boolean
)

data class PearNotification(
    val id: String,
    val title: String,
    val body: String,
    val timestampLabel: String
)

data class RecentAppEntry(
    val key: String,
    val label: String,
    val isBuiltIn: Boolean,
    val builtInApp: PearBuiltInApp? = null,
    val androidApp: InstalledAndroidApp? = null
)

data class WallpaperPreset(
    val index: Int,
    val name: String,
    val colors: List<Color>
)

val PearWallpapers = listOf(
    WallpaperPreset(0, "Aura", listOf(Color(0xFF1E3A8A), Color(0xFF6D28D9), Color(0xFFEC4899), Color(0xFFF59E0B))),
    WallpaperPreset(1, "Emerald", listOf(Color(0xFF064E3B), Color(0xFF059669), Color(0xFF10B981), Color(0xFFA7F3D0))),
    WallpaperPreset(2, "Ocean", listOf(Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD))),
    WallpaperPreset(3, "Obsidian", listOf(Color(0xFF09090B), Color(0xFF27272A), Color(0xFF52525B), Color(0xFFA1A1AA))),
    WallpaperPreset(4, "Sunset", listOf(Color(0xFF7C2D12), Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFFDBA74))),
    WallpaperPreset(5, "Midnight", listOf(Color(0xFF090D16), Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF4F46E5)))
)
