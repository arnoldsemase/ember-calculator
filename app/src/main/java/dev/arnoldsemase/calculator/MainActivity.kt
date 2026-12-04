package dev.arnoldsemase.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.arnoldsemase.calculator.ui.AppViewModelFactory
import dev.arnoldsemase.calculator.ui.SplashOverlay
import dev.arnoldsemase.calculator.ui.navigation.ArnoldNavHost
import dev.arnoldsemase.calculator.ui.settings.SettingsViewModel
import dev.arnoldsemase.calculator.ui.theme.ArnoldTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

private const val WORDMARK_MS = 450
private const val SPLASH_HOLD_MS = 600L
private const val FADE_MS = 450
private const val SYSTEM_HANDOVER_TIMEOUT_MS = 500L

class MainActivity : ComponentActivity() {
    @Volatile private var splashDrawn = false
    private val systemSplashExited = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        splash.setKeepOnScreenCondition { !splashDrawn }
        splash.setOnExitAnimationListener { provider ->
            provider.remove()
            systemSplashExited.value = true
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArnoldRoot(
                onSplashDrawn = { splashDrawn = true },
                systemSplashExited = systemSplashExited,
            )
        }
    }
}

@Composable
private fun ArnoldRoot(onSplashDrawn: () -> Unit, systemSplashExited: State<Boolean>) {
    val app = LocalContext.current.applicationContext as ArnoldApp
    val factory = remember { AppViewModelFactory(app.container) }
    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var ready by remember { mutableStateOf(!showSplash) }
    var calculatorLaidOut by remember { mutableStateOf(false) }
    val wordmark = remember { Animatable(0f) }
    val splashAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        if (!showSplash) {
            onSplashDrawn()
            return@LaunchedEffect
        }

        // Release the platform splash before playing the branded entrance.
        withFrameNanos { }
        onSplashDrawn()
        // Some activity launches have no platform splash exit callback.
        withTimeoutOrNull(SYSTEM_HANDOVER_TIMEOUT_MS) {
            snapshotFlow { systemSplashExited.value }.first { it }
        }
        withFrameNanos { }

        // Prepare the calculator under the opaque splash, without racing its animation.
        ready = true
        wordmark.animateTo(1f, tween(WORDMARK_MS, easing = FastOutSlowInEasing))
        delay(SPLASH_HOLD_MS)
        snapshotFlow { calculatorLaidOut }.first { it }
        withFrameNanos { }
        withFrameNanos { }

        // Keep the overlay in composition until the complete exit fade has finished.
        splashAlpha.animateTo(0f, tween(FADE_MS, easing = FastOutSlowInEasing))
        showSplash = false
    }

    ArnoldTheme(mode = settings.theme) {
        Box(Modifier.fillMaxSize()) {
            if (ready) {
                Box(Modifier.fillMaxSize().onGloballyPositioned {
                    if (!calculatorLaidOut && it.size.width > 0 && it.size.height > 0) {
                        calculatorLaidOut = true
                    }
                }) {
                    ArnoldNavHost(factory = factory, settingsViewModel = settingsViewModel)
                }
            }
            if (showSplash) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = splashAlpha.value }
                        .pointerInput(Unit) {
                            // Don't let taps reach calculator keys through the fading overlay.
                            awaitPointerEventScope {
                                while (true) {
                                    awaitPointerEvent().changes.forEach { it.consume() }
                                }
                            }
                        },
                ) {
                    SplashOverlay(wordmarkProgress = { wordmark.value })
                }
            }
        }
    }
}
