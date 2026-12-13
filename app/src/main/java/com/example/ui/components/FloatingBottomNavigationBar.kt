package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.outlined.PlaylistPlay
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.Screen
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.isNightMode
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun FloatingBottomNavigationBar(
    items: List<Screen>,
    selectedIndex: Int,
    onItemSelected: (Int, Screen) -> Unit,
    modifier: Modifier = Modifier,
    pageOffset: Float? = null
) {
    val isDark = isNightMode()
    val itemCount = items.size.coerceAtLeast(1)
    val safeSelected = selectedIndex.coerceIn(0, itemCount - 1)

    // Smoothly track either live pager swipe offset or animated tab tap offset
    val animatedFallbackOffset by animateFloatAsState(
        targetValue = safeSelected.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bottom_nav_indicator_offset"
    )
    val effectiveOffset = (pageOffset ?: animatedFallbackOffset).coerceIn(0f, (itemCount - 1).toFloat())

    // Dynamic theme accent with crisp contrast in light mode and vibrant glow in dark mode
    val rawThemeColor = NovaAccent
    val animatedThemeColor by animateColorAsState(
        targetValue = rawThemeColor,
        animationSpec = tween(durationMillis = 260),
        label = "bottom_nav_theme_color"
    )
    val activeContentColor = remember(animatedThemeColor, isDark) {
        if (isDark) {
            animatedThemeColor
        } else if (animatedThemeColor.luminance() > 0.45f) {
            lerp(animatedThemeColor, Color(0xFF0F172A), 0.24f)
        } else {
            animatedThemeColor
        }
    }
    val inactiveContentColor = if (isDark) {
        Color(0xFF94A3B8)
    } else {
        Color(0xFF64748B)
    }

    val barBackgroundColor = if (isDark) Color(0xFF0E1424) else Color.White
    val topDividerColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE5E7EB)

    Surface(
        color = barBackgroundColor,
        shadowElevation = if (isDark) 0.dp else 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("floating_bottom_nav_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = topDividerColor, thickness = 0.8.dp)

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 6.dp)
            ) {
                val tabWidth = maxWidth / itemCount
                val distanceFromRest = abs(effectiveOffset - effectiveOffset.roundToInt())
                val basePillWidth = (tabWidth * 0.78f).coerceIn(66.dp, 90.dp)
                val pillWidth = basePillWidth * (1f + 0.07f * distanceFromRest)
                val pillHeight = 44.dp
                val pillXOffset = (tabWidth * effectiveOffset) + ((tabWidth - pillWidth) / 2f)
                val pillShape = RoundedCornerShape(50)

                // Sliding translucent theme-colored glass pill indicator
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = pillXOffset)
                        .width(pillWidth)
                        .height(pillHeight)
                        .clip(pillShape)
                        .then(
                            if (isDark) {
                                Modifier
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                animatedThemeColor.copy(alpha = 0.22f),
                                                animatedThemeColor.copy(alpha = 0.12f),
                                                Color(0xFF0B1020).copy(alpha = 0.30f)
                                            )
                                        )
                                    )
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color.White.copy(alpha = 0.14f),
                                                0.38f to Color.White.copy(alpha = 0.03f),
                                                1.0f to animatedThemeColor.copy(alpha = 0.07f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.25.dp,
                                        brush = Brush.linearGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color.White.copy(alpha = 0.30f),
                                                0.25f to animatedThemeColor.copy(alpha = 0.78f),
                                                0.75f to animatedThemeColor.copy(alpha = 0.48f),
                                                1.0f to animatedThemeColor.copy(alpha = 0.72f)
                                            ),
                                            start = Offset(0f, 0f),
                                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                                        ),
                                        shape = pillShape
                                    )
                            } else {
                                Modifier
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                animatedThemeColor.copy(alpha = 0.22f),
                                                animatedThemeColor.copy(alpha = 0.13f)
                                            )
                                        )
                                    )
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color.White.copy(alpha = 0.45f),
                                                0.45f to Color.White.copy(alpha = 0.10f),
                                                1.0f to Color.Transparent
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.15.dp,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                animatedThemeColor.copy(alpha = 0.50f),
                                                animatedThemeColor.copy(alpha = 0.24f),
                                                animatedThemeColor.copy(alpha = 0.42f)
                                            )
                                        ),
                                        shape = pillShape
                                    )
                            }
                        )
                )

                // Navigation Tabs Row
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        val selectionFraction = (1f - abs(effectiveOffset - index)).coerceIn(0f, 1f)
                        val isSelected = selectionFraction > 0.5f

                        BottomNavItem(
                            item = item,
                            selectionFraction = selectionFraction,
                            isSelected = isSelected,
                            activeColor = activeContentColor,
                            inactiveColor = inactiveContentColor,
                            onClick = { onItemSelected(index, item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    item: Screen,
    selectionFraction: Float,
    isSelected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val itemColor = lerp(inactiveColor, activeColor, selectionFraction)
    val iconScale = 1f + (0.06f * selectionFraction)
    val iconVector = navIconFor(item, isSelected)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("nav_tab_${item.route}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = item.title,
                tint = itemColor,
                modifier = Modifier
                    .size(20.dp)
                    .scale(iconScale)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.1.sp
            ),
            color = itemColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun navIconFor(screen: Screen, selected: Boolean): ImageVector? {
    return when (screen) {
        Screen.Home -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        Screen.Videos -> if (selected) Icons.Filled.VideoLibrary else Icons.Outlined.VideoLibrary
        Screen.Folders -> if (selected) Icons.Filled.Folder else Icons.Outlined.Folder
        Screen.Playlists -> if (selected) Icons.AutoMirrored.Filled.PlaylistPlay else Icons.AutoMirrored.Outlined.PlaylistPlay
        else -> screen.icon
    }
}
