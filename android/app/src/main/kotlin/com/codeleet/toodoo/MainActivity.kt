package com.codeleet.toodoo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.codeleet.toodoo.data.Mode
import com.codeleet.toodoo.ui.ListScreen
import com.codeleet.toodoo.ui.ListViewModel
import com.codeleet.toodoo.ui.LoginScreen
import com.codeleet.toodoo.ui.LoginViewModel
import com.codeleet.toodoo.ui.StartScreen
import com.codeleet.toodoo.ui.TooDooTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TooDooApp
        setContent {
            TooDooTheme {
                val flow = remember { app.sessions.mode }
                val mode by flow.collectAsStateWithLifecycle(initialValue = null) // null until the session store has been read
                var logIn by rememberSaveable { mutableStateOf(false) } // the log-in form in place of the start screen
                LaunchedEffect(mode) {
                    // After a log-out, or "Use with an account…", the log-in form comes next.
                    if (mode is Mode.Account || mode is Mode.Local) logIn = true
                }
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    when (val m = mode) {
                        null -> {}
                        Mode.None -> if (logIn) {
                            val login = viewModel { LoginViewModel(app) }
                            val back = {
                                login.cancel()
                                logIn = false
                            }
                            BackHandler(onBack = back)
                            LoginScreen(login, onBack = back)
                        } else {
                            StartScreen(onLocal = { lifecycleScope.launch { app.startLocal() } }, onLogIn = { logIn = true })
                        }
                        // A new log-in or a new start without an account gets a new list (the key).
                        is Mode.Account -> ListScreen(viewModel(key = m.session.token) { ListViewModel(app, m) })
                        is Mode.Local -> ListScreen(viewModel(key = "local-${m.since}") { ListViewModel(app, m) })
                    }
                }
            }
        }
    }
}
