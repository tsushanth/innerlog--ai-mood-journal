package com.factory.innerlogaimoodjournal

import android.os.Bundle
import android.os.SystemClock
import android.view.Window
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import com.factory.innerlogaimoodjournal.ui.navigation.InnerLogNavGraph
import com.factory.innerlogaimoodjournal.ui.theme.InnerLogTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InnerLogTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    InnerLogNavGraph(activity = this)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val app = application as InnerLogApplication
        app.billingManager.refresh()
        applySecureFlag(window, app.lockManager.isLockEnabled())
    }

    override fun onStop() {
        super.onStop()
        (application as InnerLogApplication).lockManager.lastBackgroundedAt = SystemClock.elapsedRealtime()
    }
}

/** Hides window content from screenshots and the recents preview while app lock is on. */
fun applySecureFlag(window: Window, secure: Boolean) {
    if (secure) {
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
}
