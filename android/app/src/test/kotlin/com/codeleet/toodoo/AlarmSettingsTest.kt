package com.codeleet.toodoo

import com.codeleet.toodoo.api.Item
import com.codeleet.toodoo.reminders.Alarm
import com.codeleet.toodoo.reminders.AlarmSettings
import com.codeleet.toodoo.reminders.PendingSnooze
import com.codeleet.toodoo.reminders.SILENT
import com.codeleet.toodoo.reminders.Snooze
import com.codeleet.toodoo.reminders.SnoozeAction
import com.codeleet.toodoo.reminders.Vibration
import com.codeleet.toodoo.reminders.WhichItems
import com.codeleet.toodoo.reminders.alarmsFor
import com.codeleet.toodoo.reminders.pendingSnooze
import com.codeleet.toodoo.reminders.snoozeAction
import com.codeleet.toodoo.reminders.snoozeTarget
import com.codeleet.toodoo.reminders.withSnoozes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlarmSettingsTest {
    private val warsaw = ZoneId.of("Europe/Warsaw")
    private val now = ZonedDateTime.of(2026, 12, 3, 14, 30, 40, 0, warsaw)
    private val timed = Alarm(1, "Send invoice", now.toInstant().toEpochMilli(), false)
    private val allDay = Alarm(2, "Dentist", now.toInstant().toEpochMilli(), true)

    @Test
    fun loudOnlyWhenOnAndForTheChosenItems() {
        assertFalse(AlarmSettings().ringsLoud(timed))
        val on = AlarmSettings(loud = true)
        assertTrue(on.ringsLoud(timed))
        assertFalse(on.ringsLoud(allDay))
        assertTrue(on.copy(which = WhichItems.ALL).ringsLoud(allDay))
    }

    @Test
    fun theSheetLeavesOutTheQuickSnooze() {
        val s = AlarmSettings()
        assertEquals(Snooze.M15, s.quickSnooze)
        assertEquals(listOf(Snooze.M10, Snooze.M30, Snooze.H1, Snooze.H3, Snooze.H6, Snooze.TOMORROW, Snooze.PICK), s.sheetChoices())
        val quick10 = s.copy(quickSnooze = Snooze.M10, snoozeChoices = s.snoozeChoices + Snooze.M15)
        assertEquals(listOf(Snooze.M15, Snooze.M30, Snooze.H1, Snooze.H3, Snooze.H6, Snooze.TOMORROW, Snooze.PICK), quick10.sheetChoices())
    }

    @Test
    fun aNewChannelOnlyForSoundVolumeOrVibration() {
        val s = AlarmSettings(loud = true)
        assertEquals(s.channelId(), s.copy(ringSeconds = 300, quickSnooze = Snooze.M5, lockScreenText = false).channelId())
        val ids = setOf(
            s.channelId(), s.copy(sound = SILENT).channelId(), s.copy(alarmVolume = false).channelId(),
            s.copy(vibration = Vibration.OFF).channelId(),
        )
        assertEquals(4, ids.size)
        assertTrue(ids.all { it.startsWith(AlarmSettings.ALARM_CHANNEL_PREFIX) })
    }

    @Test
    fun shortSnoozesUseThePostponeOfTheServer() {
        assertEquals(SnoozeAction.Postpone(15), snoozeAction(Snooze.M15, now))
        assertEquals(SnoozeAction.Postpone(10), snoozeAction(Snooze.M10, now))
        assertEquals(SnoozeAction.Postpone(30), snoozeAction(Snooze.M30, now))
    }

    @Test
    fun longerSnoozesSetTheDueTime() {
        assertEquals(SnoozeAction.SetDue(LocalDate.of(2026, 12, 3), "15:30"), snoozeAction(Snooze.H1, now))
        assertEquals(SnoozeAction.SetDue(LocalDate.of(2026, 12, 3), "20:30"), snoozeAction(Snooze.H6, now))
        // Past midnight, the next day.
        val late = now.withHour(21)
        assertEquals(SnoozeAction.SetDue(LocalDate.of(2026, 12, 4), "03:30"), snoozeAction(Snooze.H6, late))
        assertEquals(SnoozeAction.SetDue(LocalDate.of(2026, 12, 4), "09:00"), snoozeAction(Snooze.TOMORROW, now))
    }

    @Test
    fun aPickedTimeIsTodayIfStillToComeElseTomorrow() {
        assertEquals(SnoozeAction.SetDue(LocalDate.of(2026, 12, 3), "18:00"), snoozeAction(Snooze.PICK, now, "18:00"))
        assertEquals(SnoozeAction.SetDue(LocalDate.of(2026, 12, 4), "08:15"), snoozeAction(Snooze.PICK, now, "08:15"))
        assertEquals(SnoozeAction.SetDue(LocalDate.of(2026, 12, 4), "14:30"), snoozeAction(Snooze.PICK, now, "14:30"))
    }

    @Test
    fun targets() {
        val due = Instant.parse("2026-12-03T13:00:00Z") // 14:00 in Warsaw, before now
        assertEquals(now.toInstant().plusSeconds(15 * 60), snoozeTarget(SnoozeAction.Postpone(15), due, now))
        val later = Instant.parse("2026-12-03T14:00:00Z") // 15:00, after now
        assertEquals(later.plusSeconds(10 * 60), snoozeTarget(SnoozeAction.Postpone(10), later, now))
        assertEquals(Instant.parse("2026-12-04T08:00:00Z"), snoozeTarget(SnoozeAction.SetDue(LocalDate.of(2026, 12, 4), "09:00"), due, now))
    }

    @Test
    fun anOfflineSnoozeIsADateAndTime() {
        val due = ZonedDateTime.of(2026, 12, 3, 14, 30, 0, 0, warsaw).toInstant().toEpochMilli()
        val p = pendingSnooze(timed.copy(at = due), SnoozeAction.Postpone(15), now)
        assertEquals("2026-12-03", p.date)
        assertEquals("14:45", p.time)
        assertEquals(due, p.was)
    }

    @Test
    fun aPendingSnoozeKeepsTheAlarmUntilTheItemChanges() {
        val due = Instant.parse("2026-12-03T13:30:00Z")
        val at = Instant.parse("2026-12-03T14:30:00Z")
        val snooze = PendingSnooze(1, "2026-12-03", "15:30", at.toEpochMilli(), due.toEpochMilli())
        val items = listOf(Item(1, "Send invoice", false, dueAt = due.toString(), overdue = true))
        // The server still has the old due time: the alarm rings at the snooze time.
        assertEquals(listOf(at.toEpochMilli()), alarmsFor(withSnoozes(items, listOf(snooze)), now.toInstant()).map { it.at })
        // The item got another due time on the web: the server's time wins.
        val moved = listOf(items[0].copy(dueAt = "2026-12-05T08:00:00Z"))
        assertNotEquals(at.toString(), withSnoozes(moved, listOf(snooze))[0].dueAt)
    }
}
