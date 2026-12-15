package com.shinewhite.elwen.ui.screens.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.player.RepeatMode
import com.shinewhite.elwen.ui.components.AddToPlaylistSheet
import com.shinewhite.elwen.ui.components.ChangeCoverSheet
import com.shinewhite.elwen.ui.components.ElwenCover
import com.shinewhite.elwen.ui.components.GlassIconButton
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.components.coverThemeBackground
import com.shinewhite.elwen.ui.components.glass
import com.shinewhite.elwen.ui.components.rememberAnimatedCoverTheme
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.formatDuration
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme
import kotlin.math.abs
import kotlin.math.sin

private enum class NowPlayingSheet { Playlist, Cover, Sleep, Equalizer }

private enum class LyricsDialog { Prompt, Editor }

private data class CoverKey(val songId: Long?, val coverPath: String?, val coverVideoPath: String?)

private data class TitleKey(val songId: Long?, val title: String, val artist: String)

@Composable
fun NowPlayingScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayerViewmodel = hiltViewModel(),
    extrasViewModel: NowPlayingViewmodel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val extras by extrasViewModel.uiState.collectAsStateWithLifecycle()
    var activeSheet by remember { mutableStateOf<NowPlayingSheet?>(null) }
    var lyricsDialog by remember { mutableStateOf<LyricsDialog?>(null) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }

    NowPlayingContent(
        state = state,
        extras = extras,
        showLyrics = showLyrics && state.lyrics != null,
        onBackClick = onBackClick,
        onFavoriteClick = viewModel::onFavoriteClick,
        onPlayPauseClick = viewModel::onPlayPauseClick,
        onNextClick = viewModel::onNextClick,
        onPreviousClick = viewModel::onPreviousClick,
        onShuffleClick = viewModel::onShuffleClick,
        onRepeatClick = viewModel::onRepeatClick,
        onSeek = viewModel::onSeek,
        onAddToPlaylistClick = { activeSheet = NowPlayingSheet.Playlist },
        onChangeCoverClick = { activeSheet = NowPlayingSheet.Cover },
        onSleepClick = { activeSheet = NowPlayingSheet.Sleep },
        onEqualizerClick = { activeSheet = NowPlayingSheet.Equalizer },
        onCoverClick = {
            if (state.lyrics == null) lyricsDialog = LyricsDialog.Prompt else showLyrics =
                !showLyrics
        },
        onLyricsCardClick = { showLyrics = false },
        onEditLyricsClick = { lyricsDialog = LyricsDialog.Editor },
        modifier = modifier
    )

    when (lyricsDialog) {
        LyricsDialog.Prompt -> NoLyricsDialog(
            onAddClick = { lyricsDialog = LyricsDialog.Editor },
            onDismiss = { lyricsDialog = null }
        )

        LyricsDialog.Editor -> LyricsEditorDialog(
            initialText = state.lyrics.orEmpty(),
            hasExisting = state.lyrics != null,
            onSave = {
                viewModel.onLyricsSaved(it)
                lyricsDialog = null
            },
            onRemove = {
                viewModel.onLyricsSaved(null)
                showLyrics = false
                lyricsDialog = null
            },
            onDismiss = { lyricsDialog = null }
        )

        null -> Unit
    }

    val songId = state.songId ?: return
    when (activeSheet) {
        NowPlayingSheet.Playlist -> AddToPlaylistSheet(
            song = Song(songId, state.title, state.artist, "", state.isFavorite),
            onDismiss = { activeSheet = null }
        )

        NowPlayingSheet.Cover -> ChangeCoverSheet(
            subtitle = "${state.title} · ${state.artist}",
            coverPath = state.coverPath,
            hasCustomCover = state.hasCustomCover,
            gradientColors = coverGradientFor(songId),
            onImagePicked = viewModel::onCoverPicked,
            onRemoveCover = viewModel::onCoverRemoved,
            onDismiss = { activeSheet = null },
            onVideoPicked = viewModel::onVideoCoverPicked
        )

        NowPlayingSheet.Sleep -> SleepTimerSheet(
            remainingMs = state.sleepRemainingMs,
            songRemainingMs = (state.durationMs - state.positionMs).coerceAtLeast(0L),
            onStart = viewModel::onStartSleepTimer,
            onCancel = viewModel::onCancelSleepTimer,
            onDismiss = { activeSheet = null }
        )

        NowPlayingSheet.Equalizer -> EqualizerSheet(onDismiss = { activeSheet = null })
        null -> Unit
    }
}

@Composable
private fun NowPlayingContent(
    state: PlayerUiState,
    extras: NowPlayingExtras,
    showLyrics: Boolean,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onSeek: (Float) -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onChangeCoverClick: () -> Unit,
    onSleepClick: () -> Unit,
    onEqualizerClick: () -> Unit,
    onCoverClick: () -> Unit,
    onLyricsCardClick: () -> Unit,
    onEditLyricsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = rememberAnimatedCoverTheme(extras.theme)
    val content = Color.White
    val contentVariant = Color.White.copy(alpha = 0.7f)
    val inactive = Color.White.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .coverThemeBackground(theme)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = ElwenDimens.screenPadding, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Close",
                    onClick = onBackClick,
                    tint = content
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "PLAYING FROM",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = contentVariant
                    )
                    Text(
                        text = extras.playlistName ?: "Library",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(160.dp),
                        textAlign = TextAlign.Center
                    )
                }
                // Keeps the title centered
                Spacer(Modifier.size(ElwenDimens.cardActionSize))
            }

            // The flexible middle: the cover view or the lyrics view
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Crossfade(
                    targetState = showLyrics,
                    animationSpec = tween(350),
                    label = "lyrics mode"
                ) { lyricsMode ->
                    if (lyricsMode && state.lyrics != null) {
                        LyricsBody(
                            state = state,
                            lyrics = state.lyrics,
                            content = content,
                            contentVariant = contentVariant,
                            onCardClick = onLyricsCardClick,
                            onFavoriteClick = onFavoriteClick,
                            onEditClick = onEditLyricsClick
                        )
                    } else {
                        CoverBody(
                            state = state,
                            extras = extras,
                            glowColor = theme.glowA,
                            content = content,
                            contentVariant = contentVariant,
                            onCoverClick = onCoverClick,
                            onFavoriteClick = onFavoriteClick
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = formatDuration(state.positionMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = contentVariant,
                    modifier = Modifier.width(38.dp)
                )
                WaveformSeekBar(
                    progress = state.progress,
                    waveform = extras.waveform,
                    activeStart = theme.accentB,
                    activeEnd = theme.accentA,
                    inactiveColor = Color.White.copy(alpha = 0.22f),
                    onSeek = onSeek,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
                Text(
                    text = formatDuration(state.durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = contentVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(38.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onShuffleClick) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (state.shuffleEnabled) content else inactive
                    )
                }
                IconButton(onClick = onPreviousClick, modifier = Modifier.size(56.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = content,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(
                    onClick = onPlayPauseClick,
                    modifier = Modifier
                        .size(ElwenDimens.playPauseButtonSize)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                ) {
                    Crossfade(targetState = state.isPlaying, label = "play pause") { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playing) "Pause" else "Play",
                            tint = content,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                IconButton(onClick = onNextClick, modifier = Modifier.size(56.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = content,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = onRepeatClick) {
                    Icon(
                        imageVector = if (state.repeatMode == RepeatMode.One) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = if (state.repeatMode == RepeatMode.Off) inactive else content
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(28.dp), fillAlpha = 0.10f, tint = Color.White)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NowPlayingAction(
                    icon = Icons.Rounded.Add,
                    label = "Playlist",
                    iconColor = content,
                    labelColor = contentVariant,
                    onClick = onAddToPlaylistClick
                )
                NowPlayingAction(
                    icon = Icons.Rounded.Image,
                    label = "Cover",
                    iconColor = content,
                    labelColor = contentVariant,
                    onClick = onChangeCoverClick
                )
                NowPlayingAction(
                    icon = Icons.Rounded.Timer,
                    label = state.sleepRemainingMs?.let { formatDuration(it) } ?: "Sleep",
                    iconColor = content,
                    labelColor = contentVariant,
                    onClick = onSleepClick
                )
                NowPlayingAction(
                    icon = Icons.Rounded.Tune,
                    label = "EQ",
                    iconColor = content,
                    labelColor = contentVariant,
                    onClick = onEqualizerClick
                )
            }
            state.errorMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun CoverBody(
    state: PlayerUiState,
    extras: NowPlayingExtras,
    glowColor: Color,
    content: Color,
    contentVariant: Color,
    onCoverClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // The cover shrinks on short screens so the title always fits below it
        val coverMax = (maxHeight - 96.dp).coerceIn(120.dp, ElwenDimens.nowPlayingCoverSize)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
        ) {
            NowPlayingArtwork(
                key = CoverKey(state.songId, state.coverPath, state.coverVideoPath),
                isPlaying = state.isPlaying,
                playlistId = extras.playlistId,
                playlistCoverPath = extras.playlistCoverPath,
                glowColor = glowColor,
                maxCoverSize = coverMax,
                onClick = onCoverClick
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedContent(
                    targetState = TitleKey(state.songId, state.title, state.artist),
                    contentKey = { it.songId },
                    transitionSpec = {
                        (fadeIn(tween(350)) + slideInHorizontally(tween(350)) { it / 5 }) togetherWith
                                (fadeOut(tween(250)) + slideOutHorizontally(tween(250)) { -it / 5 })
                    },
                    modifier = Modifier.weight(1f),
                    label = "song title"
                ) { key ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = key.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = content,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = key.artist,
                            style = MaterialTheme.typography.titleMedium,
                            color = contentVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                GlassIconButton(
                    icon = if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    onClick = onFavoriteClick,
                    tint = content
                )
            }
        }
    }
}

// The cover and the name become a compact card on top, the lyrics fill the middle
@Composable
private fun LyricsBody(
    state: PlayerUiState,
    lyrics: String,
    content: Color,
    contentVariant: Color,
    onCardClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val scrollState = remember(state.songId) { androidx.compose.foundation.ScrollState(0) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(24.dp), fillAlpha = 0.12f, tint = Color.White)
                .clickable(onClick = onCardClick)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElwenCover(
                coverPath = state.coverPath,
                gradientColors = coverGradientFor(state.songId ?: 0L),
                iconSize = 26.dp,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = state.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            GlassIconButton(
                icon = if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                onClick = onFavoriteClick,
                size = 40.dp,
                tint = content
            )
            GlassIconButton(
                icon = Icons.Rounded.Edit,
                contentDescription = "Edit lyrics",
                onClick = onEditClick,
                size = 40.dp,
                tint = content
            )
        }
        Text(
            text = lyrics,
            style = MaterialTheme.typography.titleLarge.copy(lineHeight = 34.sp),
            color = content.copy(alpha = 0.92f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun NowPlayingArtwork(
    key: CoverKey,
    isPlaying: Boolean,
    playlistId: Long?,
    playlistCoverPath: String?,
    glowColor: Color,
    maxCoverSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coverShape = RoundedCornerShape(ElwenDimens.nowPlayingCoverCorner)
    val discProgress by animateFloatAsState(
        targetValue = if (playlistId != null) 1f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "disc progress"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(maxCoverSize)
    ) {
        val fullCoverSize = minOf(maxCoverSize, maxWidth)
        // With the disc, the cover plus half of the disc fills the whole width
        val shrunkCoverSize = minOf(fullCoverSize, maxWidth / (1f + ElwenDimens.discRatio / 2f))
        val coverSize = fullCoverSize + (shrunkCoverSize - fullCoverSize) * discProgress
        val discSize = coverSize * ElwenDimens.discRatio
        val groupWidth = coverSize * (1f + ElwenDimens.discRatio / 2f * discProgress)
        val coverX = (maxWidth - groupWidth) / 2

        if (discProgress > 0f) {
            SpinningDisc(
                coverPath = playlistCoverPath,
                gradientColors = coverGradientFor((playlistId ?: 0L) + 1),
                isSpinning = isPlaying,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    // Starts hidden under the cover, ends with its center on the cover's edge
                    .offset(x = coverX + coverSize / 2 - discSize / 2 + coverSize / 2 * discProgress)
                    .size(discSize)
                    .alpha(discProgress)
            )
        }

        AnimatedContent(
            targetState = key,
            contentKey = { it.songId },
            transitionSpec = {
                (fadeIn(tween(400)) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(400)
                )) togetherWith
                        fadeOut(tween(250))
            },
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = coverX),
            label = "cover"
        ) { coverKey ->
            Box(
                modifier = Modifier
                    .size(coverSize)
                    .shadow(
                        elevation = 40.dp,
                        shape = coverShape,
                        ambientColor = glowColor.copy(alpha = 0.6f),
                        spotColor = glowColor.copy(alpha = 0.6f)
                    )
                    .clip(coverShape)
                    .clickable(onClick = onClick)
            ) {
                ElwenCover(
                    coverPath = coverKey.coverPath,
                    gradientColors = coverGradientFor(coverKey.songId ?: 0L),
                    iconSize = 120.dp,
                    modifier = Modifier.fillMaxSize()
                )
                // The still frame above stays visible until the first video frame is drawn
                if (coverKey.coverVideoPath != null) {
                    CoverVideo(
                        videoPath = coverKey.coverVideoPath,
                        isPlaying = isPlaying,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun NowPlayingAction(
    icon: ImageVector,
    label: String,
    iconColor: Color,
    labelColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor
        )
    }
}

private val previewWaveform = List(60) { 0.3f + 0.65f * abs(sin(it * 0.45f)) }

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun NowPlayingContentPreview() {
    ElwenTheme {
        NowPlayingContent(
            state = PlayerUiState(
                songId = 1,
                title = "Midnight Drive",
                artist = "Lunar Echo",
                isFavorite = true,
                isPlaying = true,
                positionMs = 88_000,
                durationMs = 222_000,
                shuffleEnabled = true,
                repeatMode = RepeatMode.All,
                lyrics = "First line of the lyrics\nSecond line of the lyrics"
            ),
            extras = NowPlayingExtras(
                waveform = previewWaveform,
                playlistId = 1,
                playlistName = "Chill Vibes"
            ),
            showLyrics = false,
            onBackClick = {},
            onFavoriteClick = {},
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {},
            onShuffleClick = {},
            onRepeatClick = {},
            onSeek = {},
            onAddToPlaylistClick = {},
            onChangeCoverClick = {},
            onSleepClick = {},
            onEqualizerClick = {},
            onCoverClick = {},
            onLyricsCardClick = {},
            onEditLyricsClick = {}
        )
    }
}