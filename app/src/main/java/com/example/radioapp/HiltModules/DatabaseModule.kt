package com.example.radioapp.HiltModules

import android.content.Context
import androidx.room.Room
import com.example.radioapp.data.local.FavoriteStationDao
import com.example.radioapp.data.local.RadioDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideRadioDatabase(@ApplicationContext context: Context): RadioDatabase {
        return Room.databaseBuilder(
            context,
            RadioDatabase::class.java,
            "radio_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideFavoriteStationDao(database: RadioDatabase): FavoriteStationDao {
        return database.favoriteStationDao()
    }
}
