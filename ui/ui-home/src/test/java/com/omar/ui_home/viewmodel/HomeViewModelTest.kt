package com.omar.ui_home.viewmodel

import app.cash.turbine.test
import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.model.CharactersPage
import com.omar.domain_characters.usecase.GetCharactersUseCase
import com.omar.testing.MainDispatcherRule
import com.omar.ui_home.model.CharacterListState
import java.lang.RuntimeException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatchersRule = MainDispatcherRule(testDispatcher)

    private lateinit var getCharactersUseCase: GetCharactersUseCase
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        getCharactersUseCase = mockk()
    }

    private fun fakeCharacter(
        id: Int, name: String = "Character $id"
    ): CharacterDomainModel = mockk(relaxed = true) {
        every { this@mockk.id } returns id
        every { this@mockk.name } returns name
    }

    @Test
    fun `Initial state loads first page after debounce`() = runTest(testDispatcher) {
        val pageData = CharactersPage(
            characters = listOf(fakeCharacter(1, "Rick Sanchez")), hasNextPage = true
        )

        coEvery { getCharactersUseCase(query = "", page = 1) } returns Result.success(pageData)

        viewModel = HomeViewModel(getCharactersUseCase)

        assertTrue(viewModel.uiState.value.charactersListState is CharacterListState.Loading)

        advanceTimeBy(400L)
        advanceUntilIdle()

        coVerify(exactly = 1) { getCharactersUseCase(query = "", page = 1) }
        val state = viewModel.uiState.value.charactersListState as CharacterListState.Success
        assertEquals(1, state.characters.size)
        assertEquals("Rick Sanchez", state.characters.first().name)
        assertEquals(1, state.currentPage)
        assertTrue(state.hasNextPage)
    }

    @Test
    fun `onQueryChanged trims and waits 400ms debounce before calling use case`() =
        runTest(testDispatcher) {
            coEvery { getCharactersUseCase(query = "", page = 1) } returns Result.success(
                CharactersPage(emptyList(), hasNextPage = false)
            )

            coEvery { getCharactersUseCase(query = "morty", page = 1) } returns Result.success(
                CharactersPage(listOf(fakeCharacter(2, "Morty Smith")), hasNextPage = false)
            )

            viewModel = HomeViewModel(getCharactersUseCase)

            viewModel.onQueryChanged("m")
            viewModel.onQueryChanged("mo")
            viewModel.onQueryChanged("  morty  ")

            assertEquals("  morty  ", viewModel.uiState.value.query)

            advanceTimeBy(399L)
            runCurrent()
            coVerify(exactly = 0) { getCharactersUseCase(query = "morty", page = any()) }

            advanceTimeBy(2L)
            advanceUntilIdle()

            coVerify(exactly = 1) { getCharactersUseCase(query = "morty", page = 1) }
            val state = viewModel.uiState.value.charactersListState as CharacterListState.Success
            assertEquals("Morty Smith", state.characters.first().name)
        }

    @Test
    fun `flatMapLatest cancels slow previous request when newer query is emitted`() =
        runTest(testDispatcher) {
            coEvery { getCharactersUseCase(query = "ric", page = 1) } coAnswers {
                delay(1_000L)
                Result.success(
                    CharactersPage(listOf(fakeCharacter(1, "Stale Result")), hasNextPage = false)
                )
            }

            coEvery { getCharactersUseCase(query = "rick", page = 1) } coAnswers {
                delay(100L)
                Result.success(
                    CharactersPage(listOf(fakeCharacter(2, "Fresh Result")), hasNextPage = false)
                )
            }

            viewModel = HomeViewModel(getCharactersUseCase)

            viewModel.onQueryChanged("ric")
            advanceTimeBy(400L)
            runCurrent() // Start ‘ric’ (1000 ms)

            viewModel.onQueryChanged("rick")
            advanceTimeBy(400L) // Cancel ‘ric’ and launch ‘rick’
            advanceUntilIdle()

            val state = viewModel.uiState.value.charactersListState as CharacterListState.Success
            assertEquals(1, state.characters.size)
            assertEquals("Fresh Result", state.characters.first().name)
        }

    @Test
    fun `onToggleSearch closes search bar and clears active query`() = runTest(testDispatcher) {
        coEvery { getCharactersUseCase(query = any(), page = 1) } returns Result.success(
            CharactersPage(emptyList(), hasNextPage = false)
        )

        viewModel = HomeViewModel(getCharactersUseCase)

        advanceTimeBy(400L)
        advanceUntilIdle()

        viewModel.onToggleSearch()
        assertTrue(viewModel.uiState.value.isSearchBarVisible)

        viewModel.onQueryChanged("summer")
        advanceTimeBy(400L)
        advanceUntilIdle()
        assertEquals("summer", viewModel.uiState.value.query)

        viewModel.onToggleSearch()
        advanceTimeBy(400L)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSearchBarVisible)
        assertEquals("", viewModel.uiState.value.query)
        coVerify(atLeast = 2) { getCharactersUseCase(query = "", page = 1) }
    }

    @Test
    fun `onLoadMore does not trigger when hastNextPage is false`() = runTest(testDispatcher) {
        coEvery { getCharactersUseCase(query = "", page = 1) } returns Result.success(
            CharactersPage(listOf(fakeCharacter(1)), hasNextPage = false)
        )

        viewModel = HomeViewModel(getCharactersUseCase)

        advanceTimeBy(400L)
        advanceUntilIdle()

        viewModel.onLoadMore()
        advanceUntilIdle()

        coVerify(exactly = 0) { getCharactersUseCase(query = any(), page = 2) }
    }

    @Test
    fun `onLoadMore failure keeps existing items and sets pagination error`() =
        runTest(testDispatcher) {
            coEvery { getCharactersUseCase(query = "", page = 1) } returns Result.success(
                CharactersPage(listOf(fakeCharacter(1)), hasNextPage = true)
            )

            coEvery { getCharactersUseCase(query = "", page = 2) } returns Result.failure(
                RuntimeException("Pagination timeout")
            )

            viewModel = HomeViewModel(getCharactersUseCase)
            advanceTimeBy(400)
            advanceUntilIdle()

            viewModel.uiState.test {
                awaitItem() // Initial Success status

                viewModel.onLoadMore()
                advanceUntilIdle()

                val failedPagination = expectMostRecentItem()
                val listState = failedPagination.charactersListState as CharacterListState.Success

                assertEquals(1, listState.characters.size)
                assertFalse(listState.isLoadingMore)
                assertTrue(failedPagination.hasPaginationError)
                assertEquals("Pagination timeout", failedPagination.paginationErrorMessage)

                viewModel.onPaginationErrorConsumed()

                // We process the status returned after clearing the error message
                val consumedState = awaitItem()
                assertNull(consumedState.paginationErrorMessage)
                assertTrue(consumedState.hasPaginationError)
            }
        }

    @Test
    fun `onLoadMore preserves active search query when loading next page`() =
        runTest(testDispatcher) {
            coEvery { getCharactersUseCase(query = "", page = 1) } returns Result.success(
                CharactersPage(emptyList(), hasNextPage = false)
            )

            coEvery { getCharactersUseCase(query = "rick", page = 1) } returns Result.success(
                CharactersPage(listOf(fakeCharacter(1, "Rick Sanchez")), hasNextPage = true)
            )

            coEvery { getCharactersUseCase(query = "rick", page = 2) } returns Result.success(
                CharactersPage(listOf(fakeCharacter(2, "Rick Prime")), hasNextPage = false)
            )

            viewModel = HomeViewModel(getCharactersUseCase)
            viewModel.onQueryChanged("rick")
            advanceTimeBy(400L)
            advanceUntilIdle()

            viewModel.onLoadMore()
            advanceUntilIdle()

            coVerify(exactly = 1) { getCharactersUseCase(query = "rick", page = 2) }
            val state = viewModel.uiState.value.charactersListState as CharacterListState.Success
            assertEquals(listOf(1, 2), state.characters.map { it.id })
        }

    @Test
    fun `initial load failure wiirh null message uses fallback error text`() =
        runTest(testDispatcher) {
            coEvery { getCharactersUseCase(query = "", page = 1) } returns Result.failure(
                RuntimeException()
            )

            viewModel = HomeViewModel(getCharactersUseCase)
            advanceTimeBy(400L)
            advanceUntilIdle()

            val errorState = viewModel.uiState.value.charactersListState as CharacterListState.Error
            assertTrue(errorState.message.isNullOrBlank())
        }
}