package com.codeleet.toodoo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codeleet.toodoo.reminders.AlarmSettings
import com.codeleet.toodoo.reminders.QUICK_SNOOZES
import com.codeleet.toodoo.reminders.RING_AGAIN
import com.codeleet.toodoo.reminders.RING_FOR
import com.codeleet.toodoo.reminders.SHEET_SNOOZES
import com.codeleet.toodoo.reminders.Vibration
import com.codeleet.toodoo.reminders.WhichItems

/** What the Reminders screen shows besides the settings: the state of the phone. */
data class RemindersUi(
    val settings: AlarmSettings,
    val soundName: String, // the name of the chosen alarm sound
    val dndAllows: Boolean, // Do Not Disturb lets the alarms ring
    val exact: Boolean, // exact alarms are allowed
)

/** What the Reminders screen does; [com.codeleet.toodoo.RemindersActivity] in the app, a fake in the screenshot tests. */
interface RemindersActions {
    fun update(change: (AlarmSettings) -> AlarmSettings)
    fun pickSound()
    fun openDnd()
    fun allowExact()
    fun test()
    fun back()
}

/** A setting with a few choices; a tap on its row opens a dialog with radio buttons. */
private data class Choice<T>(val title: String, val options: List<Pair<T, String>>, val selected: T, val onPick: (T) -> Unit)

/**
 * The Reminders screen (canvas page "26 · Android alarm reminders", frames
 * E to G). Every change is saved at once. [open] opens a choice dialog at
 * once, for the screenshots.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(ui: RemindersUi, actions: RemindersActions, open: String? = null) {
    val s = ui.settings
    var dialog by remember { mutableStateOf(open) }
    val colors = MaterialTheme.colorScheme

    val choices = mapOf(
        "Which items" to Choice("Which items", WhichItems.entries.map { it to it.label }, s.which) { v -> actions.update { it.copy(which = v) } },
        "Volume" to Choice(
            "Volume", listOf(true to "Alarm volume (rings when the phone is on silent)", false to "Notification volume"), s.alarmVolume,
        ) { v -> actions.update { it.copy(alarmVolume = v) } },
        "Vibrate" to Choice("Vibrate", Vibration.entries.map { it to it.label }, s.vibration) { v -> actions.update { it.copy(vibration = v) } },
        "Ring for" to Choice("Ring for", RING_FOR, s.ringSeconds) { v -> actions.update { it.copy(ringSeconds = v) } },
        "Ring again if I don't answer" to Choice(
            "Ring again if I don't answer", RING_AGAIN.map { (m, l) -> m to if (m == 0) l else "$l (at most 3 times)" }, s.ringAgainMinutes,
        ) { v -> actions.update { it.copy(ringAgainMinutes = v) } },
        "Quick snooze button" to Choice("Quick snooze button", QUICK_SNOOZES.map { it to it.label }, s.quickSnooze) { v -> actions.update { it.copy(quickSnooze = v) } },
    )
    fun value(name: String): String = choices.getValue(name).let { c -> c.options.first { it.first == c.selected }.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reminders", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = actions::back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
            )
        },
        containerColor = colors.background,
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 24.dp),
        ) {
            SwitchRow(
                "Ring like an alarm",
                if (s.loud) "Loud, on the alarm volume, until you act" else "Off: a normal notification with one sound",
                s.loud, big = true,
            ) { v -> actions.update { it.copy(loud = v) } }
            if (s.loud) {
                Group("How it rings")
                SettingRow("Which items", value("Which items")) { dialog = "Which items" }
                SettingRow("Sound", ui.soundName, actions::pickSound)
                SettingRow("Volume", if (s.alarmVolume) "Alarm volume, rings when on silent" else "Notification volume") { dialog = "Volume" }
                SettingRow("Vibrate", value("Vibrate")) { dialog = "Vibrate" }
                SettingRow("Ring for", value("Ring for")) { dialog = "Ring for" }
                SettingRow("Ring again if I don't answer", value("Ring again if I don't answer")) { dialog = "Ring again if I don't answer" }
            }
            Group("Snooze")
            SettingRow("Quick snooze button", value("Quick snooze button")) { dialog = "Quick snooze button" }
            SettingRow("Snooze choices", null, null)
            FlowRow(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SHEET_SNOOZES.filter { it != s.quickSnooze }.forEach { choice ->
                    val on = choice in s.snoozeChoices
                    FilterChip(
                        selected = on,
                        onClick = { actions.update { it.copy(snoozeChoices = if (on) it.snoozeChoices - choice else it.snoozeChoices + choice) } },
                        label = { Text(choice.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primaryContainer,
                            selectedLabelColor = colors.onPrimaryContainer,
                        ),
                    )
                }
            }
            Group("Phone")
            SwitchRow("Show the text on the lock screen", null, s.lockScreenText) { v -> actions.update { it.copy(lockScreenText = v) } }
            if (s.loud) {
                ActionRow(
                    "Do Not Disturb",
                    if (ui.dndAllows) "Alarms ring in Do Not Disturb." else "Do Not Disturb blocks alarms. Allow alarms, or let TooDoo ring through.",
                    "Open settings", actions::openDnd,
                )
            }
            if (ui.exact) {
                SettingRow("Exact reminders", "Allowed. Reminders ring on time.", null)
            } else {
                ActionRow("Exact reminders", "Not allowed. Reminders may come a few minutes late.", "Allow", actions::allowExact)
            }
            OutlinedButton(onClick = actions::test, modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp).heightIn(min = 48.dp)) {
                Text(if (s.loud) "Test: ring in 5 seconds" else "Test: remind in 5 seconds", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    dialog?.let { name -> choices[name]?.let { ChoiceDialog(it) { dialog = null } } }
}

@Composable
private fun <T> ChoiceDialog(choice: Choice<T>, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(choice.title) },
        text = {
            Column {
                choice.options.forEach { (v, label) ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected = v == choice.selected, role = Role.RadioButton) {
                            choice.onPick(v)
                            onClose()
                        },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        RadioButton(selected = v == choice.selected, onClick = null)
                        Text(label, fontSize = 16.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } },
    )
}

@Composable
private fun Group(title: String) {
    Text(
        title.uppercase(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingRow(name: String, value: String?, onClick: (() -> Unit)?) {
    val m = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(m.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(name, fontSize = 16.sp)
        if (value != null) Text(value, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SwitchRow(name: String, value: String?, on: Boolean, big: Boolean = false, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected = on, role = Role.Switch) { onChange(!on) }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(name, fontSize = if (big) 18.sp else 16.sp, fontWeight = if (big) FontWeight.Bold else FontWeight.Normal)
            if (value != null) Text(value, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = on, onCheckedChange = null)
    }
}

@Composable
private fun ActionRow(name: String, value: String, button: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(name, fontSize = 16.sp)
            Text(value, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OutlinedButton(onClick = onClick) { Text(button) }
    }
}
