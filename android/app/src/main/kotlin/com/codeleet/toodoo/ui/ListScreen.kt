package com.codeleet.toodoo.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeleet.toodoo.RemindersActivity
import com.codeleet.toodoo.api.ApiClient
import com.codeleet.toodoo.api.Item
import com.codeleet.toodoo.api.ItemList
import com.codeleet.toodoo.api.Label
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.VisualTransformation
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.launch

/** Shows [message] in the snackbar. [onShown] forgets it after that: a new message key would end the snackbar at once. */
@Composable
internal fun MessageEffect(message: String?, snackbar: SnackbarHostState, onShown: () -> Unit) {
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            onShown()
        }
    }
}

/** The lines of the ⋮ menu. Without an account there is no account page and no log-out. */
@Composable
fun ListMenu(vm: ListActions, list: ItemList?, onClose: () -> Unit, onClear: () -> Unit, onLabels: () -> Unit, onLeave: () -> Unit) {
    val context = LocalContext.current
    val open = { url: String -> context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }

    @Composable
    fun line(text: String, enabled: Boolean = true, action: () -> Unit) =
        DropdownMenuItem(text = { Text(text) }, enabled = enabled, onClick = {
            onClose()
            action()
        })

    val hide = list?.hideDone == true
    line(if (hide) "Show done items" else "Hide done items") { vm.setHideDone(!hide) }
    line("Clear done items", enabled = (list?.done ?: 0) > 0, action = onClear)
    line("Labels", action = onLabels)
    // "Allow exact reminders" is on the Reminders screen.
    line("Reminders") { context.startActivity(Intent(context, RemindersActivity::class.java)) }
    if (!vm.local) line("Account (web)") { open(vm.server.trimEnd('/') + "/account") }
    line("Privacy policy") { open(ApiClient.PRIVACY_POLICY) }
    HorizontalDivider()
    if (vm.local) line("Use with an account…", action = onLeave) else line("Log out ${vm.username}", action = vm::logOut)
}

/**
 * The add field as if the keyboard were open, with [text] typed and the
 * labels [picked]. Only for the screenshots of the guide: they have no real
 * keyboard, so the row of labels would not show.
 */
data class AddBarPreview(val text: String, val picked: List<Long>, val dueDate: String? = null, val dueTime: String? = null)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(vm: ListActions, addBarPreview: AddBarPreview? = null) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var menuOpen by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    var picker by remember { mutableStateOf<PickerFor?>(null) }
    val list = state.list
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val reorder = remember(listState) { Reorder(listState) }
    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val openReminders = { context.startActivity(Intent(context, RemindersActivity::class.java)) }

    LifecycleResumeEffect(Unit) {
        vm.resumed()
        onPauseOrDispose {}
    }
    MessageEffect(state.message, snackbar, vm::messageShown)
    state.pending?.let { p ->
        LaunchedEffect(p) {
            val what = when {
                p.delete -> "deleted"
                p.item.done -> "not done"
                else -> "done"
            }
            val result = snackbar.showSnackbar("“${p.item.text}” $what", actionLabel = "Undo", duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) vm.undo() else vm.commit(p)
        }
    }
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val sortedHeld = {
        haptic(view, rejected = true)
        scope.launch { snackbar.showSnackbar("Sorted by due date. Tap “By due date” to sort by hand and move items.") }
        Unit
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text("TooDoo", fontWeight = FontWeight.Bold)
                            if (list != null) {
                                Text("${list.open} open · ${list.done} done" + if (vm.local) " · on this phone" else "", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            vm.loadLabels()
                            picker = PickerFor.Filter
                        }) {
                            Box(Modifier.semantics { contentDescription = "Filter by label" }) { TagIcon(MaterialTheme.colorScheme.onSurface) }
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "More") }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                ListMenu(
                                    vm, list,
                                    onClose = { menuOpen = false },
                                    onClear = { confirmClear = true },
                                    onLabels = {
                                        vm.loadLabels()
                                        picker = PickerFor.Filter
                                    },
                                    onLeave = { leaving = true },
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ViewSwitch(today = state.today, onChange = vm::setToday)
                    Spacer(Modifier.weight(1f))
                    if (list != null) SortButton(sortDue = list.sortDue, onChange = vm::setSortDue)
                }
            }
        },
        bottomBar = { AddBar(labels = state.labels, filter = state.filter, today = state.today, onOpen = vm::loadLabels, onAdd = vm::add, preview = addBarPreview) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.refreshing,
            onRefresh = vm::refresh,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                state.filter?.let { f ->
                    item(key = "filter") {
                        InputChip(
                            selected = true,
                            onClick = { vm.setFilter(null) },
                            label = { Text("Label: ${f.name}") },
                            trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Show all items", modifier = Modifier.size(InputChipDefaults.IconSize)) },
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                        )
                    }
                }
                if (state.gestureHint) {
                    item(key = "hint") { GestureHint(onClose = vm::gestureHintSeen) }
                } else if (state.alarmHint) {
                    // One card at a time: a new user sees this one after the hint about swipe and hold.
                    item(key = "alarmHint") {
                        AlarmHint(
                            onSetUp = {
                                vm.alarmHintSeen()
                                openReminders()
                            },
                            onClose = vm::alarmHintSeen,
                        )
                    }
                }
                if (state.offline) {
                    item(key = "offline") {
                        Text(
                            "No connection. This is the list from your last visit.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        )
                    }
                }
                when {
                    list == null -> {}
                    list.items.isEmpty() && state.today && list.open + list.done == 0 -> item(key = "empty") {
                        Column(Modifier.padding(horizontal = 8.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Nothing due today", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("Items that are overdue or due today show here. Tap “All” to see all items.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    list.items.isEmpty() -> item(key = "empty") {
                        Text(
                            if (list.open + list.done == 0) "Nothing to do. Add your first item below." else "No items to show.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 24.dp),
                        )
                    }
                    else -> {
                        val now = ZonedDateTime.now(phoneZone())
                        val byId = list.items.associateBy { it.id }
                        val shown = if (reorder.dragging != null) reorder.order.mapNotNull { byId[it] } else list.items
                        // By hand every row moves, overdue or not, as on the web; by due date none.
                        val sortDue = list.sortDue
                        reorder.current = list.items.map { it.id }
                        items(shown, key = { it.id }) { item ->
                            val first = item.id == shown.first().id
                            val last = item.id == shown.last().id
                            val dragged = reorder.dragging == item.id
                            ItemRow(
                                item, now, first, last, dragged,
                                onToggle = { vm.toggle(item) },
                                onDelete = { vm.delete(item) },
                                onOpen = { vm.openSheet(item) },
                                movable = !sortDue,
                                onMoveBy = { step -> moveBy(shown, item, step)?.let { vm.move(item.id, it) } },
                                // Hold a row to lift it. In due date order the rows do not lift, as on the web.
                                hold = Modifier.pointerInput(item.id, sortDue) {
                                    if (sortDue) {
                                        detectDragGesturesAfterLongPress(onDragStart = { sortedHeld() }, onDrag = { change, _ -> change.consume() })
                                    } else {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                haptic(view)
                                                reorder.start(item.id)
                                            },
                                            onDrag = { change, amount ->
                                                change.consume()
                                                reorder.drag(amount.y)
                                            },
                                            onDragEnd = { reorder.end()?.let { (id, order) -> vm.move(id, order) } },
                                            onDragCancel = { reorder.end()?.let { (id, order) -> vm.move(id, order) } },
                                        )
                                    }
                                },
                                modifier = if (dragged) {
                                    Modifier.zIndex(1f).graphicsLayer {
                                        translationY = reorder.offset
                                        scaleX = 1.03f
                                        shadowElevation = 10.dp.toPx()
                                    }
                                } else {
                                    Modifier.animateItem()
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (leaving) {
        LeaveLocalDialog(
            onLeave = {
                leaving = false
                vm.leaveLocal()
            },
            onDismiss = { leaving = false },
        )
    }
    if (confirmClear && list != null) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear done items?") },
            text = {
                val what = if (list.done == 1) "1 done item" else "${list.done} done items"
                Text(what + (if (state.today) " due today" else "") + " will be deleted.")
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    vm.clearDone()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } },
        )
    }

    state.sheet?.let { item ->
        // The chip row in the sheet needs all labels, with fresh counts.
        LaunchedEffect(item.id) { vm.loadLabels() }
        ItemSheet(
            item = item,
            onSave = { text, due ->
                val ok = vm.save(item, text, due)
                // Android 13+ asks for notifications with the first due date, not at start-up.
                if (ok && due?.first?.isNotEmpty() == true && Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                ok
            },
            onPostpone = { vm.postpone(item, it) },
            labels = state.labels,
            onToggleLabel = { label ->
                if (item.labels.any { it.id == label.id }) vm.removeLabel(item, label) else vm.addLabel(item, label.name)
            },
            onAllLabels = {
                vm.loadLabels()
                picker = PickerFor.Item
            },
            onToggleDone = {
                vm.closeSheet()
                vm.toggle(item)
            },
            onDelete = {
                vm.closeSheet()
                vm.delete(item)
            },
            onDismiss = vm::closeSheet,
        )
    }

    picker?.let { p ->
        val sheetItem = state.sheet
        val mode = when {
            p == PickerFor.Item && sheetItem != null -> PickerMode.ForItem(sheetItem.text, sheetItem.labels.map { it.id }.toSet())
            else -> PickerMode.Filter(state.filter)
        }
        LabelPicker(
            labels = state.labels,
            mode = mode,
            onPick = { label ->
                if (mode is PickerMode.ForItem && sheetItem != null) {
                    if (label.id in mode.selected) vm.removeLabel(sheetItem, label) else vm.addLabel(sheetItem, label.name)
                } else {
                    picker = null
                    vm.setFilter(label)
                }
            },
            onCreate = { name -> if (mode is PickerMode.ForItem && sheetItem != null) vm.addLabel(sheetItem, name) else vm.createLabel(name) },
            onClearFilter = {
                picker = null
                vm.setFilter(null)
            },
            onColor = vm::setLabelColor,
            onDelete = vm::deleteLabel,
            onDismiss = { picker = null },
        )
    }
}

/** Which label picker is open. */
private enum class PickerFor { Item, Filter }

/**
 * The new order of [shown] after moving [item] one place up (-1) or down
 * (+1), or null if it cannot move there.
 */
internal fun moveBy(shown: List<Item>, item: Item, step: Int): List<Long>? {
    val ids = shown.map { it.id }.toMutableList()
    val from = ids.indexOf(item.id)
    val to = from + step
    if (from < 0 || to !in ids.indices) return null
    ids.removeAt(from)
    ids.add(to, item.id)
    return ids
}

/**
 * Drag to reorder: the dragged row follows the finger, and the rows swap
 * places when its middle crosses another row.
 */
private class Reorder(private val listState: LazyListState) {
    var dragging by mutableStateOf<Long?>(null)
        private set
    var offset by mutableFloatStateOf(0f)
        private set
    val order = mutableStateListOf<Long>()

    /** The list's ids as the server sent them; the screen keeps it up to date. */
    var current: List<Long> = emptyList()
    private var before: List<Long> = emptyList()

    fun start(id: Long) {
        before = current
        order.clear()
        order.addAll(current)
        offset = 0f
        dragging = id
    }

    fun drag(dy: Float) {
        val id = dragging ?: return
        offset += dy
        val rows = listState.layoutInfo.visibleItemsInfo
        val me = rows.find { it.key == id } ?: return
        val middle = me.offset + offset + me.size / 2f
        val target = rows.find {
            val key = it.key
            key is Long && key != id && middle >= it.offset && middle <= it.offset + it.size
        } ?: return
        val from = order.indexOf(id)
        val to = order.indexOf(target.key as Long)
        if (from < 0 || to < 0) return
        order.removeAt(from)
        order.add(to, id)
        // The row now sits where the target was; keep it under the finger.
        val newTop = if (to > from) target.offset + target.size - me.size else target.offset
        offset -= newTop - me.offset
    }

    /** Ends the drag; returns the item and the new order, or null if nothing moved. */
    fun end(): Pair<Long, List<Long>>? {
        val id = dragging ?: return null
        val moved = order.toList()
        dragging = null
        offset = 0f
        return if (moved == before) null else Pair(id, moved)
    }
}

/**
 * One row. Swipe right to mark it done (or not done), left to delete it;
 * [hold] lifts it for dragging. TalkBack gets the same as actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemRow(
    item: Item,
    now: ZonedDateTime,
    first: Boolean,
    last: Boolean,
    dragged: Boolean,
    movable: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    onMoveBy: (Int) -> Unit,
    hold: Modifier,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val dismiss = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            when (it) {
                SwipeToDismissBoxValue.EndToStart -> onDelete()
                SwipeToDismissBoxValue.StartToEnd -> onToggle()
                SwipeToDismissBoxValue.Settled -> {}
            }
            // A row marked done springs back into place; a deleted one leaves.
            it != SwipeToDismissBoxValue.StartToEnd
        },
        positionalThreshold = { it * 0.4f },
    )
    // Past the line, letting go changes the item. One tick each time the finger crosses it.
    val armed = dismiss.targetValue != SwipeToDismissBoxValue.Settled
    var wasArmed by remember { mutableStateOf(false) }
    LaunchedEffect(armed) {
        if (armed != wasArmed) haptic(view, light = true)
        wasArmed = armed
    }
    val shape = RoundedCornerShape(
        topStart = if (first) 12.dp else 0.dp, topEnd = if (first) 12.dp else 0.dp,
        bottomStart = if (last) 12.dp else 0.dp, bottomEnd = if (last) 12.dp else 0.dp,
    )
    val colors = MaterialTheme.colorScheme
    SwipeToDismissBox(
        state = dismiss,
        backgroundContent = { SwipeBackground(item, dismiss.dismissDirection, armed, shape) },
        modifier = modifier,
    ) {
        Surface(
            color = colors.surface,
            shape = shape,
            border = if (dragged) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 64.dp)
                    .clickable(onClickLabel = "Edit", onClick = onOpen)
                    // After clickable, so it sees the touch first: a hold that lifts the row is not also a tap.
                    .then(hold)
                    .semantics {
                        stateDescription = if (item.done) "Done" else "Not done"
                        customActions = buildList {
                            add(CustomAccessibilityAction(if (item.done) "Mark as not done" else "Mark as done") { onToggle(); true })
                            if (movable) {
                                add(CustomAccessibilityAction("Move up") { onMoveBy(-1); true })
                                add(CustomAccessibilityAction("Move down") { onMoveBy(1); true })
                            }
                            add(CustomAccessibilityAction("Delete") { onDelete(); true })
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    item.text,
                    fontSize = 17.sp,
                    color = if (item.done) colors.onSurfaceVariant else colors.onSurface,
                    textDecoration = if (item.done) TextDecoration.LineThrough else null,
                )
                MetaLine(item, now)
            }
        }
    }
}

/** What shows under a row while it is swiped: blue "Done", gray "Not done", or red "Delete". */
@Composable
private fun SwipeBackground(item: Item, direction: SwipeToDismissBoxValue, armed: Boolean, shape: RoundedCornerShape) {
    val colors = MaterialTheme.colorScheme
    when (direction) {
        SwipeToDismissBoxValue.Settled -> {}
        SwipeToDismissBoxValue.EndToStart -> Row(
            Modifier.fillMaxSize().background(colors.error, shape).padding(end = 20.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null, tint = colors.onError)
            Spacer(Modifier.width(8.dp))
            Text("Delete", color = colors.onError, fontWeight = FontWeight.SemiBold)
        }
        SwipeToDismissBoxValue.StartToEnd -> {
            // Before the line a light shade, past it the full color.
            val (fill, ink) = when {
                item.done && armed -> colors.onSurfaceVariant to colors.surface
                item.done -> colors.surfaceVariant to colors.onSurfaceVariant
                armed -> colors.primary to colors.onPrimary
                else -> colors.primaryContainer to colors.onPrimaryContainer
            }
            Row(
                Modifier.fillMaxSize().background(fill, shape).padding(start = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val size = if (armed) 28.dp else 20.dp
                if (item.done) UndoIcon(ink, size = size) else Icon(Icons.Filled.Check, contentDescription = null, tint = ink, modifier = Modifier.size(size))
                Spacer(Modifier.width(8.dp))
                Text(if (item.done) "Not done" else "Done", color = ink, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** The switch "All · Today" under the top bar (canvas page "22 · Today", option A1). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ViewSwitch(today: Boolean, onChange: (Boolean) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val colors = SegmentedButtonDefaults.colors(
        activeContainerColor = scheme.primary,
        activeContentColor = scheme.onPrimary,
        activeBorderColor = scheme.primary,
        inactiveContainerColor = scheme.surface,
        inactiveContentColor = scheme.onSurfaceVariant,
        inactiveBorderColor = scheme.outline,
    )
    SingleChoiceSegmentedButtonRow(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp).width(192.dp)) {
        listOf("All" to false, "Today" to true).forEachIndexed { i, (name, value) ->
            SegmentedButton(
                selected = today == value,
                onClick = { onChange(value) },
                shape = SegmentedButtonDefaults.itemShape(i, 2),
                colors = colors,
                icon = {},
                label = { Text(name, fontWeight = FontWeight.SemiBold) },
            )
        }
    }
}

/**
 * The order of the list, right of "All · Today": "By hand" or "By due date"
 * (light blue). A tap switches; the web shares the setting.
 */
@Composable
private fun SortButton(sortDue: Boolean, onChange: (Boolean) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = { onChange(!sortDue) },
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (sortDue) scheme.primaryContainer else scheme.surface,
            contentColor = if (sortDue) scheme.onPrimaryContainer else scheme.onSurface,
        ),
        border = BorderStroke(1.dp, if (sortDue) scheme.primaryContainer else scheme.outline),
        contentPadding = PaddingValues(start = 10.dp, end = 14.dp),
        modifier = Modifier.padding(end = 12.dp, bottom = 10.dp).height(40.dp).semantics {
            contentDescription = if (sortDue) "Sorted by due date. Tap to sort by hand" else "Sorted by hand. Tap to sort by due date"
        },
    ) {
        SortIcon(LocalContentColor.current)
        Spacer(Modifier.width(6.dp))
        Text(if (sortDue) "By due date" else "By hand", fontWeight = FontWeight.SemiBold)
    }
}

/** Shown above the list until the user closes it. */
/** The one-time card about loud reminders (canvas page 26, frame H). */
@Composable
private fun AlarmHint(onSetUp: () -> Unit, onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    ) {
        Column(Modifier.padding(start = 14.dp, top = 12.dp, end = 6.dp, bottom = 4.dp)) {
            Text("Reminders can now ring like an alarm, with snooze.", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onClose) { Text("Not now") }
                TextButton(
                    onClick = onSetUp,
                    colors = ButtonDefaults.textButtonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                ) { Text("Set up") }
            }
        }
    }
}

@Composable
private fun GestureHint(onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    ) {
        Row(Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Swipe and hold", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Swipe a row right to mark it done, left to delete it. Hold a row to move it.", fontSize = 15.sp)
            }
            TextButton(onClick = onClose) { Text("Got it", color = colors.onPrimaryContainer, fontWeight = FontWeight.Bold) }
        }
    }
}

/** A short buzz: [light] for the swipe line, [rejected] for a row that cannot move. */
private fun haptic(view: View, light: Boolean = false, rejected: Boolean = false) {
    val kind = when {
        light -> HapticFeedbackConstants.CLOCK_TICK
        rejected && Build.VERSION.SDK_INT >= 30 -> HapticFeedbackConstants.REJECT
        else -> HapticFeedbackConstants.LONG_PRESS
    }
    view.performHapticFeedback(kind)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MetaLine(item: Item, now: ZonedDateTime) {
    val due = dueLabel(item, now)
    if (due == null && item.labels.isEmpty()) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (due != null) {
            Text(
                due.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (due.overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
        item.labels.forEach { LabelChip(it) }
    }
}

@Composable
fun LabelChip(label: Label) {
    val shades = labelShades(label.color, isSystemInDarkTheme())
    val fill = shades?.let { Color(0xFF000000 or it.fill.toLong()) } ?: MaterialTheme.colorScheme.surfaceVariant
    val border = shades?.let { Color(0xFF000000 or it.border.toLong()) } ?: MaterialTheme.colorScheme.outlineVariant
    val text = shades?.let { Color(0xFF000000 or it.text.toLong()) } ?: MaterialTheme.colorScheme.onSurfaceVariant
    Surface(shape = RoundedCornerShape(50), color = fill, border = BorderStroke(1.dp, border)) {
        Text(label.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = text, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
    }
}

/**
 * The add field. While the keyboard is open, a row of chips shows under it:
 * first the due date of the new item ("Date", or the date with a ×), then the
 * [labels]; the labels picked there go with the new item. With a [filter],
 * its label is picked at the start, so the new item stays in the filtered
 * list. In the [today] view, the new item starts with today, all day. A date
 * typed at the end of the text ("due tomorrow 10:00", "@fri") counts as on
 * the web, until the chip's × says no to these words.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun AddBar(
    labels: List<Label>?,
    filter: Label?,
    today: Boolean,
    onOpen: () -> Unit,
    onAdd: suspend (String, List<String>, String?, String) -> Boolean,
    preview: AddBarPreview? = null,
) {
    val zone = phoneZone()
    val startDate = { if (today) LocalDate.now(zone).toString() else null }
    var text by rememberSaveable { mutableStateOf(preview?.text ?: "") }
    var picked by rememberSaveable(filter?.id) { mutableStateOf(preview?.picked ?: listOfNotNull(filter?.id)) }
    // The picked due date ("YYYY-MM-DD" or null) and time ("" all day).
    var pickedDate by rememberSaveable(today) { mutableStateOf(preview?.dueDate ?: startDate()) }
    var pickedTime by rememberSaveable(today) { mutableStateOf(preview?.dueTime ?: "") }
    // The typed date words that the user said no to (the × on the chip, or a picked date).
    var refused by rememberSaveable { mutableStateOf<String?>(null) }
    var pickingDate by remember { mutableStateOf(false) }
    var pickingTime by remember { mutableStateOf(false) }
    var refocus by remember { mutableStateOf(0) }
    var focused by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val shown = remember(labels, filter) { labelsByUse(labels.orEmpty(), filter) }
    val now = LocalDateTime.now(zone)
    val due = newDue(text, pickedDate?.let { NewDue(LocalDate.parse(it), pickedTime) }, refused, now)
    // A date from the chip counts in place of the typed one, as on the web.
    val pick = { date: LocalDate?, time: String ->
        due?.typed?.let { refused = it.words(text) }
        pickedDate = date?.toString()
        pickedTime = if (date == null) "" else time
    }
    val submit = {
        if (!busy) {
            busy = true
            val sent = text
            val sentDue = due
            // The typed date words are not part of the item's text.
            val itemText = sentDue?.typed?.let { sent.substring(0, it.start).trimEnd() } ?: sent
            // The filter's label can be picked before the label list has loaded.
            val names = (shown + listOfNotNull(filter)).distinctBy { it.id }.filter { it.id in picked }.map { it.name }
            scope.launch {
                // Text typed while the request ran stays in the field, and so do the picked labels and date.
                if (onAdd(itemText, names, sentDue?.date?.toString(), sentDue?.time ?: "") && text == sent) {
                    text = ""
                    picked = listOfNotNull(filter?.id)
                    pickedDate = startDate()
                    pickedTime = ""
                    refused = null
                }
                busy = false
            }
        }
    }
    // After a picker, the focus (and the keyboard, and the chip row) comes back.
    LaunchedEffect(refocus) {
        if (refocus > 0) {
            focus.requestFocus()
            keyboard?.show()
        }
    }
    // The back key closes the keyboard but leaves the focus in the field, so check both.
    val withLabels = preview != null || focused && WindowInsets.isImeVisible
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.background) {
        Column(Modifier.navigationBarsPadding().imePadding()) {
            HorizontalDivider(color = colors.outlineVariant)
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = if (withLabels) 8.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Add an item…") },
                    singleLine = true,
                    shape = RoundedCornerShape(26.dp),
                    visualTransformation = due?.typed?.let { TypedDueMark(it.start, it.end, colors.primary) } ?: VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submit() }),
                    modifier = Modifier.weight(1f).focusRequester(focus).semantics { contentDescription = "New item" }.onFocusChanged {
                        // The label counts change, so load them each time the field gets the focus.
                        if (it.isFocused && !focused) onOpen()
                        focused = it.isFocused
                    },
                )
                FilledIconButton(onClick = { submit() }, enabled = !busy, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = "Add")
                }
            }
            if (withLabels) {
                val todayDate = now.toLocalDate()
                val dateChip: @Composable () -> Unit = {
                    NewDueChip(
                        due = due,
                        today = todayDate,
                        passed = due != null && newDuePassed(due, now),
                        onDay = { pick(it, due?.time ?: "") },
                        onPickDate = { pickingDate = true },
                        onPickTime = { pickingTime = true },
                        onClear = { pick(null, "") },
                    )
                }
                LabelChipRow(shown, picked, "Due date and labels for the new item", Modifier.padding(bottom = 12.dp), leading = dateChip) { label ->
                    picked = if (label.id in picked) picked - label.id else picked + label.id
                }
            }
        }
    }

    if (pickingDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (due?.date ?: LocalDate.now(zone)).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        val close = {
            pickingDate = false
            refocus += 1
            Unit
        }
        DatePickerDialog(
            onDismissRequest = close,
            confirmButton = {
                TextButton(onClick = {
                    // The picker's days are UTC midnights.
                    val picked = state.selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    if (picked == null) {
                        close()
                    } else {
                        pick(picked, due?.time ?: "")
                        // The time picker follows at once, so a date and a time take one go ("All day" for none).
                        pickingDate = false
                        pickingTime = true
                    }
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = close) { Text("Cancel") } },
        ) { DatePicker(state) }
    }

    if (pickingTime && due != null) {
        val close = {
            pickingTime = false
            refocus += 1
            Unit
        }
        TimePickerDialog(due.time, zone, onPick = {
            pick(due.date, it)
            close()
        }, onDismiss = close)
    }
}
