package com.omar.domain_characters.usecase

import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.model.CharactersPage
import com.omar.domain_characters.repository.CharacterRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetCharactersUseCaseTest {

    private lateinit var repository: CharacterRepository
    private lateinit var useCase: GetCharactersUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetCharactersUseCase(repository)
    }

    @Test
    fun `invoke delegates query and page to repository and return success`() = runTest {
        val expectedPage = CharactersPage(
            characters = listOf(mockk<CharacterDomainModel>(relaxed = true)),
            hasNextPage = true
        )

        coEvery { repository.getCharacters(query = "rick", page = 2) } returns Result.success(
            expectedPage
        )

        val result = useCase(query = "rick", page = 2)

        assertTrue(result.isSuccess)
        assertEquals(expectedPage, result.getOrNull())
        coVerify(exactly = 1) { repository.getCharacters(query = "rick", page = 2) }
    }

    @Test
    fun `invoke propagates failure when repository returns error`() = runTest {
        val exception = RuntimeException("Network error")
        coEvery { repository.getCharacters(query = "", page = 1) } returns Result.failure(
            exception
        )

        val result = useCase(query = "", page = 1)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
}