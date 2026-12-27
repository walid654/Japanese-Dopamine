package com.example.ui.screens

import android.media.MediaPlayer
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.N5ListeningChapter
import com.example.data.model.N5ListeningQuestion
import com.example.data.repository.JapaneseContentRepository
import com.example.ui.components.AmbientBottomGradientBackground
import com.example.ui.components.DopamineTopBar
import com.example.ui.components.FilterChipItem
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun N5ListeningQuizScreen(
    repository: JapaneseContentRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val chapters = remember { repository.getN5ListeningQuizChapters() }
    val allQuestions = remember(chapters) { chapters.flatMap { it.questions } }
    val totalCount = allQuestions.size

    var selectedChapterFilter by remember { mutableStateOf<Int?>(null) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    var isSubmitted by remember { mutableStateOf(false) }
    var zoomedQuestion by remember { mutableStateOf<N5ListeningQuestion?>(null) }

    // MediaPlayer state
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var activeQuestionId by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(1) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

    fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        activeQuestionId = null
        isPlaying = false
        currentPosMs = 0
        durationMs = 1
    }

    fun applySpeedIfPlaying(mp: MediaPlayer?, speed: Float) {
        if (mp != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val params = mp.playbackParams
                params.speed = speed
                mp.playbackParams = params
            } catch (_: Exception) {
            }
        }
    }

    fun togglePlayQuestion(question: N5ListeningQuestion) {
        val resId = if (question.audioResId != 0) {
            question.audioResId
        } else {
            context.resources.getIdentifier(question.audioResName, "raw", context.packageName)
        }
        if (resId == 0) return

        if (activeQuestionId == question.id && mediaPlayer != null) {
            try {
                if (mediaPlayer?.isPlaying == true) {
                    mediaPlayer?.pause()
                    isPlaying = false
                } else {
                    mediaPlayer?.start()
                    applySpeedIfPlaying(mediaPlayer, playbackSpeed)
                    isPlaying = true
                }
            } catch (_: Exception) {
                releasePlayer()
            }
        } else {
            releasePlayer()
            try {
                val mp = MediaPlayer.create(context, resId) ?: return
                mediaPlayer = mp
                activeQuestionId = question.id
                durationMs = mp.duration.coerceAtLeast(1)
                currentPosMs = 0
                mp.setOnCompletionListener {
                    isPlaying = false
                    currentPosMs = 0
                    try {
                        it.seekTo(0)
                    } catch (_: Exception) {
                    }
                }
                mp.start()
                applySpeedIfPlaying(mp, playbackSpeed)
                isPlaying = true
            } catch (e: Exception) {
                e.printStackTrace()
                releasePlayer()
            }
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        while (isPlaying && mediaPlayer != null) {
            try {
                currentPosMs = mediaPlayer?.currentPosition ?: 0
                durationMs = (mediaPlayer?.duration ?: 1).coerceAtLeast(1)
            } catch (_: Exception) {
            }
            delay(180)
        }
    }

    DisposableEffect(Unit) {
        onDispose { releasePlayer() }
    }

    BackHandler {
        releasePlayer()
        onBack()
    }

    val visibleChapters = remember(chapters, selectedChapterFilter) {
        if (selectedChapterFilter == null) chapters
        else chapters.filter { it.chapter == selectedChapterFilter }
    }

    val answeredCount = selectedAnswers.size
    val totalCorrectCount = remember(isSubmitted, selectedAnswers.toMap()) {
        if (!isSubmitted) 0
        else allQuestions.count { q -> selectedAnswers[q.id] == q.correctOption }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AmbientBottomGradientBackground()

        Scaffold(
            topBar = {
                DopamineTopBar(
                    title = "N5 Listening Quiz",
                    subtitle = "聴解 · অধ্যায় ১–৪ · মোট ${toBnDigits(totalCount)}টি প্রশ্ন",
                    onBackClick = {
                        releasePlayer()
                        onBack()
                    },
                    centerTitle = true
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Top progress + chapter filter bar
                Surface(
                    color = DopamineCard.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, DopamineOutline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isSubmitted) {
                                        "মোট স্কোর: ${toBnDigits(totalCorrectCount)} / ${toBnDigits(totalCount)}"
                                    } else {
                                        "উত্তর দেওয়া হয়েছে: ${toBnDigits(answeredCount)} / ${toBnDigits(totalCount)}"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSubmitted) DopamineEmerald else DopamineTextPrimary
                                )
                                Text(
                                    text = if (isSubmitted) {
                                        val pct = if (totalCount > 0) (totalCorrectCount * 100) / totalCount else 0
                                        "সঠিকতার হার: ${toBnDigits(pct)}% • প্রতিটি অধ্যায়ের সঠিক উত্তর নিচে দেখুন"
                                    } else {
                                        "প্রতিটি প্রশ্নের অডিও শুনুন, ছবি দেখুন এবং সঠিক অপশন বাছাই করুন"
                                    },
                                    fontSize = 11.5.sp,
                                    color = DopamineTextSecondary
                                )
                            }

                            if (isSubmitted) {
                                FilledTonalButton(
                                    onClick = {
                                        selectedAnswers.clear()
                                        isSubmitted = false
                                        releasePlayer()
                                    },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = DopamineCardElevated,
                                        contentColor = DopamineAmber
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("n5_quiz_top_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "আবার দিন",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("আবার দিন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = {
                                if (totalCount == 0) 0f
                                else if (isSubmitted) totalCorrectCount.toFloat() / totalCount
                                else answeredCount.toFloat() / totalCount
                            },
                            color = if (isSubmitted) DopamineEmerald else DopamineCrimson,
                            trackColor = DopamineOutline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChipItem(
                                label = "সব অধ্যায়",
                                isSelected = selectedChapterFilter == null,
                                onClick = { selectedChapterFilter = null }
                            )
                            chapters.forEach { ch ->
                                FilterChipItem(
                                    label = ch.titleBn,
                                    isSelected = selectedChapterFilter == ch.chapter,
                                    onClick = { selectedChapterFilter = ch.chapter }
                                )
                            }
                        }
                    }
                }

                // Serial list of chapters and questions
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    visibleChapters.forEach { chapter ->
                        item(key = "chapter_header_${chapter.chapter}", contentType = "chapter_header") {
                            ChapterSectionHeader(
                                chapter = chapter,
                                isSubmitted = isSubmitted,
                                correctInChapter = chapter.questions.count {
                                    selectedAnswers[it.id] == it.correctOption
                                }
                            )
                        }

                        items(
                            items = chapter.questions,
                            key = { it.id },
                            contentType = { "quiz_question" }
                        ) { question ->
                            val isActive = activeQuestionId == question.id
                            N5QuizQuestionCard(
                                question = question,
                                selectedOption = selectedAnswers[question.id],
                                isSubmitted = isSubmitted,
                                isAudioActive = isActive,
                                isAudioPlaying = isActive && isPlaying,
                                currentPosMs = if (isActive) currentPosMs else 0,
                                totalDurationMs = if (isActive) durationMs else 1,
                                playbackSpeed = playbackSpeed,
                                onTogglePlay = { togglePlayQuestion(question) },
                                onSeek = { targetMs ->
                                    if (isActive && mediaPlayer != null) {
                                        try {
                                            mediaPlayer?.seekTo(targetMs)
                                            currentPosMs = targetMs
                                        } catch (_: Exception) {
                                        }
                                    }
                                },
                                onCycleSpeed = {
                                    val nextSpeed = when (playbackSpeed) {
                                        1.0f -> 1.2f
                                        1.2f -> 0.8f
                                        else -> 1.0f
                                    }
                                    playbackSpeed = nextSpeed
                                    if (isActive && isPlaying) {
                                        applySpeedIfPlaying(mediaPlayer, nextSpeed)
                                    }
                                },
                                onSelectOption = { chosen ->
                                    if (!isSubmitted) {
                                        selectedAnswers[question.id] = chosen
                                    }
                                },
                                onZoomImage = { zoomedQuestion = question }
                            )
                        }
                    }

                    // Bottom Submit / Retry action card
                    item(key = "quiz_footer_actions", contentType = "footer_actions") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = DopamineCard,
                            border = BorderStroke(
                                1.5.dp,
                                if (isSubmitted) DopamineEmerald.copy(alpha = 0.6f) else DopamineCrimson.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (isSubmitted) {
                                    Text(
                                        text = "কুইজ সম্পন্ন হয়েছে!",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DopamineEmerald
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "আপনার স্কোর: ${toBnDigits(totalCorrectCount)} / ${toBnDigits(totalCount)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DopamineTextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            selectedAnswers.clear()
                                            isSubmitted = false
                                            releasePlayer()
                                            scope.launch { listState.animateScrollToItem(0) }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DopamineCrimson,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("n5_quiz_retry_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "আবার দাও",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "সব প্রশ্ন উত্তর দেওয়ার পর ফলাফল দেখতে নিচে ক্লিক করুন",
                                        fontSize = 12.5.sp,
                                        color = DopamineTextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            isSubmitted = true
                                            scope.launch { listState.animateScrollToItem(0) }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DopamineCrimson,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("n5_quiz_submit_button")
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "জমা দাও (${toBnDigits(answeredCount)}/${toBnDigits(totalCount)})",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-screen zoom dialog for question images
    zoomedQuestion?.let { q ->
        val resId = resolveImageResId(q)
        if (resId != 0) {
            Dialog(
                onDismissRequest = { zoomedQuestion = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    color = DopamineDeepNight.copy(alpha = 0.96f),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "অধ্যায় ${toBnDigits(q.chapter)} • প্রশ্ন ${toBnDigits(q.number)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DopamineAmber
                            )
                            IconButton(
                                onClick = { zoomedQuestion = null },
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
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = "অধ্যায় ${q.chapter} প্রশ্ন ${q.number} বড় ছবি",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterSectionHeader(
    chapter: N5ListeningChapter,
    isSubmitted: Boolean,
    correctInChapter: Int
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DopamineCardElevated,
        border = BorderStroke(1.dp, DopamineAmber.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .testTag("n5_quiz_chapter_header_${chapter.chapter}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DopamineCrimson.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = toBnDigits(chapter.chapter),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = DopamineCrimson
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${chapter.titleBn} • ${chapter.titleJp}",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DopamineTextPrimary
                    )
                    if (chapter.subtitleBn.isNotBlank()) {
                        Text(
                            text = chapter.subtitleBn,
                            fontSize = 12.sp,
                            color = DopamineAmber
                        )
                    }
                }
            }

            if (isSubmitted) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DopamineEmerald.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, DopamineEmerald.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${toBnDigits(correctInChapter)}/${toBnDigits(chapter.questions.size)}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DopamineEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun N5QuizQuestionCard(
    question: N5ListeningQuestion,
    selectedOption: Int?,
    isSubmitted: Boolean,
    isAudioActive: Boolean,
    isAudioPlaying: Boolean,
    currentPosMs: Int,
    totalDurationMs: Int,
    playbackSpeed: Float,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onCycleSpeed: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onZoomImage: () -> Unit
) {
    val imageResId = resolveImageResId(question)
    val isCorrect = isSubmitted && selectedOption == question.correctOption
    val isWrong = isSubmitted && selectedOption != null && selectedOption != question.correctOption

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DopamineCard,
        border = BorderStroke(
            width = if (isAudioPlaying || isCorrect || isWrong) 1.5.dp else 1.dp,
            color = when {
                isCorrect -> DopamineEmerald
                isWrong -> DopamineCrimson
                isAudioPlaying -> DopamineAmber
                else -> DopamineOutline
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("n5_quiz_card_${question.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Card Header: Chapter & Question Number + Result badge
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
                        text = "অধ্যায় ${toBnDigits(question.chapter)} · প্রশ্ন ${toBnDigits(question.number)}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DopamineAmber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (isSubmitted) {
                    val badgeText = when {
                        isCorrect -> "সঠিক ✓"
                        selectedOption == null -> "উত্তর দেওয়া হয়নি • সঠিক: ${question.correctOption}"
                        else -> "ভুল • সঠিক: ${question.correctOption}"
                    }
                    val badgeColor = if (isCorrect) DopamineEmerald else DopamineCrimson
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (selectedOption != null) {
                    Text(
                        text = "নির্বাচিত: $selectedOption",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DopamineCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Audio Player Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DopamineCardElevated,
                border = BorderStroke(
                    1.dp,
                    if (isAudioPlaying) DopamineCrimson.copy(alpha = 0.7f) else DopamineOutline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onTogglePlay,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isAudioPlaying) DopamineCrimson else DopamineCard)
                                .testTag("n5_quiz_play_${question.id}")
                        ) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isAudioPlaying) "বিরতি" else "অডিও প্লে করুন",
                                tint = if (isAudioPlaying) Color.White else DopamineAmber,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAudioPlaying) {
                                    "শোনা হচ্ছে · প্রশ্ন ${toBnDigits(question.number)}"
                                } else {
                                    "লিসেনিং অডিও (প্রশ্ন ${toBnDigits(question.number)})"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAudioPlaying) DopamineAmber else DopamineTextPrimary
                            )
                            Text(
                                text = if (isAudioActive) {
                                    "${formatQuizTime(currentPosMs)} / ${formatQuizTime(totalDurationMs)}"
                                } else {
                                    "প্লে করতে ট্যাপ করুন"
                                },
                                fontSize = 11.sp,
                                color = DopamineTextSecondary
                            )
                        }

                        FilledTonalButton(
                            onClick = onCycleSpeed,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = DopamineCard,
                                contentColor = DopamineAmber
                            ),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("${playbackSpeed}x", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isAudioActive) {
                        Slider(
                            value = (currentPosMs.toFloat() / totalDurationMs.coerceAtLeast(1)).coerceIn(0f, 1f),
                            onValueChange = { frac -> onSeek((frac * totalDurationMs).toInt()) },
                            colors = SliderDefaults.colors(
                                thumbColor = DopamineCrimson,
                                activeTrackColor = DopamineCrimson,
                                inactiveTrackColor = DopamineOutline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Image or Audio-Only Indicator above options
            if (imageResId != 0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, DopamineOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onZoomImage)
                        .testTag("n5_quiz_image_${question.id}")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = imageResId),
                            contentDescription = "অধ্যায় ${question.chapter} প্রশ্ন ${question.number} ছবি",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Surface(
                            shape = CircleShape,
                            color = DopamineDeepNight.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = "ছবি বড় করে দেখুন",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DopamineCardElevated.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, DopamineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = DopamineCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "অডিও-ভিত্তিক প্রশ্ন (ছবি নেই) — অডিও শুনে ১, ২ বা ৩ বাছাই করুন",
                            fontSize = 12.sp,
                            color = DopamineTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Option buttons (1..optionCount)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (opt in 1..question.optionCount) {
                    val isSelected = selectedOption == opt
                    val isCorrectOption = opt == question.correctOption

                    val containerColor = when {
                        isSubmitted && isCorrectOption -> DopamineEmerald.copy(alpha = 0.22f)
                        isSubmitted && isSelected && !isCorrectOption -> DopamineCrimson.copy(alpha = 0.22f)
                        !isSubmitted && isSelected -> DopamineCrimson.copy(alpha = 0.24f)
                        else -> DopamineCardElevated
                    }
                    val borderColor = when {
                        isSubmitted && isCorrectOption -> DopamineEmerald
                        isSubmitted && isSelected && !isCorrectOption -> DopamineCrimson
                        !isSubmitted && isSelected -> DopamineCrimson
                        else -> DopamineOutline
                    }
                    val textColor = when {
                        isSubmitted && isCorrectOption -> DopamineEmerald
                        isSubmitted && isSelected && !isCorrectOption -> DopamineCrimson
                        !isSubmitted && isSelected -> Color.White
                        else -> DopamineTextPrimary
                    }

                    Surface(
                        onClick = { onSelectOption(opt) },
                        enabled = !isSubmitted,
                        shape = RoundedCornerShape(12.dp),
                        color = containerColor,
                        border = BorderStroke(if (isSelected || (isSubmitted && isCorrectOption)) 1.8.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("n5_quiz_${question.id}_opt_$opt")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Text(
                                text = when {
                                    isSubmitted && isCorrectOption -> "$opt ✓"
                                    isSubmitted && isSelected && !isCorrectOption -> "$opt ✕"
                                    else -> "$opt"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun resolveImageResId(question: N5ListeningQuestion): Int {
    if (question.imageResId != 0) return question.imageResId
    val name = question.imageResName ?: return 0
    val context = LocalContext.current
    return remember(name) {
        context.resources.getIdentifier(name, "drawable", context.packageName)
    }
}

private fun formatQuizTime(millis: Int): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format("%02d:%02d", mins, secs)
}

private fun toBnDigits(number: Int): String {
    val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return number.toString().map { ch ->
        if (ch in '0'..'9') bnDigits[ch - '0'] else ch
    }.joinToString("")
}
