package com.shinewhite.elwen.ui.components

import android.content.ContentUris
import android.content.Context
import android.content.IntentSender
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.repository.SongRepository
import com.shinewhite.elwen.player.PlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SongActionsViewmodel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songRepository: SongRepository,
    private val playerController: PlayerController
) : ViewModel() {

    private var pendingDeleteId: Long? = null

    // Android asks the user once more before it deletes a file this app does not own
    fun createDeleteRequest(songId: Long): Result<IntentSender> = runCatching {
        val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, songId)
        val sender = MediaStore.createDeleteRequest(context.contentResolver, listOf(uri)).intentSender
        pendingDeleteId = songId
        sender
    }

    fun onDeleteResult(deleted: Boolean) {
        val songId = pendingDeleteId ?: return
        pendingDeleteId = null
        if (!deleted) return
        playerController.removeFromQueue(songId)
        viewModelScope.launch { songRepository.removeSongRecord(songId) }
    }
}