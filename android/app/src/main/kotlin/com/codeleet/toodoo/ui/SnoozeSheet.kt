package com.codeleet.toodoo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import com.codeleet.toodoo.reminders.Snooze
import java.time.LocalTime

/**
 * The snooze sheet (canvas page "26 · Android alarm reminders", frame B):
 * the item and the snooze choices as large buttons, two to a row, and
 * "Pick a time…" across. [onPick] gets the choice, and the time ("HH:MM")
 * for "Pick a time…".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnoozeSheet(text: String, due: String, choices: List<Snooze>, onPick: (Snooze, String?) -> Unit, onDismiss: () -> Unit) {
    var picking by remember { mutableStateOf(false) }
    BackHandler(onBack = onDismiss)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface,
            // A tap on the sheet itself must not close it.
            modifier = Modifier.fillMaxWidth().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        ) {
            Column(
                Modifier.navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Snooze", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("$text · $due", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                }
                val times = choices.filter { it != Snooze.PICK }
                times.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { choice ->
                            OutlinedButton(
                                onClick = { onPick(choice, null) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(56.dp),
                            ) { Text(choice.label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface) }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                if (Snooze.PICK in choices) {
                    FilledTonalButton(
                        onClick = { picking = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                    ) { Text(Snooze.PICK.label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
    if (picking) {
        val next = LocalTime.now().plusHours(1)
        val state = rememberTimePickerState(initialHour = next.hour, initialMinute = 0, is24Hour = true)
        BasicAlertDialog(onDismissRequest = { picking = false }) {
            TimePickerBody(state, onOk = { onPick(Snooze.PICK, clockText(state.hour, state.minute)) }, onAllDay = null, onDismiss = { picking = false })
        }
    }
}
