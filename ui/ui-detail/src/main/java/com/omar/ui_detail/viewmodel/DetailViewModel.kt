package com.omar.ui_detail.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.omar.domain_characters.usecase.GetCharacterDetailUseCase
import com.omar.ui_common.navigation.AppRoute
import com.omar.ui_common.resource.AppStrings
import com.omar.ui_detail.model.CharacterDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCharacterDetailUseCase: GetCharacterDetailUseCase
) : ViewModel() {

    private val characterId: Int = savedStateHandle.toRoute<AppRoute.CharacterDetail>().characterId

    private val _uiState = MutableStateFlow<CharacterDetailUiState>(CharacterDetailUiState.Loading)
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()

    init {
        loadCharacterDetail()
    }

    fun onRetry() {
        loadCharacterDetail(forceRefresh = true)
    }

    private fun loadCharacterDetail(
        forceRefresh: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update { CharacterDetailUiState.Loading }
            getCharacterDetailUseCase(
                characterId = characterId,
                forceRefresh = forceRefresh
            )
                .onSuccess { character ->
                    _uiState.update { CharacterDetailUiState.Success(character = character) }
                }
                .onFailure { error ->
                    _uiState.update {
                        CharacterDetailUiState.Error(
                            error.message ?: AppStrings.DETAIL_LOAD_ERROR
                        )
                    }
                }
        }
    }
}