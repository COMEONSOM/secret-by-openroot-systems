package com.openroot.travelmanager

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import com.openroot.travelmanager.ui.OpenrootTravelExpenseApp
import com.openroot.travelmanager.ui.OpenrootTravelExpenseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.WHITE
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            OpenrootTravelExpenseTheme {
                OpenrootTravelExpenseApp()
            }
        }
    }
}
