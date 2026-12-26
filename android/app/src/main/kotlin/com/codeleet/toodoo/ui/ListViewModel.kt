package com.codeleet.toodoo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeleet.toodoo.TooDooApp
import com.codeleet.toodoo.api.ApiException
import com.codeleet.toodoo.api.Item
import com.codeleet.toodoo.api.ItemList
import com.codeleet.toodoo.api.Label
import com.codeleet.toodoo.api.OfflineException
import com.codeleet.toodoo.data.Mode
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ListState(
    val list: ItemList? = null,
    val refreshing: Boolean = false,
    val offline: Boolean = false, // the list is the cached one
    val message: String? = null, // shown once in a snackbar
    val pending: Pending? = null, // changed on the phone, Undo still possible
    val filter: Label? = null, // only items with this label
    val today: Boolean = false, // the Today view: only items overdue or due today
    val labels: List<Label>? = null, // all labels, loaded when a picker opens
    val sheet: Item? = null, // the item open in the item sheet
    val gestureHint: Boolean = false, // show the hint about swipe and hold
    val alarmHint: Boolean = false, // show the one-time card about loud reminders
)

/**
 * A change the list shows at once but sends when its snackbar goes away, so
 * Undo needs no request: [item] deleted, or [item] (as it was) marked done
 * or not done.
 */
data class Pending(val item: Item, val delete: Boolean)

/**
 * The list screen. Every change goes to the server, or without an account to
 * the list on the phone, and the list is loaded again after it. So the order
 * (by hand or by due date), counts and "hide done" are always those of the
 * source.
 */
/** What the list screen shows and does; [ListViewModel] in the app, a fake in the screenshot tests. */
interface ListActions {
    val state: StateFlow<ListState>
    val username: String
    val server: String

    /** Without an account: the list is only on this phone. */
    val local: Boolean
    fun exactReminders(): Boolean
    fun messageShown()
    fun refresh()
    suspend fun add(text: String, labels: List<String>, dueDate: String?, dueTime: String = ""): Boolean
    fun toggle(item: Item)
    fun delete(item: Item)
    fun undo()
    fun commit(pending: Pending)
    fun gestureHintSeen()
    fun alarmHintSeen()
    fun setFilter(label: Label?)
    fun setToday(on: Boolean)
    fun resumed()
    fun loadLabels()
    fun openSheet(item: Item)
    fun closeSheet()
    suspend fun save(item: Item, text: String?, due: Pair<String, String>?): Boolean
    fun postpone(item: Item, minutes: Int)
    fun addLabel(item: Item, name: String)
    fun createLabel(name: String)
    fun removeLabel(item: Item, label: Label)
    fun setLabelColor(label: Label, color: String)
    fun deleteLabel(label: Label)
    fun move(id: Long, order: List<Long>)
    fun setHideDone(hide: Boolean)
    fun setSortDue(on: Boolean)
    fun clearDone()
    fun logOut()

    /** Ends the use without an account; the list stays on the phone. */
    fun leaveLocal()
}

class ListViewModel(private val app: TooDooApp, mode: Mode) : ViewModel(), ListActions {
    private val source = requireNotNull(app.source(mode))
    private val session = (mode as? Mode.Account)?.session // null without an account
    private val _state = MutableStateFlow(ListState())
    override val state: StateFlow<ListState> = _state
    override val username get() = session?.username.orEmpty()
    override val server get() = session?.server.orEmpty()
    override val local get() = session == null

    /** Whether reminders ring on time (Android 12+ asks the user for exact alarms). */
    override fun exactReminders() = app.reminders.exact()

    private var loadedDay: LocalDate? = null // the phone's day of the last load

    init {
        viewModelScope.launch {
            // The view first, so that the saved list and the first load show it.
            val today = app.sessions.todayView.first()
            _state.update { it.copy(today = today) }
            showSaved()
            refresh()
        }
        viewModelScope.launch {
            val seen = app.sessions.gestureHintSeen.first()
            _state.update { it.copy(gestureHint = !seen) }
        }
        viewModelScope.launch {
            val seen = app.alarmSettings.alarmHintSeen.first()
            _state.update { it.copy(alarmHint = !seen) }
        }
        viewModelScope.launch {
            // At midnight the Today view changes. A sleeping phone wakes this
            // late, so resumed() checks the day too.
            while (true) {
                delay(millisToNextDay(ZonedDateTime.now(phoneZone())))
                if (_state.value.today) refresh()
            }
        }
        if (local) {
            // A reminder button changes the list too, also while it is on the screen.
            viewModelScope.launch { app.local.changes.drop(1).collect { reload() } }
        } else {
            app.reminders.startBackgroundLoads()
        }
    }

    override fun refresh() {
        _state.update { it.copy(refreshing = true) }
        viewModelScope.launch { reload() }
    }

    private suspend fun reload() {
        try {
            val filter = _state.value.filter
            val today = _state.value.today
            if (!local) app.reminders.sendSnoozes(source) // snoozes made without a connection
            val list = source.items(filter?.id, today)
            val pending = _state.value.pending
            _state.update { s ->
                // The view changed during the request: the load of the new view sets the list.
                if (s.today != today) return@update s
                // A filter on a label that is gone shows the whole list again (the server ignores it).
                val f = if (s.filter?.id != filter?.id) s.filter else list.label
                s.copy(
                    list = list.with(pending), refreshing = false, offline = false, filter = f,
                    sheet = s.sheet?.let { open -> list.items.find { it.id == open.id } ?: open },
                )
            }
            loadedDay = LocalDate.now(phoneZone())
            // Only the whole list can set the alarms and be the saved list.
            if (local) {
                app.reminders.sync(source.items().items)
                if (app.local.takeDamaged()) {
                    _state.update { it.copy(message = "The saved list could not be read. The app kept a copy and started a new list.") }
                }
            } else if (filter == null && !today) {
                app.cache.save(list)
                app.reminders.sync(list.items)
            } else {
                app.reminders.syncSoon()
            }
        } catch (e: Exception) {
            _state.update { it.copy(refreshing = false) }
            if (e is OfflineException) showSaved()
            fail(e)
        }
    }

    /** Shows the saved list in the current view, if the screen has no list yet. */
    private suspend fun showSaved() {
        if (local || _state.value.list != null) return
        val saved = app.cache.load() ?: return
        _state.update {
            if (it.list != null) it
            else it.copy(list = saved.viewOf(it.today, it.filter, ZonedDateTime.now(phoneZone())).with(it.pending))
        }
    }

    /**
     * Adds an item with the [labels] (names), due on [dueDate] if given, at
     * [dueTime] ("HH:MM", or "" for all day). Returns false if the text was
     * refused (the field keeps it).
     */
    override suspend fun add(text: String, labels: List<String>, dueDate: String?, dueTime: String): Boolean {
        if (text.isBlank()) {
            _state.update { it.copy(message = "Please type some text first.") }
            return false
        }
        return try {
            source.addItem(text, labels, dueDate, dueTime)
            reload()
            // In the Today view an item for a later day does not show, so say where it went.
            if (_state.value.today && dueDate != null) {
                notInTodayMessage(LocalDate.parse(dueDate), LocalDate.now(phoneZone()))?.let { m -> _state.update { it.copy(message = m) } }
            }
            true
        } catch (e: Exception) {
            fail(e)
            false
        }
    }

    /** Marks the item done (or not done) on the phone; the server hears of it when the snackbar goes. */
    override fun toggle(item: Item) = hold(Pending(item, delete = false))

    /** Takes the item off the list at once; the server delete waits for the snackbar. */
    override fun delete(item: Item) = hold(Pending(item, delete = true))

    private fun hold(p: Pending) {
        // One snackbar at a time: the change before this one goes now.
        _state.value.pending?.let { commit(it) }
        _state.update { it.copy(list = it.list.with(p), pending = p) }
    }

    override fun undo() {
        _state.update { it.copy(pending = null) }
        refresh()
    }

    /** The snackbar went away without Undo: send the change. */
    override fun commit(pending: Pending) {
        val item = pending.item
        if (pending.delete && _state.value.sheet?.id == item.id) closeSheet()
        _state.update { if (it.pending == pending) it.copy(pending = null) else it }
        change { send(pending) }
    }

    private suspend fun send(p: Pending) {
        if (p.delete) source.deleteItem(p.item.id) else source.setDone(p.item.id, !p.item.done)
    }

    override fun gestureHintSeen() {
        _state.update { it.copy(gestureHint = false) }
        viewModelScope.launch { app.sessions.setGestureHintSeen() }
    }

    override fun alarmHintSeen() {
        _state.update { it.copy(alarmHint = false) }
        viewModelScope.launch { app.alarmSettings.setAlarmHintSeen() }
    }

    /** Shows only the items with [label], or all with null. */
    override fun setFilter(label: Label?) {
        _state.update { it.copy(filter = label, list = if (it.filter?.id == label?.id) it.list else null) }
        refresh()
    }

    /** Shows the Today view, or the whole list with false. The app keeps the choice. */
    override fun setToday(on: Boolean) {
        if (_state.value.today == on) return
        _state.update { it.copy(today = on, list = null) }
        viewModelScope.launch { app.sessions.setTodayView(on) }
        refresh()
    }

    /** The app is on the screen again: the Today view needs a new load on a new day. */
    override fun resumed() {
        if (_state.value.today && loadedDay != LocalDate.now(phoneZone())) refresh()
    }

    /** Loads all labels, for the label picker and the filter. */
    override fun loadLabels() {
        viewModelScope.launch {
            try {
                val labels = source.labels()
                _state.update { it.copy(labels = labels) }
            } catch (e: Exception) {
                fail(e)
            }
        }
    }

    override fun openSheet(item: Item) = _state.update { it.copy(sheet = item) }

    override fun closeSheet() = _state.update { it.copy(sheet = null) }

    /** Saves a new text. Returns false if the server refused it. */
    suspend fun setText(item: Item, text: String): Boolean = itemChange { source.setText(item.id, text) }

    /** Sets the due date and time ("" for all day); both "" clear it. */
    suspend fun setDue(item: Item, date: String, time: String): Boolean = itemChange { source.setDue(item.id, date, time) }

    /** Saves the item sheet: a new text and a new due date (date, time), each null if unchanged. */
    override suspend fun save(item: Item, text: String?, due: Pair<String, String>?): Boolean {
        if (text != null && !setText(item, text)) return false
        if (due != null && !setDue(item, due.first, due.second)) return false
        return true
    }

    override fun postpone(item: Item, minutes: Int) = launchItemChange { source.postpone(item.id, minutes) }

    override fun addLabel(item: Item, name: String) = launchItemChange { source.addLabel(item.id, name) }

    override fun removeLabel(item: Item, label: Label) = launchItemChange { source.removeLabel(item.id, label.id) }

    /** Makes a label with no items (the label list from the top bar). */
    override fun createLabel(name: String) = change {
        source.createLabel(name)
        val labels = source.labels()
        _state.update { it.copy(labels = labels) }
    }

    override fun setLabelColor(label: Label, color: String) = change {
        source.setLabelColor(label.id, color)
        val labels = source.labels()
        _state.update { s ->
            s.copy(labels = labels, filter = s.filter?.let { f -> labels.find { it.id == f.id } ?: f })
        }
    }

    override fun deleteLabel(label: Label) = change {
        source.deleteLabel(label.id)
        val labels = source.labels()
        _state.update { s ->
            s.copy(
                labels = labels,
                filter = s.filter?.takeIf { it.id != label.id },
                sheet = s.sheet?.let { it.copy(labels = it.labels.filterNot { l -> l.id == label.id }) },
            )
        }
    }

    /**
     * Moves an item to a new place: [order] is the list's ids in their new
     * order (the screen shows it at once). The item goes right after the
     * nearest item above it that is not overdue.
     */
    override fun move(id: Long, order: List<Long>) {
        val list = _state.value.list ?: return
        val byId = list.items.associateBy { it.id }
        val at = order.indexOf(id)
        val after = order.subList(0, at.coerceAtLeast(0)).lastOrNull { byId[it]?.overdue == false } ?: 0L
        _state.update { s -> s.copy(list = s.list?.copy(items = order.mapNotNull { byId[it] })) }
        change { source.move(id, after) }
    }

    override fun setHideDone(hide: Boolean) = change { source.setHideDone(hide) }

    /** The button shows the new order at once; the list then comes in that order. */
    override fun setSortDue(on: Boolean) {
        _state.update { s -> s.copy(list = s.list?.copy(sortDue = on)) }
        change { source.setSortDue(on) }
    }

    override fun clearDone() = change {
        val n = source.clearDone(_state.value.filter?.id, _state.value.today)
        _state.update { it.copy(message = if (n == 1) "1 done item deleted." else "$n done items deleted.") }
    }

    override fun logOut() {
        viewModelScope.launch {
            session?.let { runCatching { app.api(it).logout() } }
            endSession()
        }
    }

    override fun leaveLocal() {
        viewModelScope.launch {
            // Undo is still possible for this change, but the list goes off the screen: save it now.
            val pending = _state.value.pending
            _state.update { it.copy(pending = null) }
            if (pending != null) runCatching { send(pending) }
            end { app.sessions.leaveLocal() }
        }
    }

    override fun messageShown() = _state.update { it.copy(message = null) }

    /** Sends a change that returns the item, shows it in the sheet, and reloads. */
    private suspend fun itemChange(block: suspend () -> Item): Boolean {
        return try {
            val item = block()
            _state.update { s -> s.copy(sheet = if (s.sheet?.id == item.id) item else s.sheet) }
            reload()
            true
        } catch (e: Exception) {
            fail(e)
            false
        }
    }

    private fun launchItemChange(block: suspend () -> Item) {
        viewModelScope.launch { itemChange(block) }
    }

    private fun change(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                fail(e)
            }
            reload()
        }
    }

    private suspend fun fail(e: Exception) {
        when {
            e is CancellationException -> throw e
            e is ApiException && e.loggedOut -> endSession()
            e is ApiException -> _state.update { it.copy(message = e.message) }
            e is OfflineException -> _state.update { it.copy(offline = true, message = "No connection. Changes need the server.") }
            else -> _state.update { it.copy(message = "Something went wrong. Please try again.") }
        }
    }

    /** Logs out on the phone; the screen changes to the log-in. */
    private suspend fun endSession() = end {
        app.cache.clear()
        app.sessions.clear()
    }

    /**
     * Stops this list for good, then runs [leave]. Android keeps the view
     * model after its screen is gone, and its load at midnight would set the
     * alarms of this list again.
     */
    private suspend fun end(leave: suspend () -> Unit) {
        viewModelScope.cancel()
        withContext(NonCancellable) {
            app.reminders.clear()
            leave()
        }
    }
}

/** The list as it looks with [p] done; a done item goes when done items are hidden. */
internal fun ItemList?.with(p: Pending?): ItemList? {
    if (this == null || p == null) return this
    val item = items.find { it.id == p.item.id } ?: return this
    if (p.delete) {
        return copy(
            items = items.filterNot { it.id == item.id },
            open = if (item.done) open else open - 1,
            done = if (item.done) done - 1 else done,
        )
    }
    if (item.done != p.item.done) return this // the server has it already
    val toggled = item.copy(done = !item.done)
    return copy(
        items = if (toggled.done && hideDone) items.filterNot { it.id == item.id } else items.map { if (it.id == item.id) toggled else it },
        open = if (toggled.done) open - 1 else open + 1,
        done = if (toggled.done) done + 1 else done - 1,
    )
}
