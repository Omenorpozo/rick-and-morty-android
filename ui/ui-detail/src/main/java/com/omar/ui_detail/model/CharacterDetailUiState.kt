package com.omar.ui_detail.model

import com.omar.domain_characters.model.CharacterDomainModel

sealed interface CharacterDetailUiState {
    data object Loading : CharacterDetailUiState
    data class Success(val character: CharacterDomainModel) : CharacterDetailUiState
    data class Error(val message: String) : CharacterDetailUiState
}