package com.shinewhite.elwen.ui.screens.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.player.AudioEffectsState
import com.shinewhite.elwen.player.EqBand
import com.shinewhite.elwen.ui.components.GlassIconButton
import com.shinewhite.elwen.ui.theme.ElwenTheme
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerSheet(
    onDismiss: () -> Unit,
    viewModel: EqualizerViewmodel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
    ) {
        EqualizerContent(
            state = state,
            onBandChange = viewModel::onBandChange,
            onSpeedChange = viewModel::onSpeedChange,
            onPitchChange = viewModel::onPitchChange,
            onResetClick = viewModel::onResetClick
        )
    }
}

@Composable
private fun EqualizerContent(
    state: AudioEffectsState,
    onBandChange: (Int, Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onResetClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Equalizer",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            GlassIconButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Reset",
                onClick = onResetClick,
                size = 40.dp,
                modifier = Modifier.alpha(if (state.isDefault) 0.4f else 1f)
            )
        }

        SectionLabel("BANDS")
        if (state.isEqAvailable && state.maxLevelMb > state.minLevelMb) {
            state.bands.forEach { band ->
                BandRow(
                    band = band,
                    minLevelMb = state.minLevelMb,
                    maxLevelMb = state.maxLevelMb,
                    onLevelChange = { onBandChange(band.index, it) }
                )
            }
        } else {
            Text(
                text = "The equalizer is not available on this device.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        SectionLabel("SPEED")
        ValueSlider(
            value = state.speed,
            valueRange = 0.5f..2f,
            steps = 29,
            valueText = String.format(Locale.US, "%.2fx", state.speed),
            onValueChange = { onSpeedChange((it * 20).roundToInt() / 20f) }
        )

        SectionLabel("PITCH")
        ValueSlider(
            value = state.pitch,
            valueRange = 0.5f..1.5f,
            steps = 19,
            valueText = String.format(Locale.US, "%.2fx", state.pitch),
            onValueChange = { onPitchChange((it * 20).roundToInt() / 20f) }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Deep", style = MaterialTheme.typography.labelSmall, color = colors.primary)
            Text("Thin", style = MaterialTheme.typography.labelSmall, color = colors.primary)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 10.dp)
    )
}

@Composable
private fun BandRow(
    band: EqBand,
    minLevelMb: Int,
    maxLevelMb: Int,
    onLevelChange: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val steps = ((maxLevelMb - minLevelMb) / 100 - 1).coerceAtLeast(0)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = band.label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onBackground,
            modifier = Modifier.width(64.dp)
        )
        Slider(
            value = band.levelMb.toFloat(),
            onValueChange = { onLevelChange(it.roundToInt()) },
            valueRange = minLevelMb.toFloat()..maxLevelMb.toFloat(),
            steps = steps,
            colors = sliderColors(),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = formatDecibels(band.levelMb),
            style = MaterialTheme.typography.labelMedium,
            color = colors.primary,
            textAlign = TextAlign.End,
            modifier = Modifier.width(52.dp)
        )
    }
}

@Composable
private fun ValueSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueText: String,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = sliderColors(),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End,
            modifier = Modifier.width(56.dp)
        )
    }
}

@Composable
private fun sliderColors() = SliderDefaults.colors(
    thumbColor = MaterialTheme.colorScheme.primary,
    activeTrackColor = MaterialTheme.colorScheme.primary,
    inactiveTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.18f),
    activeTickColor = Color.Transparent,
    inactiveTickColor = Color.Transparent
)

private fun formatDecibels(levelMb: Int): String =
    if (levelMb == 0) "0 dB" else String.format(Locale.US, "%+.0f dB", levelMb / 100f)

@Preview(showBackground = true, backgroundColor = 0xFF0B2B26)
@Composable
private fun EqualizerContentPreview() {
    ElwenTheme {
        EqualizerContent(
            state = AudioEffectsState(
                isEqAvailable = true,
                bands = listOf(
                    EqBand(0, "60 Hz", 600),
                    EqBand(1, "230 Hz", 0),
                    EqBand(2, "910 Hz", -300),
                    EqBand(3, "3.6 kHz", 0),
                    EqBand(4, "14 kHz", 900)
                ),
                speed = 1.25f,
                pitch = 0.9f
            ),
            onBandChange = { _, _ -> },
            onSpeedChange = {},
            onPitchChange = {},
            onResetClick = {}
        )
    }
}