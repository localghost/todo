package com.codeleet.toodoo.reminders

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlinx.serialization.Serializable

/** Which items ring like an alarm (spec 2026-11-29, section 5). */
@Serializable
enum class WhichItems(val label: String) {
    TIMED("Items with a time"),
    ALL("All items with a due date"),
}

@Serializable
enum class Vibration(val label: String, val pattern: LongArray?) {
    OFF("Off", null),
    SHORT("Short", longArrayOf(0, 300, 200, 300)),
    LONG("Long, like an alarm", longArrayOf(0, 1000, 500, 1000, 500, 1000)),
}

/** A snooze choice. [minutes] is null for the choices that pick a moment. */
@Serializable
enum class Snooze(val label: String, val minutes: Int?) {
    M5("5 min", 5),
    M10("10 min", 10),
    M15("15 min", 15),
    M30("30 min", 30),
    H1("1 hour", 60),
    H2("2 hours", 120),
    H3("3 hours", 180),
    H6("6 hours", 360),
    TOMORROW("Tomorrow 9:00", null),
    PICK("Pick a time…", null),
}

/** The times the quick snooze button can have: the server's postpone amounts. */
val QUICK_SNOOZES = listOf(Snooze.M5, Snooze.M10, Snooze.M15, Snooze.M30)

/** The choices the snooze sheet can show, in their order. */
val SHEET_SNOOZES = listOf(Snooze.M10, Snooze.M15, Snooze.M30, Snooze.H1, Snooze.H2, Snooze.H3, Snooze.H6, Snooze.TOMORROW, Snooze.PICK)

/** How long a loud reminder rings, in seconds; 0 rings until you stop it. */
val RING_FOR = listOf(15 to "15 sec", 30 to "30 sec", 60 to "1 min", 120 to "2 min", 300 to "5 min", 0 to "Until I stop it")

/** After how many minutes an unanswered reminder rings again; 0 is off. */
val RING_AGAIN = listOf(0 to "Off", 5 to "After 5 min", 10 to "After 10 min")

/** A reminder rings again at most this many times. */
const val RING_AGAIN_MAX = 3

/** The sound value for "Silent"; null is the phone's default alarm sound. */
const val SILENT = "silent"

/** The reminder settings of this phone. They are not sent to the server. */
@Serializable
data class AlarmSettings(
    val loud: Boolean = false,
    val which: WhichItems = WhichItems.TIMED,
    val sound: String? = null, // null: the phone's alarm sound; SILENT; or a sound's address
    val alarmVolume: Boolean = true, // the alarm volume (rings on silent), else the notification volume
    val vibration: Vibration = Vibration.LONG,
    val ringSeconds: Int = 60,
    val ringAgainMinutes: Int = 0,
    val quickSnooze: Snooze = Snooze.M15,
    val snoozeChoices: List<Snooze> = listOf(Snooze.M10, Snooze.M30, Snooze.H1, Snooze.H3, Snooze.H6, Snooze.TOMORROW, Snooze.PICK),
    val lockScreenText: Boolean = true,
) {
    /** Whether the reminder of [alarm] rings like an alarm. */
    fun ringsLoud(alarm: Alarm): Boolean = loud && (!alarm.allDay || which == WhichItems.ALL)

    /** The choices the snooze sheet shows: the chosen ones without the quick snooze, in the sheet's order. */
    fun sheetChoices(): List<Snooze> = SHEET_SNOOZES.filter { it in snoozeChoices && it != quickSnooze }

    /**
     * The id of the loud channel for these settings. Android does not let an
     * app change a channel's sound or vibration, so other settings get
     * another channel.
     */
    fun channelId(): String {
        val key = "${sound ?: "default"}|$alarmVolume|$vibration"
        return ALARM_CHANNEL_PREFIX + Integer.toHexString(key.hashCode())
    }

    companion object {
        const val ALARM_CHANNEL_PREFIX = "alarms-"
    }
}

/** How a snooze is sent to the server. */
sealed interface SnoozeAction {
    /** `POST /items/{id}/postpone`: from the later of the due time and now. */
    data class Postpone(val minutes: Int) : SnoozeAction

    /** `PUT /items/{id}/due`: a date and a time ("HH:MM") in the phone's zone. The repeat rule stays. */
    data class SetDue(val date: LocalDate, val time: String) : SnoozeAction
}

private val POSTPONE_MINUTES = setOf(5, 10, 15, 30)

/**
 * The action for [choice] at [now]. [picked] is the time ("HH:MM") from
 * "Pick a time…": today if it is still to come, else tomorrow.
 */
fun snoozeAction(choice: Snooze, now: ZonedDateTime, picked: String? = null): SnoozeAction {
    val minutes = choice.minutes
    return when {
        minutes != null && minutes in POSTPONE_MINUTES -> SnoozeAction.Postpone(minutes)
        minutes != null -> {
            val at = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(minutes.toLong())
            SnoozeAction.SetDue(at.toLocalDate(), clock(at.toLocalTime()))
        }
        choice == Snooze.TOMORROW -> SnoozeAction.SetDue(now.toLocalDate().plusDays(1), "09:00")
        else -> {
            val time = LocalTime.parse(picked ?: error("no time picked"))
            val day = if (time.isAfter(now.toLocalTime())) now.toLocalDate() else now.toLocalDate().plusDays(1)
            SnoozeAction.SetDue(day, clock(time))
        }
    }
}

/** When [action] makes the item due, as the server counts it, for an item due at [due]. */
fun snoozeTarget(action: SnoozeAction, due: Instant, now: ZonedDateTime): Instant = when (action) {
    is SnoozeAction.Postpone -> maxOf(due, now.toInstant()).plusSeconds(action.minutes * 60L)
    is SnoozeAction.SetDue -> action.date.atTime(LocalTime.parse(action.time)).atZone(now.zone).toInstant()
}

/** A snooze made without a connection, sent at the next load. [was] is the due time it replaced. */
@Serializable
data class PendingSnooze(val id: Long, val date: String, val time: String, val at: Long, val was: Long)

/** The pending snooze of [action] for [alarm]: always a date and time, so it does not move again when sent late. */
fun pendingSnooze(alarm: Alarm, action: SnoozeAction, now: ZonedDateTime): PendingSnooze {
    val at = snoozeTarget(action, Instant.ofEpochMilli(alarm.at), now)
    val local = at.atZone(now.zone)
    return PendingSnooze(alarm.id, local.toLocalDate().toString(), clock(local.toLocalTime()), at.toEpochMilli(), alarm.at)
}

private fun clock(t: LocalTime) = "%02d:%02d".format(t.hour, t.minute)

