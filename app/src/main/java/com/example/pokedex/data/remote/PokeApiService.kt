package com.example.pokedex.data.remote

import com.example.pokedex.data.remote.model.PokemonResponse
import retrofit2.http.GET
import retrofit2.http.Path

data class PokemonDetail(
    val id: Int,
    val name: String,
    val sprites: Sprites
)

data class Sprites(
    val front_default: String?
)

interface PokeApiService {
    @GET("pokemon?limit=100")
    suspend fun getPokemonList(): PokemonResponse

    @GET("pokemon/{name}")
    suspend fun getPokemonDetail(@Path("name") name: String): PokemonDetail
}