package com.example.myplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myplayer.ui.screens.HomeScreen
import com.example.myplayer.ui.theme.MyMusicPlayerTheme
import com.example.myplayer.ui.viewmodel.PlayerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PlayerViewModel = viewModel()
            MyMusicPlayerTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
    }
}
