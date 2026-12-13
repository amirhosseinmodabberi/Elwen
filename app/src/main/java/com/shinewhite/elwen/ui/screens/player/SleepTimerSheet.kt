package com.shinewhite.elwen.ui.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.components.ElwenPillButton
import com.shinewhite.elwen.ui.components.glass
import com.shinewhite.elwen.ui.screens.home.formatDuration
import com.shinewhite.elwen.ui.theme.ElwenTheme

private val sleepOptionMinutes = listOf(5, 10, 15, 30, 45, 60)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerSheet(
    remainingMs: Long?,
    songRemainingMs: Long,
    onStart: (Long) -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
    ) {
        SleepTimerContent(
            remainingMs = remainingMs,
            songRemainingMs = songRemainingMs,
            onStart = {
                onStart(it)
                onDismiss()
            },
            onCancel = {
                onCancel()
                onDismiss()
            }
        )
    }
}

@Composable
private fun SleepTimerContent(
    remainingMs: Long?,
    songRemainingMs: Long,
    onStart: (Long) -> Unit,
    onCancel: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Sleep timer",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )
        if (remainingMs != null) {
            Text(
                text = "Music stops in ${formatDuration(remainingMs)}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.primary
            )
            ElwenPillButton(
                text = "Turn off timer",
                icon = Icons.Rounded.Close,
                onClick = onCancel,
                isAccent = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        sleepOptionMinutes.forEach { minutes ->
            SleepOptionRow(
                label = "$minutes minutes",
                icon = Icons.Rounded.Timer,
                onClick = { onStart(minutes * 60_000L) }
            )
        }
        SleepOptionRow(
            label = "End of this song",
            icon = Icons.Rounded.Timer,
            onClick = { onStart(songRemainingMs) }
        )
    }
}

@Composable
private fun SleepOptionRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(22.dp), fillAlpha = 0.08f)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onBackground,
            modifier = Modifier
                .size(38.dp)
                .background(colors.primaryContainer.copy(alpha = 0.7f), CircleShape)
                .padding(10.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = colors.onBackground
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B2B26)
@Composable
private fun SleepTimerContentPreview() {
    ElwenTheme {
        SleepTimerContent(
            remainingMs = 754_000,
            songRemainingMs = 120_000,
            onStart = {},
            onCancel = {}
        )
    }
}