package com.codeleet.toodoo.reminders

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.codeleet.toodoo.api.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.reminderData by preferencesDataStore("reminders")

private val SETTINGS = stringPreferencesKey("settings")
private val ALARM_HINT_SEEN = booleanPreferencesKey("alarm_hint_seen")

/** Keeps the reminder settings of this phone. Logging out keeps them. */
class AlarmSettingsStore(private val context: Context) {
    val settings: Flow<AlarmSettings> = context.reminderData.data.map { p ->
        p[SETTINGS]?.let { runCatching { json.decodeFromString<AlarmSettings>(it) }.getOrNull() } ?: AlarmSettings()
    }

    /** The settings now, for the receivers (a small file, read quickly). */
    fun current(): AlarmSettings = runBlocking { settings.first() }

    suspend fun update(change: (AlarmSettings) -> AlarmSettings) {
        context.reminderData.edit { p ->
            val now = p[SETTINGS]?.let { runCatching { json.decodeFromString<AlarmSettings>(it) }.getOrNull() } ?: AlarmSettings()
            p[SETTINGS] = json.encodeToString(AlarmSettings.serializer(), change(now))
        }
    }

    /** Whether the one-time card "Reminders can now ring like an alarm" was closed. */
    val alarmHintSeen: Flow<Boolean> = context.reminderData.data.map { it[ALARM_HINT_SEEN] == true }

    suspend fun setAlarmHintSeen() {
        context.reminderData.edit { it[ALARM_HINT_SEEN] = true }
    }
}
