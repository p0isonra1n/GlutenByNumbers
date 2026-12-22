package com.glutenbynumbers.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.glutenbynumbers.app.ui.GlutenByNumbersApp
import com.glutenbynumbers.app.ui.theme.GlutenByNumbersTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GlutenByNumbersTheme {
                GlutenByNumbersApp()
            }
        }
    }
}
