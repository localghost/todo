package com.codeleet.toodoo.data

import com.codeleet.toodoo.api.ApiException
import com.codeleet.toodoo.api.Item
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

// The rules of the list without an account (spec 2026-12-26). They give the
// same results and messages as the server (internal/todo, internal/web/api.go).
// A change there needs the same change here.

internal const val MAX_TEXT = 500 // characters in an item text
internal const val MAX_ITEMS = 5000
internal const val MAX_LABELS = 50
internal const val MAX_ITEM_LABELS = 5
internal const val MAX_LABEL_NAME = 30 // characters in a label name
private const val ALL_DAY_HOUR = 9
private val POSTPONE_MINUTES = setOf(5, 10, 15, 30)

/** The colors new labels get, in turn. */
internal val LABEL_COLORS = listOf("#868279", "#d1382e", "#e5711a", "#e9bd16", "#38c75d", "#2ed1c8", "#2555da", "#6b44bb")

/** When an item is due; an all-day item is due at 09:00. */
internal data class Due(val at: Instant, val allDay: Boolean)

internal fun badLabel(message: String) = ApiException(422, "bad_label", message)
internal fun itemLabelsFull() = badLabel("An item can have at most $MAX_ITEM_LABELS labels.")
private fun badDue(message: String = "Please choose a valid date and time.") = ApiException(422, "bad_due", message)

/** [s] with each run of whitespace as one space, and none at the ends. */
private fun collapse(s: String): String =
    s.map { if (it.isWhitespace()) ' ' else it }.joinToString("").split(' ').filter { it.isNotEmpty() }.joinToString(" ")

private fun characters(s: String) = s.codePointCount(0, s.length)

/** The text of an item, cleaned; refused if empty or too long. */
internal fun cleanText(text: String): String {
    val clean = collapse(text)
    if (clean.isEmpty()) throw ApiException(422, "bad_text", "Please type some text first.")
    if (characters(clean) > MAX_TEXT) throw ApiException(422, "bad_text", "The text is too long: at most $MAX_TEXT characters.")
    return clean
}

/** Reads a date ("2026-10-22") and a time ("14:30", "1430", or "" for all day); null if both are empty. */
internal fun parseDue(date: String, clock: String, zone: ZoneId): Due? {
    val d = date.trim()
    val c = clock.trim()
    if (d.isEmpty()) {
        if (c.isEmpty()) return null
        throw badDue("Pick a day for the due date.")
    }
    val day = try {
        LocalDate.parse(d)
    } catch (e: DateTimeParseException) {
        throw badDue()
    }
    if (c.isEmpty()) return Due(day.atTime(ALL_DAY_HOUR, 0).atZone(zone).toInstant(), true)
    return Due(day.atTime(parseClock(c) ?: throw badDue()).atZone(zone).toInstant(), false)
}

private val withColon = Regex("([0-9]{1,2}):([0-9]{2})?")
private val digitsOnly = Regex("([0-9]{1,2})([0-9]{2})?")

/** Reads a 24-hour time as typed: "14" and "14:" are 14:00, "930" is 09:30. */
private fun parseClock(s: String): LocalTime? {
    val m = withColon.matchEntire(s) ?: digitsOnly.matchEntire(s) ?: return null
    val hour = m.groupValues[1].toInt()
    val minute = m.groupValues[2].ifEmpty { "0" }.toInt()
    return if (hour > 23 || minute > 59) null else LocalTime.of(hour, minute)
}

/** The name of one label, cleaned. */
internal fun cleanLabelName(name: String): String {
    val clean = collapse(name)
    return when {
        clean.isEmpty() -> throw badLabel("The name cannot be empty.")
        ',' in clean -> throw badLabel("A label name cannot contain a comma.")
        characters(clean) > MAX_LABEL_NAME -> throw badLabel("A label can have at most $MAX_LABEL_NAME characters.")
        else -> clean
    }
}

/** The label names of a new item: a comma separates names, and empty and repeated names go. */
internal fun parseLabels(names: List<String>): List<String> {
    val clean = names.flatMap { it.split(',') }.map(::collapse).filter { it.isNotEmpty() }.map(::cleanLabelName).distinctBy { it.lowercase() }
    if (clean.size > MAX_ITEM_LABELS) throw itemLabelsFull()
    return clean
}

private val colorForm = Regex("#[0-9a-fA-F]{6}")

internal fun cleanColor(color: String): String {
    if (!colorForm.matches(color)) throw badLabel("Pick a color.")
    return color.lowercase()
}

/** When the item is due, or null. */
internal fun Item.due(): Instant? = dueAt?.let(Instant::parse)

/** The end of the due time: the due moment, or for an all-day item the start of the next day. */
private fun dueEnd(item: Item, zone: ZoneId): Instant? {
    val at = item.due() ?: return null
    return if (item.dueAllDay) at.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant() else at
}

/** Whether the item is open and past its due time; an all-day item only after its day. */
internal fun isOverdue(item: Item, now: ZonedDateTime): Boolean {
    if (item.done) return false
    val end = dueEnd(item, now.zone) ?: return false
    return if (item.dueAllDay) !now.toInstant().isBefore(end) else now.toInstant().isAfter(end)
}

/** The items by due date: overdue first, then the nearest date, then without a date; equal ones keep their order. */
internal fun dueOrder(items: List<Item>, now: ZonedDateTime): List<Item> {
    val (over, rest) = items.partition { isOverdue(it, now) }
    return over.sortedWith(compareBy({ it.due() }, { it.id })) + rest.sortedWith(compareBy(nullsLast()) { dueEnd(it, now.zone) })
}

/** [ids] with [id] right after [after] (0: first), or null if one of them is missing. */
internal fun moveAfter(ids: List<Long>, id: Long, after: Long): List<Long>? {
    if (id !in ids || (after != 0L && after !in ids)) return null
    if (after == id) return ids
    val rest = ids - id
    val at = if (after == 0L) 0 else rest.indexOf(after) + 1
    return rest.take(at) + id + rest.drop(at)
}

/** The new due time of a postponed item: [minutes] after the later of its due time and [now]. */
internal fun postponedTo(item: Item, minutes: Int, now: Instant): Instant {
    if (minutes !in POSTPONE_MINUTES) throw ApiException(400, "bad_postpone", "Unknown postpone amount.")
    val due = item.due()
    if (item.done || due == null) throw ApiException(409, "cannot_postpone", "Only open items with a due date can be postponed.")
    return maxOf(due, now).plus(minutes.toLong(), ChronoUnit.MINUTES).truncatedTo(ChronoUnit.SECONDS)
}
