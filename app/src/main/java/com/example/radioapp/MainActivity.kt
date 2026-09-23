package com.example.radioapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.composables.BrowseScreen
import com.example.radioapp.composables.FavoritesScreen
import com.example.radioapp.composables.HomeScreen
import com.example.radioapp.ui.theme.RadioAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RadioAppTheme {
                RadioApp()
            }
        }
    }
}

@Composable
@Preview
fun RadioApp() {

    val navController = rememberNavController()

    val navItems = listOf(
        BottomNavItem(
            route = "home",
            label = "Home",
            icon = Icons.Default.Home
        ),
        BottomNavItem(
            route = "browse",
            label = "Browse",
            icon = Icons.Default.Search
        ),
        BottomNavItem(
            route = "favorites",
            label = "Favorites",
            icon = Icons.Default.Favorite
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry?.destination?.route

    val homeViewModel: com.example.radioapp.ViewModels.HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val favoritesViewModel: com.example.radioapp.ViewModels.FavoritesViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    
    val currentStation by homeViewModel.playerManager.currentStation.collectAsStateWithLifecycle()
    val isPlaying by homeViewModel.playerManager.isPlaying.collectAsStateWithLifecycle()
    val hasNext by homeViewModel.playerManager.hasNext.collectAsStateWithLifecycle()
    val hasPrevious by homeViewModel.playerManager.hasPrevious.collectAsStateWithLifecycle()
    val isQueueActive by homeViewModel.playerManager.isQueueActive.collectAsStateWithLifecycle()

    val isFavorite by androidx.compose.runtime.produceState(initialValue = false, currentStation) {
        val station = currentStation
        if (station != null) {
            val uuid = station.stationuuid ?: station.url_resolved ?: station.url ?: ""
            favoritesViewModel.isFavorite(uuid).collect {
                value = it
            }
        } else {
            value = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") { HomeScreen() }
                    composable("browse") {
                        BrowseScreen(onNavigateToGenre = { genre ->
                            navController.navigate("genreDetail/$genre") { launchSingleTop = true }
                        })
                    }
                    composable("favorites") { FavoritesScreen() }
                    composable(
                        route = "genreDetail/{genre}",
                        arguments = listOf(androidx.navigation.navArgument("genre") { type = androidx.navigation.NavType.StringType })
                    ) { backStackEntry ->
                        val genre = backStackEntry.arguments?.getString("genre") ?: ""
                        com.example.radioapp.composables.GenreDetailScreen(
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }

                val station = currentStation
                if (station != null) {
                    androidx.compose.foundation.layout.BoxWithConstraints(
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    ) {
                        com.example.radioapp.composables.ExpandablePlayer(
                            station = station,
                            isPlaying = isPlaying,
                            onPlayPause = { homeViewModel.playerManager.playPause() },
                            onNext = { homeViewModel.playerManager.skipToNext() },
                            onPrevious = { homeViewModel.playerManager.skipToPrevious() },
                            hasNext = hasNext,
                            hasPrevious = hasPrevious,
                            isQueueActive = isQueueActive,
                            isFavorite = isFavorite,
                            onToggleFavorite = { favoritesViewModel.toggleFavorite(station, isFavorite) },
                            expandedHeight = this.maxHeight
                        )
                    }
                }
            }
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)