package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.data.GrowmintRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainScaffold
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.GrowmintEarnTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      GrowmintEarnTheme {
        var showSplash by remember { mutableStateOf(true) }
        val isLoggedIn by GrowmintRepository.isLoggedIn.collectAsState()

        when {
          showSplash -> {
            SplashScreen(onTimeout = { showSplash = false })
          }
          !isLoggedIn -> {
            AuthScreen(onLoginSuccess = {
              // state changes, will recompose to MainScaffold
            })
          }
          else -> {
            MainScaffold(onLogout = {
              // returns to auth screen
            })
          }
        }
      }
    }
  }
}
