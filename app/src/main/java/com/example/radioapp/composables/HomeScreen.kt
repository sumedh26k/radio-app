
package com.example.radioapp.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.ViewModels.HomeViewModel



@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val stations by viewModel.stations
        .collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.getStationsList()
    }

    val listState = rememberLazyListState()

    val isAtTop =
        listState.firstVisibleItemIndex == 0 &&
                listState.firstVisibleItemScrollOffset == 0

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF1E1E1E)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {

            // Main scrollable content
            LazyColumn(
                modifier = Modifier.fillMaxSize().fillMaxHeight().background(Color.Red),
                state = listState
            ) {

                // Big header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E1E1E))
                            .padding(horizontal = 20.dp)
                    ) {

                        // Back button
                        /*IconButton(
                            onClick = onBackClick
                        ) {
                            Icon(
                                imageVector =
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }*/

                        Spacer(
                            modifier = Modifier.height(50.dp)
                        )

                        // Header title
                        Text(
                            text = "Indian Radio",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        // Station count
                        Text(
                            text = "${stations.size} stations",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(
                            modifier = Modifier.height(30.dp)
                        )
                    }
                }

                // Station list
                items(stations) { station ->
                    Text(
                        text = station.name ?: "Unknown station",
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E1E1E))
                            .padding(16.dp)
                    )
                }
            }

            // Small header
            // Appears only after scrolling
            if (!isAtTop) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E1E)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                   /* IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }*/

                    Text(
                        text = "Indian Radio",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            /*
            ExpandablePlayer(
                modifier = Modifier.align(
                    Alignment.BottomCenter
                )
            )
            */
        }
    }
}
