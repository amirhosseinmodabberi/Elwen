package com.shinewhite.elwen.ui.screens.player

import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

// A separate muted player, so the song's own playback is never touched
@Composable
fun CoverVideo(
    videoPath: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var aspectRatio by remember(videoPath) { mutableFloatStateOf(1f) }
    val player = remember(videoPath) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ONE
            setMediaItem(MediaItem.fromUri(Uri.fromFile(File(videoPath))))
            prepare()
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    aspectRatio =
                        videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
                }
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    // The video moves only while music plays and the app is on screen
    LaunchedEffect(player, isPlaying, lifecycleState) {
        player.playWhenReady = isPlaying && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    }

    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val side = maxWidth
        // The video is scaled to fill the square and the extra part is cropped
        val videoWidth = if (aspectRatio >= 1f) side * aspectRatio else side
        val videoHeight = if (aspectRatio >= 1f) side else side / aspectRatio

        AndroidView(
            factory = { TextureView(it) },
            update = { player.setVideoTextureView(it) },
            modifier = Modifier
                .requiredSize(videoWidth, videoHeight)
                .align(Alignment.Center)
        )
    }
}