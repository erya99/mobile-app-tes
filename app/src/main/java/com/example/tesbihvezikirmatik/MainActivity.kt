package com.example.tesbihvezikirmatik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.tesbihvezikirmatik.ui.screens.CounterScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Tasarladığımız ekranı burada çağırıyoruz
            CounterScreen()
        }
    }
}