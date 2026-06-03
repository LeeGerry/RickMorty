package com.gerry.rickmorty.data

data class CharacterResponse(
    val info: PageInfo,
    val results: List<Character>
)

data class PageInfo (
    val pages: Int,
)

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val image: String,
    val location: CharacterLocation
)

data class CharacterLocation(
    val name: String,
    val url: String
)

data class Location(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residents: List<String>
)
