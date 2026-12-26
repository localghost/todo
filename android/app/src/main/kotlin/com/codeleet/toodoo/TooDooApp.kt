package com.codeleet.toodoo

import android.app.Application
import com.codeleet.toodoo.api.ApiClient
import com.codeleet.toodoo.api.NetworkGuard
import com.codeleet.toodoo.data.ListCache
import com.codeleet.toodoo.data.LocalStore
import com.codeleet.toodoo.data.Mode
import com.codeleet.toodoo.data.Session
import com.codeleet.toodoo.data.SessionStore
import com.codeleet.toodoo.data.TodoSource
import com.codeleet.toodoo.reminders.AlarmSettingsStore
import com.codeleet.toodoo.reminders.Reminders
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient

/** Holds the app's single instances. */
class TooDooApp : Application() {
    lateinit var sessions: SessionStore
        private set
    lateinit var cache: ListCache
        private set
    /** The list without an account. */
    lateinit var local: LocalStore
        private set
    lateinit var reminders: Reminders
        private set
    lateinit var alarmSettings: AlarmSettingsStore
        private set
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        // The calls run on Dispatchers.IO, so they can wait for the mode.
        .addInterceptor(NetworkGuard { runBlocking { sessions.mode.first() } is Mode.Local })
        .build()

    override fun onCreate() {
        super.onCreate()
        sessions = SessionStore(this)
        cache = ListCache(filesDir)
        local = LocalStore(filesDir)
        reminders = Reminders(this)
        alarmSettings = AlarmSettingsStore(this)
        Reminders.createChannel(this)
    }

    /** Starts the use without an account. Requests that already run (a slow log-in) stop: the guard only refuses new ones. */
    suspend fun startLocal() {
        sessions.startLocal()
        http.dispatcher.cancelAll()
    }

    fun api(session: Session) = ApiClient(http, session.server, session.token)

    /** Where the list is in [mode]; null when no mode is chosen. */
    fun source(mode: Mode): TodoSource? = when (mode) {
        Mode.None -> null
        is Mode.Account -> api(mode.session)
        is Mode.Local -> local
    }

    /** A client without a token, for the log-in. Null if [server] is not allowed. */
    fun loginApi(server: String): ApiClient? =
        ApiClient.checkServer(server)?.let { ApiClient(http, it.toString(), null) }
}
