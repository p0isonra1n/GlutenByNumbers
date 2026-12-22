package com.glutenbynumbers.app.data

import android.content.Context

/**
 * Lightweight SharedPreferences store for bookmarked / watchlist additive codes.
 */
class BookmarkStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSavedCodes(): Set<String> =
        prefs.getStringSet(KEY_SAVED_CODES, emptySet())?.toSet() ?: emptySet()

    fun saveCodes(codes: Set<String>) {
        prefs.edit().putStringSet(KEY_SAVED_CODES, codes).apply()
    }

    companion object {
        private const val PREFS_NAME = "gluten_by_numbers_prefs"
        private const val KEY_SAVED_CODES = "saved_additive_codes"
    }
}
