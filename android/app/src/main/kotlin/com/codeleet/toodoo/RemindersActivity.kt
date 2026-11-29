package com.codeleet.toodoo

import android.app.NotificationManager
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.codeleet.toodoo.reminders.AlarmSettings
import com.codeleet.toodoo.reminders.Reminders
import com.codeleet.toodoo.reminders.SILENT
import com.codeleet.toodoo.ui.RemindersActions
import com.codeleet.toodoo.ui.RemindersScreen
import com.codeleet.toodoo.ui.RemindersUi
import com.codeleet.toodoo.ui.TooDooTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** The Reminders screen (⋮ menu › Reminders): how reminders ring and snooze on this phone. */
class RemindersActivity : ComponentActivity(), RemindersActions {
    private val app get() = application as TooDooApp
    private var resumes by mutableIntStateOf(0) // the phone's state is read again on each return

    private val soundPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val data = result.data ?: return@registerForActivityResult
        @Suppress("DEPRECATION")
        val picked: Uri? = if (Build.VERSION.SDK_INT >= 33) {
            data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        } else {
            data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
        val sound = when {
            picked == null -> SILENT
            picked == Settings.System.DEFAULT_ALARM_ALERT_URI -> null
            else -> picked.toString()
        }
        update { it.copy(sound = sound) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TooDooTheme {
                val settings by app.alarmSettings.settings.collectAsStateWithLifecycle(initialValue = null)
                val s = settings ?: return@TooDooTheme
                // On each return (from the sound picker or Android's settings) the phone's state is read again.
                key(resumes) { RemindersScreen(RemindersUi(s, soundName(s), dndAllows(s), app.reminders.exact()), this@RemindersActivity) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumes++
    }

    override fun update(change: (AlarmSettings) -> AlarmSettings) {
        lifecycleScope.launch { app.alarmSettings.update(change) }
    }

    override fun pickSound() {
        lifecycleScope.launch {
            val s = app.alarmSettings.settings.first()
            val existing: Uri? = when (s.sound) {
                SILENT -> null
                null -> Settings.System.DEFAULT_ALARM_ALERT_URI
                else -> Uri.parse(s.sound)
            }
            soundPicker.launch(
                Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Alarm sound")
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, Settings.System.DEFAULT_ALARM_ALERT_URI)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing),
            )
        }
    }

    /** Opens the settings of the loud channel, where "Override Do Not Disturb" is. */
    override fun openDnd() {
        lifecycleScope.launch {
            val id = Reminders.alarmChannel(this@RemindersActivity, app.alarmSettings.settings.first())
            startActivity(
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                    .putExtra(Settings.EXTRA_CHANNEL_ID, id),
            )
        }
    }

    override fun allowExact() {
        // Without it, Android may deliver reminders a few minutes late.
        startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
    }

    override fun test() {
        app.reminders.test()
    }

    override fun back() = finish()

    private fun soundName(s: AlarmSettings): String = when (s.sound) {
        SILENT -> "Silent"
        null -> "Phone's alarm sound" + (title(Reminders.defaultAlarmSound())?.let { " ($it)" } ?: "")
        else -> title(Uri.parse(s.sound)) ?: "Alarm sound"
    }

    private fun title(uri: Uri): String? = runCatching { RingtoneManager.getRingtone(this, uri)?.getTitle(this) }.getOrNull()

    /** Whether Do Not Disturb, as it is set now, lets the loud reminders ring. */
    private fun dndAllows(s: AlarmSettings): Boolean = runCatching {
        val manager = getSystemService(NotificationManager::class.java)
        val bypass = manager.getNotificationChannel(s.channelId())?.canBypassDnd() == true
        when (manager.currentInterruptionFilter) {
            NotificationManager.INTERRUPTION_FILTER_NONE -> bypass
            NotificationManager.INTERRUPTION_FILTER_PRIORITY ->
                bypass || (manager.notificationPolicy.priorityCategories and NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS) != 0
            else -> true // off, or only alarms
        }
    }.getOrDefault(true)
}
