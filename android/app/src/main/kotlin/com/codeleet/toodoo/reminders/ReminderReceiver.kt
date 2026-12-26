package com.codeleet.toodoo.reminders

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.codeleet.toodoo.MainActivity
import com.codeleet.toodoo.R
import com.codeleet.toodoo.TooDooApp
import com.codeleet.toodoo.api.ApiException
import com.codeleet.toodoo.api.OfflineException
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Shows a reminder when an alarm goes off, quietly or like an alarm (spec
 * 2026-11-29), and runs its buttons "Done" and the quick snooze. The
 * buttons change the list (on the server, or on the phone without an account)
 * without opening the app; "Snooze…" opens
 * [SnoozeActivity].
 *
 * A loud reminder loops its sound (FLAG_INSISTENT). At the end of "Ring
 * for" it is posted again on the quiet channel, which stops the sound, and
 * "Ring again" may ring it once more later.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.data?.lastPathSegment?.toLongOrNull() ?: return
        val app = context.applicationContext as TooDooApp
        when (intent.action) {
            SHOW -> alarmOf(app, id, intent)?.let { show(context, it, loudAllowed = true, count = 0) }
            QUIET -> alarmOf(app, id, intent)?.let { alarm ->
                if (!isShown(context, id)) return
                quiet(context, alarm)
                val settings = app.alarmSettings.current()
                val count = intent.getIntExtra(EXTRA_COUNT, 0)
                if (settings.ringsLoud(alarm) && settings.ringAgainMinutes > 0 && count < RING_AGAIN_MAX) {
                    val again = followUp(context, AGAIN, alarm, count + 1)
                    app.reminders.setFollowUp(System.currentTimeMillis() + settings.ringAgainMinutes * 60_000L, again)
                }
            }
            AGAIN -> alarmOf(app, id, intent)?.let { alarm ->
                if (isShown(context, id)) show(context, alarm, loudAllowed = true, count = intent.getIntExtra(EXTRA_COUNT, 0))
            }
            DISMISSED -> stopFollowUps(context, id)
            DONE, SNOOZE -> {
                close(context, id)
                if (id == Reminders.TEST_ID) return
                val alarm = alarmOf(app, id, intent)
                val pending = goAsync()
                val done = intent.action == DONE
                val minutes = intent.getIntExtra(EXTRA_MINUTES, 10)
                scope.launch {
                    try {
                        if (done) setDone(app, id) else snooze(app, alarm, id, SnoozeAction.Postpone(minutes))
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val SHOW = "com.codeleet.toodoo.SHOW_REMINDER"
        const val DONE = "com.codeleet.toodoo.REMINDER_DONE"
        const val SNOOZE = "com.codeleet.toodoo.REMINDER_POSTPONE"
        const val QUIET = "com.codeleet.toodoo.REMINDER_QUIET"
        const val AGAIN = "com.codeleet.toodoo.REMINDER_AGAIN"
        const val DISMISSED = "com.codeleet.toodoo.REMINDER_DISMISSED"
        const val EXTRA_TEXT = "text"
        const val EXTRA_AT = "at"
        const val EXTRA_ALL_DAY = "all_day"
        const val EXTRA_COUNT = "count"
        const val EXTRA_MINUTES = "minutes"
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        /** An intent for this receiver about [alarm], which carries the alarm, so it works after the alarm file forgot it. */
        fun intent(context: Context, action: String, alarm: Alarm, count: Int = 0): Intent =
            Intent(context, ReminderReceiver::class.java)
                .setAction(action)
                .setData(Reminders.itemUri(alarm.id))
                .putExtra(EXTRA_TEXT, alarm.text)
                .putExtra(EXTRA_AT, alarm.at)
                .putExtra(EXTRA_ALL_DAY, alarm.allDay)
                .putExtra(EXTRA_COUNT, count)

        /** The alarm in [intent], else the one in the alarm file. */
        private fun alarmOf(app: TooDooApp, id: Long, intent: Intent): Alarm? {
            val text = intent.getStringExtra(EXTRA_TEXT)
            return if (text != null) {
                Alarm(id, text, intent.getLongExtra(EXTRA_AT, System.currentTimeMillis()), intent.getBooleanExtra(EXTRA_ALL_DAY, false))
            } else {
                app.reminders.alarm(id)
            }
        }

        private fun isShown(context: Context, id: Long): Boolean =
            context.getSystemService(NotificationManager::class.java).activeNotifications.any { it.id == id.toInt() }

        /** Shows the reminder of [alarm]: loud if the settings say so and [loudAllowed], else quiet. */
        fun show(context: Context, alarm: Alarm, loudAllowed: Boolean, count: Int) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return
            val app = context.applicationContext as TooDooApp
            val settings = app.alarmSettings.current()
            val loud = loudAllowed && settings.ringsLoud(alarm)
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = if (loud) Reminders.alarmChannel(context, settings) else Reminders.CHANNEL
            val title = reminderTitle(alarm, ZoneId.systemDefault())
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
            val builder = NotificationCompat.Builder(context, channel)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(alarm.text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(alarm.text))
                .setWhen(alarm.at)
                .setShowWhen(true)
                .setCategory(if (loud) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
                .setPriority(if (loud) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(open)
                .setDeleteIntent(followUp(context, DISMISSED, alarm, 0))
                .setAutoCancel(true)
                .addAction(0, "Done", broadcast(context, intent(context, DONE, alarm)))
                .addAction(0, settings.quickSnooze.label, broadcast(context, intent(context, SNOOZE, alarm).putExtra(EXTRA_MINUTES, settings.quickSnooze.minutes ?: 15)))
                .addAction(0, "Snooze…", SnoozeActivity.pendingIntent(context, alarm))
            if (loud) builder.setSubText("Alarm")
            if (!loudAllowed) builder.setSilent(true)
            if (settings.lockScreenText) {
                builder.setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            } else {
                builder.setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                builder.setPublicVersion(
                    NotificationCompat.Builder(context, channel)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText("TooDoo reminder")
                        .build(),
                )
            }
            val note = builder.build()
            if (loud) note.flags = note.flags or Notification.FLAG_INSISTENT
            stopFollowUps(context, alarm.id)
            manager.cancel(alarm.id.toInt()) // a new post rings again; the old one must not keep looping
            manager.notify(alarm.id.toInt(), note)
            if (loud && settings.ringSeconds > 0) {
                app.reminders.setFollowUp(System.currentTimeMillis() + settings.ringSeconds * 1000L, followUp(context, QUIET, alarm, count))
            }
        }

        /** Stops the sound and leaves the reminder in the shade, silent. */
        fun quiet(context: Context, alarm: Alarm) = show(context, alarm, loudAllowed = false, count = 0)

        /** Closes the reminder and its follow-up alarms. */
        fun close(context: Context, id: Long) {
            stopFollowUps(context, id)
            context.getSystemService(NotificationManager::class.java).cancel(id.toInt())
        }

        private fun stopFollowUps(context: Context, id: Long) {
            val reminders = (context.applicationContext as TooDooApp).reminders
            for (action in listOf(QUIET, AGAIN)) {
                val probe = Intent(context, ReminderReceiver::class.java).setAction(action).setData(Reminders.itemUri(id))
                PendingIntent.getBroadcast(context, 0, probe, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE)
                    ?.let { reminders.cancelFollowUp(it) }
            }
        }

        private fun followUp(context: Context, action: String, alarm: Alarm, count: Int): PendingIntent =
            broadcast(context, intent(context, action, alarm, count))

        private fun broadcast(context: Context, intent: Intent): PendingIntent =
            PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        private suspend fun setDone(app: TooDooApp, id: Long) {
            try {
                val source = app.source(app.sessions.mode.first()) ?: return
                app.reminders.update(source.setDone(id, true))
            } catch (e: ApiException) {
                if (e.loggedOut) app.reminders.clear()
            } catch (e: Exception) {
                // No connection: the reminder is gone, the item stays as it was.
            }
        }

        /**
         * Snoozes item [id] in the list. With an account but without a connection the snooze is
         * set on the phone and sent at the next load (spec section 4).
         */
        suspend fun snooze(app: TooDooApp, alarm: Alarm?, id: Long, action: SnoozeAction) {
            try {
                val source = app.source(app.sessions.mode.first()) ?: return
                val item = when (action) {
                    is SnoozeAction.Postpone -> source.postpone(id, action.minutes)
                    is SnoozeAction.SetDue -> source.setDue(id, action.date.toString(), action.time)
                }
                app.reminders.update(item)
            } catch (e: OfflineException) {
                if (alarm == null) return
                app.reminders.snoozeOffline(pendingSnooze(alarm, action, ZonedDateTime.now()), alarm.text)
                app.reminders.syncSoon()
                Handler(Looper.getMainLooper()).post {
                    Toast.makeText(app, "Snoozed on this phone only. The due time will change when you are back online.", Toast.LENGTH_LONG).show()
                }
            } catch (e: ApiException) {
                if (e.loggedOut) app.reminders.clear()
            } catch (e: Exception) {
                // Another failure: the reminder is gone, the item stays as it was.
            }
        }
    }
}
