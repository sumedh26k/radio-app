package com.example.radioapp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.data.repository.RadioRepository
import com.example.radioapp.player.RadioPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: RadioRepository,
    val playerManager: RadioPlayerManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun getStationsList() {
        if (_uiState.value is HomeUiState.Success) return
        
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            
            val result = repository.getHomeData()
            
            if (result.isSuccess) {
                _uiState.value = HomeUiState.Success(result.getOrDefault(com.example.radioapp.data.repository.RadioRepository.HomeData(emptyList(), emptyList(), emptyMap())))
            } else {
                _uiState.value = HomeUiState.Error(result.exceptionOrNull()?.message ?: "An unknown error occurred")
            }
        }
    }
}