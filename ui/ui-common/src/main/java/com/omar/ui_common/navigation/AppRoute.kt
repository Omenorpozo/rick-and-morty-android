package com.omar.ui_common.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {

    @Serializable
    data object Home : AppRoute

    @Serializable
    data class CharacterDetail(
        val characterId: Int
    ) : AppRoute
}