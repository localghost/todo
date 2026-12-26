package com.codeleet.toodoo

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import com.codeleet.toodoo.ui.MessageEffect
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A message must stay on the screen until its snackbar ends (a failed save, a damaged list). */
class MessageEffectTest {
    private object NoNodes : AbstractApplier<Unit>(Unit) {
        override fun insertTopDown(index: Int, instance: Unit) {}
        override fun insertBottomUp(index: Int, instance: Unit) {}
        override fun remove(index: Int, count: Int) {}
        override fun move(from: Int, to: Int, count: Int) {}
        override fun onClear() {}
    }

    @Test
    fun messageStaysUntilDismissed() = runBlocking {
        val clock = BroadcastFrameClock()
        withContext(clock) {
            val recomposer = Recomposer(coroutineContext)
            val run = launch(start = CoroutineStart.UNDISPATCHED) { recomposer.runRecomposeAndApplyChanges() }
            val bar = SnackbarHostState()
            var message by mutableStateOf<String?>("not saved")
            val composition = Composition(NoNodes, recomposer)
            composition.setContent { MessageEffect(message, bar) { message = null } }
            suspend fun frames() = repeat(5) {
                Snapshot.sendApplyNotifications()
                clock.sendFrame(System.nanoTime())
                delay(10)
            }
            frames()
            assertEquals("not saved", bar.currentSnackbarData?.visuals?.message)
            assertEquals(SnackbarDuration.Short, bar.currentSnackbarData?.visuals?.duration)
            bar.currentSnackbarData?.dismiss()
            frames()
            assertNull(message)
            assertNull(bar.currentSnackbarData)
            composition.dispose()
            recomposer.cancel()
            run.cancel()
        }
    }
}
