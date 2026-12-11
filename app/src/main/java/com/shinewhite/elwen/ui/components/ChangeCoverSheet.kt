package com.shinewhite.elwen.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.theme.ElwenTheme
import com.shinewhite.elwen.ui.theme.Green300
import com.shinewhite.elwen.ui.theme.Green700

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeCoverSheet(
    subtitle: String,
    coverPath: String?,
    hasCustomCover: Boolean,
    gradientColors: List<Color>,
    onImagePicked: (Uri) -> Unit,
    onRemoveCover: () -> Unit,
    onDismiss: () -> Unit
) {
    val pickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImagePicked(uri)
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
    ) {
        ChangeCoverContent(
            subtitle = subtitle,
            coverPath = coverPath,
            gradientColors = gradientColors,
            onGalleryClick = {
                pickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRemoveClick = {
                onRemoveCover()
                onDismiss()
            },
            onCancelClick = onDismiss,
            hasCustomCover = hasCustomCover
        )
    }
}

@Composable
private fun ChangeCoverContent(
    subtitle: String,
    coverPath: String?,
    hasCustomCover: Boolean,
    gradientColors: List<Color>,
    onGalleryClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElwenCover(
                coverPath = coverPath,
                gradientColors = gradientColors,
                iconSize = 38.dp,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(26.dp))
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Change cover",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        CoverOptionRow(
            icon = Icons.Rounded.Image,
            label = "Choose from gallery",
            onClick = onGalleryClick
        )
        if (hasCustomCover) {
            CoverOptionRow(
                icon = Icons.Rounded.Restore,
                label = "Use default cover",
                onClick = onRemoveClick
            )
        }
        ElwenPillButton(
            text = "Cancel",
            icon = Icons.Rounded.Close,
            onClick = onCancelClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CoverOptionRow(icon: ImageVector, label: String, onClick: () -> Unit) {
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
            color = colors.onBackground,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.primary
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B2B26)
@Composable
private fun ChangeCoverContentPreview() {
    ElwenTheme {
        ChangeCoverContent(
            subtitle = "Midnight Drive · Lunar Echo",
            coverPath = null,
            hasCustomCover = false,
            gradientColors = listOf(Green700, Green300),
            onGalleryClick = {},
            onRemoveClick = {},
            onCancelClick = {}
        )
    }
}