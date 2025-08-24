package com.example.pokedex.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokedex.data.remote.PokemonRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(name: String) {
    val repo = remember { PokemonRepository() }
    var spriteUrl by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(name) {
        try {
            val detail = repo.getPokemonDetail(name)
            spriteUrl = detail.sprites.front_default
        } catch (e: Exception) {
            error = e.message
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text(name.replaceFirstChar { it.uppercase() }) })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when {
                error != null -> Text("Error: $error")
                spriteUrl == null -> CircularProgressIndicator()
                else -> AsyncImage(model = spriteUrl, contentDescription = name, modifier = Modifier.size(200.dp))
            }
        }
    }
}