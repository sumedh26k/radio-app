package com.example.radioapp.ViewModels

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import retrofit2.Retrofit
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(
    public val retrofit: Retrofit
) : ViewModel() {

}