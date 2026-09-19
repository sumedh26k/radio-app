package com.example.radioapp.composables

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// ============================================================
// STATES
// ============================================================
enum class PlayerState { Collapsed, Expanded }

// ============================================================
// DRAG STATE HOLDER
// ============================================================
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

// ============================================================
// MAIN PLAYER COMPOSABLE
// ============================================================
@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun ExpandablePlayer(modifier: Modifier = Modifier) {

    val collapsedHeight = 64.dp
    val expandedHeight = LocalConfiguration.current.screenHeightDp.dp

    val collapsedPx = with(LocalDensity.current) { collapsedHeight.toPx() }
    val expandedPx = with(LocalDensity.current) { expandedHeight.toPx() }

    val draggableState = rememberPlayerDraggableState(collapsedPx, expandedPx)
    val scope = rememberCoroutineScope()

    val progress by remember {
        derivedStateOf {
            val offset = draggableState.offset
            val range = expandedPx - collapsedPx
            (-offset / range).coerceIn(0f, 1f)
        }
    }

    val currentHeight: Dp = lerp(collapsedHeight, expandedHeight, progress)

    // Collapse on back press when expanded
    BackHandler(enabled = progress > 0.5f) {
        scope.launch { draggableState.animateTo(PlayerState.Collapsed) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(currentHeight)
            .background(Color(0xFF121212))
            .anchoredDraggable(draggableState, Orientation.Vertical)
    ) {
        MiniPlayerContent(
            modifier = Modifier
                .graphicsLayer { alpha = 1f - progress }
                .align(Alignment.TopCenter),
            onClick = {
                scope.launch { draggableState.animateTo(PlayerState.Expanded) }
            }
        )

        ExpandedPlayerContent(
            modifier = Modifier.graphicsLayer { alpha = progress },
            onCollapse = {
                scope.launch { draggableState.animateTo(PlayerState.Collapsed) }
            }
        )
    }
}

// ============================================================
// MINI PLAYER UI (collapsed bar)
// ============================================================
@Composable
fun MiniPlayerContent(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Outer Box gives us a BoxScope, so matchParentSize() below is valid.
    // The background tap-target sits UNDER the Row (added first = drawn first/bottom),
    // and the Row's own controls (play button) sit on top and still get their own clicks.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        // Invisible full-size layer that catches taps anywhere on the bar
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .clickableWithoutRipple(onClick)
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF3A3A3A))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("Song Title", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Artist Name", color = Color.Gray, fontSize = 13.sp)
            }

            IconButton(onClick = { /* play/pause */ }) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White)
            }
        }
    }
}

// Small helper so tapping the bar doesn't show a ripple over your controls
@Composable
fun Modifier.clickableWithoutRipple(onClick: () -> Unit): Modifier = this.then(
    Modifier.clickable(
        indication = null,
        interactionSource = remember { MutableInteractionSource() }
    ) { onClick() }
)

// ============================================================
// EXPANDED PLAYER UI (full screen)
// ============================================================
@Composable
fun ExpandedPlayerContent(
    modifier: Modifier = Modifier,
    onCollapse: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        IconButton(onClick = onCollapse) {
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Collapse", tint = Color.White)
        }

        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF3A3A3A)),
            contentAlignment = Alignment.Center
        ) {
            Text("Album Art", color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text("Song Title", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Artist Name", color = Color.Gray, fontSize = 16.sp)

        Spacer(modifier = Modifier.height(24.dp))

        Slider(
            value = 0.3f,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(onClick = { /* previous */ }) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Previous", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(24.dp))
            IconButton(
                onClick = { /* play/pause */ },
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.Black)
            }
            Spacer(modifier = Modifier.width(24.dp))
            IconButton(onClick = { /* next */ }) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Next", tint = Color.White)
            }
        }
    }
}
