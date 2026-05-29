package com.gerry.rickmorty.network

import com.gerry.rickmorty.data.Character
import com.gerry.rickmorty.data.CharacterResponse
import com.gerry.rickmorty.data.Location
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

interface RickMortyApi {
    @GET("character")
    suspend fun getCharacters(): CharacterResponse

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): Character

    @GET
    suspend fun getLocation(@Url url: String): Location

    companion object {
        const val BASE_URL = "https://rickandmortyapi.com/api/"
    }
}