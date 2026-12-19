/**
 * lyonmusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Spotify-style language list for lyrics translation.
 * Adapted from Music (xian) LyricsLanguagePicker UX; wired to Lyon preferences.
 */

package com.music.lyon.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.music.lyon.constants.LanguageCodeToName

/**
 * Curated translate targets shown in the picker (Spotify-like list).
 * Codes must exist in [LanguageCodeToName] / translator backends.
 */
data class LyricsTranslateOption(
    val code: String?,
    val label: String,
)

private fun defaultTranslateOptions(): List<LyricsTranslateOption> {
    val preferred = listOf(
        "id" to "Indonesia",
        "en" to "English",
        "de" to "Jerman",
        "pt" to "Portugis",
        "fr" to "Prancis",
        "ru" to "Rusia",
        "es" to "Spanyol",
        "fil" to "Tagalog",
        "tr" to "Turki",
        "ja" to "Jepang",
        "ko" to "Korea",
        "zh-CN" to "Cina (Sederhana)",
        "vi" to "Vietnam",
        "ar" to "Arab",
        "hi" to "Hindi",
        "th" to "Thai",
        "it" to "Italia",
        "nl" to "Belanda",
    )
    return preferred.map { (code, fallback) ->
        LyricsTranslateOption(
            code = code,
            label = LanguageCodeToName[code] ?: fallback
        )
    }
}

/**
 * Bottom sheet: first row disables translation; other rows set target language.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsTranslateLanguageSheet(
    currentLanguageCode: String,
    translationEnabled: Boolean,
    onDisableTranslation: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val options = remember { defaultTranslateOptions() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Terjemahkan lirik",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item(key = "off") {
                    LanguageRow(
                        label = "Nonaktif",
                        selected = !translationEnabled,
                        onClick = {
                            onDisableTranslation()
                            onDismiss()
                        }
                    )
                }
                items(options, key = { it.code ?: it.label }) { option ->
                    val code = option.code ?: return@items
                    LanguageRow(
                        label = option.label,
                        selected = translationEnabled && currentLanguageCode == code,
                        onClick = {
                            onSelectLanguage(code)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
