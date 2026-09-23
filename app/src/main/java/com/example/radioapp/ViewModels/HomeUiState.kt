package com.example.radioapp.ViewModels

import com.example.radioapp.data.models.RadioStation

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val homeData: com.example.radioapp.data.repository.RadioRepository.HomeData) : HomeUiState
    data class Error(val message: String) : HomeUiState
}
