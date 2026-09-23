package com.example.radioapp.data.remote

import com.example.radioapp.data.models.RadioStation
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RadioBrowserApi {

    @GET("json/stations/bycountry/{country}")
    suspend fun getStationsByCountry(
        @Path("country") country: String,
        @Query("limit") limit: Int = 500,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("hidebroken") hideBroken: Boolean = true
    ): List<RadioStation>

    @GET("json/stations/bytag/{tag}")
    suspend fun getTopStationsByTag(
        @Path("tag") tag: String,
        @Query("limit") limit: Int = 30,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("hidebroken") hideBroken: Boolean = true
    ): List<RadioStation>

    @GET("json/tags")
    suspend fun getTags(
        @Query("order") order: String = "stationcount",
        @Query("reverse") reverse: Boolean = true,
        @Query("limit") limit: Int = 10
    ): List<com.example.radioapp.data.models.Tag>
    
    @GET("json/stations/search")
    suspend fun searchStations(
        @Query("name") name: String = "",
        @Query("tag") tag: String? = null,
        @Query("country") country: String = "India",
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("hidebroken") hideBroken: Boolean = true
    ): List<RadioStation>
}