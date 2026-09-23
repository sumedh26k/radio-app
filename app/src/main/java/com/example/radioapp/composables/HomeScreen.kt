package com.example.radioapp.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.radioapp.ViewModels.HomeUiState
import com.example.radioapp.ViewModels.HomeViewModel
import com.example.radioapp.data.models.RadioStation

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    favoritesViewModel: com.example.radioapp.ViewModels.FavoritesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentStation by viewModel.playerManager.currentStation.collectAsStateWithLifecycle()
    val isPlaying by viewModel.playerManager.isPlaying.collectAsStateWithLifecycle()
    val hasNext by viewModel.playerManager.hasNext.collectAsStateWithLifecycle()
    val hasPrevious by viewModel.playerManager.hasPrevious.collectAsStateWithLifecycle()

    val isFavorite by androidx.compose.runtime.produceState(initialValue = false, currentStation) {
        if (currentStation != null) {
            val uuid = currentStation!!.stationuuid ?: currentStation!!.url_resolved ?: currentStation!!.url ?: ""
            favoritesViewModel.isFavorite(uuid).collect {
                value = it
            }
        } else {
            value = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getStationsList()
    }

    val listState = rememberLazyListState()
    val isAtTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        userScrollEnabled = false
                    ) {
                        item { HeaderPlaceholder() }
                        items(4) { GenreRowPlaceholder() }
                    }
                }
                
                is HomeUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = listState
                    ) {
                        item {
                            val totalStations = state.homeData.genres.values.sumOf { it.size } + state.homeData.hottest.size + state.homeData.mostVoted.size
                            Header(totalStations = totalStations)
                        }

                        if (state.homeData.hottest.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Hottest Stations",
                                    color = MaterialTheme.colorScheme.onBackground,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                                )
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                                ) {
                                    item { Spacer(modifier = Modifier.width(24.dp)) }
                                    items(state.homeData.hottest) { station ->
                                        Box(modifier = Modifier.clickable {
                                            android.util.Log.d("HomeScreen", "Clicked hottest station: ${station.name}")
                                            viewModel.playerManager.playStation(station)
                                        }) {
                                            HottestStationItem(station = station)
                                        }
                                    }
                                    item { Spacer(modifier = Modifier.width(8.dp)) }
                                }
                            }
                        }

                        if (state.homeData.mostVoted.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Most Voted",
                                    color = MaterialTheme.colorScheme.onBackground,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                                )
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                                ) {
                                    item { Spacer(modifier = Modifier.width(24.dp)) }
                                    items(state.homeData.mostVoted) { station ->
                                        Box(modifier = Modifier.clickable {
                                            android.util.Log.d("HomeScreen", "Clicked most voted station: ${station.name}")
                                            viewModel.playerManager.playStation(station)
                                        }) {
                                            StationItem(station = station)
                                        }
                                    }
                                    item { Spacer(modifier = Modifier.width(8.dp)) }
                                }
                            }
                        }

                        state.homeData.genres.forEach { (genre, stations) ->
                            if (stations.isNotEmpty()) {
                                item {
                                    Text(
                                        text = genre.replaceFirstChar { it.uppercase() },
                                        color = MaterialTheme.colorScheme.onBackground,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                                    )
                                    
                                    LazyRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 24.dp)
                                    ) {
                                        item { Spacer(modifier = Modifier.width(24.dp)) }
                                        items(stations) { station ->
                                            Box(modifier = Modifier.clickable {
                                                android.util.Log.d("HomeScreen", "Clicked station: ${station.name}")
                                                viewModel.playerManager.playStation(station)
                                            }) {
                                                StationItem(station = station)
                                            }
                                        }
                                        item { Spacer(modifier = Modifier.width(8.dp)) }
                                    }
                                }
                            }
                        }
                    }

                    if (!isAtTop) {
                        SmallStickyHeader()
                    }
                }
                
                is HomeUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Text(
                            text = "Error: ${state.message}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.getStationsList() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            
            // End of inner Box
            }

            // Still inside outer Box (which has BoxScope)
            if (currentStation != null) {
                ExpandablePlayer(
                    station = currentStation!!,
                    isPlaying = isPlaying,
                    onPlayPause = { viewModel.playerManager.playPause() },
                    onNext = { viewModel.playerManager.skipToNext() },
                    onPrevious = { viewModel.playerManager.skipToPrevious() },
                    hasNext = hasNext,
                    hasPrevious = hasPrevious,
                    isQueueActive = viewModel.playerManager.isQueueActive.collectAsStateWithLifecycle().value,
                    isFavorite = isFavorite,
                    onToggleFavorite = { favoritesViewModel.toggleFavorite(currentStation!!, isFavorite) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        } // End of outer Box
    } // End of Scaffold content lambda
} // End of HomeScreen


@Composable
fun Header(totalStations: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Text(
            text = "Radio Stations",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$totalStations stations available",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun SmallStickyHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Radio Stations",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
fun HeaderPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Box(
            modifier = Modifier
                .width(200.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .shimmer()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer()
        )
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun GenreRowPlaceholder() {
    Column {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .width(100.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Spacer(modifier = Modifier.width(24.dp))
            repeat(3) {
                Column(
                    modifier = Modifier
                        .width(130.dp)
                        .padding(end = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(114.dp)
                            .height(114.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .shimmer()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer()
                    )
                }
            }
        }
    }
}
