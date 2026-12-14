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

    private var pendingDeleteIds: List<Long> = emptyList()

    // Android asks the user once more before it deletes files this app does not own
    fun createDeleteRequest(songIds: List<Long>): Result<IntentSender> = runCatching {
        val uris = songIds.map {
            ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, it)
        }
        val sender = MediaStore.createDeleteRequest(context.contentResolver, uris).intentSender
        pendingDeleteIds = songIds
        sender
    }

    fun onDeleteResult(deleted: Boolean) {
        val ids = pendingDeleteIds
        pendingDeleteIds = emptyList()
        if (!deleted || ids.isEmpty()) return
        ids.forEach { playerController.removeFromQueue(it) }
        viewModelScope.launch { songRepository.removeSongRecords(ids) }
    }

    fun playNext(songId: Long) {
        viewModelScope.launch {
            songRepository.getSong(songId)?.let { playerController.playNext(it) }
        }
    }
}