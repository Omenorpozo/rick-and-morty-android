package com.omar.domain_characters.usecase

import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.repository.CharacterRepository

class GetCharacterDetailUseCase(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(
        characterId: Int,
        forceRefresh: Boolean = false
    ): Result<CharacterDomainModel> {
        return repository.getCharacterById(
            id = characterId,
            forceRefresh = forceRefresh
        )
    }
}