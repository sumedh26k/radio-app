package com.example.radioapp.data.repository

import com.example.radioapp.data.local.FavoriteStationDao
import com.example.radioapp.data.local.toFavoriteEntity
import com.example.radioapp.data.local.toRadioStation
import com.example.radioapp.data.models.RadioStation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepository @Inject constructor(
    private val favoriteStationDao: FavoriteStationDao
) {
    fun getAllFavorites(): Flow<List<RadioStation>> {
        return favoriteStationDao.getAllFavorites().map { entities ->
            entities.map { it.toRadioStation() }
        }
    }

    fun isFavorite(uuid: String): Flow<Boolean> {
        return favoriteStationDao.isFavorite(uuid).map { it > 0 }
    }

    suspend fun toggleFavorite(station: RadioStation, isCurrentlyFavorite: Boolean) {
        withContext(Dispatchers.IO) {
            if (isCurrentlyFavorite) {
                favoriteStationDao.deleteFavorite(station.toFavoriteEntity())
            } else {
                favoriteStationDao.insertFavorite(station.toFavoriteEntity())
            }
        }
    }
}
