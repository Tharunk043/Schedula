package com.example.shedula

import android.os.Bundle
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.shedula.navigation.SchedulaNavGraph
import com.example.shedula.ui.theme.ShedulaTheme

class MainActivity : ComponentActivity() {

    // Tracks whether Compose has painted its very first frame.
    // The system splash stays visible until this is true, so there
    // is ZERO gap (no white flash) between the system splash and our
    // custom Compose SplashScreen.
    private var isComposeReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // MUST be called before super.onCreate
        val splashScreen = installSplashScreen()

        // Keep system splash on screen until Compose first-draw is complete
        splashScreen.setKeepOnScreenCondition { !isComposeReady }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ShedulaTheme {
                SchedulaNavGraph()
            }
        }

        // Signal ready after Compose has laid out and drawn its first frame
        window.decorView.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    return if (isComposeReady) {
                        // First frame drawn – remove listener and allow draw
                        window.decorView.viewTreeObserver
                            .removeOnPreDrawListener(this)
                        true
                    } else {
                        // Mark ready and allow one draw pass so Compose renders
                        isComposeReady = true
                        false
                    }
                }
            }
        )
    }
}