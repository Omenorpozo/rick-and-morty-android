package com.omar.ui_detail.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import app.cash.turbine.test
import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.usecase.GetCharacterDetailUseCase
import com.omar.testing.MainDispatcherRule
import com.omar.ui_common.navigation.AppRoute
import com.omar.ui_detail.model.CharacterDetailUiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var getCharacterDetailUseCase: GetCharacterDetailUseCase

    @Before
    fun setUp() {
        savedStateHandle = mockk(relaxed = true)
        getCharacterDetailUseCase = mockk()

        mockkStatic("androidx.navigation.SavedStateHandleKt")
        every { savedStateHandle.toRoute<AppRoute.CharacterDetail>() } returns
                AppRoute.CharacterDetail(characterId = 1)
    }

    @After
    fun tearDown() {
        unmockkStatic("androidx.navigation.SavedStateHandleKt")
    }

    @Test
    fun `initial load emits Loading then Success with character detail`() =
        runTest(testDispatcher) {
            val character = mockk<CharacterDomainModel>(relaxed = true) {
                every { id } returns 1
                every { name } returns "Rick Sanchez"
            }

            coEvery {
                getCharacterDetailUseCase(characterId = 1, forceRefresh = false)
            } returns Result.success(character)

            val viewModel = DetailViewModel(
                savedStateHandle = savedStateHandle,
                getCharacterDetailUseCase = getCharacterDetailUseCase
            )

            viewModel.uiState.test {
                assertEquals(CharacterDetailUiState.Loading, awaitItem())

                advanceUntilIdle()

                val successState = awaitItem() as CharacterDetailUiState.Success
                assertEquals(character, successState.character)
                coVerify(exactly = 1) {
                    getCharacterDetailUseCase(
                        characterId = 1,
                        forceRefresh = false
                    )
                }
            }
        }

    @Test
    fun `initial load failures emits Error with exception message`() = runTest(testDispatcher) {
        coEvery {
            getCharacterDetailUseCase(
                characterId = 1,
                forceRefresh = false
            )
        } returns Result.failure(
            RuntimeException("Character not found")
        )

        val viewModel = DetailViewModel(
            savedStateHandle = savedStateHandle,
            getCharacterDetailUseCase = getCharacterDetailUseCase
        )

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState.Loading, awaitItem())

            advanceUntilIdle()

            val errorState = awaitItem() as CharacterDetailUiState.Error
            assertEquals("Character not found", errorState.message)
        }
    }

    @Test
    fun `initial load failure with null message uses fallback string`() = runTest(testDispatcher) {
        coEvery {
            getCharacterDetailUseCase(
                characterId = 1,
                forceRefresh = false
            )
        } returns Result.failure(
            RuntimeException()
        )

        val viewModel = DetailViewModel(
            savedStateHandle = savedStateHandle,
            getCharacterDetailUseCase = getCharacterDetailUseCase
        )

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState.Loading, awaitItem())

            advanceUntilIdle()

            val errorState = awaitItem() as CharacterDetailUiState.Error
            assertFalse(errorState.message.isNullOrBlank())
        }
    }

    @Test
    fun `onRetry calls use case with forceRefresh true and updates state`() =
        runTest(testDispatcher) {
            val initialCharacter = mockk<CharacterDomainModel>(relaxed = true) {
                every { name } returns "Old Rick"
            }

            val refreshCharacter = mockk<CharacterDomainModel>(relaxed = true) {
                every { name } returns "Refresh Rick"
            }

            coEvery {
                getCharacterDetailUseCase(
                    characterId = 1,
                    forceRefresh = false
                )
            } returns Result.success(
                initialCharacter
            )

            coEvery {
                getCharacterDetailUseCase(
                    characterId = 1,
                    forceRefresh = true
                )
            } returns Result.success(
                refreshCharacter
            )

            val viewModel = DetailViewModel(
                savedStateHandle = savedStateHandle,
                getCharacterDetailUseCase = getCharacterDetailUseCase
            )

            advanceUntilIdle()

            viewModel.uiState.test {
                val firstSuccess = awaitItem() as CharacterDetailUiState.Success
                assertEquals(initialCharacter, firstSuccess.character)

                viewModel.onRetry()
                assertEquals(CharacterDetailUiState.Loading, awaitItem())

                advanceUntilIdle()

                val secondSuccess = awaitItem() as CharacterDetailUiState.Success
                assertEquals(refreshCharacter, secondSuccess.character)

                coVerify(exactly = 1) {
                    getCharacterDetailUseCase(
                        characterId = 1,
                        forceRefresh = true
                    )
                }
            }
        }
}