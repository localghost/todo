package com.codeleet.toodoo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.codeleet.toodoo.data.Mode
import com.codeleet.toodoo.ui.ListScreen
import com.codeleet.toodoo.ui.ListViewModel
import com.codeleet.toodoo.ui.LoginScreen
import com.codeleet.toodoo.ui.LoginViewModel
import com.codeleet.toodoo.ui.TooDooTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TooDooApp
        setContent {
            TooDooTheme {
                val flow = remember { app.sessions.mode }
                val mode by flow.collectAsStateWithLifecycle(initialValue = null) // null until the session store has been read
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    when (val m = mode) {
                        null -> {}
                        Mode.None -> LoginScreen(viewModel { LoginViewModel(app) })
                        // A new log-in or a new start without an account gets a new list (the key).
                        is Mode.Account -> ListScreen(viewModel(key = m.session.token) { ListViewModel(app, m) })
                        is Mode.Local -> ListScreen(viewModel(key = "local-${m.since}") { ListViewModel(app, m) })
                    }
                }
            }
        }
    }
}
