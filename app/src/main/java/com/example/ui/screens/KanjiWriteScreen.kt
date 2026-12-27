package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LearningItem
import com.example.ui.components.AmbientBottomGradientBackground
import com.example.ui.components.AudioSpeakerButton
import com.example.ui.components.DopamineTopBar
import com.example.ui.components.FilterChipItem
import com.example.ui.theme.*
import com.example.util.KanjiWriteEvaluation
import com.example.util.KanjiWriteRecognizer
import com.example.util.StrokePoint
import com.example.util.TtsManager
import kotlin.math.roundToInt

private enum class KanjiWriteStage {
    SETUP,
    PRACTICE
}

private data class NumberedKanjiItem(
    val serialNumber: Int,
    val item: LearningItem
)

@Composable
fun KanjiWriteScreen(
    allKanjiItems: List<LearningItem>,
    ttsManager: TtsManager,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numberedKanji = remember(allKanjiItems) {
        allKanjiItems.mapIndexed { index, item ->
            NumberedKanjiItem(serialNumber = index + 1, item = item)
        }
    }

    var stage by remember { mutableStateOf(KanjiWriteStage.SETUP) }
    var selectionInput by remember { mutableStateOf("1-10") }
    var shuffleOrder by remember { mutableStateOf(false) }
    var practiceQueue by remember { mutableStateOf<List<NumberedKanjiItem>>(emptyList()) }

    val selectedNumbers = remember(selectionInput, numberedKanji.size) {
        KanjiWriteRecognizer.parseKanjiSelectionInput(selectionInput, numberedKanji.size)
    }

    when (stage) {
        KanjiWriteStage.SETUP -> {
            BackHandler { onBack() }
            KanjiWriteSetupView(
                numberedKanji = numberedKanji,
                selectionInput = selectionInput,
                onSelectionInputChange = { selectionInput = it },
                selectedNumbers = selectedNumbers,
                shuffleOrder = shuffleOrder,
                onShuffleChange = { shuffleOrder = it },
                onToggleSerial = { serial ->
                    val current = selectedNumbers.toMutableList()
                    if (serial in current) {
                        current.remove(serial)
                    } else {
                        current.add(serial)
                    }
                    selectionInput = KanjiWriteRecognizer.formatCompactSelection(current)
                },
                onStartPractice = {
                    val itemsBySerial = numberedKanji.associateBy { it.serialNumber }
                    val chosen = selectedNumbers.mapNotNull { itemsBySerial[it] }
                    if (chosen.isNotEmpty()) {
                        practiceQueue = if (shuffleOrder) chosen.shuffled() else chosen
                        stage = KanjiWriteStage.PRACTICE
                    }
                },
                onBack = onBack,
                modifier = modifier
            )
        }

        KanjiWriteStage.PRACTICE -> {
            BackHandler { stage = KanjiWriteStage.SETUP }
            KanjiWritePracticeView(
                practiceQueue = practiceQueue,
                ttsManager = ttsManager,
                onChangeSelection = { stage = KanjiWriteStage.SETUP },
                onExitToKanji = onBack,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun KanjiWriteSetupView(
    numberedKanji: List<NumberedKanjiItem>,
    selectionInput: String,
    onSelectionInputChange: (String) -> Unit,
    selectedNumbers: List<Int>,
    shuffleOrder: Boolean,
    onShuffleChange: (Boolean) -> Unit,
    onToggleSerial: (Int) -> Unit,
    onStartPractice: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedSet = remember(selectedNumbers) { selectedNumbers.toSet() }
    val presetRanges = remember(numberedKanji.size) {
        val total = numberedKanji.size
        listOf(
            "1-10",
            "1-25",
            "26-50",
            "51-75",
            "76-100",
            "101-$total",
            "1-$total"
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        AmbientBottomGradientBackground()

        Scaffold(
            topBar = {
                DopamineTopBar(
                    title = "Kanji Write",
                    subtitle = "নম্বর দিয়ে কান্জি রাইটিং টেস্ট সিলেক্ট করুন",
                    onBackClick = onBack,
                    centerTitle = true
                )
            },
            bottomBar = {
                Surface(
                    color = DopamineDeepNight.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, DopamineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = onStartPractice,
                            enabled = selectedNumbers.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DopamineCrimson,
                                disabledContainerColor = DopamineCardElevated
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("kanji_write_start_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Draw,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (selectedNumbers.isNotEmpty()) {
                                    "লেখা শুরু করুন (${selectedNumbers.size}টি কান্জি)"
                                } else {
                                    "অন্তত ১টি কান্জি নম্বর দিন"
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                // Range & Comma Selection Input Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DopamineCard,
                    border = BorderStroke(1.dp, DopamineCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "কত নম্বর থেকে কত নম্বর লিখতে চান?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DopamineTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "রেঞ্জ লিখতে 1-10 অথবা আলাদা আলাদা নম্বরের জন্য কমা দিয়ে 38, 34 লিখুন। একসাথেও লেখা যাবে (যেমন: 1-5, 34, 38)",
                            fontSize = 11.5.sp,
                            color = DopamineTextSecondary,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = selectionInput,
                            onValueChange = onSelectionInputChange,
                            placeholder = {
                                Text(
                                    "যেমন: 1-10 অথবা 38, 34",
                                    color = DopamineTextSecondary,
                                    fontSize = 14.sp
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                            trailingIcon = {
                                if (selectionInput.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSelectionInputChange("") },
                                        modifier = Modifier.testTag("clear_kanji_selection_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear Selection",
                                            tint = DopamineTextSecondary
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DopamineCardElevated,
                                unfocusedContainerColor = DopamineCardElevated,
                                focusedBorderColor = DopamineCyan,
                                unfocusedBorderColor = DopamineOutline,
                                focusedTextColor = DopamineTextPrimary,
                                unfocusedTextColor = DopamineTextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("kanji_write_range_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val summaryText = if (selectedNumbers.isNotEmpty()) {
                                val preview = selectedNumbers.take(6).joinToString(", ") { "#$it" } +
                                    if (selectedNumbers.size > 6) " ..." else ""
                                "নির্বাচিত: ${selectedNumbers.size}টি ($preview)"
                            } else {
                                "1 থেকে ${numberedKanji.size} এর মধ্যে সঠিক নম্বর দিন"
                            }
                            Text(
                                text = summaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedNumbers.isNotEmpty()) DopamineEmerald else DopamineCrimson,
                                modifier = Modifier.weight(1f)
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Shuffle",
                                    fontSize = 12.sp,
                                    color = DopamineTextSecondary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = shuffleOrder,
                                    onCheckedChange = onShuffleChange,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = DopamineCyan
                                    ),
                                    modifier = Modifier.testTag("kanji_write_shuffle_switch")
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Range Presets
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(presetRanges, key = { it }) { preset ->
                        val isSelected = selectionInput.trim() == preset
                        FilterChipItem(
                            label = preset,
                            isSelected = isSelected,
                            onClick = { onSelectionInputChange(preset) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "সিরিয়াল অনুযায়ী ট্যাপ করেও সিলেক্ট করতে পারেন (১–${numberedKanji.size}):",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DopamineAmber,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Numbered Kanji Selection Grid (shows serial + meaning without spoiling Kanji)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = numberedKanji,
                        key = { it.serialNumber }
                    ) { entry ->
                        val isSelected = entry.serialNumber in selectedSet
                        Surface(
                            onClick = { onToggleSerial(entry.serialNumber) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) DopamineCyan.copy(alpha = 0.16f) else DopamineCard,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) DopamineCyan else DopamineOutline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("kanji_select_tile_${entry.serialNumber}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "#${entry.serialNumber}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelected) DopamineCyan else DopamineAmber
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = entry.item.english ?: entry.item.bangla,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DopamineTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = entry.item.bangla,
                                    fontSize = 10.5.sp,
                                    color = DopamineEmerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KanjiWritePracticeView(
    practiceQueue: List<NumberedKanjiItem>,
    ttsManager: TtsManager,
    onChangeSelection: () -> Unit,
    onExitToKanji: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (practiceQueue.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(DopamineDeepNight),
            contentAlignment = Alignment.Center
        ) {
            Text("কোনো কান্জি সিলেক্ট করা হয়নি", color = DopamineTextSecondary)
        }
        return
    }

    var currentIndex by remember(practiceQueue) { mutableIntStateOf(0) }
    var correctCount by remember(practiceQueue) { mutableIntStateOf(0) }
    var isCompleted by remember(practiceQueue) { mutableStateOf(false) }

    // Canvas & Brush state
    var completedStrokes by remember(currentIndex, practiceQueue) {
        mutableStateOf<List<List<StrokePoint>>>(emptyList())
    }
    var activeStroke by remember(currentIndex, practiceQueue) {
        mutableStateOf<List<StrokePoint>>(emptyList())
    }
    var brushSizeDp by remember { mutableFloatStateOf(16f) }
    var isSubmitted by remember(currentIndex, practiceQueue) { mutableStateOf(false) }
    var hasScoredCurrent by remember(currentIndex, practiceQueue) { mutableStateOf(false) }
    var evaluation by remember(currentIndex, practiceQueue) { mutableStateOf<KanjiWriteEvaluation?>(null) }
    var canvasWidthPx by remember { mutableFloatStateOf(0f) }
    var canvasHeightPx by remember { mutableFloatStateOf(0f) }

    val currentEntry = practiceQueue[currentIndex.coerceIn(0, practiceQueue.lastIndex)]
    val item = currentEntry.item
    val readings = remember(item.romaji) { KanjiWriteRecognizer.splitKanjiReadings(item.romaji) }
    val isSpeaking by ttsManager.isSpeaking.collectAsState()
    val density = LocalDensity.current
    val brushSizePx = with(density) { brushSizeDp.dp.toPx() }
    val scrollState = rememberScrollState()

    fun resetCurrentCanvas() {
        completedStrokes = emptyList()
        activeStroke = emptyList()
        isSubmitted = false
        evaluation = null
    }

    fun submitDrawing() {
        if (isSubmitted) return
        val allStrokes = if (activeStroke.isNotEmpty()) {
            completedStrokes + listOf(activeStroke)
        } else {
            completedStrokes
        }
        val result = KanjiWriteRecognizer.evaluateKanjiDrawing(
            targetKanji = item.japanese,
            strokes = allStrokes
        )
        evaluation = result
        isSubmitted = true
        if (!hasScoredCurrent) {
            if (result.isCorrect) {
                correctCount++
            }
            hasScoredCurrent = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AmbientBottomGradientBackground()

        Scaffold(
            topBar = {
                DopamineTopBar(
                    title = "Kanji Write • #${currentEntry.serialNumber}",
                    subtitle = "প্রশ্ন ${currentIndex + 1} / ${practiceQueue.size} • সঠিক: $correctCount",
                    onBackClick = onChangeSelection,
                    centerTitle = true
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / practiceQueue.size.coerceAtLeast(1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = DopamineCyan,
                    trackColor = DopamineCardElevated
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Meaning Prompt Card (Shows ONLY meaning, NO Kanji & NO readings before Submit)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DopamineCard,
                    border = BorderStroke(1.dp, DopamineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DopamineAmber.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, DopamineAmber.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "KANJI #${currentEntry.serialNumber}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DopamineAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (!item.english.isNullOrBlank()) {
                            Text(
                                text = item.english,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = DopamineTextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                        }

                        Text(
                            text = item.bangla,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DopamineEmerald,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "এই অর্থের কান্জিটি নিচে ব্রাশ দিয়ে লিখুন",
                            fontSize = 12.sp,
                            color = DopamineTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Drawing Canvas + Side Brush Size Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val canvasBorderColor = when {
                        !isSubmitted -> DopamineOutline
                        evaluation?.isCorrect == true -> DopamineEmerald
                        else -> DopamineCrimson
                    }

                    // Clean Drawing Canvas (NO Kanji watermark)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = DopamineCard,
                        border = BorderStroke(1.5.dp, canvasBorderColor),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .heightIn(max = 310.dp)
                            .testTag("kanji_write_canvas")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .onSizeChanged { size ->
                                        canvasWidthPx = size.width.toFloat()
                                        canvasHeightPx = size.height.toFloat()
                                    }
                                    .pointerInput(currentIndex, isSubmitted) {
                                        if (isSubmitted) return@pointerInput
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            down.consume()
                                            val currentPoints = mutableListOf(
                                                StrokePoint(
                                                    x = down.position.x.coerceIn(0f, size.width.toFloat()),
                                                    y = down.position.y.coerceIn(0f, size.height.toFloat())
                                                )
                                            )
                                            activeStroke = currentPoints.toList()

                                            while (true) {
                                                val event = awaitPointerEvent()
                                                val change = event.changes.firstOrNull() ?: break
                                                if (!change.pressed) {
                                                    change.consume()
                                                    break
                                                }
                                                change.consume()
                                                val nx = change.position.x.coerceIn(0f, size.width.toFloat())
                                                val ny = change.position.y.coerceIn(0f, size.height.toFloat())
                                                val last = currentPoints.last()
                                                val dx = nx - last.x
                                                val dy = ny - last.y
                                                if (dx * dx + dy * dy >= 4f) {
                                                    currentPoints.add(StrokePoint(nx, ny))
                                                    activeStroke = currentPoints.toList()
                                                }
                                            }

                                            if (currentPoints.isNotEmpty()) {
                                                completedStrokes = completedStrokes + listOf(currentPoints.toList())
                                                activeStroke = emptyList()
                                            }
                                        }
                                    }
                            ) {
                                val w = size.width
                                val h = size.height
                                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                val gridColor = Color(0xFF3A3252)

                                // Subtle practice crosshairs only (no character watermark)
                                drawLine(
                                    color = gridColor,
                                    start = Offset(w / 2f, 12f),
                                    end = Offset(w / 2f, h - 12f),
                                    strokeWidth = 2f,
                                    pathEffect = dashEffect
                                )
                                drawLine(
                                    color = gridColor,
                                    start = Offset(12f, h / 2f),
                                    end = Offset(w - 12f, h / 2f),
                                    strokeWidth = 2f,
                                    pathEffect = dashEffect
                                )

                                val strokeStyle = Stroke(
                                    width = brushSizePx,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )

                                fun drawPointList(pts: List<StrokePoint>) {
                                    if (pts.isEmpty()) return
                                    if (pts.size == 1) {
                                        drawCircle(
                                            color = DopamineTextPrimary,
                                            radius = brushSizePx / 2f,
                                            center = Offset(pts[0].x, pts[0].y)
                                        )
                                        return
                                    }
                                    val path = Path().apply {
                                        moveTo(pts[0].x, pts[0].y)
                                        for (i in 1 until pts.size) {
                                            val prev = pts[i - 1]
                                            val curr = pts[i]
                                            val midX = (prev.x + curr.x) / 2f
                                            val midY = (prev.y + curr.y) / 2f
                                            quadraticTo(prev.x, prev.y, midX, midY)
                                        }
                                        val last = pts.last()
                                        lineTo(last.x, last.y)
                                    }
                                    drawPath(
                                        path = path,
                                        color = DopamineTextPrimary,
                                        style = strokeStyle
                                    )
                                }

                                for (stroke in completedStrokes) {
                                    drawPointList(stroke)
                                }
                                drawPointList(activeStroke)
                            }

                            if (completedStrokes.isEmpty() && activeStroke.isEmpty()) {
                                Text(
                                    text = "এখানে লিখুন",
                                    fontSize = 13.sp,
                                    color = DopamineTextSecondary.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp)
                                )
                            }
                        }
                    }

                    // Side Custom Brush Size Control Panel
                    SideBrushSizeControl(
                        brushSizeDp = brushSizeDp,
                        onBrushSizeChange = { brushSizeDp = it.coerceIn(6f, 34f) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Row: Undo, Clear, Submit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (completedStrokes.isNotEmpty() && !isSubmitted) {
                                completedStrokes = completedStrokes.dropLast(1)
                            }
                        },
                        enabled = completedStrokes.isNotEmpty() && !isSubmitted,
                        border = BorderStroke(1.dp, DopamineOutline),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("kanji_write_undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo Stroke",
                            tint = if (completedStrokes.isNotEmpty() && !isSubmitted) DopamineTextPrimary else DopamineTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Undo",
                            fontSize = 13.sp,
                            color = if (completedStrokes.isNotEmpty() && !isSubmitted) DopamineTextPrimary else DopamineTextSecondary
                        )
                    }

                    OutlinedButton(
                        onClick = { resetCurrentCanvas() },
                        enabled = (completedStrokes.isNotEmpty() || isSubmitted),
                        border = BorderStroke(1.dp, DopamineOutline),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("kanji_write_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Clear Canvas",
                            tint = DopamineAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Clear",
                            fontSize = 13.sp,
                            color = DopamineTextPrimary
                        )
                    }

                    Button(
                        onClick = { submitDrawing() },
                        enabled = completedStrokes.isNotEmpty() && !isSubmitted,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DopamineCrimson,
                            disabledContainerColor = DopamineCardElevated
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("kanji_write_submit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "সাবমিট",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Answer Reveal Section (Only visible AFTER Submit — shows for BOTH correct and wrong)
                AnimatedVisibility(
                    visible = isSubmitted && evaluation != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val eval = evaluation
                    if (eval != null) {
                        val accentColor = if (eval.isCorrect) DopamineEmerald else DopamineCrimson
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = DopamineCard,
                            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("kanji_write_answer_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Result Banner
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (eval.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = if (eval.isCorrect) "সঠিক হয়েছে! ✓" else "ভুল হয়েছে ✕",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black,
                                                color = accentColor
                                            )
                                            Text(
                                                text = eval.reason,
                                                fontSize = 11.5.sp,
                                                color = DopamineTextSecondary
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = accentColor.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "${(eval.score * 100).roundToInt()}%",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    color = DopamineOutline,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )

                                // Reference Kanji + Onyomi / Kunyomi Answer
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(72.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = DopamineCardElevated,
                                        border = BorderStroke(1.dp, DopamineAmber.copy(alpha = 0.55f))
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = item.japanese,
                                                fontSize = 38.sp,
                                                fontWeight = FontWeight.Black,
                                                color = DopamineTextPrimary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        if (readings.kunyomi != null || readings.onyomi != null) {
                                            if (readings.kunyomi != null) {
                                                Text(
                                                    text = "Kunyomi (কুন-ইয়োমি)",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DopamineAmber
                                                )
                                                Text(
                                                    text = readings.kunyomi,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DopamineTextPrimary
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                            }
                                            if (readings.onyomi != null) {
                                                Text(
                                                    text = "Onyomi (অন-ইয়োমি)",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DopamineCyan
                                                )
                                                Text(
                                                    text = readings.onyomi,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DopamineTextPrimary
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "Onyomi / Kunyomi",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DopamineAmber
                                            )
                                            Text(
                                                text = readings.combined,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DopamineTextPrimary
                                            )
                                        }
                                    }

                                    AudioSpeakerButton(
                                        onClick = { ttsManager.speak(item.audioPhrase ?: item.japanese) },
                                        isSpeaking = isSpeaking,
                                        size = 48
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { resetCurrentCanvas() },
                                        border = BorderStroke(1.dp, DopamineOutline),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("kanji_write_retry_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            tint = DopamineTextPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("আবার লিখুন", color = DopamineTextPrimary, fontSize = 13.sp)
                                    }

                                    Button(
                                        onClick = {
                                            if (currentIndex < practiceQueue.lastIndex) {
                                                currentIndex++
                                            } else {
                                                isCompleted = true
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DopamineEmerald, contentColor = Color.Black),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("kanji_write_next_button")
                                    ) {
                                        Text(
                                            text = if (currentIndex < practiceQueue.lastIndex) "পরবর্তী" else "সম্পন্ন",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (isCompleted) {
        val total = practiceQueue.size.coerceAtLeast(1)
        val pct = (correctCount * 100) / total
        AlertDialog(
            onDismissRequest = onChangeSelection,
            confirmButton = {
                Button(
                    onClick = {
                        isCompleted = false
                        currentIndex = 0
                        correctCount = 0
                        resetCurrentCanvas()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DopamineCrimson)
                ) {
                    Text("আবার শুরু করুন")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onChangeSelection,
                    border = BorderStroke(1.dp, DopamineOutline)
                ) {
                    Text("নম্বর বদলান", color = DopamineTextPrimary)
                }
            },
            title = {
                Text(
                    text = "Kanji Writing সম্পন্ন!",
                    fontWeight = FontWeight.Bold,
                    color = DopamineTextPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "স্কোর: $correctCount / ${practiceQueue.size} ($pct%)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DopamineAmber
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "আপনি নির্বাচিত সবগুলো কান্জি প্র্যাকটিস শেষ করেছেন।",
                        fontSize = 13.5.sp,
                        color = DopamineTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onExitToKanji) {
                        Text("Kanji তালিকায় ফিরে যান", color = DopamineCyan)
                    }
                }
            },
            containerColor = DopamineCard,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun SideBrushSizeControl(
    brushSizeDp: Float,
    onBrushSizeChange: (Float) -> Unit
) {
    val minSize = 6f
    val maxSize = 34f
    var trackHeightPx by remember { mutableFloatStateOf(1f) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DopamineCard,
        border = BorderStroke(1.dp, DopamineOutline),
        modifier = Modifier.width(60.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "ব্রাশ",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = DopamineCyan
            )

            // Live Brush Thickness Dot Preview
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DopamineCardElevated),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size((brushSizeDp * 0.8f).dp.coerceIn(5.dp, 26.dp))
                        .clip(CircleShape)
                        .background(DopamineTextPrimary)
                )
            }

            Text(
                text = "${brushSizeDp.roundToInt()}",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = DopamineAmber
            )

            // Plus button (48dp touch target)
            IconButton(
                onClick = { onBrushSizeChange(brushSizeDp + 4f) },
                modifier = Modifier.testTag("brush_size_increase_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase Brush Size",
                    tint = DopamineTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Custom Vertical Draggable Brush Slider
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(68.dp)
                    .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { change, _ ->
                            change.consume()
                            val fraction = 1f - (change.position.y / trackHeightPx).coerceIn(0f, 1f)
                            onBrushSizeChange(minSize + fraction * (maxSize - minSize))
                        }
                    }
                    .testTag("brush_size_vertical_slider"),
                contentAlignment = Alignment.Center
            ) {
                val fraction = ((brushSizeDp - minSize) / (maxSize - minSize)).coerceIn(0f, 1f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val trackW = 8.dp.toPx()
                    val left = (size.width - trackW) / 2f
                    val padY = 10.dp.toPx()
                    val usableH = (size.height - padY * 2).coerceAtLeast(1f)

                    // Track background
                    drawRoundRect(
                        color = DopamineCardElevated,
                        topLeft = Offset(left, padY),
                        size = Size(trackW, usableH),
                        cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                    )

                    // Active fill from bottom
                    val fillH = usableH * fraction
                    drawRoundRect(
                        color = DopamineCyan,
                        topLeft = Offset(left, padY + (usableH - fillH)),
                        size = Size(trackW, fillH),
                        cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                    )

                    // Thumb
                    val thumbY = padY + (usableH - fillH)
                    drawCircle(
                        color = Color.White,
                        radius = 8.dp.toPx(),
                        center = Offset(size.width / 2f, thumbY)
                    )
                    drawCircle(
                        color = DopamineCyan,
                        radius = 5.dp.toPx(),
                        center = Offset(size.width / 2f, thumbY)
                    )
                }
            }

            // Minus button (48dp touch target)
            IconButton(
                onClick = { onBrushSizeChange(brushSizeDp - 4f) },
                modifier = Modifier.testTag("brush_size_decrease_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease Brush Size",
                    tint = DopamineTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
