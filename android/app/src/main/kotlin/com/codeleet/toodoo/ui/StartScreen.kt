package com.codeleet.toodoo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codeleet.toodoo.api.ApiClient

/** The first screen (issue #21, option E3): use the app without an account, or log in. */
@Composable
fun StartScreen(onLocal: () -> Unit, onLogIn: () -> Unit) {
    var asking by rememberSaveable { mutableStateOf(false) }
    val uri = LocalUriHandler.current

    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        Spacer(Modifier.height(40.dp))
        AppHead("Your to-do list")
        Spacer(Modifier.height(48.dp))
        Button(onClick = { asking = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text("Use without an account", fontSize = 17.sp)
        }
        Hint("Your list stays on this phone.\nThe app makes no internet connection.")
        Row(
            Modifier.fillMaxWidth().padding(vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HorizontalDivider(Modifier.weight(1f))
            Text("or", color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(Modifier.weight(1f))
        }
        OutlinedButton(onClick = onLogIn, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text("Log in or sign up", fontSize = 17.sp)
        }
        Hint("Your list is on the server. You can use it\non this phone and on the web.")
        Spacer(Modifier.height(24.dp))
        TextButton(onClick = { uri.openUri(ApiClient.PRIVACY_POLICY) }, modifier = Modifier.fillMaxWidth()) {
            Text("Privacy policy", textAlign = TextAlign.Center)
        }
    }
    if (asking) {
        StartLocalDialog(
            onStart = {
                asking = false
                onLocal()
            },
            onDismiss = { asking = false },
        )
    }
}

/** The icon, the name and one line, for the start screen and the log-in. */
@Composable
internal fun AppHead(line: String) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(44.dp))
            }
        }
        Text("TooDoo", color = MaterialTheme.colorScheme.onBackground, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text(line, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 15.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
}

/** What the use without an account means, before it starts. */
@Composable
fun StartLocalDialog(onStart: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Keep your list only on this phone?") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (line in listOf(
                    "The app makes no internet connection.",
                    "Nobody else gets your list.",
                    "If you uninstall the app or lose the phone, the list is gone.",
                    "You cannot move the list to an account later.",
                )) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("•")
                        Text(line)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onStart) { Text("Start") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** Before the end of the use without an account. */
@Composable
fun LeaveLocalDialog(onLeave: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Use with an account?") },
        text = {
            Text(
                "Your list stays on this phone, but its reminders stop. It is not copied to the account.\n\n" +
                    "To open it again, choose “Use without an account” on the start screen.",
            )
        },
        confirmButton = { TextButton(onClick = onLeave) { Text("Go to log-in") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
