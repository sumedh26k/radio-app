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
    data class Success(val genre: String, val stations: List<RadioStation>) : GenreDetailUiState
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

    init {
        loadGenreStations()
    }

    private fun loadGenreStations() {
        viewModelScope.launch {
            _uiState.value = GenreDetailUiState.Loading
            
            // Re-fetch home data (which is cached) to get the genre's stations
            val result = repository.getHomeData()
            if (result.isSuccess) {
                val homeData = result.getOrDefault(com.example.radioapp.data.repository.RadioRepository.HomeData(emptyList(), emptyList(), emptyMap()))
                val stations = homeData.genres[genre] ?: emptyList()
                
                if (stations.isNotEmpty()) {
                    _uiState.value = GenreDetailUiState.Success(genre, stations)
                } else {
                    _uiState.value = GenreDetailUiState.Error("No stations found for genre: $genre")
                }
            } else {
                _uiState.value = GenreDetailUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }
}
