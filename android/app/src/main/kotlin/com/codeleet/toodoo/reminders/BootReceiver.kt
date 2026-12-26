package com.codeleet.toodoo.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.codeleet.toodoo.TooDooApp
import com.codeleet.toodoo.data.Mode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Sets the alarms again after a reboot, an app update, or a change of the exact-alarm permission. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED" -> {
                val app = context.applicationContext as TooDooApp
                app.reminders.restore()
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        // Without an account there is nothing to load.
                        if (app.sessions.mode.first() is Mode.Account) app.reminders.syncSoon()
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }
}
