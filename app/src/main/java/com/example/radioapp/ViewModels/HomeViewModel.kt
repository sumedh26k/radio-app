package com.example.radioapp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.data.models.RadioStation
import com.example.radioapp.data.remote.RadioBrowserApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val api: RadioBrowserApi
) : ViewModel() {

    private val _stations = MutableStateFlow<List<RadioStation>>(emptyList())

    val stations: StateFlow<List<RadioStation>> = _stations.asStateFlow()

    fun getStationsList() {
        viewModelScope.launch {
            _stations.value = api.getStationsByCountry("India", hideBroken = true)
        }
    }
}