package com.codeleet.toodoo.data

import com.codeleet.toodoo.api.ApiException
import com.codeleet.toodoo.api.Item
import com.codeleet.toodoo.api.ItemList
import com.codeleet.toodoo.api.Label
import com.codeleet.toodoo.api.json
import com.codeleet.toodoo.ui.inToday
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The file local.json. */
@Serializable
private data class LocalData(
    val version: Int,
    @SerialName("next_item") val nextItem: Long = 1, // an id is never used twice: reminders know items by id
    @SerialName("next_label") val nextLabel: Long = 1,
    @SerialName("hide_done") val hideDone: Boolean = false,
    @SerialName("sort_due") val sortDue: Boolean = false,
    val items: List<LocalItem> = emptyList(), // in the order made by hand
    val labels: List<Label> = emptyList(), // in the order they were made
)

@Serializable
private data class LocalItem(
    val id: Long,
    val text: String,
    val done: Boolean = false,
    @SerialName("due_at") val dueAt: String? = null, // RFC 3339, UTC
    @SerialName("due_all_day") val dueAllDay: Boolean = false,
    val labels: List<Long> = emptyList(),
)

private const val VERSION = 1

private fun itemGone() = ApiException(404, "not_found", "This item no longer exists.")
private fun labelGone() = ApiException(404, "not_found", "This label no longer exists.")
private fun notRead() = ApiException(500, "not_read", "The list could not be read. Please try again.")
private fun notSaved() = ApiException(507, "not_saved", "The change could not be saved. Is the phone's storage full?")

/**
 * The list without an account (spec 2026-12-26): one file in the app's
 * private storage, [dir]/local.json. It has no network client, so nothing
 * here can leave the phone. The list is in memory; a change goes to the file
 * first and then to the memory. Use one instance for the whole app: its lock
 * keeps the screen and the reminders from losing each other's changes.
 */
class LocalStore(
    private val dir: File,
    private val now: () -> Instant = Instant::now,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) : TodoSource {
    private val file = File(dir, "local.json")
    private val lock = Mutex()
    private var data: LocalData? = null // null until the first use
    private val damagedNotice = File(dir, "local-damaged.notice") // there until the user has been told
    private val _changes = MutableStateFlow(0)

    /** A new value after each saved change, also one that a reminder button makes. */
    val changes: StateFlow<Int> = _changes

    /** True once, if the file could not be read and a new list was started. */
    suspend fun takeDamaged(): Boolean = read {
        damagedNotice.delete()
    }

    override suspend fun items(labelId: Long?, today: Boolean): ItemList = read { d ->
        val at = now().atZone(zone())
        val filter = d.labels.find { it.id == labelId }
        val view = d.view(filter?.id, today, at)
        val shown = if (d.hideDone) view.filterNot { it.done } else view
        ItemList(
            items = if (d.sortDue) dueOrder(shown, at) else shown,
            open = view.count { !it.done },
            done = view.count { it.done },
            hideDone = d.hideDone,
            label = filter,
            sortDue = d.sortDue,
        )
    }

    override suspend fun item(id: Long): Item = read { it.show(id) }

    override suspend fun addItem(text: String, labels: List<String>, dueDate: String?, dueTime: String): Item {
        var id = 0L
        return change({ it.show(id) }) { d ->
            val clean = cleanText(text)
            val due = parseDue(dueDate.orEmpty(), if (dueDate == null) "" else dueTime, zone())
            val names = parseLabels(labels)
            if (d.items.size >= MAX_ITEMS) throw ApiException(422, "bad_text", "You have 5,000 items. Delete some first.")
            var next = d
            val labelIds = names.map { name -> next.withLabel(name).also { next = it.first }.second.id }
            id = d.nextItem
            next.copy(nextItem = id + 1, items = d.items + LocalItem(id, clean, dueAt = due?.at?.toString(), dueAllDay = due?.allDay == true, labels = labelIds))
        }
    }

    override suspend fun setDone(id: Long, done: Boolean): Item = changeItem(id) { it.copy(done = done) }

    override suspend fun setText(id: Long, text: String): Item = changeItem(id) { it.copy(text = cleanText(text)) }

    override suspend fun setDue(id: Long, date: String, time: String): Item = changeItem(id) {
        val due = parseDue(date, time, zone())
        it.copy(dueAt = due?.at?.toString(), dueAllDay = due?.allDay == true)
    }

    override suspend fun postpone(id: Long, minutes: Int): Item = change({ it.show(id) }) { d ->
        val at = postponedTo(d.show(id), minutes, now())
        d.withItem(id) { it.copy(dueAt = at.toString(), dueAllDay = false) }
    }

    override suspend fun deleteItem(id: Long) = change({}) { d ->
        d.stored(id)
        d.copy(items = d.items.filterNot { it.id == id })
    }

    override suspend fun clearDone(labelId: Long?, today: Boolean): Int {
        var deleted = 0
        return change({ deleted }) { d ->
            val filter = d.labels.find { it.id == labelId }?.id
            val gone = d.view(filter, today, now().atZone(zone())).filter { it.done }.map { it.id }.toSet()
            deleted = gone.size
            d.copy(items = d.items.filterNot { it.id in gone })
        }
    }

    override suspend fun move(id: Long, after: Long) = change({}) { d ->
        if (d.sortDue) throw ApiException(409, "sort_due", "The list is sorted by due date.")
        val order = moveAfter(d.items.map { it.id }, id, after) ?: throw itemGone()
        val byId = d.items.associateBy { it.id }
        d.copy(items = order.map { byId.getValue(it) })
    }

    override suspend fun setHideDone(hide: Boolean) = change({}) { it.copy(hideDone = hide) }

    override suspend fun setSortDue(on: Boolean) = change({}) { it.copy(sortDue = on) }

    override suspend fun addLabel(id: Long, name: String): Item = change({ it.show(id) }) { d ->
        val clean = cleanLabelName(name)
        val item = d.stored(id)
        val (next, label) = d.withLabel(clean)
        when {
            label.id in item.labels -> d
            item.labels.size >= MAX_ITEM_LABELS -> throw itemLabelsFull()
            else -> next.withItem(id) { it.copy(labels = it.labels + label.id) }
        }
    }

    override suspend fun removeLabel(id: Long, labelId: Long): Item = changeItem(id) { it.copy(labels = it.labels - labelId) }

    override suspend fun labels(): List<Label> = read { d ->
        d.labels.sortedWith(byName).map { l -> l.copy(items = d.items.count { l.id in it.labels }) }
    }

    override suspend fun createLabel(name: String): Label {
        val clean = cleanLabelName(name)
        return change({ d -> d.withLabel(clean).second }) { d -> d.withLabel(clean).first }
    }

    override suspend fun setLabelColor(labelId: Long, color: String) = change({}) { d ->
        val clean = cleanColor(color)
        d.checkLabel(labelId)
        d.copy(labels = d.labels.map { if (it.id == labelId) it.copy(color = clean) else it })
    }

    override suspend fun deleteLabel(labelId: Long) = change({}) { d ->
        d.checkLabel(labelId)
        d.copy(labels = d.labels.filterNot { it.id == labelId }, items = d.items.map { it.copy(labels = it.labels - labelId) })
    }

    private val byName = compareBy<Label>({ it.name.lowercase() }, { it.id })

    private fun LocalData.stored(id: Long): LocalItem = items.find { it.id == id } ?: throw itemGone()

    private fun LocalData.checkLabel(id: Long) {
        if (labels.none { it.id == id }) throw labelGone()
    }

    private fun LocalData.withItem(id: Long, edit: (LocalItem) -> LocalItem): LocalData {
        stored(id)
        return copy(items = items.map { if (it.id == id) edit(it) else it })
    }

    /** The label [name] (upper and lower case are the same), and the data with it if it is new. */
    private fun LocalData.withLabel(name: String): Pair<LocalData, Label> {
        labels.find { it.name.equals(name, ignoreCase = true) }?.let { return this to it }
        if (labels.size >= MAX_LABELS) throw badLabel("You have $MAX_LABELS labels. Delete one on the Labels page first.")
        val label = Label(nextLabel, name, LABEL_COLORS[labels.size % LABEL_COLORS.size])
        return copy(nextLabel = nextLabel + 1, labels = labels + label) to label
    }

    private fun LocalData.show(id: Long): Item = stored(id).show(labels.associateBy { it.id }, now().atZone(zone()))

    private fun LocalItem.show(byId: Map<Long, Label>, at: ZonedDateTime): Item {
        val item = Item(id, text, done, dueAt, dueAllDay, labels = labels.mapNotNull(byId::get).sortedWith(byName))
        return item.copy(overdue = isOverdue(item, at))
    }

    /** The items with label [labelId] if given, and of the Today view if [today], by hand and with the done ones. */
    private fun LocalData.view(labelId: Long?, today: Boolean, at: ZonedDateTime): List<Item> {
        val byId = labels.associateBy { it.id }
        return items.filter { labelId == null || labelId in it.labels }.map { it.show(byId, at) }.filter { !today || inToday(it, at) }
    }

    private suspend fun <T> read(block: (LocalData) -> T): T = withContext(Dispatchers.IO) {
        lock.withLock { block(loaded()) }
    }

    /** Saves the data that [edit] makes and returns its [result]. If [edit] or the write fails, nothing changes. */
    private suspend fun <T> change(result: (LocalData) -> T, edit: (LocalData) -> LocalData): T = withContext(Dispatchers.IO) {
        lock.withLock {
            val old = loaded()
            val new = edit(old)
            if (new != old) {
                save(new)
                data = new
                _changes.update { it + 1 }
            }
            result(new)
        }
    }

    private suspend fun changeItem(id: Long, edit: (LocalItem) -> LocalItem): Item = change({ it.show(id) }) { it.withItem(id, edit) }

    private fun loaded(): LocalData = data ?: load().also { data = it }

    private fun load(): LocalData {
        if (!file.exists()) return LocalData(VERSION)
        val text = try {
            file.readText()
        } catch (e: IOException) {
            throw notRead() // not damage: the file stays, and the next try can work
        }
        try {
            return json.decodeFromString<LocalData>(text).also { d ->
                check(d.version == VERSION)
                d.items.forEach { it.dueAt?.let(Instant::parse) }
            }
        } catch (e: Exception) {
            // Damaged, see below.
        }
        // Keep the damaged file: a new list must not overwrite it.
        runCatching { damagedNotice.createNewFile() }
        val copy = generateSequence(1) { it + 1 }
            .map { File(dir, if (it == 1) "local-damaged.json" else "local-damaged-$it.json") }
            .first { !it.exists() }
        if (!file.renameTo(copy)) throw notSaved()
        return LocalData(VERSION)
    }

    /** Writes a new file and puts it in place of the old one, so a power cut leaves one of them complete. */
    private fun save(d: LocalData) {
        val tmp = File(dir, file.name + ".tmp")
        try {
            FileOutputStream(tmp).use {
                it.write(json.encodeToString(LocalData.serializer(), d).toByteArray())
                it.fd.sync()
            }
        } catch (e: IOException) {
            throw notSaved()
        }
        if (!tmp.renameTo(file)) throw notSaved()
    }
}
