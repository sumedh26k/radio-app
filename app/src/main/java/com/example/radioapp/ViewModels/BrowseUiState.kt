package com.example.radioapp.ViewModels

import com.example.radioapp.data.models.RadioStation

sealed class BrowseUiState {
    object LoadingGenres : BrowseUiState()
    data class GenresLoaded(val genres: List<String>) : BrowseUiState()
    object Searching : BrowseUiState()
    data class SearchResults(val stations: List<RadioStation>) : BrowseUiState()
    data class Error(val message: String) : BrowseUiState()
}
