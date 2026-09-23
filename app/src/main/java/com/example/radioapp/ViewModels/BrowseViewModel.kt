package com.example.radioapp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.data.repository.RadioRepository
import com.example.radioapp.player.RadioPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val repository: RadioRepository,
    val playerManager: RadioPlayerManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<BrowseUiState>(BrowseUiState.LoadingGenres)
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var searchJob: Job? = null
    
    private var cachedGenres: List<String> = emptyList()

    init {
        loadGenres()
    }

    private fun loadGenres() {
        viewModelScope.launch {
            _uiState.value = BrowseUiState.LoadingGenres
            val result = repository.getGenres()
            if (result.isSuccess) {
                cachedGenres = result.getOrDefault(emptyList())
                _uiState.value = BrowseUiState.GenresLoaded(cachedGenres)
            } else {
                _uiState.value = BrowseUiState.Error(result.exceptionOrNull()?.message ?: "Failed to load genres")
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()

        if (query.isBlank()) {
            _uiState.value = BrowseUiState.GenresLoaded(cachedGenres)
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.value = BrowseUiState.Searching
            delay(500) // Debounce search
            val result = repository.searchStations(query)
            if (result.isSuccess) {
                _uiState.value = BrowseUiState.SearchResults(result.getOrDefault(emptyList()))
            } else {
                _uiState.value = BrowseUiState.Error(result.exceptionOrNull()?.message ?: "Failed to search stations")
            }
        }
    }
    
    fun onGenreClicked(genre: String) {
        onSearchQueryChanged(genre)
    }
}
