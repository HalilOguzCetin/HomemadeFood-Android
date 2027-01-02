package com.homemadefood.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import android.graphics.Color
import com.homemadefood.app.data.remote.RetrofitClient
import com.homemadefood.app.navigation.NavigationHomemadeFoodApp
import com.homemadefood.app.ui.theme.HomemadeFoodTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        RetrofitClient.initialize(
            applicationContext
        )

        // The app uses a light brand theme even when the device is in dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            HomemadeFoodTheme {
                NavigationHomemadeFoodApp()
            }
        }
    }
}