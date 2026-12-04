package com.example.poketrainer.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.poketrainer.ui.navigation.AppKey
import com.example.poketrainer.ui.navigation.TopLevelDestination

@Composable
fun PokeTrainerNavigationBar (
    currentDestination: AppKey,
    onNavigate: (AppKey) -> Unit,
    modifier: Modifier = Modifier,
){
    NavigationBar(modifier = modifier) {
        TopLevelDestination.entries.forEach{ destination ->
            val selected = currentDestination == destination.key
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination.key) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label,
                    )
                },
                label = {
                    Text(text = destination.label)
                },
            )
        }
    }
}