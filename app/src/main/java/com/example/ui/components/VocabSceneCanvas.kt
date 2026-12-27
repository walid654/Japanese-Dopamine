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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal fun toBanglaDigits(input: String): String {
    val map = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )
    return input.map { map[it] ?: it }.joinToString("")
}

@Composable
internal fun BeginnerSpatialScene(
    sceneType: String,
    icon: String,
    accent: Color,
    isCompact: Boolean
) {
    // Special case: Underground / Subway (ちか)
    if (sceneType == "POS_DOWN" && icon == "🚇") {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .width(if (isCompact) 44.dp else 90.dp)
                    .height(if (isCompact) 8.dp else 12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF16A34A))
            )
            Spacer(modifier = Modifier.height(if (isCompact) 2.dp else 4.dp))
            Text(text = "⬇️", fontSize = if (isCompact) 11.sp else 15.sp)
            Text(text = "🚇", fontSize = if (isCompact) 20.sp else 32.sp)
        }
        return
    }

    val woodTop = Color(0xFF92400E)
    val woodLeg = Color(0xFF78350F)
    val boxFill = Color(0xFFD97706)
    val boxStroke = Color(0xFF92400E)
    val appleRed = Color(0xFFEF4444)
    val highlightGreen = Color(0xFF16A34A)
    val treeGreen = Color(0xFF15803D)

    when (sceneType) {
        "POS_RIGHT" -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 6.dp)
            ) {
                Text(text = "🧑", fontSize = if (isCompact) 20.sp else 34.sp)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = highlightGreen
                ) {
                    Text(
                        text = "➡",
                        fontSize = if (isCompact) 18.sp else 26.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = if (isCompact) 4.dp else 8.dp, vertical = 1.dp)
                    )
                }
            }
            return
        }
        "POS_LEFT" -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEA580C)
                ) {
                    Text(
                        text = "⬅",
                        fontSize = if (isCompact) 18.sp else 26.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = if (isCompact) 4.dp else 8.dp, vertical = 1.dp)
                    )
                }
                Text(text = "🧑", fontSize = if (isCompact) 20.sp else 34.sp)
            }
            return
        }
        "POS_NEXT" -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp)
            ) {
                Text(text = "🏠", fontSize = if (isCompact) 18.sp else 32.sp)
                Text(text = "↔️", fontSize = if (isCompact) 12.sp else 18.sp)
                Text(text = "🏠", fontSize = if (isCompact) 18.sp else 32.sp)
            }
            return
        }
        "POS_BETWEEN" -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 1.dp else 4.dp)
            ) {
                Text(text = "🌳", fontSize = if (isCompact) 16.sp else 28.sp)
                Surface(
                    shape = CircleShape,
                    color = appleRed.copy(alpha = 0.18f),
                    border = BorderStroke(1.5.dp, appleRed)
                ) {
                    Text(
                        text = "🧑",
                        fontSize = if (isCompact) 16.sp else 28.sp,
                        modifier = Modifier.padding(if (isCompact) 1.dp else 3.dp)
                    )
                }
                Text(text = "🌳", fontSize = if (isCompact) 16.sp else 28.sp)
            }
            return
        }
        "POS_NEAR" -> {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(text = "🧑", fontSize = if (isCompact) 20.sp else 34.sp)
                Text(text = "🏠", fontSize = if (isCompact) 22.sp else 38.sp)
            }
            return
        }
        "POS_FAR" -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp)
            ) {
                Text(text = "🧑", fontSize = if (isCompact) 18.sp else 30.sp)
                Text(
                    text = "┄┄┄▶",
                    fontSize = if (isCompact) 11.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(text = "🏔️", fontSize = if (isCompact) 13.sp else 20.sp)
            }
            return
        }
    }

    // Visual Everyday Table / Box / House + Red Ball/Apple on Canvas
    Canvas(modifier = Modifier.size(if (isCompact) 48.dp else 94.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val ballR = w * 0.135f

        fun drawWoodenTable(topY: Float, tableW: Float, legH: Float) {
            val left = cx - tableW / 2f
            drawRoundRect(
                color = woodTop,
                topLeft = Offset(left, topY),
                size = Size(tableW, h * 0.10f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Legs
            drawRect(woodLeg, Offset(left + tableW * 0.10f, topY + h * 0.10f), Size(w * 0.07f, legH))
            drawRect(woodLeg, Offset(left + tableW * 0.83f, topY + h * 0.10f), Size(w * 0.07f, legH))
        }

        fun drawRedBallWithShine(bx: Float, by: Float, radius: Float = ballR) {
            drawCircle(appleRed, radius, Offset(bx, by))
            drawCircle(Color.White.copy(alpha = 0.5f), radius * 0.28f, Offset(bx - radius * 0.3f, by - radius * 0.3f))
            // Leaf on top like an apple!
            drawOval(highlightGreen, Offset(bx - radius * 0.1f, by - radius * 1.25f), Size(radius * 0.55f, radius * 0.35f))
        }

        when (sceneType) {
            "POS_UP" -> {
                drawWoodenTable(h * 0.52f, w * 0.72f, h * 0.36f)
                drawRedBallWithShine(cx, h * 0.37f)
            }
            "POS_DOWN" -> {
                drawWoodenTable(h * 0.18f, w * 0.72f, h * 0.68f)
                drawRedBallWithShine(cx, h * 0.72f)
            }
            "POS_FRONT" -> {
                // Box behind (muted), bright apple right in front
                drawRoundRect(
                    color = boxFill.copy(alpha = 0.45f),
                    topLeft = Offset(cx - w * 0.20f, h * 0.16f),
                    size = Size(w * 0.50f, h * 0.44f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = boxStroke,
                    topLeft = Offset(cx - w * 0.20f, h * 0.16f),
                    size = Size(w * 0.50f, h * 0.44f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 4f)
                )
                drawRedBallWithShine(cx - w * 0.14f, h * 0.68f, ballR * 1.25f)
            }
            "POS_BEHIND" -> {
                // Apple peeking behind a green bush/box
                drawRedBallWithShine(cx + w * 0.22f, h * 0.34f, ballR * 1.05f)
                drawRoundRect(
                    color = treeGreen,
                    topLeft = Offset(cx - w * 0.34f, h * 0.30f),
                    size = Size(w * 0.54f, h * 0.52f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }
            "POS_INSIDE" -> {
                // Open cardboard box with apple inside
                val bx = cx - w * 0.32f
                val by = h * 0.34f
                val bw = w * 0.64f
                val bh = h * 0.52f
                // Back inside of box
                drawRoundRect(Color(0xFFFDE68A), Offset(bx, by), Size(bw, bh), CornerRadius(10f, 10f))
                drawRedBallWithShine(cx, by + bh * 0.40f, ballR * 1.2f)
                // Front rim covering bottom half of ball so it's visibly INSIDE
                drawRoundRect(boxFill, Offset(bx, by + bh * 0.46f), Size(bw, bh * 0.54f), CornerRadius(8f, 8f))
                drawRoundRect(boxStroke, Offset(bx, by), Size(bw, bh), CornerRadius(10f, 10f), style = Stroke(4f))
            }
            "POS_OUTSIDE" -> {
                // Closed box on left, apple clearly outside on right
                val bx = w * 0.08f
                val by = h * 0.30f
                val bw = w * 0.46f
                val bh = h * 0.52f
                drawRoundRect(boxFill.copy(alpha = 0.8f), Offset(bx, by), Size(bw, bh), CornerRadius(10f, 10f))
                drawRoundRect(boxStroke, Offset(bx, by), Size(bw, bh), CornerRadius(10f, 10f), style = Stroke(4f))
                drawRedBallWithShine(w * 0.78f, h * 0.64f, ballR * 1.15f)
            }
        }
    }
}

@Composable
internal fun BeginnerPointingScene(
    sceneType: String,
    targetIcon: String,
    accent: Color,
    isCompact: Boolean
) {
    val cleanTarget = if (targetIcon in listOf("➡️", "👉")) "📍" else targetIcon
    if (isCompact) {
        val text = when (sceneType) {
            "POINT_NEAR" -> "🙋$cleanTarget"
            "POINT_MID" -> "🙋👉🧑$cleanTarget"
            else -> "🙋👉 ·· $cleanTarget"
        }
        Text(text = text, fontSize = 15.sp, textAlign = TextAlign.Center)
        return
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (sceneType) {
            "POINT_NEAR" -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFDCFCE7),
                    border = BorderStroke(1.5.dp, Color(0xFF16A34A))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = "🙋", fontSize = 30.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = cleanTarget, fontSize = 30.sp)
                    }
                }
            }
            "POINT_MID" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🙋👉", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFDBEAFE),
                        border = BorderStroke(1.5.dp, Color(0xFF2563EB))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "🧑", fontSize = 24.sp)
                            Text(text = cleanTarget, fontSize = 24.sp)
                        }
                    }
                }
            }
            else -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🙋👉", fontSize = 24.sp)
                    Text(
                        text = " ┄┄┄▶ ",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = accent
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(1.5.dp, Color(0xFFD97706))
                    ) {
                        Text(
                            text = cleanTarget,
                            fontSize = 22.sp,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BeginnerComparisonScene(sceneType: String, accent: Color, isCompact: Boolean) {
    val bigSize = if (isCompact) 26.sp else 44.sp
    val smallSize = if (isCompact) 14.sp else 20.sp
    when (sceneType) {
        "SIZE_BIG" -> Row(verticalAlignment = Alignment.Bottom) {
            Text(text = "🐘", fontSize = bigSize)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "🐭", fontSize = smallSize, modifier = Modifier.alpha(0.35f))
        }
        "SIZE_SMALL" -> Row(verticalAlignment = Alignment.Bottom) {
            Text(text = "🐘", fontSize = bigSize, modifier = Modifier.alpha(0.25f))
            Spacer(modifier = Modifier.width(4.dp))
            Surface(
                shape = CircleShape,
                color = Color(0xFFFEE2E2),
                border = BorderStroke(1.5.dp, Color(0xFFEF4444))
            ) {
                Text(text = "🐭", fontSize = smallSize, modifier = Modifier.padding(3.dp))
            }
        }
        "LEN_LONG" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🚂🚃🚃🚃", fontSize = if (isCompact) 13.sp else 21.sp)
            if (!isCompact) {
                Text(text = "◀━━━━━━▶", fontSize = 13.sp, fontWeight = FontWeight.Black, color = accent)
            }
        }
        "LEN_SHORT" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "✏️", fontSize = if (isCompact) 22.sp else 36.sp)
            if (!isCompact) {
                Text(text = "◀━▶", fontSize = 13.sp, fontWeight = FontWeight.Black, color = accent)
            }
        }
        "HEIGHT_HIGH" -> Row(verticalAlignment = Alignment.Bottom) {
            Text(text = "⬆️", fontSize = if (isCompact) 16.sp else 26.sp)
            Text(text = "🏢", fontSize = bigSize)
        }
        "HEIGHT_LOW" -> Row(verticalAlignment = Alignment.Bottom) {
            Text(text = "🏢", fontSize = bigSize, modifier = Modifier.alpha(0.25f))
            Spacer(modifier = Modifier.width(4.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "⬇️", fontSize = if (isCompact) 12.sp else 16.sp)
                Text(text = "🏠", fontSize = smallSize)
            }
        }
        "QTY_MANY" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🍎🍎🍎🍎", fontSize = if (isCompact) 10.sp else 18.sp)
            Text(text = "🍎🍎🍎🍎", fontSize = if (isCompact) 10.sp else 18.sp)
        }
        else -> {
            // QTY_FEW
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "🍎",
                    fontSize = if (isCompact) 18.sp else 28.sp,
                    modifier = Modifier.padding(horizontal = if (isCompact) 6.dp else 12.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
internal fun BeginnerTimelineScene(sceneType: String, icon: String, accent: Color, isCompact: Boolean) {
    when (sceneType) {
        "TIMELINE_DAY" -> {
            val activeIdx = icon.toIntOrNull() ?: 2
            if (isCompact) {
                val shortLabels = listOf("গত পরশু", "গতকাল", "আজ", "আগামীকাল", "আগামী পরশু")
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent
                ) {
                    Text(
                        text = shortLabels.getOrElse(activeIdx) { "আজ" },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            } else {
                val displayText = when (activeIdx) {
                    0 -> "◀◀ ২ দিন আগে"
                    1 -> "◀ গতকাল"
                    2 -> "☀️ আজ (Today)"
                    3 -> "আগামীকাল ▶"
                    else -> "২ দিন পর ▶▶"
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeIdx == 2) Color(0xFFFF2E55) else accent,
                    border = BorderStroke(2.dp, Color.White)
                ) {
                    Text(
                        text = displayText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
        "TIMELINE_UNIT" -> {
            val parts = icon.split("|")
            val mode = parts.getOrElse(0) { "CURR" }
            val unitLabel = parts.getOrElse(1) { "" }
            val arrowBadge = when (mode) {
                "PAST" -> "⬅️ $unitLabel"
                "CURR" -> "📍 $unitLabel"
                else -> "$unitLabel ➡️"
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent,
                border = BorderStroke(1.5.dp, Color.White)
            ) {
                Text(
                    text = arrowBadge,
                    fontSize = if (isCompact) 10.sp else 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = if (isCompact) 6.dp else 12.dp, vertical = if (isCompact) 4.dp else 8.dp)
                )
            }
        }
        else -> {
            val isStart = icon == "START"
            Text(
                text = if (isStart) "🚩 শুরু ━━▶" else "━━▶ শেষ 🏁",
                fontSize = if (isCompact) 12.sp else 19.sp,
                fontWeight = FontWeight.Black,
                color = accent
            )
        }
    }
}

@Composable
internal fun BeginnerCalendarScene(sceneType: String, icon: String, accent: Color, isCompact: Boolean) {
    val weekdayMap = mapOf(
        "月" to "সোম",
        "火" to "মঙ্গল",
        "水" to "বুধ",
        "木" to "বৃহঃ",
        "金" to "শুক্র",
        "土" to "শনি",
        "日" to "রবি"
    )
    val isHoliday = icon == "日" || icon == "金"
    val headerText = if (sceneType == "WEEKDAY") "বার" else "তারিখ"
    val bodyText = if (sceneType == "WEEKDAY") {
        weekdayMap[icon] ?: icon
    } else {
        toBanglaDigits(icon)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(2.dp, if (isHoliday) Color(0xFFEF4444) else accent),
        modifier = Modifier
            .width(if (isCompact) 48.dp else 84.dp)
            .height(if (isCompact) 46.dp else 74.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isHoliday) Color(0xFFEF4444) else accent)
                    .padding(vertical = if (isCompact) 1.dp else 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = headerText,
                    fontSize = if (isCompact) 8.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = bodyText,
                    fontSize = if (sceneType == "WEEKDAY") (if (isCompact) 13.sp else 20.sp) else (if (isCompact) 17.sp else 28.sp),
                    fontWeight = FontWeight.Black,
                    color = if (isHoliday) Color(0xFFDC2626) else Color(0xFF0F172A)
                )
            }
        }
    }
}

@Composable
internal fun BeginnerPowerLightScene(isOn: Boolean, isCompact: Boolean) {
    Canvas(modifier = Modifier.size(if (isCompact) 46.dp else 82.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val bulbCenter = Offset(cx, h * 0.40f)
        val r = w * 0.24f

        if (isOn) {
            // Rays around lit yellow bulb
            val rayColor = Color(0xFFF59E0B)
            val rays = listOf(
                Offset(0f, -1f), Offset(0.75f, -0.75f), Offset(1f, 0f),
                Offset(-0.75f, -0.75f), Offset(-1f, 0f)
            )
            rays.forEach { dir ->
                drawLine(
                    color = rayColor,
                    start = Offset(bulbCenter.x + dir.x * r * 1.25f, bulbCenter.y + dir.y * r * 1.25f),
                    end = Offset(bulbCenter.x + dir.x * r * 1.75f, bulbCenter.y + dir.y * r * 1.75f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(Color(0xFFFDE047), r, bulbCenter)
            drawCircle(Color(0xFFD97706), r, bulbCenter, style = Stroke(3f))
        } else {
            drawCircle(Color(0xFFCBD5E1), r, bulbCenter)
            drawCircle(Color(0xFF64748B), r, bulbCenter, style = Stroke(3f))
            // Clear red OFF slash
            drawLine(
                color = Color(0xFFEF4444),
                start = Offset(cx - r * 1.2f, bulbCenter.y + r * 1.1f),
                end = Offset(cx + r * 1.2f, bulbCenter.y - r * 1.1f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }
        // Bulb screw base
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(cx - r * 0.55f, bulbCenter.y + r * 0.85f),
            size = Size(r * 1.1f, h * 0.18f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}

@Composable
internal fun BeginnerDoorScene(isOpen: Boolean, accent: Color, isCompact: Boolean) {
    Canvas(modifier = Modifier.size(if (isCompact) 46.dp else 82.dp)) {
        val w = size.width
        val h = size.height
        val frameX = w * 0.24f
        val frameY = h * 0.12f
        val frameW = w * 0.52f
        val frameH = h * 0.78f

        if (isOpen) {
            // Bright sunny opening inside frame
            drawRect(Color(0xFFFEF08A), Offset(frameX, frameY), Size(frameW, frameH))
            // Swung-open angled door leaf
            val doorPath = Path().apply {
                moveTo(frameX, frameY)
                lineTo(frameX + frameW * 0.52f, frameY + frameH * 0.10f)
                lineTo(frameX + frameW * 0.52f, frameY + frameH * 0.90f)
                lineTo(frameX, frameY + frameH)
                close()
            }
            drawPath(doorPath, Color(0xFF92400E))
            drawRect(Color(0xFF78350F), Offset(frameX, frameY), Size(frameW, frameH), style = Stroke(5f))
            // Outward arrow showing open
            drawLine(Color(0xFF16A34A), Offset(w * 0.62f, h * 0.50f), Offset(w * 0.88f, h * 0.50f), strokeWidth = 6f, cap = StrokeCap.Round)
        } else {
            // Solid shut door inside frame
            drawRect(Color(0xFF92400E), Offset(frameX, frameY), Size(frameW, frameH))
            drawRect(Color(0xFF451A03), Offset(frameX, frameY), Size(frameW, frameH), style = Stroke(5f))
            // Door knob
            drawCircle(Color(0xFFFBBF24), w * 0.05f, Offset(frameX + frameW * 0.78f, frameY + frameH * 0.52f))
            // Inward closing arrows on both sides
            drawLine(Color(0xFFEF4444), Offset(w * 0.06f, h * 0.50f), Offset(frameX - 4f, h * 0.50f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(Color(0xFFEF4444), Offset(w * 0.94f, h * 0.50f), Offset(frameX + frameW + 4f, h * 0.50f), strokeWidth = 5f, cap = StrokeCap.Round)
        }
    }
}

@Composable
internal fun BeginnerEverydayObjectCanvas(sceneType: String, accent: Color, isCompact: Boolean) {
    Canvas(modifier = Modifier.size(if (isCompact) 48.dp else 86.dp)) {
        val w = size.width
        val h = size.height
        when (sceneType) {
            "DESK_TABLE" -> {
                // Wooden desk with tabletop + drawer + 4 legs
                drawRoundRect(Color(0xFFB45309), Offset(w * 0.10f, h * 0.28f), Size(w * 0.80f, h * 0.14f), CornerRadius(8f, 8f))
                drawRect(Color(0xFF92400E), Offset(w * 0.18f, h * 0.42f), Size(w * 0.64f, h * 0.16f))
                drawCircle(Color(0xFFFDE68A), w * 0.04f, Offset(w * 0.50f, h * 0.50f))
                drawRect(Color(0xFF78350F), Offset(w * 0.16f, h * 0.42f), Size(w * 0.08f, h * 0.44f))
                drawRect(Color(0xFF78350F), Offset(w * 0.76f, h * 0.42f), Size(w * 0.08f, h * 0.44f))
            }
            "NAME_CARD" -> {
                // Business/ID Card with person icon & lines
                drawRoundRect(Color.White, Offset(w * 0.08f, h * 0.22f), Size(w * 0.84f, h * 0.56f), CornerRadius(12f, 12f))
                drawRoundRect(accent, Offset(w * 0.08f, h * 0.22f), Size(w * 0.84f, h * 0.56f), CornerRadius(12f, 12f), style = Stroke(4f))
                drawCircle(accent, w * 0.10f, Offset(w * 0.26f, h * 0.44f))
                drawRoundRect(accent.copy(alpha = 0.75f), Offset(w * 0.16f, h * 0.56f), Size(w * 0.20f, h * 0.12f), CornerRadius(6f, 6f))
                drawLine(Color(0xFF334155), Offset(w * 0.44f, h * 0.40f), Offset(w * 0.82f, h * 0.40f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(Color(0xFF94A3B8), Offset(w * 0.44f, h * 0.54f), Offset(w * 0.76f, h * 0.54f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(Color(0xFF94A3B8), Offset(w * 0.44f, h * 0.66f), Offset(w * 0.70f, h * 0.66f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
            "STAIRS" -> {
                val steps = 4
                for (i in 0 until steps) {
                    val sx = w * (0.14f + i * 0.18f)
                    val sy = h * (0.72f - i * 0.16f)
                    drawRect(Color(0xFF64748B), Offset(sx, sy), Size(w * 0.22f, h * 0.86f - sy))
                }
                drawLine(accent, Offset(w * 0.16f, h * 0.56f), Offset(w * 0.78f, h * 0.16f), strokeWidth = 6f, cap = StrokeCap.Round)
            }
            "ESCALATOR" -> {
                // Diagonal moving ramp with steps
                val ramp = Path().apply {
                    moveTo(w * 0.10f, h * 0.76f)
                    lineTo(w * 0.78f, h * 0.22f)
                    lineTo(w * 0.90f, h * 0.22f)
                    lineTo(w * 0.90f, h * 0.42f)
                    lineTo(w * 0.24f, h * 0.86f)
                    lineTo(w * 0.10f, h * 0.86f)
                    close()
                }
                drawPath(ramp, Color(0xFF475569))
                drawLine(Color(0xFFEF4444), Offset(w * 0.10f, h * 0.62f), Offset(w * 0.76f, h * 0.10f), strokeWidth = 6f, cap = StrokeCap.Round)
            }
            "ELEVATOR" -> {
                // Elevator doors with up/down triangles
                drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.70f), CornerRadius(10f, 10f))
                drawRoundRect(Color(0xFF475569), Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.70f), CornerRadius(10f, 10f), style = Stroke(4f))
                drawLine(Color(0xFF334155), Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.90f), strokeWidth = 4f)
                drawCircle(Color(0xFF16A34A), w * 0.06f, Offset(w * 0.40f, h * 0.10f))
                drawCircle(Color(0xFFEF4444), w * 0.06f, Offset(w * 0.60f, h * 0.10f))
            }
            "VENDING_MACHINE" -> {
                // Tall red/blue drink machine with display window & pickup slot
                drawRoundRect(Color(0xFFDC2626), Offset(w * 0.22f, h * 0.08f), Size(w * 0.56f, h * 0.84f), CornerRadius(12f, 12f))
                drawRoundRect(Color(0xFFE0F2FE), Offset(w * 0.28f, h * 0.16f), Size(w * 0.44f, h * 0.38f), CornerRadius(6f, 6f))
                // Mini colorful drink cans inside
                drawRect(Color(0xFF2563EB), Offset(w * 0.32f, h * 0.22f), Size(w * 0.08f, h * 0.12f))
                drawRect(Color(0xFF16A34A), Offset(w * 0.44f, h * 0.22f), Size(w * 0.08f, h * 0.12f))
                drawRect(Color(0xFFF59E0B), Offset(w * 0.56f, h * 0.22f), Size(w * 0.08f, h * 0.12f))
                // Pickup flap at bottom
                drawRoundRect(Color(0xFF1E293B), Offset(w * 0.28f, h * 0.68f), Size(w * 0.44f, h * 0.16f), CornerRadius(6f, 6f))
            }
            "BUILDING_FLOOR" -> {
                // 3-story building with highlighted 2nd floor
                drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.22f, h * 0.12f), Size(w * 0.56f, h * 0.80f), CornerRadius(8f, 8f))
                drawRect(Color(0xFFFBBF24), Offset(w * 0.22f, h * 0.38f), Size(w * 0.56f, h * 0.24f))
                drawRoundRect(Color(0xFF334155), Offset(w * 0.22f, h * 0.12f), Size(w * 0.56f, h * 0.80f), CornerRadius(8f, 8f), style = Stroke(4f))
                drawLine(Color(0xFF334155), Offset(w * 0.22f, h * 0.38f), Offset(w * 0.78f, h * 0.38f), strokeWidth = 3f)
                drawLine(Color(0xFF334155), Offset(w * 0.22f, h * 0.62f), Offset(w * 0.78f, h * 0.62f), strokeWidth = 3f)
            }
            "WINDOW" -> {
                // Blue-sky window with white cross frame
                drawRoundRect(Color(0xFF7DD3FC), Offset(w * 0.16f, h * 0.14f), Size(w * 0.68f, h * 0.72f), CornerRadius(10f, 10f))
                drawRoundRect(Color(0xFF92400E), Offset(w * 0.16f, h * 0.14f), Size(w * 0.68f, h * 0.72f), CornerRadius(10f, 10f), style = Stroke(6f))
                drawLine(Color(0xFF92400E), Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.86f), strokeWidth = 5f)
                drawLine(Color(0xFF92400E), Offset(w * 0.16f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), strokeWidth = 5f)
            }
        }
    }
}
