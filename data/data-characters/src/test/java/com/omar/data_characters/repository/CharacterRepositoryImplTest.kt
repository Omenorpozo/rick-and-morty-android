package com.omar.data_characters.repository

import com.omar.data_characters.remote.api.CharacterApiService
import com.omar.data_characters.remote.dto.response.CharacterDto
import com.omar.data_characters.remote.dto.response.CharacterListResponseDto
import com.omar.data_characters.remote.dto.response.LocationSummaryDto
import com.omar.data_characters.remote.dto.response.PageInfoDto
import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.model.CharactersPage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class CharacterRepositoryImplTest {

    private lateinit var apiService: CharacterApiService
    private lateinit var charactersCache: CharacterCache<CharactersPage>
    private lateinit var detailCache: CharacterCache<CharacterDomainModel>
    private lateinit var repository: CharacterRepositoryImpl

    @Before
    fun setUp() {
        apiService = mockk()
        charactersCache = CharacterCache(ttlMillis = 60_000L, nowMillis = { 1_000L })
        detailCache = CharacterCache(ttlMillis = 60_000L, nowMillis = { 1_000L })
        repository = CharacterRepositoryImpl(
            apiService = apiService,
            charactersCache = charactersCache,
            detailCache = detailCache
        )
    }

    @Test
    fun `getCharacters returns cached page without calling api when forceRefresh is false`() =
        runTest {
            val cachedPage = CharactersPage(
                characters = listOf(fakeDomainCharacter(1, "Rick Sanchez")),
                hasNextPage = true
            )

            charactersCache.put("{rick}_1", cachedPage)

            val result =
                repository.getCharacters(query = "  RICK  ", page = 1, forceRefresh = false)

            assertTrue(result.isSuccess)
            assertEquals(cachedPage, result.getOrNull())
            coVerify(exactly = 0) { apiService.getCharacters(any(), any()) }
        }

    @Test
    fun `getCharacters fetches from api normalizes query stores in cache and maps hasNextPage`() =
        runTest {
            val response = CharacterListResponseDto(
                info = PageInfoDto(
                    count = 20,
                    pages = 2,
                    next = "https://api/page=2",
                    prev = null
                ),
                results = listOf(fakeCharacterDto(1, "Rick Sanchez"))
            )

            coEvery { apiService.getCharacters(name = "rick", page = 1) } returns response

            val result =
                repository.getCharacters(query = "  RiCk  ", page = null, forceRefresh = false)

            assertTrue(result.isSuccess)
            val page = result.getOrNull()!!
            assertEquals(1, page.characters.size)
            assertEquals("Rick Sanchez", page.characters.first().name)
            assertTrue(page.hasNextPage)
            assertEquals(page, charactersCache.get("{rick}_1"))
        }

    @Test
    fun `getCharacters passes null name to api when query is blank`() = runTest {
        val response = CharacterListResponseDto(
            info = PageInfoDto(count = 1, pages = 1, next = null, prev = null),
            results = listOf(fakeCharacterDto(1, "Rick"))
        )

        coEvery { apiService.getCharacters(name = null, page = 1) } returns response

        val result = repository.getCharacters(query = "   ", page = 1, forceRefresh = false)

        assertTrue(result.isSuccess)
        assertFalse(result.getOrNull()!!.hasNextPage)
        coVerify(exactly = 1) { apiService.getCharacters(name = null, page = 1) }
    }

    @Test
    fun `getCharacters bypass cache when forceRefresh is true`() = runTest {
        charactersCache.put("{}_1", CharactersPage(emptyList(), hasNextPage = false))
        val freshResponse = CharacterListResponseDto(
            info = PageInfoDto(count = 1, pages = 1, next = null, prev = null),
            results = listOf(fakeCharacterDto(2, "Morty Smith"))
        )

        coEvery { apiService.getCharacters(name = null, page = 1) } returns freshResponse

        val result = repository.getCharacters(query = "", page = 1, forceRefresh = true)

        assertTrue(result.isSuccess)
        assertEquals(listOf(2), result.getOrNull()!!.characters.map { it.id })
        coVerify(exactly = 1) { apiService.getCharacters(name = null, page = 1) }
    }

    @Test
    fun `getCharacters returns empty success page when api responds with 404`() = runTest {
        val notFoundException = HttpException(
            Response.error<CharacterListResponseDto>(404, "Not found".toResponseBody())
        )

        coEvery { apiService.getCharacters(name = "unknown", page = 1) } throws notFoundException

        val result = repository.getCharacters(query = "unknown", page = 1, forceRefresh = false)

        assertTrue(result.isSuccess)
        assertEquals(CharactersPage(emptyList(), hasNextPage = false), result.getOrNull())
    }

    @Test
    fun `getCharacters returns failure when api responds with 500 error`() = runTest {
        val serverException = HttpException(
            Response.error<CharacterListResponseDto>(500, "Server error".toResponseBody())
        )

        coEvery { apiService.getCharacters(name = null, page = 1) } throws serverException

        val result = repository.getCharacters(query = "", page = 1, forceRefresh = false)

        assertTrue(result.isFailure)
        assertEquals(serverException, result.exceptionOrNull())
    }

    @Test(expected = CancellationException::class)
    fun `getCharacters rethrows CancellationException`() = runTest {
        coEvery { apiService.getCharacters(any(), any()) } throws CancellationException("Cancelled")

        repository.getCharacters(query = "", page = 1, forceRefresh = false)
    }

    @Test
    fun `getCharacterById returns cached detail when forceRefresh is false`() = runTest {
        val cached = fakeDomainCharacter(6, "Big Head Morty")
        detailCache.put("detail_6", cached)

        val result = repository.getCharacterById(id = 6, forceRefresh = false)

        assertTrue(result.isSuccess)
        assertEquals(cached, result.getOrNull())
        coVerify(exactly = 0) { apiService.getCharacterById(any()) }
    }

    @Test
    fun `getCharacterById fetches from api and caches result on miss or forceRefresh`() = runTest {
        detailCache.put("detail_6", fakeDomainCharacter(6, "Stale name"))
        coEvery { apiService.getCharacterById(6) } returns fakeCharacterDto(6, "Fresh name")

        val result = repository.getCharacterById(id = 6, forceRefresh = true)

        assertTrue(result.isSuccess)
        assertEquals("Fresh name", result.getOrNull()!!.name)
        assertEquals("Fresh name", detailCache.get("detail_6")!!.name)
    }

    @Test(expected = CancellationException::class)
    fun `getCharacterById rethrows CancellationException`() = runTest {
        coEvery { apiService.getCharacterById(6) } throws CancellationException("Cancelled")

        repository.getCharacterById(id = 6, forceRefresh = false)
    }

    private fun fakeCharacterDto(id: Int, name: String) = CharacterDto(
        id = id,
        name = name,
        status = "Alive",
        species = "Human",
        type = "Human",
        gender = "Male",
        image = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
        origin = LocationSummaryDto(name = "Earth", url = ""),
        location = LocationSummaryDto(name = "Citadel", url = "")
    )

    private fun fakeDomainCharacter(id: Int, name: String) = CharacterDomainModel(
        id = id,
        name = name,
        status = "Alive",
        species = "Human",
        imageUrl = "https://example.com/$id.png",
        originName = "Earth",
        locationName = "Citadel"
    )
}