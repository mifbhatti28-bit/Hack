package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.attemptAutoSignIn
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOut
import com.example.ui.CyberAiProApp
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CyberSplashScreen
import com.example.ui.theme.CyberAiProTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureAppCheck(this, intent)

        setContent {
            AppRootContent()
        }
    }
}

@Composable
private fun AppRootContent() {
    val context = LocalContext.current
    val view = LocalView.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val appScope = rememberCoroutineScope()

    var autoSignInDone by remember { mutableStateOf(false) }
    var splashTimerDone by remember { mutableStateOf(false) }
    var activeDarkTheme by remember { mutableStateOf(true) }

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val insetsController = WindowCompat.getInsetsController(window, view)
        insetsController.isAppearanceLightStatusBars = !activeDarkTheme
        insetsController.isAppearanceLightNavigationBars = !activeDarkTheme
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { autoSignInDone = true },
            onUnauthenticated = { autoSignInDone = true },
            scope = this
        )
    }

    LaunchedEffect(Unit) {
        delay(550)
        splashTimerDone = true
    }

    if (!autoSignInDone || !splashTimerDone) {
        activeDarkTheme = true
        CyberAiProTheme(darkTheme = true) {
            CyberSplashScreen()
        }
        return
    }

    val user = currentUser
    if (user == null) {
        activeDarkTheme = true
        CyberAiProTheme(darkTheme = true) {
            AuthScreen(
                onAuthSuccess = { /* Auth state listener updates automatically */ }
            )
        }
    } else {
        key(user.uid) {
            CyberAiProApp(
                currentUser = user,
                onSignOut = {
                    signOut(credentialManager, appScope)
                },
                onThemeChanged = { isDark ->
                    activeDarkTheme = isDark
                }
            )
        }
    }
}
