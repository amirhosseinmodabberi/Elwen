package com.shinewhite.elwen.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.screens.navigation.ElwenDestination
import com.shinewhite.elwen.ui.theme.ElwenDimens
import dev.chrisbanes.haze.HazeState

@Composable
fun GlassBottomBar(
    currentRoute: String?,
    hazeState: HazeState,
    onItemClick: (ElwenDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(ElwenDimens.bottomBarHeight)
            .glassBlur(hazeState, RoundedCornerShape(ElwenDimens.bottomBarCorner))
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ElwenDestination.bottomBarItems.forEach { item ->
            GlassBottomBarItem(
                destination = item,
                selected = item.route == currentRoute,
                onClick = { onItemClick(item) }
            )
        }
    }
}

@Composable
private fun GlassBottomBarItem(
    destination: ElwenDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(26.dp))
            .background(if (selected) colors.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = destination.label,
            tint = if (selected) colors.onPrimary else colors.primary
        )
        if (selected) {
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onPrimary
            )
        }
    }
}
