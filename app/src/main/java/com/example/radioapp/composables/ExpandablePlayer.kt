package com.example.radioapp.composables

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

enum class PlayerState { Collapsed, Expanded }

@Composable
fun rememberPlayerDraggableState(
    collapsedHeightPx: Float,
    expandedHeightPx: Float
): AnchoredDraggableState<PlayerState> {
    val density = LocalDensity.current
    return remember {
        AnchoredDraggableState(
            initialValue = PlayerState.Collapsed,
            anchors = DraggableAnchors {
                PlayerState.Collapsed at 0f
                PlayerState.Expanded at -(expandedHeightPx - collapsedHeightPx)
            },
            positionalThreshold = { distance -> distance * 0.4f },
            velocityThreshold = { with(density) { 400.dp.toPx() } },
            snapAnimationSpec = tween(300),
            decayAnimationSpec = exponentialDecay()
        )
    }
}


@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun ExpandablePlayer(
    station: com.example.radioapp.data.models.RadioStation,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    hasNext: Boolean,
    hasPrevious: Boolean,
    isQueueActive: Boolean = false,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    expandedHeight: Dp = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp
) {
    val collapsedHeight = 72.dp

    val collapsedPx = with(androidx.compose.ui.platform.LocalDensity.current) { collapsedHeight.toPx() }
    val expandedPx = with(androidx.compose.ui.platform.LocalDensity.current) { expandedHeight.toPx() }

    val draggableState = rememberPlayerDraggableState(collapsedPx, expandedPx)
    val scope = rememberCoroutineScope()

    val progress by remember {
        derivedStateOf {
            val offset = draggableState.offset
            if (offset.isNaN()) {
                0f
            } else {
                val range = expandedPx - collapsedPx
                if (range == 0f) 0f else (-offset / range).coerceIn(0f, 1f)
            }
        }
    }

    val currentHeight: Dp = lerp(collapsedHeight, expandedHeight, progress)

    BackHandler(enabled = progress > 0.5f) {
        scope.launch { draggableState.animateTo(PlayerState.Collapsed) }
    }

    // Modern dynamic gradient background
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.background
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(currentHeight)
            .background(brush = backgroundBrush)
            .anchoredDraggable(draggableState, Orientation.Vertical)
    ) {
        if (progress < 1f) {
            MiniPlayerContent(
                station = station,
                isPlaying = isPlaying,
                onPlayPause = onPlayPause,
                modifier = Modifier
                    .graphicsLayer { alpha = 1f - progress }
                    .align(Alignment.TopCenter),
                onClick = {
                    scope.launch { draggableState.animateTo(PlayerState.Expanded) }
                }
            )
        }

        if (progress > 0f) {
            ExpandedPlayerContent(
                station = station,
                isPlaying = isPlaying,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrevious = onPrevious,
                hasNext = hasNext,
                hasPrevious = hasPrevious,
                isQueueActive = isQueueActive,
                isFavorite = isFavorite,
                onToggleFavorite = onToggleFavorite,
                modifier = Modifier.graphicsLayer {
                    alpha = progress
                },
                onCollapse = {
                    scope.launch { draggableState.animateTo(PlayerState.Collapsed) }
                }
            )
        }
    }
}

@Composable
fun MiniPlayerContent(
    station: com.example.radioapp.data.models.RadioStation,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .clickableWithoutRipple(onClick)
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val radioPainter = androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Rounded.Radio)

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                if (!station.favicon.isNullOrEmpty()) {
                    AsyncImage(
                        model = station.favicon,
                        contentDescription = station.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        placeholder = radioPainter,
                        error = radioPainter
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Radio,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxSize(0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name?.trim() ?: "Unknown station",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = station.tags?.split(",")?.firstOrNull()?.trim()?.replaceFirstChar { it.uppercase() } ?: "Radio",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onPlayPause) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun Modifier.clickableWithoutRipple(onClick: () -> Unit): Modifier = this.then(
    Modifier.clickable(
        indication = null,
        interactionSource = remember { MutableInteractionSource() }
    ) { onClick() }
)

@Composable
fun ExpandedPlayerContent(
    station: com.example.radioapp.data.models.RadioStation,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    hasNext: Boolean,
    hasPrevious: Boolean,
    isQueueActive: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    onCollapse: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCollapse) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Collapse", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        val radioPainter = androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Rounded.Radio)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(elevation = 24.dp, shape = RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (!station.favicon.isNullOrEmpty()) {
                AsyncImage(
                    model = station.favicon,
                    contentDescription = station.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    placeholder = radioPainter,
                    error = radioPainter
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Radio,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxSize(0.5f)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name?.trim() ?: "Unknown station",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                val metaTags = remember(station) {
                    val list = mutableListOf<String>()
                    if (!station.codec.isNullOrEmpty()) {
                        val bitrateText = if (station.bitrate != null && station.bitrate > 0) " • ${station.bitrate} kbps" else ""
                        list.add("${station.codec.uppercase()}$bitrateText")
                    }
                    if (!station.country.isNullOrEmpty()) {
                        list.add(station.country)
                    }
                    if (!station.language.isNullOrEmpty()) {
                        list.addAll(station.language.split(",").take(2).map { it.trim().replaceFirstChar { c -> c.uppercase() } })
                    }
                    if (!station.tags.isNullOrEmpty()) {
                        list.addAll(station.tags.split(",").map { it.trim().replaceFirstChar { c -> c.uppercase() } }.filter { it.isNotEmpty() })
                    }
                    if (list.isEmpty()) list.add("Radio")
                    list
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(metaTags) { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tag,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            // Animated Favorite Heart
            val heartScale by animateFloatAsState(if (isFavorite) 1.2f else 1.0f, label = "heartScale")
            val heartColor by animateColorAsState(if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant, label = "heartColor")
            
            IconButton(
                onClick = onToggleFavorite, 
                modifier = Modifier
                    .scale(heartScale)
                    .padding(top = 2.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = heartColor,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isQueueActive) {
                IconButton(
                    onClick = onPrevious,
                    enabled = hasPrevious,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = if (hasPrevious) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(40.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(56.dp))
            }
            
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .size(88.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            if (isQueueActive) {
                IconButton(
                    onClick = onNext,
                    enabled = hasNext,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = if (hasNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(40.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(56.dp))
            }
        }
    }
}
