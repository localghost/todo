package com.codeleet.toodoo

import com.codeleet.toodoo.data.Mode
import com.codeleet.toodoo.data.Session
import com.codeleet.toodoo.data.modeOf
import org.junit.Assert.assertEquals
import org.junit.Test

class ModeTest {
    @Test
    fun modes() {
        val s = Session("https://toodoo.fly.dev", "tok", "ann")
        assertEquals(Mode.None, modeOf(null, null))
        assertEquals(Mode.Account(s), modeOf(s, null)) // an update keeps the log-in
        assertEquals(Mode.Local(5), modeOf(null, 5))
        assertEquals(Mode.Local(5), modeOf(s, 5)) // if both are set, nothing is sent
    }
}
