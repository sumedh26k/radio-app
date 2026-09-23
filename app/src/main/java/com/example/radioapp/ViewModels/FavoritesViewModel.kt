package com.example.radioapp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.data.models.RadioStation
import com.example.radioapp.data.repository.FavoritesRepository
import com.example.radioapp.player.RadioPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
    val playerManager: RadioPlayerManager
) : ViewModel() {

    val favoriteStations: StateFlow<List<RadioStation>> = favoritesRepository.getAllFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun isFavorite(uuid: String): StateFlow<Boolean> {
        return favoritesRepository.isFavorite(uuid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = false
            )
    }

    fun toggleFavorite(station: RadioStation, isCurrentlyFavorite: Boolean) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(station, isCurrentlyFavorite)
        }
    }
}
