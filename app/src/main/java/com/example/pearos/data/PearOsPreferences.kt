package com.example.pearos.data

import android.content.Context
import android.graphics.Bitmap
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.pearos.model.PearNotification
import com.example.pearos.model.ReminderItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Context.pearDataStore: DataStore<Preferences> by preferencesDataStore(name = "pearos_prefs")

data class PearPersistedState(
    val setupCompleted: Boolean = false,
    val selectedLanguage: String = "English",
    val selectedRegion: String = "United States",
    val passcode: String? = null,
    val isLocked: Boolean = false,
    val wallpaperIndex: Int = 0,
    val dockKeys: List<String> = DEFAULT_DOCK_KEYS,
    val installedExtras: Set<String> = emptySet(),
    val hiddenPackages: Set<String> = emptySet(),
    val notesContent: String = "",
    val filesMap: Map<String, String> = DEFAULT_FILES,
    val calendarEvents: Map<String, List<String>> = emptyMap(),
    val reminders: List<ReminderItem> = DEFAULT_REMINDERS,
    val notifications: List<PearNotification> = emptyList(),
    val savedPhotoPaths: List<String> = emptyList(),
    val snakeHighScore: Int = 0,
    val welcomed: Boolean = false,
    val bannerDismissed: Boolean = false
) {
    companion object {
        val DEFAULT_DOCK_KEYS = listOf(
            "builtin:phone",
            "builtin:browser",
            "builtin:messages",
            "builtin:music"
        )
        val DEFAULT_FILES = mapOf(
            "README.txt" to "Welcome to PearOS Files.\nCreate, edit, and manage local notes and text files right on your home launcher."
        )
        val DEFAULT_REMINDERS = listOf(
            ReminderItem("rem_1", "Try Spotlight search for installed apps", false),
            ReminderItem("rem_2", "Tap the Dynamic Island for Control Center", false)
        )
    }
}

class PearOsPreferences(private val context: Context) {

    private object Keys {
        val SETUP_COMPLETED = booleanPreferencesKey("setup_completed")
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val SELECTED_REGION = stringPreferencesKey("selected_region")
        val PASSCODE = stringPreferencesKey("passcode")
        val IS_LOCKED = booleanPreferencesKey("is_locked")
        val WALLPAPER_INDEX = intPreferencesKey("wallpaper_index")
        val DOCK_KEYS = stringPreferencesKey("dock_keys_json")
        val INSTALLED_EXTRAS = stringPreferencesKey("installed_extras_json")
        val HIDDEN_PACKAGES = stringPreferencesKey("hidden_packages_json")
        val NOTES_CONTENT = stringPreferencesKey("notes_content")
        val FILES_JSON = stringPreferencesKey("files_json")
        val CALENDAR_EVENTS_JSON = stringPreferencesKey("calendar_events_json")
        val REMINDERS_JSON = stringPreferencesKey("reminders_json")
        val NOTIFICATIONS_JSON = stringPreferencesKey("notifications_json")
        val SAVED_PHOTOS_JSON = stringPreferencesKey("saved_photos_json")
        val SNAKE_HIGH_SCORE = intPreferencesKey("snake_high_score")
        val WELCOMED = booleanPreferencesKey("welcomed")
        val BANNER_DISMISSED = booleanPreferencesKey("banner_dismissed")
    }

    val stateFlow: Flow<PearPersistedState> = context.pearDataStore.data.map { prefs ->
        PearPersistedState(
            setupCompleted = prefs[Keys.SETUP_COMPLETED] ?: false,
            selectedLanguage = prefs[Keys.SELECTED_LANGUAGE] ?: "English",
            selectedRegion = prefs[Keys.SELECTED_REGION] ?: "United States",
            passcode = prefs[Keys.PASSCODE]?.takeIf { it.isNotEmpty() },
            isLocked = prefs[Keys.IS_LOCKED] ?: false,
            wallpaperIndex = prefs[Keys.WALLPAPER_INDEX] ?: 0,
            dockKeys = parseStringList(prefs[Keys.DOCK_KEYS]) ?: PearPersistedState.DEFAULT_DOCK_KEYS,
            installedExtras = (parseStringList(prefs[Keys.INSTALLED_EXTRAS]) ?: emptyList()).toSet(),
            hiddenPackages = (parseStringList(prefs[Keys.HIDDEN_PACKAGES]) ?: emptyList()).toSet(),
            notesContent = prefs[Keys.NOTES_CONTENT] ?: "",
            filesMap = parseFilesMap(prefs[Keys.FILES_JSON]) ?: PearPersistedState.DEFAULT_FILES,
            calendarEvents = parseEventsMap(prefs[Keys.CALENDAR_EVENTS_JSON]),
            reminders = parseReminders(prefs[Keys.REMINDERS_JSON]) ?: PearPersistedState.DEFAULT_REMINDERS,
            notifications = parseNotifications(prefs[Keys.NOTIFICATIONS_JSON]),
            savedPhotoPaths = parseStringList(prefs[Keys.SAVED_PHOTOS_JSON]) ?: emptyList(),
            snakeHighScore = prefs[Keys.SNAKE_HIGH_SCORE] ?: 0,
            welcomed = prefs[Keys.WELCOMED] ?: false,
            bannerDismissed = prefs[Keys.BANNER_DISMISSED] ?: false
        )
    }

    suspend fun setSetupCompleted(completed: Boolean) {
        context.pearDataStore.edit { it[Keys.SETUP_COMPLETED] = completed }
    }

    suspend fun setLanguage(language: String) {
        context.pearDataStore.edit { it[Keys.SELECTED_LANGUAGE] = language }
    }

    suspend fun setRegion(region: String) {
        context.pearDataStore.edit { it[Keys.SELECTED_REGION] = region }
    }

    suspend fun setPasscode(code: String?) {
        context.pearDataStore.edit { prefs ->
            if (code.isNullOrEmpty()) {
                prefs.remove(Keys.PASSCODE)
            } else {
                prefs[Keys.PASSCODE] = code
            }
        }
    }

    suspend fun setLocked(locked: Boolean) {
        context.pearDataStore.edit { it[Keys.IS_LOCKED] = locked }
    }

    suspend fun setWallpaperIndex(index: Int) {
        context.pearDataStore.edit { it[Keys.WALLPAPER_INDEX] = index }
    }

    suspend fun setDockKeys(keys: List<String>) {
        context.pearDataStore.edit { it[Keys.DOCK_KEYS] = JSONArray(keys).toString() }
    }

    suspend fun setInstalledExtras(extras: Set<String>) {
        context.pearDataStore.edit { it[Keys.INSTALLED_EXTRAS] = JSONArray(extras.toList()).toString() }
    }

    suspend fun setHiddenPackages(hidden: Set<String>) {
        context.pearDataStore.edit { it[Keys.HIDDEN_PACKAGES] = JSONArray(hidden.toList()).toString() }
    }

    suspend fun setNotesContent(content: String) {
        context.pearDataStore.edit { it[Keys.NOTES_CONTENT] = content }
    }

    suspend fun setFilesMap(files: Map<String, String>) {
        val obj = JSONObject()
        files.forEach { (k, v) -> obj.put(k, v) }
        context.pearDataStore.edit { it[Keys.FILES_JSON] = obj.toString() }
    }

    suspend fun setCalendarEvents(events: Map<String, List<String>>) {
        val obj = JSONObject()
        events.forEach { (dateKey, list) ->
            obj.put(dateKey, JSONArray(list))
        }
        context.pearDataStore.edit { it[Keys.CALENDAR_EVENTS_JSON] = obj.toString() }
    }

    suspend fun setReminders(items: List<ReminderItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("done", item.done)
            })
        }
        context.pearDataStore.edit { it[Keys.REMINDERS_JSON] = arr.toString() }
    }

    suspend fun setNotifications(items: List<PearNotification>) {
        val arr = JSONArray()
        items.take(12).forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("body", n.body)
                put("time", n.timestampLabel)
            })
        }
        context.pearDataStore.edit { it[Keys.NOTIFICATIONS_JSON] = arr.toString() }
    }

    suspend fun setWelcomed(welcomed: Boolean) {
        context.pearDataStore.edit { it[Keys.WELCOMED] = welcomed }
    }

    suspend fun setBannerDismissed(dismissed: Boolean) {
        context.pearDataStore.edit { it[Keys.BANNER_DISMISSED] = dismissed }
    }

    suspend fun setSnakeHighScore(score: Int) {
        context.pearDataStore.edit { it[Keys.SNAKE_HIGH_SCORE] = score }
    }

    suspend fun saveDrawingBitmap(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "pear_photos").apply { mkdirs() }
            val file = File(dir, "pear_paint_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            file.absolutePath
        }.getOrNull()
    }

    suspend fun addSavedPhotoPath(path: String) {
        context.pearDataStore.edit { prefs ->
            val current = parseStringList(prefs[Keys.SAVED_PHOTOS_JSON]) ?: emptyList()
            val updated = (listOf(path) + current).distinct().take(30)
            prefs[Keys.SAVED_PHOTOS_JSON] = JSONArray(updated).toString()
        }
    }

    suspend fun removeSavedPhotoPath(path: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                val f = File(path)
                if (f.exists() && f.parentFile?.name == "pear_photos") {
                    f.delete()
                }
            }
        }
        context.pearDataStore.edit { prefs ->
            val current = parseStringList(prefs[Keys.SAVED_PHOTOS_JSON]) ?: emptyList()
            val updated = current.filterNot { it == path }
            prefs[Keys.SAVED_PHOTOS_JSON] = JSONArray(updated).toString()
        }
    }

    suspend fun clearAll() {
        withContext(Dispatchers.IO) {
            runCatching {
                File(context.filesDir, "pear_photos").deleteRecursively()
                File(context.filesDir, "pear_memos").deleteRecursively()
            }
        }
        context.pearDataStore.edit { it.clear() }
    }

    private fun parseStringList(raw: String?): List<String>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i -> arr.optString(i) }.filter { it.isNotEmpty() }
        }.getOrNull()
    }

    private fun parseFilesMap(raw: String?): Map<String, String>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val result = linkedMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                result[k] = obj.optString(k, "")
            }
            result
        }.getOrNull()
    }

    private fun parseEventsMap(raw: String?): Map<String, List<String>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = linkedMapOf<String, List<String>>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val arr = obj.optJSONArray(k) ?: continue
                result[k] = List(arr.length()) { i -> arr.optString(i) }.filter { it.isNotEmpty() }
            }
            result
        }.getOrElse { emptyMap() }
    }

    private fun parseReminders(raw: String?): List<ReminderItem>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                ReminderItem(
                    id = obj.optString("id", "rem_$i"),
                    text = obj.optString("text", ""),
                    done = obj.optBoolean("done", false)
                )
            }
        }.getOrNull()
    }

    private fun parseNotifications(raw: String?): List<PearNotification> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                PearNotification(
                    id = obj.optString("id", "notif_$i"),
                    title = obj.optString("title", ""),
                    body = obj.optString("body", ""),
                    timestampLabel = obj.optString("time", "")
                )
            }
        }.getOrElse { emptyList() }
    }
}
