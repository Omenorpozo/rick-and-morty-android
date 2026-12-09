package com.omar.domain_characters.repository

import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.model.CharactersPage

interface CharacterRepository {

    suspend fun getCharacters(
        query: String = "",
        page: Int? = null,
        forceRefresh: Boolean = false
    ): Result<CharactersPage>

    suspend fun getCharacterById(
        id: Int,
        forceRefresh: Boolean = false
    ): Result<CharacterDomainModel>
}