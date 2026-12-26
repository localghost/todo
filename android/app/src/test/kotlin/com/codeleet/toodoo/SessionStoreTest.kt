package com.codeleet.toodoo

import androidx.datastore.preferences.core.mutablePreferencesOf
import com.codeleet.toodoo.data.Mode
import com.codeleet.toodoo.data.Session
import com.codeleet.toodoo.data.putLocal
import com.codeleet.toodoo.data.putSession
import com.codeleet.toodoo.data.removeLocal
import com.codeleet.toodoo.data.storedMode
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionStoreTest {
    private val session = Session("https://example.com/", "tok", "ann")

    @Test
    fun logInIsKept() {
        val p = mutablePreferencesOf()
        p.putSession(session)
        assertEquals(Mode.Account(session), p.storedMode())
    }

    // A log-in that ends after the user chose "Use without an account" must leave no session behind.
    @Test
    fun lateLogInIsDroppedInLocalMode() {
        val p = mutablePreferencesOf()
        p.putLocal(5)
        p.putSession(session)
        assertEquals(Mode.Local(5), p.storedMode())
        p.removeLocal()
        assertEquals(Mode.None, p.storedMode())
    }
}
