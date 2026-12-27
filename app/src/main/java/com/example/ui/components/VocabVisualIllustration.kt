package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VocabVisualSpec

@Composable
fun VocabPictureCardArt(
    spec: VocabVisualSpec?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    isCompact: Boolean = false,
    showCaptionPill: Boolean = !isCompact
) {
    val visual = spec ?: VocabVisualSpec(
        id = "default",
        sceneType = "OBJECT",
        icon = "📘",
        captionBn = "",
        theme = "OBJECT"
    )
    val palette = remember(visual.theme, visual.sceneType) { themePalette(visual.theme, visual.sceneType) }
    val bgBrush = remember(palette) {
        Brush.verticalGradient(listOf(palette.topBg, palette.bottomBg))
    }

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
        color = palette.topBg,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .padding(if (isCompact) 4.dp else 8.dp),
            contentAlignment = Alignment.Center
        ) {
            // Subtle spotlight halo behind artwork
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height * 0.45f
                drawCircle(
                    color = palette.accent.copy(alpha = 0.14f),
                    radius = minOf(size.width, size.height) * 0.42f,
                    center = Offset(cx, cy)
                )
                if (!isCompact) {
                    drawOval(
                        color = palette.accent.copy(alpha = 0.14f),
                        topLeft = Offset(size.width * 0.20f, size.height * 0.77f),
                        size = Size(size.width * 0.60f, size.height * 0.10f)
                    )
                }
            }

            // Scene-specific beginner-friendly visual illustration
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (showCaptionPill && visual.captionBn.isNotBlank()) 20.dp else 0.dp),
                contentAlignment = Alignment.Center
            ) {
                when (visual.sceneType) {
                    "POINT_NEAR", "POINT_MID", "POINT_FAR" ->
                        BeginnerPointingScene(visual.sceneType, visual.icon, palette.accent, isCompact)
                    "POS_UP", "POS_DOWN", "POS_FRONT", "POS_BEHIND",
                    "POS_RIGHT", "POS_LEFT", "POS_INSIDE", "POS_OUTSIDE",
                    "POS_NEXT", "POS_NEAR", "POS_FAR", "POS_BETWEEN" ->
                        BeginnerSpatialScene(visual.sceneType, visual.icon, palette.accent, isCompact)
                    "MOVE_GO", "MOVE_COME", "MOVE_RETURN",
                    "MOVE_ENTER", "MOVE_EXIT", "MOVE_STRAIGHT", "MOVE_TURN_RIGHT" ->
                        MotionScene(visual.sceneType, visual.icon, visual.subIcon, palette.accent, isCompact)
                    "SIZE_BIG", "SIZE_SMALL", "LEN_LONG", "LEN_SHORT",
                    "HEIGHT_HIGH", "HEIGHT_LOW", "QTY_MANY", "QTY_FEW" ->
                        BeginnerComparisonScene(visual.sceneType, palette.accent, isCompact)
                    "COLOR_SWATCH" ->
                        ColorSwatchScene(visual.icon, isCompact)
                    "TIMELINE_DAY", "TIMELINE_UNIT", "TIMELINE_RANGE" ->
                        BeginnerTimelineScene(visual.sceneType, visual.icon, palette.accent, isCompact)
                    "WEEKDAY", "CALENDAR_DAY" ->
                        BeginnerCalendarScene(visual.sceneType, visual.icon, palette.accent, isCompact)
                    "CLOCK_TIME" ->
                        ClockFaceScene(visual.icon, palette.accent, isCompact)
                    "COUNT_DOTS" ->
                        CountVisualScene(visual.icon.toIntOrNull() ?: 1, palette.accent, isCompact)
                    "TIME_MORNING", "TIME_NOON", "TIME_NIGHT" ->
                        SkyTimeScene(visual.sceneType, isCompact)
                    "GIVE_SEND", "RECEIVE_BORROW" ->
                        ExchangeScene(visual.sceneType == "GIVE_SEND", visual.icon, palette.accent, isCompact)
                    "POWER_ON", "POWER_OFF" ->
                        BeginnerPowerLightScene(visual.sceneType == "POWER_ON", isCompact)
                    "DOOR_OPEN", "DOOR_CLOSE" ->
                        BeginnerDoorScene(visual.sceneType == "DOOR_OPEN", palette.accent, isCompact)
                    "DESK_TABLE", "NAME_CARD", "STAIRS", "ESCALATOR",
                    "ELEVATOR", "VENDING_MACHINE", "BUILDING_FLOOR", "WINDOW" ->
                        BeginnerEverydayObjectCanvas(visual.sceneType, palette.accent, isCompact)
                    "KANJI_BADGE", "NUMBER_BADGE" ->
                        CharacterBadgeScene(visual.icon, palette.accent, isCompact)
                    "PERSON_SELF", "PERSON_YOU", "PERSON_OTHER", "PERSON_CHILD" ->
                        PersonFocusScene(visual.sceneType, visual.icon, palette.accent, isCompact)
                    "GLOBE_PERSON" ->
                        ObjectSpotlightScene("🌍", "🧑", palette.accent, isCompact)
                    "BADGE" ->
                        PersonNameHonorificScene(palette.accent, isCompact)
                    "CHECK_YES", "CROSS_NO" ->
                        ActionStatusScene(visual.sceneType == "CHECK_YES", visual.icon, palette.accent, isCompact)
                    "PAIR_LINK" ->
                        PairLinkScene(visual.icon, palette.accent, isCompact)
                    "QUESTION_WH" ->
                        QuestionSpotlightScene(visual.icon, palette.accent, isCompact)
                    "CONVERSATION" ->
                        SpeechBubbleScene(visual.icon, visual.subIcon, palette.accent, isCompact)
                    else ->
                        ObjectSpotlightScene(visual.icon, visual.subIcon, palette.accent, isCompact)
                }
            }

            // Crisp visual label pill at bottom of picture frame
            if (showCaptionPill && visual.captionBn.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (visual.sceneType == "TIME_NIGHT") Color(0xFF12162E).copy(alpha = 0.90f)
                    else Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(0.8.dp, palette.accent.copy(alpha = 0.40f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = visual.captionBn,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (visual.sceneType == "TIME_NIGHT") Color(0xFFF8FAFC) else Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ObjectSpotlightScene(
    icon: String,
    subIcon: String?,
    accent: Color,
    isCompact: Boolean
) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = icon,
            fontSize = if (isCompact) 30.sp else 54.sp,
            textAlign = TextAlign.Center
        )
        if (!subIcon.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = if (isCompact) 4.dp else 12.dp, y = if (isCompact) 4.dp else 6.dp)
            ) {
                Text(
                    text = subIcon,
                    fontSize = if (isCompact) 13.sp else 21.sp,
                    modifier = Modifier.padding(if (isCompact) 2.dp else 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MotionScene(
    sceneType: String,
    icon: String,
    subIcon: String?,
    accent: Color,
    isCompact: Boolean
) {
    when (sceneType) {
        "MOVE_GO" -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = if (isCompact) 20.sp else 32.sp)
            Text(text = " ➔ ", fontSize = if (isCompact) 14.sp else 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF16A34A))
            Text(text = subIcon ?: "🏫", fontSize = if (isCompact) 20.sp else 34.sp)
        }
        "MOVE_COME" -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = if (isCompact) 20.sp else 32.sp)
            Text(text = " ➔ ", fontSize = if (isCompact) 14.sp else 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF2563EB))
            Surface(
                shape = CircleShape,
                color = Color(0xFFDBEAFE),
                border = BorderStroke(1.5.dp, Color(0xFF2563EB))
            ) {
                Text(
                    text = "🙋",
                    fontSize = if (isCompact) 16.sp else 26.sp,
                    modifier = Modifier.padding(2.dp)
                )
            }
        }
        "MOVE_RETURN" -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = if (isCompact) 20.sp else 32.sp)
            Text(text = " ➔ ", fontSize = if (isCompact) 14.sp else 22.sp, fontWeight = FontWeight.Black, color = accent)
            Text(text = "🏠", fontSize = if (isCompact) 20.sp else 34.sp)
        }
        "MOVE_ENTER" -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "🚶", fontSize = if (isCompact) 18.sp else 30.sp)
            Text(text = " ➔ ", fontSize = if (isCompact) 14.sp else 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF16A34A))
            Text(text = "🏠", fontSize = if (isCompact) 20.sp else 34.sp)
        }
        "MOVE_EXIT" -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "🏠", fontSize = if (isCompact) 20.sp else 34.sp)
            Text(text = " ➔ ", fontSize = if (isCompact) 14.sp else 22.sp, fontWeight = FontWeight.Black, color = Color(0xFFEA580C))
            Text(text = "🚶", fontSize = if (isCompact) 18.sp else 30.sp)
        }
        "MOVE_STRAIGHT" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = Color(0xFF16A34A)) {
                Text(
                    text = "⬆",
                    fontSize = if (isCompact) 18.sp else 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = if (isCompact) 6.dp else 10.dp, vertical = 2.dp)
                )
            }
            if (!isCompact) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = "🛣️", fontSize = 20.sp)
            }
        }
        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = accent) {
                Text(
                    text = "↱",
                    fontSize = if (isCompact) 20.sp else 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = if (isCompact) 7.dp else 12.dp, vertical = 1.dp)
                )
            }
            if (!isCompact) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "🛣️", fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun ColorSwatchScene(iconSpec: String, isCompact: Boolean) {
    val parts = iconSpec.split("|")
    val color = remember(iconSpec) {
        when (parts.firstOrNull()) {
            "#FFFFFF" -> Color.White
            "#1F2937" -> Color(0xFF1F2937)
            "#EF4444" -> Color(0xFFEF4444)
            "#3B82F6" -> Color(0xFF3B82F6)
            "#10B981" -> Color(0xFF10B981)
            else -> Color(0xFF6366F1)
        }
    }
    Surface(
        shape = CircleShape,
        color = color,
        border = BorderStroke(3.dp, Color(0xFF334155).copy(alpha = 0.45f)),
        modifier = Modifier.size(if (isCompact) 36.dp else 66.dp)
    ) {}
}

@Composable
private fun ClockFaceScene(icon: String, accent: Color, isCompact: Boolean) {
    val isHalf = icon == "🕧"
    val isMinute = icon == "⏱️"
    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(if (isCompact) 42.dp else 72.dp)) {
            val r = size.minDimension * 0.44f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(Color.White, r, c)
            if (isHalf) {
                // Shade right half of clock to visually mean "Half (½)"
                drawArc(
                    color = Color(0xFFFDE047),
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2f, r * 2f)
                )
            } else if (isMinute) {
                // Highlight 15-minute slice to show minutes
                drawArc(
                    color = Color(0xFFBAE6FD),
                    startAngle = -90f,
                    sweepAngle = 90f,
                    useCenter = true,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2f, r * 2f)
                )
            }
            drawCircle(accent, r, c, style = Stroke(width = 5f))
            drawLine(Color(0xFF0F172A), c, Offset(c.x, c.y - r * 0.58f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(
                Color(0xFFFF2E55),
                c,
                if (isHalf) Offset(c.x, c.y + r * 0.60f) else Offset(c.x + r * 0.52f, c.y),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawCircle(Color(0xFFFF2E55), 4.5f, c)
        }
        if (isHalf && !isCompact) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFFF2E55),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-2).dp)
            ) {
                Text(
                    text = "½",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun CountVisualScene(count: Int, accent: Color, isCompact: Boolean) {
    val safeCount = count.coerceIn(1, 10)
    val banglaDigit = toBanglaDigits(safeCount.toString())
    if (isCompact) {
        Surface(
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(1.5.dp, accent)
        ) {
            Text(
                text = banglaDigit,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        return
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = BorderStroke(2.dp, accent)
        ) {
            Text(
                text = banglaDigit,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        val rows = if (safeCount <= 5) listOf(safeCount) else listOf(5, safeCount - 5)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            rows.forEach { n ->
                Text(
                    text = "🍎".repeat(n),
                    fontSize = if (safeCount > 6) 13.sp else 16.sp
                )
            }
        }
    }
}

@Composable
private fun SkyTimeScene(sceneType: String, isCompact: Boolean) {
    val icon = when (sceneType) {
        "TIME_MORNING" -> "🌅"
        "TIME_NOON" -> "☀️"
        else -> "🌙✨"
    }
    Text(text = icon, fontSize = if (isCompact) 26.sp else 48.sp)
}

@Composable
private fun ExchangeScene(isGive: Boolean, icon: String, accent: Color, isCompact: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (isGive) {
            Text(text = "🙋", fontSize = if (isCompact) 18.sp else 28.sp)
            Text(text = "➔$icon➔", fontSize = if (isCompact) 13.sp else 20.sp, fontWeight = FontWeight.Bold, color = accent)
            Text(text = "🧑", fontSize = if (isCompact) 18.sp else 28.sp)
        } else {
            Text(text = "🧑", fontSize = if (isCompact) 18.sp else 28.sp)
            Text(text = "➔$icon➔", fontSize = if (isCompact) 13.sp else 20.sp, fontWeight = FontWeight.Bold, color = accent)
            Surface(
                shape = CircleShape,
                color = Color(0xFFDCFCE7),
                border = BorderStroke(1.2.dp, Color(0xFF16A34A))
            ) {
                Text(text = "🙋", fontSize = if (isCompact) 16.sp else 26.sp, modifier = Modifier.padding(2.dp))
            }
        }
    }
}

@Composable
private fun CharacterBadgeScene(glyph: String, accent: Color, isCompact: Boolean) {
    val display = toBanglaDigits(glyph)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(2.dp, accent),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(
            text = display,
            fontSize = if (display.length > 3) (if (isCompact) 13.sp else 21.sp) else (if (isCompact) 22.sp else 34.sp),
            fontWeight = FontWeight.Black,
            color = Color(0xFF0F172A),
            modifier = Modifier.padding(horizontal = if (isCompact) 8.dp else 14.dp, vertical = if (isCompact) 4.dp else 8.dp)
        )
    }
}

@Composable
private fun PersonFocusScene(sceneType: String, icon: String, accent: Color, isCompact: Boolean) {
    val cleanIcon = if (icon == "🫵") "👉🧑" else icon
    val tag = when (sceneType) {
        "PERSON_SELF" -> "আমি"
        "PERSON_YOU" -> "তুমি"
        "PERSON_CHILD" -> "শিশু"
        else -> "সে"
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = cleanIcon, fontSize = if (isCompact) 24.sp else 44.sp)
        if (!isCompact) {
            Surface(shape = RoundedCornerShape(6.dp), color = accent) {
                Text(
                    text = tag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PersonNameHonorificScene(accent: Color, isCompact: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "🧑", fontSize = if (isCompact) 22.sp else 36.sp)
        if (!isCompact) {
            Spacer(modifier = Modifier.width(6.dp))
            Surface(shape = RoundedCornerShape(8.dp), color = accent) {
                Text(
                    text = "জনাব",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun ActionStatusScene(isPositive: Boolean, icon: String, accent: Color, isCompact: Boolean) {
    val bgColor = if (isPositive) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
    val borderColor = if (isPositive) Color(0xFF16A34A) else Color(0xFFEF4444)
    Surface(
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(2.dp, borderColor)
    ) {
        Text(
            text = icon,
            fontSize = if (isCompact) 22.sp else 40.sp,
            modifier = Modifier.padding(if (isCompact) 6.dp else 10.dp)
        )
    }
}

@Composable
private fun PairLinkScene(icon: String, accent: Color, isCompact: Boolean) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.5f))
    ) {
        Text(
            text = if (icon == "🔗") "🍎 + 🍌" else "👍 ↔ 👎",
            fontSize = if (isCompact) 14.sp else 24.sp,
            modifier = Modifier.padding(horizontal = if (isCompact) 6.dp else 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun QuestionSpotlightScene(icon: String, accent: Color, isCompact: Boolean) {
    Box(contentAlignment = Alignment.Center) {
        Text(text = icon, fontSize = if (isCompact) 26.sp else 44.sp)
        Surface(
            shape = CircleShape,
            color = Color(0xFFFF2E55),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = if (isCompact) 6.dp else 12.dp, y = (-4).dp)
        ) {
            Text(
                text = "?",
                fontSize = if (isCompact) 11.sp else 16.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.padding(horizontal = if (isCompact) 5.dp else 7.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun SpeechBubbleScene(icon: String, subIcon: String?, accent: Color, isCompact: Boolean) {
    Surface(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = if (isCompact) 8.dp else 14.dp, vertical = if (isCompact) 4.dp else 8.dp)
        ) {
            Text(text = icon, fontSize = if (isCompact) 22.sp else 36.sp)
            if (!subIcon.isNullOrBlank() && !isCompact) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = subIcon, fontSize = 22.sp)
            }
        }
    }
}

private data class ThemePalette(
    val topBg: Color,
    val bottomBg: Color,
    val accent: Color
)

private fun themePalette(theme: String, sceneType: String): ThemePalette {
    if (sceneType == "TIME_NIGHT") {
        return ThemePalette(Color(0xFF1A1F3C), Color(0xFF28305E), Color(0xFFFBBF24))
    }
    return when (theme) {
        "FOOD" -> ThemePalette(Color(0xFFFFF7ED), Color(0xFFFFE4C4), Color(0xFFEA580C))
        "PLACE" -> ThemePalette(Color(0xFFEFF6FF), Color(0xFFDBEAFE), Color(0xFF2563EB))
        "PERSON", "SELF", "YOU", "OTHER" -> ThemePalette(Color(0xFFF5F3FF), Color(0xFFEDE9FE), Color(0xFF7C3AED))
        "VEHICLE" -> ThemePalette(Color(0xFFECFEFF), Color(0xFFCFFAFE), Color(0xFF0891B2))
        "NATURE" -> ThemePalette(Color(0xFFECFDF5), Color(0xFFD1FAE5), Color(0xFF059669))
        "CLOTHES" -> ThemePalette(Color(0xFFFDF2F8), Color(0xFFFCE7F3), Color(0xFFDB2777))
        "TIME" -> ThemePalette(Color(0xFFFFFBEB), Color(0xFFFEF3C7), Color(0xFFD97706))
        "COUNTRY" -> ThemePalette(Color(0xFFF0F9FF), Color(0xFFE0F2FE), Color(0xFF0284C7))
        "POSITION", "POINT" -> ThemePalette(Color(0xFFF8FAFC), Color(0xFFE2E8F0), Color(0xFF475569))
        "ACTION" -> ThemePalette(Color(0xFFFFF1F2), Color(0xFFFFE4E6), Color(0xFFE11D48))
        "MONEY" -> ThemePalette(Color(0xFFFEFCE8), Color(0xFFFEF9C3), Color(0xFFCA8A04))
        "STUDY" -> ThemePalette(Color(0xFFEEF2FF), Color(0xFFE0E7FF), Color(0xFF4F46E5))
        "QUESTION" -> ThemePalette(Color(0xFFFFF1F2), Color(0xFFFCE7F3), Color(0xFFE11D48))
        else -> ThemePalette(Color(0xFFF8FAFC), Color(0xFFF1F5F9), Color(0xFF64748B))
    }
}
