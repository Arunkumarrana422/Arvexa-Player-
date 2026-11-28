package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.NovaPrimary
import com.example.ui.theme.NovaSecondary
import com.example.ui.theme.isNightMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EqualizerPanelContent(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isForVideo: Boolean = true,
    useFrostedGlass: Boolean = false,
    forceDarkGlass: Boolean = false
) {
    val audioPlayerManager = remember { com.example.player.AudioPlayerManager.activeInstance }
    val novaPlayerManager = remember { com.example.player.NovaPlayerManager.activeInstance }

    val isEqEnabledState = if (isForVideo) {
        novaPlayerManager?.isEqualizerEnabled?.collectAsState()
    } else {
        audioPlayerManager?.isEqualizerEnabled?.collectAsState()
    }
    val isEqEnabled = isEqEnabledState?.value ?: false

    val selectedPresetState = if (isForVideo) {
        novaPlayerManager?.selectedPreset?.collectAsState()
    } else {
        audioPlayerManager?.selectedPreset?.collectAsState()
    }
    val selectedPreset = selectedPresetState?.value ?: "Normal"

    val bandLevelsState = if (isForVideo) {
        novaPlayerManager?.bandLevels?.collectAsState()
    } else {
        audioPlayerManager?.bandLevels?.collectAsState()
    }
    val bandLevels = bandLevelsState?.value ?: listOf(0.5f, 0.5f, 0.5f, 0.5f, 0.5f)

    val bassBoostState = if (isForVideo) {
        novaPlayerManager?.bassBoostLevel?.collectAsState()
    } else {
        audioPlayerManager?.bassBoostLevel?.collectAsState()
    }
    val bassBoost = bassBoostState?.value ?: 0.5f

    val virtualizerState = if (isForVideo) {
        novaPlayerManager?.virtualizerLevel?.collectAsState()
    } else {
        audioPlayerManager?.virtualizerLevel?.collectAsState()
    }
    val virtualizer = virtualizerState?.value ?: 0.5f

    // "Custom" is placed first before "Normal"
    val presets = listOf("Custom", "Normal", "Pop", "Rock", "Jazz", "Bass Boost", "Vocal", "Heavy Metal", "Flat")

    // Theme color definitions
    val isDark = isNightMode()
    val useDarkGlassText = isForVideo || forceDarkGlass || (useFrostedGlass && isDark)
    val useLightGlassText = useFrostedGlass && !isForVideo && !forceDarkGlass && !isDark
    val effectiveAccent = if (useLightGlassText) lerp(NovaAccent, Color(0xFF0F172A), 0.22f) else NovaAccent

    val titleTextColor = when {
        useDarkGlassText -> Color.White
        useLightGlassText -> Color(0xFF0F172A)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subtitleTextColor = when {
        useDarkGlassText -> Color.White.copy(alpha = 0.76f)
        useLightGlassText -> Color(0xFF334155)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val dividerColor = when {
        useDarkGlassText -> Color.White.copy(alpha = 0.14f)
        useLightGlassText -> Color(0xFF0F172A).copy(alpha = 0.10f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val unselectedChipBg = when {
        useDarkGlassText -> Color.White.copy(alpha = 0.11f)
        useLightGlassText -> Color.White.copy(alpha = 0.56f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val unselectedChipBorder = when {
        useDarkGlassText -> Color.White.copy(alpha = 0.24f)
        useLightGlassText -> Color(0xFF64748B).copy(alpha = 0.30f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    }
    val unselectedChipText = when {
        useDarkGlassText -> Color.White.copy(alpha = 0.94f)
        useLightGlassText -> Color(0xFF0F172A)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("equalizer_panel_content")
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Brush.linearGradient(listOf(NovaPrimary, NovaSecondary)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Equalizer, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Equalizer & Sound FX",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = titleTextColor
                    )
                    Text(
                        text = "Audio Enhancement Engine",
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleTextColor,
                        fontSize = 11.sp
                    )
                }
            }

            Switch(
                checked = isEqEnabled,
                onCheckedChange = { enabled ->
                    if (isForVideo) {
                        novaPlayerManager?.setEqualizerEnabled(enabled)
                    } else {
                        audioPlayerManager?.setEqualizerEnabled(enabled)
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = effectiveAccent,
                    uncheckedTrackColor = when {
                        useDarkGlassText -> Color.White.copy(alpha = 0.18f)
                        useLightGlassText -> Color(0xFF64748B).copy(alpha = 0.22f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    },
                    uncheckedThumbColor = when {
                        useDarkGlassText -> Color.White.copy(alpha = 0.80f)
                        useLightGlassText -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    },
                    uncheckedBorderColor = when {
                        useDarkGlassText -> Color.White.copy(alpha = 0.30f)
                        useLightGlassText -> Color(0xFF64748B).copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                ),
                modifier = Modifier
                    .scale(0.82f)
                    .testTag("equalizer_master_switch")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Presets Section (Disabled when Equalizer is OFF)
        Text(
            text = "PRESETS",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isEqEnabled) effectiveAccent else effectiveAccent.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = if (isEqEnabled) 1f else 0.56f }
        ) {
            presets.forEach { preset ->
                val isSelected = selectedPreset == preset && isEqEnabled
                val chipBorder = if (!isEqEnabled) unselectedChipBorder
                                 else if (isSelected) effectiveAccent
                                 else unselectedChipBorder
                val chipBg = if (!isEqEnabled) unselectedChipBg
                             else if (isSelected) effectiveAccent.copy(alpha = if (useLightGlassText) 0.18f else 0.25f)
                             else unselectedChipBg
                val chipTextColor = if (!isEqEnabled) unselectedChipText
                                    else if (isSelected) effectiveAccent
                                    else unselectedChipText

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = chipBorder,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .background(chipBg)
                        .clickable(enabled = isEqEnabled) {
                            if (isEqEnabled) {
                                if (isForVideo) {
                                    novaPlayerManager?.setPreset(preset)
                                } else {
                                    audioPlayerManager?.setPreset(preset)
                                }
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("eq_preset_$preset")
                ) {
                    Text(
                        text = preset,
                        color = chipTextColor,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(vertical = 16.dp))

        // 5-Band Sliders (Disabled when Equalizer is OFF)
        Text(
            text = "5-BAND EQUALIZER",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isEqEnabled) effectiveAccent else effectiveAccent.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(12.dp))

        val bandNames = listOf(
            "60 Hz (Sub Bass)",
            "230 Hz (Bass)",
            "910 Hz (Midrange)",
            "3 kHz (Upper Mid)",
            "14 kHz (Treble)"
        )

        bandNames.forEachIndexed { index, name ->
            val value = bandLevels.getOrElse(index) { 0.5f }
            EqBandSlider(
                label = name,
                value = value,
                enabled = isEqEnabled,
                useDarkGlassText = useDarkGlassText,
                useLightGlassText = useLightGlassText,
                accentColor = effectiveAccent,
                onValueChange = { newVal ->
                    if (isEqEnabled) {
                        if (isForVideo) {
                            novaPlayerManager?.setBandLevel(index, newVal)
                        } else {
                            audioPlayerManager?.setBandLevel(index, newVal)
                        }
                    }
                }
            )
        }

        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(vertical = 16.dp))

        // Sound Effects: Bass Boost & 3D Virtualizer (Disabled when Equalizer is OFF)
        Text(
            text = "SOUND ENHANCEMENTS",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isEqEnabled) effectiveAccent else effectiveAccent.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(12.dp))

        EqBandSlider(
            label = "Bass Boost",
            value = bassBoost,
            enabled = isEqEnabled,
            useDarkGlassText = useDarkGlassText,
            useLightGlassText = useLightGlassText,
            accentColor = effectiveAccent,
            onValueChange = { newVal ->
                if (isEqEnabled) {
                    if (isForVideo) {
                        novaPlayerManager?.setBassBoost(newVal)
                    } else {
                        audioPlayerManager?.setBassBoost(newVal)
                    }
                }
            }
        )

        EqBandSlider(
            label = "3D Surround Virtualizer",
            value = virtualizer,
            enabled = isEqEnabled,
            useDarkGlassText = useDarkGlassText,
            useLightGlassText = useLightGlassText,
            accentColor = effectiveAccent,
            onValueChange = { newVal ->
                if (isEqEnabled) {
                    if (isForVideo) {
                        novaPlayerManager?.setVirtualizer(newVal)
                    } else {
                        audioPlayerManager?.setVirtualizer(newVal)
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EqBandSlider(
    label: String,
    value: Float,
    enabled: Boolean,
    useDarkGlassText: Boolean,
    useLightGlassText: Boolean,
    accentColor: Color,
    onValueChange: (Float) -> Unit
) {
    val enabledTextColor = when {
        useDarkGlassText -> Color.White
        useLightGlassText -> Color(0xFF0F172A)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val disabledTextColor = when {
        useDarkGlassText -> Color.White.copy(alpha = 0.85f)
        useLightGlassText -> Color(0xFF334155)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    }
    val inactiveTrackColor = when {
        useDarkGlassText -> Color.White.copy(alpha = 0.22f)
        useLightGlassText -> Color(0xFF0F172A).copy(alpha = 0.16f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    }
    val thumbBorderColor = when {
        useDarkGlassText -> Color.White.copy(alpha = 0.90f)
        useLightGlassText -> Color.White
        else -> MaterialTheme.colorScheme.surface
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.56f }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = if (enabled) enabledTextColor else disabledTextColor,
                fontSize = 12.sp
            )
            Text(
                text = "${(value * 100).toInt()}%",
                color = if (enabled) accentColor else accentColor.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = inactiveTrackColor,
                disabledThumbColor = accentColor.copy(alpha = 0.65f),
                disabledActiveTrackColor = accentColor.copy(alpha = 0.55f),
                disabledInactiveTrackColor = inactiveTrackColor.copy(alpha = 0.6f)
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            color = if (enabled) accentColor else accentColor.copy(alpha = 0.75f),
                            shape = CircleShape
                        )
                        .border(
                            width = 2.dp,
                            color = thumbBorderColor,
                            shape = CircleShape
                        )
                )
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    modifier = Modifier.height(3.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = accentColor,
                        inactiveTrackColor = inactiveTrackColor,
                        disabledActiveTrackColor = accentColor.copy(alpha = 0.75f),
                        disabledInactiveTrackColor = inactiveTrackColor
                    )
                )
            }
        )
    }
}

@Composable
fun FrostedGlassSheetBox(
    useDarkGlass: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    val glassGradient = if (useDarkGlass) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF0E1629).copy(alpha = 0.46f),
                0.35f to Color(0xFF0B1222).copy(alpha = 0.54f),
                1.0f to Color(0xFF070C18).copy(alpha = 0.66f)
            )
        )
    } else {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.62f),
                0.4f to Color(0xFFF8FAFC).copy(alpha = 0.70f),
                1.0f to Color(0xFFF1F5F9).copy(alpha = 0.78f)
            )
        )
    }

    val topSpecularHighlight = if (useDarkGlass) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.16f),
                0.22f to Color.White.copy(alpha = 0.04f),
                1.0f to Color.Transparent
            )
        )
    } else {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.48f),
                0.22f to Color.White.copy(alpha = 0.12f),
                1.0f to Color.Transparent
            )
        )
    }

    val glassBorderBrush = if (useDarkGlass) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.10f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.88f),
                Color(0xFF94A3B8).copy(alpha = 0.25f)
            )
        )
    }

    val dragHandleColor = if (useDarkGlass) Color.White.copy(alpha = 0.45f) else Color(0xFF64748B).copy(alpha = 0.42f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(sheetShape)
            .background(glassGradient)
            .background(topSpecularHighlight)
            .border(BorderStroke(1.dp, glassBorderBrush), sheetShape)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 2.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(dragHandleColor)
                    .align(Alignment.CenterHorizontally)
            )
            content()
        }
    }
}

@Composable
fun FrostedGlassEqualizerContainer(
    onDismiss: () -> Unit,
    isForVideo: Boolean = false,
    forceDarkGlass: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = isNightMode()
    val useDarkGlass = isForVideo || forceDarkGlass || isDark

    FrostedGlassSheetBox(
        useDarkGlass = useDarkGlass,
        modifier = modifier
    ) {
        EqualizerPanelContent(
            onDismiss = onDismiss,
            isForVideo = isForVideo,
            useFrostedGlass = true,
            forceDarkGlass = forceDarkGlass
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerBottomSheet(
    onDismiss: () -> Unit,
    isForVideo: Boolean = true
) {
    val isDark = isNightMode()
    val useDarkGlass = isForVideo || isDark
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = if (useDarkGlass) 0.22f else 0.14f),
        contentColor = if (useDarkGlass) Color.White else Color(0xFF0F172A),
        dragHandle = null
    ) {
        FrostedGlassEqualizerContainer(
            onDismiss = onDismiss,
            isForVideo = isForVideo
        )
    }
}
