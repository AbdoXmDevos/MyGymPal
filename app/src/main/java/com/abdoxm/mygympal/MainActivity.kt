package com.abdoxm.mygympal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abdoxm.mygympal.ui.MainScreen
import com.abdoxm.mygympal.ui.theme.MyGymPalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyGymPalTheme {
                MainScreen()
            }
        }
    }
}
