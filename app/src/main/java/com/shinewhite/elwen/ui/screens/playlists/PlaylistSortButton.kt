package com.shinewhite.elwen.ui.screens.playlists

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.components.ElwenDropdownMenu
import com.shinewhite.elwen.ui.components.ElwenMenuItem
import com.shinewhite.elwen.ui.components.GlassIconButton

@Composable
fun PlaylistSortButton(
    current: PlaylistSortOrder,
    onSelected: (PlaylistSortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        GlassIconButton(
            icon = Icons.Rounded.SwapVert,
            contentDescription = "Change order",
            onClick = { expanded = true },
            size = 52.dp
        )
        ElwenDropdownMenu(expanded = expanded, onDismiss = { expanded = false }) {
            PlaylistSortOrder.entries.forEach { order ->
                ElwenMenuItem(
                    text = order.label,
                    trailingIcon = if (order == current) Icons.Rounded.Check else null,
                    onClick = {
                        onSelected(order)
                        expanded = false
                    }
                )
            }
        }
    }
}