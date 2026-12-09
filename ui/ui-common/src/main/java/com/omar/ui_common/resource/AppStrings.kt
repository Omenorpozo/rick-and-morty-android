package com.omar.ui_common.resource

object AppStrings {
    // Common
    const val BACK = "Back"
    const val RETRY = "Retry"
    const val GENERIC_ERROR = "An unexpected error has occurred"

    // Home
    const val HOME_TITLE = "Rick & Morty"
    const val SEARCH_OPEN = "Search"
    const val SEARCH_CLOSE = "Close search"
    const val SEARCH_PLACEHOLDER = "Search for a character..."
    const val EMPTY_CHARACTERS = "No characters available"
    const val TRY_UPLOAD_IMAGE = "Try uploading the image again"
    fun emptySearchResult(query: String) = "No characters found for \"$query\""

    // Detail
    const val DETAIL_TITLE = "Character details"
    const val DETAIL_LOAD_ERROR = "Could not load character details"
    const val LABEL_STATUS = "Status"
    const val LABEL_SPECIES = "Species"
    const val LABEL_ORIGIN = "Origin"
    const val LABEL_LOCATION = "Location"
}