package com.example.shedula

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.shedula.navigation.SchedulaNavGraph
import com.example.shedula.ui.theme.ShedulaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShedulaTheme {
                SchedulaNavGraph()
            }
        }
    }
}