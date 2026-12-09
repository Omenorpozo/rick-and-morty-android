package com.omar.domain_characters.model

data class CharacterDomainModel(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val imageUrl: String,
    val originName: String,
    val locationName: String
)