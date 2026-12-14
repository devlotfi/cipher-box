package com.github.devlotfi.cipherbox.client

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import com.example.compose.AppTheme
import com.github.devlotfi.cipherbox.client.navigation.MainNavigation

class MainActivity : FragmentActivity() {
  companion object {
    init {
      System.loadLibrary("shared")
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    if ((applicationContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
      window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
    setContent {
      AppTheme {
        Providers {
          MainNavigation()
        }
      }
    }
  }
}