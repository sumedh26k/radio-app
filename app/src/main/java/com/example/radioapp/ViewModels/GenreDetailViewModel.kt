package com.example.radioapp.ViewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.data.models.RadioStation
import com.example.radioapp.data.repository.RadioRepository
import com.example.radioapp.player.RadioPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface GenreDetailUiState {
    data object Loading : GenreDetailUiState
    data class Success(val genre: String, val stations: List<RadioStation>, val isLoadingMore: Boolean, val hasMore: Boolean) : GenreDetailUiState
    data class Error(val message: String) : GenreDetailUiState
}

@HiltViewModel
class GenreDetailViewModel @Inject constructor(
    private val repository: RadioRepository,
    val playerManager: RadioPlayerManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val genre: String = savedStateHandle.get<String>("genre") ?: ""

    private val _uiState = MutableStateFlow<GenreDetailUiState>(GenreDetailUiState.Loading)
    val uiState: StateFlow<GenreDetailUiState> = _uiState.asStateFlow()
    
    private val PAGE_SIZE = 30
    private var currentOffset = 0
    private var isFetching = false

    init {
        loadInitialStations()
    }

    private fun loadInitialStations() {
        viewModelScope.launch {
            _uiState.value = GenreDetailUiState.Loading
            isFetching = true
            val result = repository.getStationsByGenrePaginated(genre, offset = currentOffset, limit = PAGE_SIZE)
            isFetching = false
            
            if (result.isSuccess) {
                val stations = result.getOrDefault(emptyList())
                _uiState.value = GenreDetailUiState.Success(
                    genre = genre,
                    stations = stations,
                    isLoadingMore = false,
                    hasMore = stations.size == PAGE_SIZE
                )
            } else {
                _uiState.value = GenreDetailUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }
    
    fun loadMoreStations() {
        val currentState = _uiState.value
        if (currentState !is GenreDetailUiState.Success || isFetching || !currentState.hasMore) return
        
        viewModelScope.launch {
            isFetching = true
            _uiState.value = currentState.copy(isLoadingMore = true)
            
            currentOffset += PAGE_SIZE
            val result = repository.getStationsByGenrePaginated(genre, offset = currentOffset, limit = PAGE_SIZE)
            
            isFetching = false
            if (result.isSuccess) {
                val newStations = result.getOrDefault(emptyList())
                _uiState.value = currentState.copy(
                    stations = currentState.stations + newStations,
                    isLoadingMore = false,
                    hasMore = newStations.size == PAGE_SIZE
                )
            } else {
                // Keep the current items but stop loading more
                _uiState.value = currentState.copy(isLoadingMore = false, hasMore = false)
            }
        }
    }
}
