package com.example.radioapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.radioapp.data.models.RadioStation

@Entity(tableName = "favorite_stations")
data class FavoriteStationEntity(
    @PrimaryKey
    val stationuuid: String,
    val name: String,
    val urlResolved: String,
    val favicon: String,
    val tags: String
)

fun FavoriteStationEntity.toRadioStation(): RadioStation {
    return RadioStation(
        stationuuid = stationuuid,
        name = name,
        url_resolved = urlResolved,
        favicon = favicon,
        tags = tags,
        // Provide empty or default values for other fields since they are not critical for playback
        url = "",
        homepage = "",
        country = "",
        countrycode = "",
        state = "",
        language = "",
        languagecodes = "",
        votes = 0,
        lastchangetime = "",
        codec = "",
        bitrate = 0,
        hls = 0,
        lastcheckok = 0,
        lastchecktime = "",
        lastcheckoktime = "",
        lastlocalchecktime = "",
        clicktimestamp = "",
        clickcount = 0,
        clicktrend = 0,
        ssl_error = 0,
        geo_lat = null,
        geo_long = null,
        has_extended_info = false
    )
}

fun RadioStation.toFavoriteEntity(): FavoriteStationEntity {
    return FavoriteStationEntity(
        stationuuid = this.stationuuid ?: this.url_resolved ?: this.url ?: "",
        name = this.name ?: "Unknown",
        urlResolved = this.url_resolved ?: "",
        favicon = this.favicon ?: "",
        tags = this.tags ?: ""
    )
}
