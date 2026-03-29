package com.todo.curator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.todo.curator.ui.CuratorApp
import com.todo.curator.ui.theme.TheCuratorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TheCuratorTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CuratorApp()
                }
            }
        }
    }
}
