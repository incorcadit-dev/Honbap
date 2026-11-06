package com.example.honbap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.honbap.navigation.AppNavHost
import com.example.honbap.ui.theme.HonbapTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HonbapTheme {
                AppNavHost(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
