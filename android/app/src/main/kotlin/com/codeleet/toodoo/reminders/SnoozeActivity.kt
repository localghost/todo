package com.codeleet.toodoo.reminders

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.codeleet.toodoo.TooDooApp
import com.codeleet.toodoo.ui.SnoozeSheet
import com.codeleet.toodoo.ui.TooDooTheme
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The sheet behind "Snooze…" (spec 2026-11-29, section 4). It shows over the
 * lock screen. Opening it stops the sound; a tap on a choice snoozes and
 * closes it; back or a tap outside closes it and leaves the reminder quiet.
 */
class SnoozeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Over the lock screen on Android 8.1 and newer; 8.0 asks to unlock first.
        if (Build.VERSION.SDK_INT >= 27) setShowWhenLocked(true)
        val app = application as TooDooApp
        val alarm = alarmOf(intent) ?: return finish()
        if (savedInstanceState == null) ReminderReceiver.quiet(this, alarm)
        val settings = app.alarmSettings.current()
        val zone = ZoneId.systemDefault()
        val due = if (alarm.allDay) "due today" else "due " + Instant.ofEpochMilli(alarm.at).atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))
        setContent {
            TooDooTheme {
                SnoozeSheet(
                    text = alarm.text,
                    due = due,
                    choices = settings.sheetChoices(),
                    onPick = { choice, time ->
                        ReminderReceiver.close(this, alarm.id)
                        if (alarm.id != Reminders.TEST_ID) {
                            val action = snoozeAction(choice, ZonedDateTime.now(zone), time)
                            scope.launch { ReminderReceiver.snooze(app, alarm, alarm.id, action) }
                        }
                        finish()
                    },
                    onDismiss = { finish() },
                )
            }
        }
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun pendingIntent(context: Context, alarm: Alarm): PendingIntent {
            val intent = Intent(context, SnoozeActivity::class.java)
                .setData(Reminders.itemUri(alarm.id))
                .putExtra(ReminderReceiver.EXTRA_TEXT, alarm.text)
                .putExtra(ReminderReceiver.EXTRA_AT, alarm.at)
                .putExtra(ReminderReceiver.EXTRA_ALL_DAY, alarm.allDay)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }

        private fun alarmOf(intent: Intent): Alarm? {
            val id = intent.data?.lastPathSegment?.toLongOrNull() ?: return null
            val text = intent.getStringExtra(ReminderReceiver.EXTRA_TEXT) ?: return null
            return Alarm(id, text, intent.getLongExtra(ReminderReceiver.EXTRA_AT, 0), intent.getBooleanExtra(ReminderReceiver.EXTRA_ALL_DAY, false))
        }
    }
}
