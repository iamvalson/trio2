package com.trio.accesslauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.trio.accesslauncher.ui.AppRoot
import com.trio.accesslauncher.viewmodel.LauncherViewModel
import com.trio.accesslauncher.viewmodel.NavigationViewModel

/**
 * Single entry point activity, also declared as the HOME activity in the manifest.
 * Because launchMode is "singleTask", the system reuses this instance on every
 * Home press/gesture instead of creating a new one — onNewIntent is where we react
 * to those re-entries by resetting to the favorites screen, same as any other launcher.
 *
 * Home activities aren't shown in the system Overview/Recents by default — that's
 * automatic for an activity registered with CATEGORY_HOME, not something this app
 * has to opt into.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppRoot()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            ViewModelProvider(this, LauncherViewModel.Factory)[LauncherViewModel::class.java].goHome()
            ViewModelProvider(this)[NavigationViewModel::class.java].goHome()
        }
    }
}
