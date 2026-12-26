package com.codeleet.toodoo.data

import com.codeleet.toodoo.api.Item
import com.codeleet.toodoo.api.ItemList
import com.codeleet.toodoo.api.Label

/**
 * Where the list is: on the server ([com.codeleet.toodoo.api.ApiClient]) or
 * only on this phone ([LocalStore]). A refused change throws
 * [com.codeleet.toodoo.api.ApiException] with a message for the user.
 */
interface TodoSource {
    /** The list, only with the label [labelId] if given; [today]: only the items of the Today view. */
    suspend fun items(labelId: Long? = null, today: Boolean = false): ItemList

    suspend fun item(id: Long): Item

    /** Adds an item; [dueDate] ("2026-11-05") makes it due that day, at [dueTime] ("10:00") or all day (""). */
    suspend fun addItem(text: String, labels: List<String> = emptyList(), dueDate: String? = null, dueTime: String = ""): Item

    suspend fun setDone(id: Long, done: Boolean): Item

    suspend fun setText(id: Long, text: String): Item

    /** Sets the due date ("2026-10-22") and time ("14:30", "1430", or "" for all day); both "" clear it. */
    suspend fun setDue(id: Long, date: String, time: String): Item

    suspend fun postpone(id: Long, minutes: Int): Item

    suspend fun deleteItem(id: Long)

    /** Deletes the done items of the view and returns how many. */
    suspend fun clearDone(labelId: Long? = null, today: Boolean = false): Int

    /** Puts the item right after item [after] (0: first). */
    suspend fun move(id: Long, after: Long)

    suspend fun setHideDone(hide: Boolean)

    /** Sorts the list by due date ([on]) or by hand. */
    suspend fun setSortDue(on: Boolean)

    /** Adds the label [name] to the item, making the label if needed. */
    suspend fun addLabel(id: Long, name: String): Item

    suspend fun removeLabel(id: Long, labelId: Long): Item

    /** All labels by name, with their number of items. */
    suspend fun labels(): List<Label>

    /** Makes the label [name] with no items; a name that exists gives that label. */
    suspend fun createLabel(name: String): Label

    suspend fun setLabelColor(labelId: Long, color: String)

    suspend fun deleteLabel(labelId: Long)
}
