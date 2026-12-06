package com.example.poketrainer.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

fun pokemonTypeColor(tipo: String): Color {
    return when (tipo.trim().lowercase()) {
        "normal" -> Color(0xFFA8A77A)
        "fuego" -> Color(0xFFEE8130)
        "agua" -> Color(0xFF6390F0)
        "planta"-> Color(0xFF7AC74C)
        "eléctrico", "electrico" -> Color(0xFFF7D02C)
        "hielo" -> Color(0xFF96D9D6)
        "lucha" -> Color(0xFFC22E28)
        "veneno" -> Color(0xFFA33EA1)
        "tierra"-> Color(0xFFE2BF65)
        "volador" -> Color(0xFFA98FF3)
        "psíquico", "psiquico" -> Color(0xFFF95587)
        "bicho" -> Color(0xFFA6B91A)
        "roca" -> Color(0xFFB6A136)
        "fantasma" -> Color(0xFF735797)
        "dragón" -> Color(0xFF6F35FC)
        "siniestro" -> Color(0xFF705746)
        "acero"  -> Color(0xFFB7B7CE)
        "hada" -> Color(0xFFD685AD)
        else -> Color(0xFF9E9E9E)
    }
}

private fun pokemonTypeTextColor(tipo: String): Color {
    return when (tipo.trim().lowercase()) {
        "eléctrico", "electrico",
        "hielo",
        "tierra",
        "acero" -> Color(0xFF1C1B1F)
        else -> Color.White
    }
}

@Composable
fun TypeChip(
    tipo: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = pokemonTypeColor(tipo),
        contentColor = pokemonTypeTextColor(tipo),
    ) {
        Text(
            text = tipo.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}