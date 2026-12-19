/**
 * lyonmusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.music.lyon.lyrics

import android.content.Context
import com.music.lyon.betterlyrics.BetterLyrics
import com.music.lyon.constants.EnableBetterLyricsPortatoKey
import com.music.lyon.utils.dataStore
import com.music.lyon.utils.get

object BetterLyricsPortatoLyricsProvider : LyricsProvider {
    override val name = "BetterLyricsPortato"

    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableBetterLyricsPortatoKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = BetterLyrics.getPortatoLyrics(title, artist, duration, album)

    override suspend fun getAllLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
        callback: (String) -> Unit,
    ) {
        BetterLyrics.getAllPortatoLyrics(title, artist, duration, album, callback)
    }
}

