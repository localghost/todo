package com.codeleet.toodoo

import com.codeleet.toodoo.api.ApiException
import com.codeleet.toodoo.api.Item
import com.codeleet.toodoo.data.LABEL_COLORS
import com.codeleet.toodoo.data.LocalStore
import java.io.File
import java.time.Instant
import java.time.ZoneId
import kotlin.system.measureTimeMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** The list without an account: one file on the phone, with the rules of the server. */
class LocalStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    // Friday 2 October 2026, 16:00 in Warsaw.
    private fun store() = LocalStore(folder.root, { Instant.parse("2026-10-02T14:00:00Z") }, { ZoneId.of("Europe/Warsaw") })

    private val file get() = File(folder.root, "local.json")

    private suspend fun refused(status: Int, code: String, message: String, block: suspend () -> Unit) {
        try {
            block()
        } catch (e: ApiException) {
            assertEquals(listOf(status, code, message), listOf(e.status, e.code, e.message))
            return
        }
        fail("not refused: $message")
    }

    private fun List<Item>.texts() = map { it.text }

    @Test
    fun startsEmpty() = runBlocking {
        val list = store().items()
        assertEquals(emptyList<Item>(), list.items)
        assertEquals(0 to 0, list.open to list.done)
        assertFalse(store().takeDamaged())
    }

    @Test
    fun addAndReopen() = runBlocking {
        val s = store()
        s.addItem("  Pay   rent ", listOf("home"), "2026-10-05", "1030")
        s.addItem("Plants")
        s.addItem("Library", dueDate = "2026-10-01")
        s.setHideDone(true)
        s.setSortDue(true)
        val want = s.items()
        assertEquals(want, store().items())
        assertEquals(listOf("Library", "Pay rent", "Plants"), want.items.texts())
        assertTrue(want.hideDone && want.sortDue)
        val rent = want.items[1]
        assertEquals("2026-10-05T08:30:00Z", rent.dueAt)
        assertFalse(rent.dueAllDay)
        assertEquals(listOf("home"), rent.labels.map { it.name })
        assertTrue(want.items[0].dueAllDay && want.items[0].overdue)
    }

    @Test
    fun changesOfAnItem() = runBlocking {
        val s = store()
        val id = s.addItem("a", listOf("home"), "2026-10-02", "15:00").id
        assertTrue(s.item(id).overdue)
        assertEquals("b", s.setText(id, " b ").text)
        refused(422, "bad_text", "Please type some text first.") { s.setText(id, " ") }
        // Postponed from now, because the due time is over.
        assertEquals("2026-10-02T14:10:00Z", s.postpone(id, 10).dueAt)
        val allDay = s.setDue(id, "2026-10-04", "")
        assertTrue(allDay.dueAllDay)
        assertEquals("2026-10-04T07:00:00Z", allDay.dueAt)
        assertTrue(s.setDone(id, true).done)
        assertTrue(s.setDone(id, true).done) // twice gives the same
        assertFalse(s.setDone(id, false).done)
        val none = s.setDue(id, "", "")
        assertNull(none.dueAt)
        assertFalse(none.dueAllDay)
        assertEquals(listOf("home"), none.labels.map { it.name })
        s.deleteItem(id)
        val gone = "This item no longer exists."
        refused(404, "not_found", gone) { s.item(id) }
        refused(404, "not_found", gone) { s.setDone(id, true) }
        refused(404, "not_found", gone) { s.deleteItem(id) }
        assertEquals(s.items(), store().items())
    }

    @Test
    fun idsAreNeverUsedAgain() = runBlocking {
        val s = store()
        val item = s.addItem("a").id
        val label = s.createLabel("home").id
        s.deleteItem(item)
        s.deleteLabel(label)
        val again = store()
        assertTrue(again.addItem("b").id > item)
        assertTrue(again.createLabel("work").id > label)
    }

    @Test
    fun listAsTheServer() = runBlocking {
        val s = store()
        s.addItem("later", listOf("home"), "2026-10-09")
        s.addItem("today", listOf("home"), "2026-10-02", "18:00")
        s.setDone(s.addItem("done today", dueDate = "2026-10-02").id, true)
        s.setDone(s.addItem("done").id, true)
        s.addItem("overdue", dueDate = "2026-10-01")
        val home = s.labels().single().id

        assertEquals(listOf("later", "today", "done today", "done", "overdue"), s.items().items.texts())
        s.setHideDone(true)
        val open = s.items()
        assertEquals(listOf("later", "today", "overdue"), open.items.texts())
        assertEquals(3 to 2, open.open to open.done)

        val today = s.items(today = true)
        assertEquals(listOf("today", "overdue"), today.items.texts())
        assertEquals(2 to 1, today.open to today.done)

        val label = s.items(labelId = home)
        assertEquals(listOf("later", "today"), label.items.texts())
        assertEquals(home, label.label?.id)
        assertEquals(2 to 0, label.open to label.done)
        assertEquals(listOf("today"), s.items(home, today = true).items.texts())

        s.setSortDue(true)
        assertEquals(listOf("overdue", "today", "later"), s.items().items.texts())
    }

    @Test
    fun filterOnAMissingLabelShowsAll() = runBlocking {
        val s = store()
        s.addItem("a")
        val list = s.items(labelId = 99)
        assertEquals(listOf("a"), list.items.texts())
        assertNull(list.label)
    }

    @Test
    fun clearDoneInTheView() = runBlocking {
        val s = store()
        s.addItem("open")
        for ((text, label, due) in listOf(
            Triple("home", "home", null), Triple("today", "work", "2026-10-02"), Triple("other", "work", null),
        )) s.setDone(s.addItem(text, listOf(label), due).id, true)
        val home = s.labels().first { it.name == "home" }.id
        assertEquals(1, s.clearDone(labelId = home))
        assertEquals(listOf("open", "today", "other"), s.items().items.texts())
        assertEquals(1, s.clearDone(today = true))
        assertEquals(listOf("open", "other"), s.items().items.texts())
        assertEquals(1, s.clearDone())
        assertEquals(0, s.clearDone())
        assertEquals(listOf("open"), store().items().items.texts())
    }

    @Test
    fun moveRules() = runBlocking {
        val s = store()
        val (a, b, c) = listOf("a", "b", "c").map { s.addItem(it).id }
        s.move(c, 0)
        s.move(a, b)
        assertEquals(listOf("c", "b", "a"), store().items().items.texts())
        refused(404, "not_found", "This item no longer exists.") { s.move(a, 99) }
        s.setSortDue(true)
        refused(409, "sort_due", "The list is sorted by due date.") { s.move(a, 0) }
    }

    @Test
    fun labelRules() = runBlocking {
        val s = store()
        val item = s.addItem("a", listOf("home")).id
        assertEquals(listOf("home"), s.addLabel(item, " HOME ").labels.map { it.name })
        val work = s.createLabel("Work")
        assertEquals(LABEL_COLORS[1], work.color)
        assertEquals(work.id, s.createLabel("work").id)
        assertEquals(listOf("home", "Work"), s.addLabel(item, "work").labels.map { it.name })
        s.createLabel("art")
        assertEquals(listOf("art" to 0, "home" to 1, "Work" to 1), s.labels().map { it.name to it.items })

        s.setLabelColor(work.id, "#12AB34")
        assertEquals("#12ab34", s.item(item).labels[1].color)
        refused(422, "bad_label", "Pick a color.") { s.setLabelColor(work.id, "red") }
        val gone = "This label no longer exists."
        refused(404, "not_found", gone) { s.setLabelColor(99, "#12ab34") }
        refused(404, "not_found", gone) { s.deleteLabel(99) }

        assertEquals(listOf("Work"), s.removeLabel(item, s.item(item).labels[0].id).labels.map { it.name })
        s.deleteLabel(work.id)
        assertEquals("a", s.item(item).text)
        assertEquals(emptyList<Any>(), s.item(item).labels)
        assertEquals(s.labels(), store().labels())
    }

    @Test
    fun labelLimits() = runBlocking {
        val s = store()
        val item = s.addItem("a", listOf("l1", "l2", "l3", "l4", "l5")).id
        refused(422, "bad_label", "An item can have at most 5 labels.") { s.addLabel(item, "l6") }
        assertEquals(5, s.addLabel(item, "L5").labels.size) // has it already
        assertEquals(5, s.labels().size) // the refused label was not made
        for (i in 6..50) s.createLabel("l$i")
        val full = "You have 50 labels. Delete one on the Labels page first."
        refused(422, "bad_label", full) { s.createLabel("l51") }
        refused(422, "bad_label", full) { s.addItem("b", listOf("l1", "l51")) }
        assertEquals(1, s.items().items.size)
        assertEquals("l50", s.createLabel("L50").name)
    }

    private fun manyItems(n: Int) {
        val items = (1..n).joinToString(",") { """{"id":$it,"text":"${"x".repeat(200)}","due_at":"2026-12-28T08:00:00Z"}""" }
        file.writeText("""{"version":1,"next_item":${n + 1},"items":[$items]}""")
    }

    @Test
    fun tooManyItems() = runBlocking {
        manyItems(4999)
        val s = store()
        s.addItem("number 5,000")
        refused(422, "bad_text", "You have 5,000 items. Delete some first.") { s.addItem("one more") }
        assertEquals(5000, s.items().open)
    }

    @Test
    fun fiveThousandItems() = runBlocking {
        manyItems(5000)
        val s = store()
        val open = measureTimeMillis { s.items() }
        val change = measureTimeMillis { s.setDone(1, true) }
        println("5000 items, ${file.length() / 1024} KB: open $open ms, one change $change ms")
        assertTrue("a change took $change ms", change < 2000)
    }

    @Test
    fun failedWriteChangesNothing() = runBlocking {
        val s = store()
        s.addItem("a")
        val before = s.items()
        val inTheWay = File(folder.root, "local.json.tmp")
        assertTrue(inTheWay.mkdir())
        refused(507, "not_saved", "The change could not be saved. Is the phone's storage full?") { s.addItem("b") }
        assertEquals(before, s.items())
        inTheWay.delete()
        s.addItem("c")
        assertEquals(listOf("a", "c"), store().items().items.texts())
    }

    @Test
    fun damagedFileIsKept() = runBlocking {
        file.writeText("{oops")
        val s = store()
        assertEquals(0, s.items().items.size)
        assertTrue(s.takeDamaged())
        assertFalse(s.takeDamaged())
        s.addItem("new")
        assertEquals("{oops", File(folder.root, "local-damaged.json").readText())
        assertFalse(store().takeDamaged())
    }

    // A reminder button can be the first to read the damaged file, in a process that ends before the screen opens.
    @Test
    fun damageIsToldInALaterProcess() = runBlocking {
        file.writeText("{oops")
        store().items()
        assertTrue(store().takeDamaged())
        assertFalse(store().takeDamaged())
    }

    // A read error is not damage: the file must stay in its place.
    @Test
    fun readErrorKeepsTheFile() = runBlocking {
        file.mkdir() // exists, but reading it fails
        refused(500, "not_read", "The list could not be read. Please try again.") { store().items() }
        assertTrue(file.exists())
        assertFalse(File(folder.root, "local-damaged.json").exists())
    }

    // The open list hears of a change that a reminder button makes.
    @Test
    fun changesAreAnnounced() = runBlocking {
        val s = store()
        val start = s.changes.value
        val item = s.addItem("a")
        val added = s.changes.value
        assertTrue(added != start)
        s.items()
        s.setDone(item.id, false) // changes nothing
        assertEquals(added, s.changes.value)
        s.setDone(item.id, true)
        assertTrue(s.changes.value != added)
    }

    // A readable file with a bad value must not fail at each start.
    @Test
    fun badValuesAreDamageToo() = runBlocking {
        file.writeText("""{"version":1,"items":[{"id":1,"text":"a","due_at":"soon"}]}""")
        assertTrue(store().takeDamaged())
        file.writeText("""{"version":2}""")
        assertTrue(store().takeDamaged())
    }

    @Test
    fun secondDamagedFileKeepsTheFirstCopy() = runBlocking {
        file.writeText("first")
        store().items()
        file.writeText("second")
        store().items()
        assertEquals("first", File(folder.root, "local-damaged.json").readText())
        assertEquals("second", File(folder.root, "local-damaged-2.json").readText())
    }

    @Test
    fun changesAtTheSameTimeAllStay() = runBlocking {
        val s = store()
        withContext(Dispatchers.IO) { (1..50).map { async { s.addItem("item $it") } }.awaitAll() }
        val list = s.items().items
        assertEquals(50, list.map { it.id }.toSet().size)
        assertEquals(50, list.map { it.text }.toSet().size)
        assertEquals(list, store().items().items)
    }
}
