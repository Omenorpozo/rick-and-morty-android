package com.omar.domain_characters.usecase

import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.repository.CharacterRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetCharacterDetailUseCaseTest {

    private lateinit var repository: CharacterRepository
    private lateinit var useCase: GetCharacterDetailUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetCharacterDetailUseCase(repository)
    }

    @Test
    fun `invoke delegates characterId and forceRefresh to repository`() = runTest {
        val character = mockk<CharacterDomainModel>(relaxed = true)

        coEvery { repository.getCharacterById(id = 1, forceRefresh = true) } returns Result.success(
            character
        )

        val result = useCase(characterId = 1, forceRefresh = true)

        assertTrue(result.isSuccess)
        assertEquals(character, result.getOrNull())
        coVerify(exactly = 1) { repository.getCharacterById(id = 1, forceRefresh = true) }
    }

    @Test
    fun `invoke propagates failure from repository`() = runTest {
        val exception = IllegalStateException("Character not found")

        coEvery {
            repository.getCharacterById(
                id = 1,
                forceRefresh = false
            )
        } returns Result.failure(
            exception
        )

        val result = useCase(characterId = 1, forceRefresh = false)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
}