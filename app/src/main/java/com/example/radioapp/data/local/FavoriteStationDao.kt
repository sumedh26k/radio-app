package com.example.radioapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
abstract class FavoriteStationDao {

    @Query("SELECT * FROM favorite_stations")
    abstract fun getAllFavorites(): Flow<List<FavoriteStationEntity>>

    @Query("SELECT COUNT(*) FROM favorite_stations WHERE stationuuid = :uuid")
    abstract fun isFavorite(uuid: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insertFavorite(station: FavoriteStationEntity)

    @Delete
    abstract fun deleteFavorite(station: FavoriteStationEntity)
    
    open fun deleteFavoriteByUuid(uuid: String) {
        deleteFavorite(FavoriteStationEntity(uuid, "", "", "", ""))
    }
}
