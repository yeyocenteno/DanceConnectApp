package com.example.danceconnectapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.ui.navegation.AppNavigation
import com.example.danceconnectapp.ui.theme.DanceConnectTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DanceConnectTheme {
                AppNavigation()  // <-- Aquí se llama a la función de navegación
            }
        }
    }

}