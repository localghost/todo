package com.codeleet.toodoo

import com.codeleet.toodoo.api.ApiException
import com.codeleet.toodoo.api.Item
import com.codeleet.toodoo.data.LABEL_COLORS
import com.codeleet.toodoo.data.cleanColor
import com.codeleet.toodoo.data.cleanLabelName
import com.codeleet.toodoo.data.cleanText
import com.codeleet.toodoo.data.dueOrder
import com.codeleet.toodoo.data.isOverdue
import com.codeleet.toodoo.data.moveAfter
import com.codeleet.toodoo.data.parseDue
import com.codeleet.toodoo.data.parseLabels
import com.codeleet.toodoo.data.postponedTo
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** The rules of the local mode give the same results as the server: the cases are from internal/todo. */
class LocalRulesTest {
    private val warsaw = ZoneId.of("Europe/Warsaw")

    private fun at(day: Int, hour: Int, minute: Int = 0, zone: ZoneId = warsaw) = ZonedDateTime.of(2026, 10, day, hour, minute, 0, 0, zone)

    private fun due(at: ZonedDateTime?, allDay: Boolean = false, text: String = "a", done: Boolean = false, id: Long = 1) =
        Item(id, text, done, at?.toInstant()?.toString(), allDay)

    private fun refused(status: Int, code: String, message: String, block: () -> Unit) {
        val e = assertThrows(ApiException::class.java) { block() }
        assertEquals(listOf(status, code, message), listOf(e.status, e.code, e.message))
    }

    // due_test.go

    @Test
    fun dueWithAndWithoutTime() {
        val timed = parseDue("2026-10-03", "14:00", warsaw)!!
        assertEquals(at(3, 14).toInstant(), timed.at)
        assertFalse(timed.allDay)
        val allDay = parseDue(" 2026-10-03 ", "", warsaw)!!
        assertEquals(at(3, 9).toInstant(), allDay.at)
        assertTrue(allDay.allDay)
        assertNull(parseDue("", " ", warsaw))
    }

    @Test
    fun badDue() {
        refused(422, "bad_due", "Pick a day for the due date.") { parseDue("", "14:00", warsaw) }
        for ((date, clock) in listOf("2026-13-01" to "", "2026-10-03" to "25:00", "tomorrow" to "", "2026-02-30" to "")) {
            refused(422, "bad_due", "Please choose a valid date and time.") { parseDue(date, clock, warsaw) }
        }
    }

    @Test
    fun badTimes() {
        for (clock in listOf("25:00", "14:60", "2400", "1460", "12345", "1:3", "ab", ":30", "14:300", "1 4", "١٤")) {
            refused(422, "bad_due", "Please choose a valid date and time.") { parseDue("2026-10-03", clock, warsaw) }
        }
    }

    @Test
    fun shortTimes() {
        val cases = mapOf(
            "14" to (14 to 0), "14:" to (14 to 0), "930" to (9 to 30), "1430" to (14 to 30),
            "9:30" to (9 to 30), "09:30" to (9 to 30), "0" to (0 to 0), "23:59" to (23 to 59),
        )
        for ((clock, want) in cases) {
            val got = parseDue("2026-10-03", clock, warsaw)!!
            assertEquals(clock, at(3, want.first, want.second).toInstant(), got.at)
            assertFalse(got.allDay)
        }
    }

    @Test
    fun dueReadsTheZone() {
        val tokyo = ZoneId.of("Asia/Tokyo")
        assertEquals(Instant.parse("2026-10-03T05:00:00Z"), parseDue("2026-10-03", "14:00", tokyo)!!.at)
        assertEquals(Instant.parse("2026-10-03T00:00:00Z"), parseDue("2026-10-03", "", tokyo)!!.at)
    }

    // overdue_test.go

    @Test
    fun overdueRule() {
        val timed = due(at(3, 14))
        assertFalse(isOverdue(timed, at(3, 13, 59)))
        assertFalse(isOverdue(timed, at(3, 14)))
        assertTrue(isOverdue(timed, at(3, 14, 1)))
        val allDay = due(at(3, 9), allDay = true)
        assertFalse(isOverdue(allDay, at(3, 23, 59)))
        assertTrue(isOverdue(allDay, at(4, 0)))
        assertFalse(isOverdue(allDay, at(4, 0).withZoneSameInstant(ZoneId.of("America/New_York"))))
        assertFalse(isOverdue(timed.copy(done = true), at(4, 0)))
        assertFalse(isOverdue(due(null), at(4, 0)))
    }

    @Test
    fun overdueWithoutMidnight() {
        val santiago = ZoneId.of("America/Santiago")
        val item = due(ZonedDateTime.of(2026, 9, 5, 9, 0, 0, 0, santiago), allDay = true)
        assertFalse(isOverdue(item, ZonedDateTime.of(2026, 9, 5, 23, 30, 0, 0, santiago)))
        assertTrue(isOverdue(item, ZonedDateTime.of(2026, 9, 6, 1, 30, 0, 0, santiago)))
    }

    // sort_test.go

    @Test
    fun dueOrderCases() {
        val items = listOf(
            due(at(2, 14), text = "dentist"),
            due(null, text = "plants"),
            due(at(3, 10), text = "invoice"),
            due(at(2, 9), allDay = true, text = "today all day"),
            due(at(6, 9), text = "meeting"),
            due(at(2, 18), text = "rent"),
            due(null, text = "bike"),
            due(at(1, 9), text = "milk", done = true),
            due(at(3, 10), text = "invoice two"),
            due(at(1, 9), allDay = true, text = "library"),
        )
        assertEquals(
            listOf("library", "dentist", "milk", "rent", "today all day", "invoice", "invoice two", "meeting", "plants", "bike"),
            dueOrder(items, at(2, 16)).map { it.text },
        )
    }

    @Test
    fun overdueAtTheSameMomentGoById() {
        val items = listOf(due(at(1, 9), id = 7), due(at(1, 9), id = 4))
        assertEquals(listOf(4L, 7L), dueOrder(items, at(2, 16)).map { it.id })
    }

    // postpone_test.go

    @Test
    fun postponeCases() {
        val now = at(3, 16).toInstant().plusMillis(700)
        // Overdue counts from now, in whole seconds.
        assertEquals(at(3, 16, 10).toInstant(), postponedTo(due(at(1, 8)), 10, now))
        assertEquals(at(4, 14, 30).toInstant(), postponedTo(due(at(4, 14)), 30, now))
        assertEquals(at(4, 9, 5).toInstant(), postponedTo(due(at(4, 9), allDay = true), 5, now))
        val cannot = "Only open items with a due date can be postponed."
        refused(409, "cannot_postpone", cannot) { postponedTo(due(null), 5, now) }
        refused(409, "cannot_postpone", cannot) { postponedTo(due(at(1, 8), done = true), 5, now) }
        refused(400, "bad_postpone", "Unknown postpone amount.") { postponedTo(due(at(1, 8)), 7, now) }
    }

    // label_test.go

    @Test
    fun labelNames() {
        assertEquals("home office", cleanLabelName("  home  office "))
        assertEquals("ł".repeat(30), cleanLabelName("ł".repeat(30)))
        refused(422, "bad_label", "The name cannot be empty.") { cleanLabelName("  ") }
        refused(422, "bad_label", "A label name cannot contain a comma.") { cleanLabelName("x, y") }
        refused(422, "bad_label", "A label can have at most 30 characters.") { cleanLabelName("x".repeat(31)) }
    }

    @Test
    fun labelsOfANewItem() {
        assertEquals(emptyList<String>(), parseLabels(listOf(" ", "")))
        assertEquals(listOf("work", "home office"), parseLabels(listOf(" work ", "  home  office ")))
        assertEquals(listOf("Work", "home"), parseLabels(listOf("Work, work", "WORK", "home")))
        refused(422, "bad_label", "An item can have at most 5 labels.") { parseLabels(listOf("a", "b", "c", "d", "e", "f")) }
        refused(422, "bad_label", "A label can have at most 30 characters.") { parseLabels(listOf("x".repeat(31))) }
    }

    @Test
    fun colors() {
        assertEquals("#2ed1c8", cleanColor("#2ED1C8"))
        for (c in listOf("red", "#d1382", "#d1382e0", "#g1382e", "d1382e9", "")) {
            refused(422, "bad_label", "Pick a color.") { cleanColor(c) }
        }
        assertEquals(listOf("#868279", "#d1382e", "#e5711a", "#e9bd16", "#38c75d", "#2ed1c8", "#2555da", "#6b44bb"), LABEL_COLORS)
    }

    // limits_test.go

    @Test
    fun textLimits() {
        val max = "ż".repeat(500)
        assertEquals(max, cleanText("  $max  "))
        refused(422, "bad_text", "The text is too long: at most 500 characters.") { cleanText(max + "a") }
        refused(422, "bad_text", "Please type some text first.") { cleanText(" \n ") }
    }

    @Test
    fun textCountsCharacters() {
        assertEquals(500, cleanText("😀".repeat(500)).codePointCount(0, 1000))
        assertThrows(ApiException::class.java) { cleanText("😀".repeat(501)) }
        assertEquals("a b", cleanText("  a \u00a0\n b "))
    }

    @Test
    fun moveCases() {
        assertEquals(listOf(3L, 1L, 2L), moveAfter(listOf(1, 2, 3), 3, 0))
        assertEquals(listOf(2L, 1L, 3L), moveAfter(listOf(1, 2, 3), 1, 2))
        assertEquals(listOf(1L, 2L), moveAfter(listOf(1, 2), 1, 1))
        assertNull(moveAfter(listOf(1, 2), 1, 9))
        assertNull(moveAfter(listOf(1, 2), 9, 0))
    }
}
