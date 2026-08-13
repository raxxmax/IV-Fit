package com.example.ivfit.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ivfit.ui.theme.NeonGreen

@Composable
fun WheelPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visibleItemCount: Int = 5,
    itemHeight: Dp = 48.dp
) {
    require(visibleItemCount % 2 != 0) { "visibleItemCount must be an odd number" }
    
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val halfVisibleItemCount = visibleItemCount / 2
    
    val density = LocalDensity.current
    val itemHeightPx = with(density) { itemHeight.toPx() }
    
    // Sync external selectedIndex to internal scroll state when it changes programmatically
    LaunchedEffect(selectedIndex) {
        if (listState.firstVisibleItemIndex != selectedIndex) {
            listState.animateScrollToItem(selectedIndex)
        }
    }

    // Determine the currently centered item
    val centeredItemIndex by remember {
        derivedStateOf {
            val offset = listState.firstVisibleItemScrollOffset
            val index = listState.firstVisibleItemIndex
            if (offset > itemHeightPx / 2) {
                (index + 1).coerceAtMost(items.lastIndex)
            } else {
                index
            }
        }
    }

    // Call callback only when center item actually changes
    LaunchedEffect(centeredItemIndex) {
        if (centeredItemIndex != selectedIndex && centeredItemIndex in items.indices) {
            onSelectedIndexChange(centeredItemIndex)
        }
    }

    Box(
        modifier = modifier
            .height(itemHeight * visibleItemCount)
            .semantics {
                contentDescription = "Picker showing ${items.getOrNull(centeredItemIndex) ?: ""}"
            },
        contentAlignment = Alignment.Center
    ) {
        // Selection highlight background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .background(Color.White.copy(alpha = 0.1f)) // subtle highlighted background
        )
        
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = itemHeight * halfVisibleItemCount)
        ) {
            itemsIndexed(items) { index, item ->
                // Calculate distance from center (0 means it's centered)
                val distanceFromCenter = Math.abs(index - centeredItemIndex)
                
                val alpha by animateFloatAsState(
                    targetValue = if (distanceFromCenter == 0) 1f else 0.3f,
                    animationSpec = tween(150),
                    label = "alpha"
                )
                
                val scale by animateFloatAsState(
                    targetValue = if (distanceFromCenter == 0) 1.2f else 1.0f,
                    animationSpec = tween(150),
                    label = "scale"
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable {
                            // Allow clicking an item to scroll to it
                            onSelectedIndexChange(index)
                        }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .alpha(alpha),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item,
                        fontSize = 22.sp, // Base font size
                        fontWeight = if (distanceFromCenter == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (distanceFromCenter == 0) NeonGreen else Color.White
                    )
                }
            }
        }
    }
}
