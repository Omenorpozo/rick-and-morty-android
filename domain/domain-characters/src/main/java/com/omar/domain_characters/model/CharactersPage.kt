package com.omar.domain_characters.model

data class CharactersPage(
    val characters: List<CharacterDomainModel>,
    val hasNextPage: Boolean
)
