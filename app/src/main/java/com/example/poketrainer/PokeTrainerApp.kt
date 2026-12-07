package com.example.poketrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.navigation.PokeTrainerNavigation
import com.example.poketrainer.ui.theme.PokeTrainerTheme

class PokeTrainerApp : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = AppContainer(applicationContext)

        setContent {
            PokeTrainerTheme {
                PokeTrainerNavigation(
                    container = container,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}