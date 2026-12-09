package com.omar.ui_home.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omar.ui_common.components.AppTopbar
import com.omar.ui_common.components.EmptyContent
import com.omar.ui_common.components.ErrorContent
import com.omar.ui_common.components.FullScreenLoading
import com.omar.ui_common.components.PaginationLoadingItem
import com.omar.ui_common.resource.AppStrings
import com.omar.ui_common.theme.AppSpacing
import com.omar.ui_home.components.CharacterCard
import com.omar.ui_home.model.CharacterListState
import com.omar.ui_home.model.HomeUiState
import com.omar.ui_home.viewmodel.HomeViewModel

@Composable
fun HomeRoute(
    onCharacterClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onQueryChanged = viewModel::onQueryChanged,
        onToggleSearch = viewModel::onToggleSearch,
        onRetry = viewModel::onRetry,
        onLoadMore = viewModel::onLoadMore,
        onPaginationErrorConsumed = viewModel::onPaginationErrorConsumed,
        onCharacterClick = onCharacterClick
    )
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    uiState: HomeUiState,
    onQueryChanged: (String) -> Unit,
    onToggleSearch: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onPaginationErrorConsumed: () -> Unit,
    onCharacterClick: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    val snackBarHostState = remember { SnackbarHostState() }
    val currentUiState by rememberUpdatedState(uiState)

    LaunchedEffect(uiState.paginationErrorMessage) {
        val errorMsg = uiState.paginationErrorMessage
        if (errorMsg != null) {
            snackBarHostState.showSnackbar(errorMsg)
            onPaginationErrorConsumed()
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val successState = currentUiState.charactersListState as? CharacterListState.Success

            if (successState == null ||
                !successState.hasNextPage ||
                successState.isLoadingMore ||
                currentUiState.hasPaginationError
            ) {
                false
            } else {
                val layoutInfo = listState.layoutInfo
                val totalItems = layoutInfo.totalItemsCount
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                totalItems > 0 && lastVisibleIndex >= totalItems - 3
            }
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onLoadMore()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        topBar = {
            Column {
                AppTopbar(
                    title = AppStrings.HOME_TITLE,
                    actions = {
                        IconButton(onClick = onToggleSearch) {
                            Icon(
                                imageVector = if (uiState.isSearchBarVisible) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = if (uiState.isSearchBarVisible) AppStrings.SEARCH_CLOSE else AppStrings.SEARCH_OPEN
                            )
                        }
                    }
                )

                if (uiState.isSearchBarVisible) {
                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = onQueryChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = AppSpacing.large,
                                vertical = AppSpacing.small
                            ),
                        placeholder = { Text(AppStrings.SEARCH_PLACEHOLDER) },
                        shape = RoundedCornerShape(AppSpacing.medium),
                        singleLine = true
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val listUiState = uiState.charactersListState) {
                is CharacterListState.Loading -> {
                    FullScreenLoading()
                }

                is CharacterListState.Error -> {
                    ErrorContent(
                        message = listUiState.message,
                        onRetry = onRetry
                    )
                }

                is CharacterListState.Success -> {
                    if (listUiState.characters.isEmpty()) {
                        EmptyContent(
                            message = if (uiState.query.isBlank()) {
                                AppStrings.EMPTY_CHARACTERS
                            } else {
                                AppStrings.emptySearchResult(uiState.query)
                            }
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = AppSpacing.large,
                                end = AppSpacing.large,
                                top = AppSpacing.large,
                                bottom = AppSpacing.extraLarge
                            ),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.medium)
                        ) {
                            itemsIndexed(
                                items = listUiState.characters,
                                key = { _, character -> character.id }
                            ) { _, character ->
                                CharacterCard(
                                    character = character,
                                    onClick = onCharacterClick
                                )
                            }

                            if (listUiState.isLoadingMore) {
                                item(key = "pagination_loading") {
                                    PaginationLoadingItem()
                                }
                            } else if (uiState.hasPaginationError) {
                                item(key = "pagination_retry") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = AppSpacing.large),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Button(onClick = onLoadMore) {
                                            Text(AppStrings.RETRY)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}