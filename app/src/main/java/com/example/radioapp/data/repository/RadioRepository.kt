package com.example.radioapp.data.repository

import com.example.radioapp.data.models.RadioStation
import com.example.radioapp.data.remote.RadioBrowserApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RadioRepository @Inject constructor(
    private val api: RadioBrowserApi
) {
data class HomeData(
    val hottest: List<RadioStation>,
    val mostVoted: List<RadioStation>,
    val genres: Map<String, List<RadioStation>>
)

    private var cachedHomeData: HomeData? = null

    suspend fun getHomeData(): Result<HomeData> = withContext(Dispatchers.IO) {
        if (cachedHomeData != null) {
            return@withContext Result.success(cachedHomeData!!)
        }

        try {
            // Fetch top 500 stations for India (default order is votes)
            val indiaStations = api.getStationsByCountry("India", limit = 500)
            
            // Hottest stations (ordered by clickcount)
            val hottestStations = api.getStationsByCountry("India", limit = 20, order = "clickcount")
            
            // Most Voted stations (first 20 of indiaStations)
            val mostVotedStations = indiaStations.take(20)

            // Extract all valid tags, split by comma, clean up and filter out 'added by shivam'
            val allTags = indiaStations.flatMap { station ->
                station.tags?.split(",")
                    ?.map { it.trim().lowercase() }
                    ?.filter { it.isNotEmpty() && it != "added by shivam" }
                    ?: emptyList()
            }

            // Count frequencies and get top 10 tags
            val top10Tags = allTags.groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(10)
                .map { it.key }

            // Group stations by these top 10 tags
            val genreResults = mutableMapOf<String, List<RadioStation>>()
            for (tag in top10Tags) {
                val stationsForTag = indiaStations.filter { station ->
                    station.tags?.split(",")
                        ?.map { it.trim().lowercase() }
                        ?.contains(tag) == true
                }.take(30) // Take top 30 for each genre

                if (stationsForTag.isNotEmpty()) {
                    genreResults[tag] = stationsForTag
                }
            }
            
            val homeData = HomeData(hottestStations, mostVotedStations, genreResults)
            cachedHomeData = homeData
            
            Result.success(homeData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGenres(): Result<List<String>> = withContext(Dispatchers.IO) {
        val result = getHomeData()
        if (result.isSuccess) {
            Result.success(result.getOrDefault(HomeData(emptyList(), emptyList(), emptyMap())).genres.keys.toList())
        } else {
            Result.failure(result.exceptionOrNull() ?: Exception("Unknown error"))
        }
    }

    suspend fun searchStations(query: String): Result<List<RadioStation>> = withContext(Dispatchers.IO) {
        try {
            val stations = api.searchStations(name = query)
            Result.success(stations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStationsByGenrePaginated(genre: String, offset: Int, limit: Int): Result<List<RadioStation>> = withContext(Dispatchers.IO) {
        try {
            val stations = api.searchStations(tag = genre, name = "", offset = offset, limit = limit)
            Result.success(stations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
