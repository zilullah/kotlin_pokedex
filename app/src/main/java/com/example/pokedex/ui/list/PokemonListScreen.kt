package com.example.pokedex.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokedex.data.remote.PokemonRepository
import com.example.pokedex.data.remote.model.Pokemon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(onItemClick: (String) -> Unit) {
    val repository = remember { PokemonRepository() }
    var pokemons by remember { mutableStateOf<List<Pokemon>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            withContext(Dispatchers.IO) {
                val response = repository.getPokemonList()
                pokemons = response.results
            }
        } catch (e: Exception) {
            error = e.message
        }
    }

    val filtered = remember(pokemons, query) {
        if (query.isBlank()) pokemons
        else pokemons.filter { it.name.contains(query.trim(), ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Pokédex") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search Pokémon") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                singleLine = true
            )

            when {
                error != null -> {
                    Text(
                        text = "Error: $error",
                        modifier = Modifier.padding(16.dp)
                    )
                }
                filtered.isEmpty() -> {
                    Text(
                        text = "Loading...",
                        modifier = Modifier.padding(16.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered) { p ->
                            PokemonRow(p.name) { onItemClick(p.name) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonRow(name: String, onClick: () -> Unit) {
    val id = name
    val imageUrl = "https://img.pokemondb.net/sprites/home/normal/$name.png"
    ListItem(
        headlineContent = { Text(name.replaceFirstChar { it.uppercase() }) },
        leadingContent = {
            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                modifier = Modifier.size(56.dp)
            )
        },
        modifier = Modifier
            .clickable { onClick() }
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )

}