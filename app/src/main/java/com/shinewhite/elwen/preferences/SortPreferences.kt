package com.shinewhite.elwen.preferences

import android.content.Context
import com.shinewhite.elwen.database.model.SongSortOrder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SortPreferences @Inject constructor(
    @ApplicationContext context: Context
) {

    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    private val _sortOrder = MutableStateFlow(readSortOrder())
    val sortOrder: StateFlow<SongSortOrder> = _sortOrder.asStateFlow()

    fun setSortOrder(order: SongSortOrder) {
        preferences.edit().putString(KEY_SORT_ORDER, order.name).apply()
        _sortOrder.value = order
    }

    private fun readSortOrder(): SongSortOrder {
        val saved = preferences.getString(KEY_SORT_ORDER, null)
        return SongSortOrder.entries.firstOrNull { it.name == saved } ?: SongSortOrder.Title
    }

    private companion object {
        const val FILE_NAME = "elwen_preferences"
        const val KEY_SORT_ORDER = "song_sort_order"
    }
}