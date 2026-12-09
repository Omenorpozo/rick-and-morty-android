package com.omar.ui_home.model

import com.omar.domain_characters.model.CharacterDomainModel

data class HomeUiState(
    val query: String = "",
    val isSearchBarVisible: Boolean = false,
    val paginationErrorMessage: String? = null,
    val hasPaginationError: Boolean = false,
    val charactersListState: CharacterListState = CharacterListState.Loading
)

sealed interface CharacterListState {
    data object Loading : CharacterListState
    data class Error(val message: String? = null) : CharacterListState
    data class Success(
        val characters: List<CharacterDomainModel>,
        val currentPage: Int = 1,
        val isLoadingMore: Boolean = false,
        val hasNextPage: Boolean = false
    ) : CharacterListState
}