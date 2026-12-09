package com.omar.ui_home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omar.domain_characters.usecase.GetCharactersUseCase
import com.omar.ui_home.model.CharacterListState
import com.omar.ui_home.model.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCharacters: GetCharactersUseCase
) : ViewModel() {

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
        const val INITIAL_PAGE = 1
        const val MIN_LOAD_MORE_INTERVAL_MS = 600L
        const val MIN_PAGINATION_LOADER_MS = 350L
    }

    private data class LoadRequest(
        val query: String, val page: Int, val isLoadMore: Boolean
    )

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private val requestFlow = MutableSharedFlow<LoadRequest>(extraBufferCapacity = 1)
    private var lastRequestedPage: Int = INITIAL_PAGE
    private var lastLoadMoreTimestampMs: Long = 0L

    init {
        observeSearchQuery()
        observeRequest()
    }

    @OptIn(FlowPreview::class)
    private fun observeSearchQuery() {
        queryFlow.map { it.trim() }.debounce(SEARCH_DEBOUNCE_MS).distinctUntilChanged()
            .onEach { normalizedQuery ->
                lastRequestedPage = INITIAL_PAGE
                requestFlow.tryEmit(
                    LoadRequest(
                        query = normalizedQuery, page = INITIAL_PAGE, isLoadMore = false
                    )
                )
            }.launchIn(viewModelScope)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeRequest() {
        requestFlow.flatMapLatest { request ->
            _uiState.update { current ->
                val updateListState = if (request.isLoadMore) {
                    (current.charactersListState as? CharacterListState.Success)?.copy(
                        isLoadingMore = true
                    ) ?: current.charactersListState
                } else {
                    CharacterListState.Loading
                }

                current.copy(
                    paginationErrorMessage = null,
                    hasPaginationError = false,
                    charactersListState = updateListState
                )
            }

            flow {
                val startTime = System.currentTimeMillis()
                val result = getCharacters(query = request.query, page = request.page)

                if (request.isLoadMore) {
                    val elapsed = System.currentTimeMillis() - startTime
                    if (elapsed < MIN_PAGINATION_LOADER_MS) {
                        delay(MIN_PAGINATION_LOADER_MS - elapsed)
                    }
                }

                emit(request to result)
            }
        }.onEach { (request, result) ->
            result.onSuccess { pageData ->
                _uiState.update { current ->
                    if (request.isLoadMore) {
                        val successState =
                            current.charactersListState as? CharacterListState.Success
                                ?: return@update current

                        current.copy(
                            paginationErrorMessage = null,
                            hasPaginationError = false,
                            charactersListState = successState.copy(
                                characters = (successState.characters + pageData.characters).distinctBy { it.id },
                                currentPage = request.page,
                                isLoadingMore = false,
                                hasNextPage = pageData.hasNextPage
                            )
                        )
                    } else {
                        current.copy(
                            paginationErrorMessage = null,
                            hasPaginationError = false,
                            charactersListState = CharacterListState.Success(
                                characters = pageData.characters,
                                currentPage = INITIAL_PAGE,
                                isLoadingMore = false,
                                hasNextPage = pageData.hasNextPage
                            )
                        )
                    }
                }
            }.onFailure { error ->
                _uiState.update { current ->
                    if (request.isLoadMore) {
                        val successState =
                            current.charactersListState as? CharacterListState.Success
                                ?: return@update current

                        lastRequestedPage = successState.currentPage
                        lastLoadMoreTimestampMs = 0L

                        current.copy(
                            paginationErrorMessage = error.message,
                            hasPaginationError = true,
                            charactersListState = successState.copy(isLoadingMore = false)
                        )
                    } else {
                        current.copy(
                            paginationErrorMessage = null,
                            hasPaginationError = false,
                            charactersListState = CharacterListState.Error(error.message)
                        )
                    }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun onQueryChanged(newQuery: String) {
        _uiState.update { current -> current.copy(query = newQuery) }
        queryFlow.value = newQuery
    }

    fun onToggleSearch() {
        _uiState.update { current ->
            val nextVisible = !current.isSearchBarVisible
            if (!nextVisible && current.query.isNotEmpty()) {
                queryFlow.value = ""
                current.copy(isSearchBarVisible = false, query = "")
            } else {
                current.copy(isSearchBarVisible = nextVisible)
            }
        }
    }

    fun onRetry() {
        lastRequestedPage = INITIAL_PAGE
        requestFlow.tryEmit(
            LoadRequest(
                query = _uiState.value.query.trim(), page = INITIAL_PAGE, isLoadMore = false
            )
        )
    }

    fun onLoadMore() {
        val currentSuccess =
            _uiState.value.charactersListState as? CharacterListState.Success ?: return
        val nextPage = currentSuccess.currentPage + 1
        val now = System.currentTimeMillis()

        if (
            currentSuccess.isLoadingMore ||
            !currentSuccess.hasNextPage ||
            nextPage <= lastRequestedPage ||
            (now - lastLoadMoreTimestampMs) < MIN_LOAD_MORE_INTERVAL_MS
        ) return

        lastLoadMoreTimestampMs = now
        lastRequestedPage = nextPage
        _uiState.update { it.copy(paginationErrorMessage = null, hasPaginationError = false) }
        requestFlow.tryEmit(
            LoadRequest(
                query = _uiState.value.query.trim(),
                page = nextPage,
                isLoadMore = true
            )
        )
    }

    fun onPaginationErrorConsumed() {
        _uiState.update { current ->
            current.copy(paginationErrorMessage = null)
        }
    }
}