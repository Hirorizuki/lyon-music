/**
 * lyonmusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.music.lyon.models

import com.music.innertube.models.YTItem
import com.music.lyon.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<YTItem>,
)
