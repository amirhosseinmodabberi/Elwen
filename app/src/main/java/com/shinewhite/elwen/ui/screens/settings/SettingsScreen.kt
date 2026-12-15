package com.shinewhite.elwen.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.ui.components.ElwenScreenHeader
import com.shinewhite.elwen.ui.components.glass
import com.shinewhite.elwen.ui.screens.player.EqualizerSheet
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenPalette
import com.shinewhite.elwen.ui.theme.ElwenTheme

private val SwatchSize = 28.dp
private val SwatchStep = 18.dp

@Composable
fun SettingsScreen(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsScreenViewmodel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showEqualizer by remember { mutableStateOf(false) }

    SettingsContent(
        state = state,
        onSearchClick = onSearchClick,
        onThemeSelected = viewModel::onThemeSelected,
        onEqualizerClick = { showEqualizer = true },
        modifier = modifier
    )

    if (showEqualizer) EqualizerSheet(onDismiss = { showEqualizer = false })
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onSearchClick: () -> Unit,
    onThemeSelected: (String) -> Unit,
    onEqualizerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = ElwenDimens.bottomBarSpace + ElwenDimens.miniPlayerSpace),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ElwenScreenHeader(
                subtitle = "Preferences",
                title = "Settings",
                onSearchClick = onSearchClick,
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
        }
        item {
            Text(
                text = "APPEARANCE",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
        }
        items(state.themes, key = { it.id }) { palette ->
            ThemeOption(
                palette = palette,
                selected = palette.id == state.selectedThemeId,
                onClick = { onThemeSelected(palette.id) },
                modifier = Modifier
                    .animateItem()
                    .padding(horizontal = ElwenDimens.screenPadding)
            )
        }
        item {
            Text(
                text = "SOUND",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = ElwenDimens.screenPadding, end = ElwenDimens.screenPadding, top = 10.dp)
            )
        }
        item {
            SettingsRow(
                icon = Icons.Rounded.Tune,
                title = "Equalizer",
                subtitle = "Bands, speed and pitch",
                onClick = onEqualizerClick,
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
        }
    }
}

@Composable
private fun ThemeOption(
    palette: ElwenPalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(shape, fillAlpha = if (selected) 0.16f else 0.08f)
            .then(if (selected) Modifier.border(2.dp, colors.primary, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SwatchStack(colors = palette.swatches)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = palette.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground
            )
            Text(
                text = if (palette.isDark) "Dark" else "Light",
                style = MaterialTheme.typography.bodySmall,
                color = colors.primary
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = colors.onPrimary,
                modifier = Modifier
                    .size(28.dp)
                    .background(colors.primary, CircleShape)
                    .padding(6.dp)
            )
        }
    }
}

@Composable
private fun SwatchStack(colors: List<Color>) {
    val outline = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)

    Box(
        modifier = Modifier
            .width(SwatchSize + SwatchStep * (colors.size - 1))
            .height(SwatchSize)
    ) {
        colors.forEachIndexed { index, color ->
            Box(
                modifier = Modifier
                    .offset(x = SwatchStep * index)
                    .size(SwatchSize)
                    .background(color, CircleShape)
                    .border(1.dp, outline, CircleShape)
            )
        }
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(22.dp), fillAlpha = 0.08f)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onBackground,
            modifier = Modifier
                .size(40.dp)
                .background(colors.primaryContainer.copy(alpha = 0.7f), CircleShape)
                .padding(10.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.primary
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.primary
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun SettingsContentPreview() {
    ElwenTheme {
        SettingsContent(
            state = SettingsUiState(selectedThemeId = "wine"),
            onSearchClick = {},
            onThemeSelected = {},
            onEqualizerClick = {}
        )
    }
}