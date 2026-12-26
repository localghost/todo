package com.codeleet.toodoo.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.codeleet.toodoo.TooDooApp
import com.codeleet.toodoo.api.ApiException
import com.codeleet.toodoo.api.OfflineException
import kotlinx.coroutines.flow.first

/** Loads the whole list in the background, saves it for when there is no connection, and sets the alarms for it. */
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as TooDooApp
        val session = app.sessions.session.first() ?: return Result.success()
        return try {
            val api = app.api(session)
            app.reminders.sendSnoozes(api)
            val list = api.items()
            // The user logged out during the load: these items must not set alarms.
            if (app.sessions.session.first()?.token != session.token) return Result.success()
            app.cache.save(list)
            app.reminders.sync(list.items)
            Result.success()
        } catch (e: OfflineException) {
            Result.retry()
        } catch (e: ApiException) {
            if (e.loggedOut) app.reminders.clear()
            Result.success()
        }
    }
}
