package com.gerry.rickmorty.network

import com.gerry.rickmorty.network.RickMortyApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl(RickMortyApi.Companion.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: RickMortyApi = retrofit.create(RickMortyApi::class.java)
}