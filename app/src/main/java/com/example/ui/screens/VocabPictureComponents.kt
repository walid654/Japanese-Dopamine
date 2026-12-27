package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.LearningItem
import com.example.data.model.VocabVisualSpec
import com.example.ui.components.AudioSpeakerButton
import com.example.ui.components.BookmarkStarButton
import com.example.ui.components.VocabPictureCardArt
import com.example.ui.theme.*

@Composable
fun VocabPictureGridCard(
    item: LearningItem,
    visualSpec: VocabVisualSpec?,
    isBookmarked: Boolean,
    isSpeaking: Boolean,
    onCardClick: () -> Unit,
    onSpeak: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onCardClick,
        shape = RoundedCornerShape(18.dp),
        color = DopamineCard,
        border = BorderStroke(
            width = if (isSpeaking) 1.5.dp else 1.dp,
            color = if (isSpeaking) DopamineCrimson else DopamineOutline
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("vocab_picture_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VocabPictureCardArt(
                spec = visualSpec,
                cornerRadius = 14.dp,
                isCompact = false,
                showCaptionPill = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.japanese,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = DopamineTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = item.romaji,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = DopamineAmber,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = item.bangla,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = DopamineEmerald,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp,
                modifier = Modifier.defaultMinSize(minHeight = 36.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AudioSpeakerButton(
                    onClick = onSpeak,
                    isSpeaking = isSpeaking,
                    size = 38
                )
                BookmarkStarButton(
                    isBookmarked = isBookmarked,
                    onToggle = onToggleBookmark,
                    size = 38
                )
            }
        }
    }
}

@Composable
fun VocabPictureSpotlightDialog(
    items: List<LearningItem>,
    currentIndex: Int,
    visualLookup: (String) -> VocabVisualSpec?,
    bookmarkedIds: Set<String>,
    isSpeaking: Boolean,
    onIndexChange: (Int) -> Unit,
    onSpeak: (LearningItem) -> Unit,
    onToggleBookmark: (LearningItem) -> Unit,
    onDismiss: () -> Unit
) {
    val safeIndex = currentIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val item = items.getOrNull(safeIndex) ?: return
    val spec = visualLookup(item.id)
    val isBookmarked = bookmarkedIds.contains(item.id)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DopamineCard,
            border = BorderStroke(1.5.dp, DopamineOutline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("vocab_spotlight_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DopamineCardElevated
                    ) {
                        Text(
                            text = "Lesson ${item.lesson} • ${safeIndex + 1}/${items.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DopamineAmber,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BookmarkStarButton(
                            isBookmarked = isBookmarked,
                            onToggle = { onToggleBookmark(item) },
                            size = 40
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(DopamineCardElevated)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = DopamineTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                VocabPictureCardArt(
                    spec = spec,
                    cornerRadius = 20.dp,
                    isCompact = false,
                    showCaptionPill = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = item.japanese,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = DopamineTextPrimary,
                    textAlign = TextAlign.Center,
                    lineHeight = 40.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.romaji,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DopamineAmber,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DopamineEmerald.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, DopamineEmerald.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = item.bangla,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DopamineEmerald,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Prev / Audio / Next Navigation Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (safeIndex > 0) onIndexChange(safeIndex - 1) },
                        enabled = safeIndex > 0,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (safeIndex > 0) DopamineCardElevated else DopamineCardElevated.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "পূর্ববর্তী শব্দ",
                            tint = if (safeIndex > 0) DopamineTextPrimary else DopamineTextSecondary.copy(alpha = 0.35f)
                        )
                    }

                    AudioSpeakerButton(
                        onClick = { onSpeak(item) },
                        isSpeaking = isSpeaking,
                        size = 56
                    )

                    IconButton(
                        onClick = { if (safeIndex < items.lastIndex) onIndexChange(safeIndex + 1) },
                        enabled = safeIndex < items.lastIndex,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (safeIndex < items.lastIndex) DopamineCrimson else DopamineCardElevated.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "পরবর্তী শব্দ",
                            tint = if (safeIndex < items.lastIndex) Color.White else DopamineTextSecondary.copy(alpha = 0.35f)
                        )
                    }
                }
            }
        }
    }
}
