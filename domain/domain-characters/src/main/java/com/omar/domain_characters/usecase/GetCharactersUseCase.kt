package com.omar.domain_characters.usecase

import com.omar.domain_characters.model.CharactersPage
import com.omar.domain_characters.repository.CharacterRepository

class GetCharactersUseCase(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(
        query: String = "",
        page: Int? = null,
        forceRefresh: Boolean = false
    ): Result<CharactersPage> {
        return repository.getCharacters(
            query = query,
            page = page,
            forceRefresh = forceRefresh
        )
    }
}