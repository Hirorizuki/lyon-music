/**
 * lyonmusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Spotify-style lyrics sheet: collapsed preview at the bottom, drag/tap to expand full lyrics.
 * Translation language picker adapted from Music (xian) UX, using Lyon LyricsTranslationHelper.
 */

package com.music.lyon.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.lyon.LocalDatabase
import com.music.lyon.LocalPlayerConnection
import com.music.lyon.R
import com.music.lyon.constants.LanguageCodeToName
import com.music.lyon.constants.LyricsPeekHeight
import com.music.lyon.constants.TranslateLanguageKey
import com.music.lyon.constants.TranslateLyricsKey
import com.music.lyon.constants.TranslateModeKey
import com.music.lyon.db.entities.LyricsEntity
import com.music.lyon.di.LyricsHelperEntryPoint
import com.music.lyon.lyrics.LyricsTranslationHelper
import com.music.lyon.lyrics.LyricsUtils
import com.music.lyon.models.MediaMetadata
import com.music.lyon.ui.component.BottomSheet
import com.music.lyon.ui.component.BottomSheetState
import com.music.lyon.ui.component.Lyrics
import com.music.lyon.utils.rememberPreference
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LyricsBottomSheet(
    state: BottomSheetState,
    mediaMetadata: MediaMetadata?,
    positionProvider: () -> Long,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val playerConnection = LocalPlayerConnection.current ?: return
    val currentLyrics by playerConnection.currentLyrics.collectAsState(initial = null)
    val context = LocalContext.current
    val database = LocalDatabase.current
    val scope = rememberCoroutineScope()

    var translateLanguage by rememberPreference(TranslateLanguageKey, "id")
    var translateMode by rememberPreference(TranslateModeKey, "Literal")
    var translateEnabled by rememberPreference(TranslateLyricsKey, defaultValue = false)
    var showLangSheet by remember { mutableStateOf(false) }

    // Ensure lyrics are loaded when metadata is present
    LaunchedEffect(mediaMetadata?.id, currentLyrics) {
        if (mediaMetadata != null && currentLyrics == null) {
            delay(400)
            withContext(Dispatchers.IO) {
                try {
                    val entryPoint = EntryPointAccessors.fromApplication(
                        context.applicationContext,
                        LyricsHelperEntryPoint::class.java
                    )
                    val fetched = entryPoint.lyricsHelper().getLyrics(mediaMetadata)
                    database.query {
                        upsert(
                            LyricsEntity(
                                mediaMetadata.id,
                                fetched.lyrics,
                                fetched.provider
                            )
                        )
                    }
                } catch (_: Exception) {
                }
            }
        }
    }

    var previewTick by remember { mutableStateOf(0) }
    LaunchedEffect(mediaMetadata?.id, state.isCollapsed) {
        while (state.isCollapsed) {
            previewTick++
            delay(400)
        }
    }

    val previewLines = remember(currentLyrics, previewTick) {
        val raw = currentLyrics?.lyrics?.trim().orEmpty()
        if (raw.isEmpty()) emptyList()
        else {
            val parsed = runCatching {
                LyricsUtils.parseLyrics(raw)
            }.getOrNull()
            if (parsed.isNullOrEmpty()) {
                raw.lines().filter { it.isNotBlank() }.take(3)
            } else {
                val pos = positionProvider()
                val idx = parsed.indexOfLast { it.time <= pos }.coerceAtLeast(0)
                parsed.drop(idx).take(3).map { it.text }
            }
        }
    }

    BottomSheet(
        state = state,
        modifier = modifier,
        background = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(backgroundColor.copy(alpha = 0.92f))
            )
        },
        collapsedContent = {
            SpotifyLyricsPeekCard(
                previewLines = previewLines,
                contentColor = contentColor,
                translateEnabled = translateEnabled,
                translateLanguageLabel = LanguageCodeToName[translateLanguage]
                    ?: translateLanguage.uppercase(),
                onExpand = { state.expandSoft() },
                onOpenTranslate = { showLangSheet = true },
            )
        },
        content = {
            Column(Modifier.fillMaxSize()) {
                // Top bar: grabber + translate
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { state.collapseSoft() }) {
                        Text(
                            text = stringResource(R.string.lyrics),
                            color = contentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = { showLangSheet = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Translate,
                            contentDescription = "Translate",
                            tint = if (translateEnabled) contentColor else contentColor.copy(alpha = 0.55f)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Lyrics(
                        sliderPositionProvider = { positionProvider() },
                        showLyrics = true,
                    )
                }
            }
        }
    )

    if (showLangSheet) {
        LyricsTranslateLanguageSheet(
            currentLanguageCode = translateLanguage,
            translationEnabled = translateEnabled,
            onDisableTranslation = {
                translateEnabled = false
                LyricsTranslationHelper.triggerClearTranslations()
            },
            onSelectLanguage = { code ->
                translateLanguage = code
                translateEnabled = true
                LyricsTranslationHelper.triggerManualTranslation()
            },
            onDismiss = { showLangSheet = false }
        )
    }
}

@Composable
private fun BoxScope.SpotifyLyricsPeekCard(
    previewLines: List<String>,
    contentColor: Color,
    translateEnabled: Boolean,
    translateLanguageLabel: String,
    onExpand: () -> Unit,
    onOpenTranslate: () -> Unit,
) {
    val cardBg = contentColor.copy(alpha = 0.12f)
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onExpand
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Pratinjau lirik",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor.copy(alpha = 0.9f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (translateEnabled) {
                    Text(
                        text = translateLanguageLabel.substringBefore(" ("),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.7f),
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Translate,
                    contentDescription = "Translate",
                    tint = contentColor.copy(alpha = if (translateEnabled) 0.95f else 0.55f),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenTranslate
                        )
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (previewLines.isEmpty()) {
            Text(
                text = "Lirik tidak tersedia",
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.55f)
            )
        } else {
            previewLines.forEachIndexed { index, line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = if (index == 0) 16.sp else 14.sp,
                        fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = contentColor.copy(alpha = if (index == 0) 0.95f else 0.55f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tampilkan lirik",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = contentColor.copy(alpha = 0.8f),
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(contentColor.copy(alpha = 0.14f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
