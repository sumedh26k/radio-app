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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
                    val listState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()

                    LaunchedEffect(listState) {
                        androidx.compose.runtime.snapshotFlow {
                            val layoutInfo = listState.layoutInfo
                            val totalItemsNumber = layoutInfo.totalItemsCount
                            val lastVisibleItemIndex = (layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) + 1

                            lastVisibleItemIndex > (totalItemsNumber - 4) // Load more when 4 items away from end
                        }.collect { shouldLoadMore ->
                            if (shouldLoadMore) {
                                viewModel.loadMoreStations()
                            }
                        }
                    }
                    
                    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        // Removed stations size text
                        
                        itemsIndexed(state.stations) { index, station ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        android.util.Log.d("GenreDetailScreen", "Clicked station: ${station.name} at index $index")
                                        viewModel.playerManager.playList(state.stations, index)
                                    }
                            ) {
                                BrowseStationItem(station = station)
                            }
                        }
                        
                        if (state.isLoadingMore) {
                            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(32.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        
                        val bottomPadding = if (currentStation != null) 80.dp else 16.dp
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                            Spacer(modifier = Modifier.height(bottomPadding))
                        }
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
            
        }
    }
}
