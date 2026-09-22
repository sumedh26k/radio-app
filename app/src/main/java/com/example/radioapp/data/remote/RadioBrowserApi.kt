package com.example.radioapp.data.remote

import com.example.radioapp.data.models.RadioStation
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RadioBrowserApi {

    @GET("json/stations/bycountry/{country}")
    suspend fun getStationsByCountry(
        @Path("country") country: String,
        @Query("hidebroken") hideBroken: Boolean
    ): List<RadioStation>
}