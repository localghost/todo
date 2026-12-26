package com.codeleet.toodoo.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.codeleet.toodoo.api.ApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** A logged-in user: the server, the bearer token, and the name to show. */
data class Session(val server: String, val token: String, val username: String)

private val Context.sessionData by preferencesDataStore("session")

private val SERVER = stringPreferencesKey("server")
private val TOKEN = stringPreferencesKey("token")
private val USERNAME = stringPreferencesKey("username")
private val GESTURE_HINT_SEEN = booleanPreferencesKey("gesture_hint_seen")
private val TODAY_VIEW = booleanPreferencesKey("today_view")
private val LOCAL_SINCE = longPreferencesKey("local_since")

/** Keeps the session in the app's private storage (never in backups). */
class SessionStore(private val context: Context) {
    /** How the user uses the app: with an account, without one, or not chosen yet. */
    val mode: Flow<Mode> = context.sessionData.data.map { p ->
        modeOf(p[TOKEN]?.let { Session(p[SERVER] ?: ApiClient.DEFAULT_SERVER, it, p[USERNAME].orEmpty()) }, p[LOCAL_SINCE])
    }.distinctUntilChanged()

    /** The session, or null when nobody is logged in (also without an account). */
    val session: Flow<Session?> = mode.map { (it as? Mode.Account)?.session }

    /** The server of the last log-in, for the log-in screen. */
    val lastServer: Flow<String> = context.sessionData.data.map { it[SERVER] ?: ApiClient.DEFAULT_SERVER }

    /** The username of the last log-in, for the log-in screen. */
    val lastUsername: Flow<String> = context.sessionData.data.map { it[USERNAME].orEmpty() }

    /** Whether the user closed the hint about swipe and hold on the list. */
    val gestureHintSeen: Flow<Boolean> = context.sessionData.data.map { it[GESTURE_HINT_SEEN] == true }

    suspend fun setGestureHintSeen() {
        context.sessionData.edit { it[GESTURE_HINT_SEEN] = true }
    }

    /** Whether the list shows the Today view; the app keeps the choice after a restart. */
    val todayView: Flow<Boolean> = context.sessionData.data.map { it[TODAY_VIEW] == true }

    suspend fun setTodayView(on: Boolean) {
        context.sessionData.edit { it[TODAY_VIEW] = on }
    }

    suspend fun save(s: Session) {
        context.sessionData.edit {
            it[SERVER] = s.server
            it[TOKEN] = s.token
            it[USERNAME] = s.username
        }
    }

    /** Starts the use without an account. The server and username stay for a later log-in. */
    suspend fun startLocal() {
        context.sessionData.edit {
            it.remove(TOKEN)
            it[LOCAL_SINCE] = System.currentTimeMillis()
        }
    }

    /** Ends the use without an account: back to the start screen. The list stays in its file. */
    suspend fun leaveLocal() {
        context.sessionData.edit {
            it.remove(LOCAL_SINCE)
            it.remove(TODAY_VIEW)
        }
    }

    /** Logs out: the token and the view go, the server and username stay for the next log-in. */
    suspend fun clear() {
        context.sessionData.edit {
            it.remove(TOKEN)
            it.remove(TODAY_VIEW)
        }
    }
}
