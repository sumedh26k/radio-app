package com.example.radioapp.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.ViewModels.GenreDetailUiState
import com.example.radioapp.ViewModels.GenreDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: GenreDetailViewModel = hiltViewModel(),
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    val titleText = if (uiState is GenreDetailUiState.Success) {
                        (uiState as GenreDetailUiState.Success).genre.replaceFirstChar { it.uppercase() }
                    } else {
                        "Genre Details"
                    }
                    Text(titleText, fontWeight = FontWeight.Bold) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val state = uiState) {
                is GenreDetailUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                is GenreDetailUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            Text(
                                text = "${state.stations.size} Stations",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }
                        
                        itemsIndexed(state.stations) { index, station ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clickable {
                                        android.util.Log.d("GenreDetailScreen", "Clicked station: ${station.name} at index $index")
                                        viewModel.playerManager.playList(state.stations, index)
                                    }
                            ) {
                                StationItem(station = station)
                            }
                        }
                        
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }
                is GenreDetailUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
            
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
        }
    }
}
