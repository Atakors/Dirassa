package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.EducationViewModel
import com.example.ui.MainLayout
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: EducationViewModel = viewModel()
      val isDarkModeOverride by viewModel.isDarkModeOverride.collectAsStateWithLifecycle()
      
      val useDarkTheme = when (isDarkModeOverride) {
        true -> true
        false -> false
        null -> isSystemInDarkTheme()
      }

      MyApplicationTheme(darkTheme = useDarkTheme) {
        Surface(
          modifier = Modifier.fillMaxSize()
        ) {
          MainLayout(viewModel = viewModel)
        }
      }
    }
  }
}
