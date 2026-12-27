package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class StrokePoint(
    val x: Float,
    val y: Float
)

data class KanjiReadings(
    val kunyomi: String?,
    val onyomi: String?,
    val combined: String
)

data class KanjiWriteEvaluation(
    val isCorrect: Boolean,
    val score: Float,
    val precision: Float,
    val recall: Float,
    val reason: String
)

object KanjiWriteRecognizer {

    const val GRID_SIZE = 64
    private const val INNER_PAD = 6
    private const val INNER_SIZE = GRID_SIZE - 2 * INNER_PAD
    private const val TEMPLATE_RENDER_SIZE = 160

    /**
     * Parses serial selections like:
     * - "1-10" -> [1, 2, ..., 10]
     * - "38, 34" -> [38, 34]
     * - "1-5, 34, 38" -> [1, 2, 3, 4, 5, 34, 38]
     * Supports Bengali numerals (০-৯) as well as ASCII digits (0-9).
     */
    fun parseKanjiSelectionInput(raw: String, maxNumber: Int = 110): List<Int> {
        if (raw.isBlank() || maxNumber <= 0) return emptyList()

        val ascii = normalizeDigits(raw)
            .replace('–', '-')
            .replace('—', '-')
            .replace('−', '-')
            .replace('।', ',')
            .replace(Regex("\\s*-\\s*"), "-")

        val tokens = ascii.split(Regex("[,;\\n\\s]+")).filter { it.isNotBlank() }
        val result = LinkedHashSet<Int>()

        for (token in tokens) {
            if ('-' in token) {
                val parts = token.split('-')
                if (parts.size == 2) {
                    val a = parts[0].toIntOrNull()
                    val b = parts[1].toIntOrNull()
                    if (a != null && b != null) {
                        val start = min(a, b).coerceAtLeast(1)
                        val end = max(a, b).coerceAtMost(maxNumber)
                        if (start <= end) {
                            for (n in start..end) {
                                result.add(n)
                            }
                        }
                    }
                }
            } else {
                val num = token.toIntOrNull()
                if (num != null && num in 1..maxNumber) {
                    result.add(num)
                }
            }
        }
        return result.toList()
    }

    fun formatCompactSelection(numbers: List<Int>): String {
        if (numbers.isEmpty()) return ""
        return numbers.joinToString(", ")
    }

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '\u09E6'..'\u09EF') {
                sb.append(('0'.code + (ch.code - '\u09E6'.code)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun splitKanjiReadings(romaji: String): KanjiReadings {
        val trimmed = romaji.trim()
        return if ('•' in trimmed) {
            val parts = trimmed.split('•', limit = 2)
            val kun = parts.getOrNull(0)?.trim()?.takeIf { it.isNotEmpty() }
            val on = parts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
            KanjiReadings(kunyomi = kun, onyomi = on, combined = trimmed)
        } else {
            KanjiReadings(kunyomi = null, onyomi = null, combined = trimmed)
        }
    }

    fun evaluateKanjiDrawing(
        targetKanji: String,
        strokes: List<List<StrokePoint>>
    ): KanjiWriteEvaluation {
        val nonEmptyStrokes = strokes.filter { it.isNotEmpty() }
        if (nonEmptyStrokes.isEmpty()) {
            return KanjiWriteEvaluation(
                isCorrect = false,
                score = 0f,
                precision = 0f,
                recall = 0f,
                reason = "ক্যানভাসে কান্জিটি লিখুন"
            )
        }

        // Compute stroke length and tight bounding box
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var totalLength = 0f
        var pointCount = 0

        for (stroke in nonEmptyStrokes) {
            for (i in stroke.indices) {
                val p = stroke[i]
                if (p.x < minX) minX = p.x
                if (p.y < minY) minY = p.y
                if (p.x > maxX) maxX = p.x
                if (p.y > maxY) maxY = p.y
                pointCount++
                if (i > 0) {
                    totalLength += hypot(p.x - stroke[i - 1].x, p.y - stroke[i - 1].y)
                }
            }
        }

        val uW = max(1f, maxX - minX)
        val uH = max(1f, maxY - minY)
        if (pointCount < 3 || totalLength < 24f || max(uW, uH) < 20f) {
            return KanjiWriteEvaluation(
                isCorrect = false,
                score = 0f,
                precision = 0f,
                recall = 0f,
                reason = "আরও স্পষ্ট করে সম্পূর্ণ কান্জিটি আঁকুন"
            )
        }

        val targetTemplate = renderTargetTemplate(targetKanji)
            ?: return KanjiWriteEvaluation(
                isCorrect = false,
                score = 0f,
                precision = 0f,
                recall = 0f,
                reason = "টার্গেট কান্জি লোড করা যায়নি"
            )

        val userAspect = uW / uH
        val targetAspect = targetTemplate.aspectRatio

        // Guard extreme aspect ratio mismatches (e.g. drawing a square or vertical line for '一')
        if (targetAspect > 3.0f && userAspect < 1.8f) {
            return KanjiWriteEvaluation(
                isCorrect = false,
                score = 0.2f,
                precision = 0.2f,
                recall = 0.2f,
                reason = "আকৃতি মেলেনি — নিচের সঠিক কান্জিটি দেখুন"
            )
        }
        if (targetAspect < 0.35f && userAspect > 0.65f) {
            return KanjiWriteEvaluation(
                isCorrect = false,
                score = 0.2f,
                precision = 0.2f,
                recall = 0.2f,
                reason = "আকৃতি মেলেনি — নিচের সঠিক কান্জিটি দেখুন"
            )
        }

        // Candidate A: strictly aspect-preserving fit
        val userMaskPreserve = renderUserStrokesMask(
            strokes = nonEmptyStrokes,
            minX = minX,
            minY = minY,
            uW = uW,
            uH = uH,
            targetAspect = null
        )
        var bestEval = scoreMasks(targetTemplate.mask, userMaskPreserve, GRID_SIZE)

        // Candidate B: gentle aspect flex (up to 1.38x) for square-ish Kanji handwritten slightly narrow/wide
        if (targetAspect in 0.45f..2.2f) {
            val userMaskFlex = renderUserStrokesMask(
                strokes = nonEmptyStrokes,
                minX = minX,
                minY = minY,
                uW = uW,
                uH = uH,
                targetAspect = targetAspect
            )
            val flexEval = scoreMasks(targetTemplate.mask, userMaskFlex, GRID_SIZE)
            if (flexEval.score > bestEval.score) {
                bestEval = flexEval
            }
        }

        return bestEval
    }

    private data class TargetTemplate(
        val mask: BooleanArray,
        val aspectRatio: Float
    )

    private fun renderTargetTemplate(kanji: String): TargetTemplate? {
        val rawBmp = Bitmap.createBitmap(TEMPLATE_RENDER_SIZE, TEMPLATE_RENDER_SIZE, Bitmap.Config.ARGB_8888)
        val rawCanvas = Canvas(rawBmp)
        rawCanvas.drawColor(Color.BLACK)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 116f
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }
        val fm = paint.fontMetrics
        val baseline = TEMPLATE_RENDER_SIZE / 2f - (fm.ascent + fm.descent) / 2f
        rawCanvas.drawText(kanji, TEMPLATE_RENDER_SIZE / 2f, baseline, paint)

        val rawPixels = IntArray(TEMPLATE_RENDER_SIZE * TEMPLATE_RENDER_SIZE)
        rawBmp.getPixels(rawPixels, 0, TEMPLATE_RENDER_SIZE, 0, 0, TEMPLATE_RENDER_SIZE, TEMPLATE_RENDER_SIZE)

        var tMinX = TEMPLATE_RENDER_SIZE
        var tMinY = TEMPLATE_RENDER_SIZE
        var tMaxX = -1
        var tMaxY = -1

        for (y in 0 until TEMPLATE_RENDER_SIZE) {
            val rowOffset = y * TEMPLATE_RENDER_SIZE
            for (x in 0 until TEMPLATE_RENDER_SIZE) {
                val lum = Color.red(rawPixels[rowOffset + x])
                if (lum > 72) {
                    if (x < tMinX) tMinX = x
                    if (y < tMinY) tMinY = y
                    if (x > tMaxX) tMaxX = x
                    if (y > tMaxY) tMaxY = y
                }
            }
        }

        if (tMaxX < tMinX || tMaxY < tMinY) {
            rawBmp.recycle()
            return null
        }

        val tW = (tMaxX - tMinX + 1).toFloat()
        val tH = (tMaxY - tMinY + 1).toFloat()
        val scale = min(INNER_SIZE / tW, INNER_SIZE / tH)
        val dstW = tW * scale
        val dstH = tH * scale
        val dstLeft = (GRID_SIZE - dstW) / 2f
        val dstTop = (GRID_SIZE - dstH) / 2f

        val normBmp = Bitmap.createBitmap(GRID_SIZE, GRID_SIZE, Bitmap.Config.ARGB_8888)
        val normCanvas = Canvas(normBmp)
        normCanvas.drawColor(Color.BLACK)
        normCanvas.drawBitmap(
            rawBmp,
            android.graphics.Rect(tMinX, tMinY, tMaxX + 1, tMaxY + 1),
            android.graphics.RectF(dstLeft, dstTop, dstLeft + dstW, dstTop + dstH),
            Paint(Paint.FILTER_BITMAP_FLAG)
        )

        val normPixels = IntArray(GRID_SIZE * GRID_SIZE)
        normBmp.getPixels(normPixels, 0, GRID_SIZE, 0, 0, GRID_SIZE, GRID_SIZE)
        rawBmp.recycle()
        normBmp.recycle()

        val mask = BooleanArray(GRID_SIZE * GRID_SIZE) { idx ->
            Color.red(normPixels[idx]) > 64
        }
        return TargetTemplate(mask = mask, aspectRatio = tW / tH)
    }

    private fun renderUserStrokesMask(
        strokes: List<List<StrokePoint>>,
        minX: Float,
        minY: Float,
        uW: Float,
        uH: Float,
        targetAspect: Float?
    ): BooleanArray {
        val baseScale = min(INNER_SIZE / uW, INNER_SIZE / uH)
        var scaleX = baseScale
        var scaleY = baseScale

        if (targetAspect != null) {
            val currentAspect = uW / uH
            val ratio = (targetAspect / currentAspect).coerceIn(0.72f, 1.38f)
            if (ratio > 1f) {
                scaleX = baseScale * ratio
            } else {
                scaleY = baseScale / ratio
            }
            // Keep within INNER_SIZE bounds
            val maxFit = min(INNER_SIZE / (uW * scaleX / baseScale), INNER_SIZE / (uH * scaleY / baseScale))
            if (maxFit < baseScale) {
                val adj = maxFit / baseScale
                scaleX *= adj
                scaleY *= adj
            }
        }

        val drawnW = uW * scaleX
        val drawnH = uH * scaleY
        val offsetX = (GRID_SIZE - drawnW) / 2f - minX * scaleX
        val offsetY = (GRID_SIZE - drawnH) / 2f - minY * scaleY

        val bmp = Bitmap.createBitmap(GRID_SIZE, GRID_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.BLACK)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 3.8f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        for (stroke in strokes) {
            val path = Path()
            val p0 = stroke[0]
            path.moveTo(p0.x * scaleX + offsetX, p0.y * scaleY + offsetY)
            if (stroke.size == 1) {
                path.lineTo(p0.x * scaleX + offsetX + 0.1f, p0.y * scaleY + offsetY + 0.1f)
            } else {
                for (i in 1 until stroke.size) {
                    val p = stroke[i]
                    path.lineTo(p.x * scaleX + offsetX, p.y * scaleY + offsetY)
                }
            }
            canvas.drawPath(path, paint)
        }

        val pixels = IntArray(GRID_SIZE * GRID_SIZE)
        bmp.getPixels(pixels, 0, GRID_SIZE, 0, 0, GRID_SIZE, GRID_SIZE)
        bmp.recycle()

        return BooleanArray(GRID_SIZE * GRID_SIZE) { idx ->
            Color.red(pixels[idx]) > 64
        }
    }

    /**
     * Pure-Kotlin Chamfer distance evaluation between two normalized binary masks.
     * Tolerates messy human handwriting shifts while rejecting missing strokes or extra wrong strokes.
     */
    fun scoreMasks(
        targetMask: BooleanArray,
        userMask: BooleanArray,
        gridSize: Int = GRID_SIZE
    ): KanjiWriteEvaluation {
        val total = gridSize * gridSize
        require(targetMask.size == total && userMask.size == total)

        val distToTarget = computeChamferDistance(targetMask, gridSize)
        val distToUser = computeChamferDistance(userMask, gridSize)

        var userCount = 0
        var userWeightedSum = 0f
        var farOutliers = 0

        for (i in 0 until total) {
            if (userMask[i]) {
                userCount++
                val d = distToTarget[i] / 3.0f
                userWeightedSum += distanceWeight(d)
                if (d > 5.8f) farOutliers++
            }
        }

        var targetCount = 0
        var targetWeightedSum = 0f
        var missedTarget = 0

        for (i in 0 until total) {
            if (targetMask[i]) {
                targetCount++
                val d = distToUser[i] / 3.0f
                targetWeightedSum += distanceWeight(d)
                if (d > 5.8f) missedTarget++
            }
        }

        if (userCount == 0 || targetCount == 0) {
            return KanjiWriteEvaluation(
                isCorrect = false,
                score = 0f,
                precision = 0f,
                recall = 0f,
                reason = "ক্যানভাসে কান্জিটি লিখুন"
            )
        }

        val precision = userWeightedSum / userCount
        val recall = targetWeightedSum / targetCount
        val farOutlierRatio = farOutliers.toFloat() / userCount
        val missedTargetRatio = missedTarget.toFloat() / targetCount
        val f1 = if (precision + recall > 0f) (2f * precision * recall) / (precision + recall) else 0f

        // 3x3 spatial region structural completeness check (catches missing/extra inner parts like 口 vs 田 or 二 vs 三)
        var missingRegion = false
        var extraRegion = false
        val bandStart = INNER_PAD
        val bandSpan = (gridSize - 2 * INNER_PAD).coerceAtLeast(3)

        for (cy in 0 until 3) {
            val y0 = bandStart + (cy * bandSpan) / 3
            val y1 = if (cy == 2) gridSize - bandStart else bandStart + ((cy + 1) * bandSpan) / 3
            for (cx in 0 until 3) {
                val x0 = bandStart + (cx * bandSpan) / 3
                val x1 = if (cx == 2) gridSize - bandStart else bandStart + ((cx + 1) * bandSpan) / 3

                var regionTarget = 0
                var regionTargetMissed = 0
                var regionUser = 0
                var regionUserOutlier = 0

                for (y in y0 until y1) {
                    val row = y * gridSize
                    for (x in x0 until x1) {
                        val idx = row + x
                        if (targetMask[idx]) {
                            regionTarget++
                            if (distToUser[idx] / 3.0f > 5.8f) regionTargetMissed++
                        }
                        if (userMask[idx]) {
                            regionUser++
                            if (distToTarget[idx] / 3.0f > 5.8f) regionUserOutlier++
                        }
                    }
                }

                if (regionTarget.toFloat() / targetCount >= 0.045f &&
                    regionTargetMissed.toFloat() / regionTarget >= 0.65f
                ) {
                    missingRegion = true
                }
                if (regionUser.toFloat() / userCount >= 0.045f &&
                    regionUserOutlier.toFloat() / regionUser >= 0.65f
                ) {
                    extraRegion = true
                }
            }
        }

        // Thickness-invariant directional (horizontal vs vertical edge) structural check
        val targetDir = computeDirectionalProfile(targetMask, gridSize)
        val userDir = computeDirectionalProfile(userMask, gridSize)
        val horizDiff = abs(targetDir.horizRatio - userDir.horizRatio)
        val vertDiff = abs(targetDir.vertRatio - userDir.vertRatio)
        val directionMatched = horizDiff <= 0.18f && vertDiff <= 0.18f

        val isCorrect = f1 >= 0.62f &&
            precision >= 0.56f &&
            recall >= 0.56f &&
            farOutlierRatio <= 0.24f &&
            missedTargetRatio <= 0.24f &&
            directionMatched &&
            !missingRegion &&
            !extraRegion

        val reason = when {
            isCorrect -> "দারুণ! হাতের লেখা কান্জির সাথে মিলেছে"
            missingRegion || missedTargetRatio > 0.24f || recall < 0.56f ->
                "কিছু দাগ বাদ পড়েছে বা মেলেনি — নিচের সঠিক কান্জিটি দেখুন"
            extraRegion || farOutlierRatio > 0.24f || precision < 0.56f ->
                "অতিরিক্ত বা ভিন্ন দাগ দেওয়া হয়েছে — নিচের সঠিক কান্জিটি দেখুন"
            !directionMatched ->
                "দাগের দিক বা গঠন মেলেনি — নিচের সঠিক কান্জিটি দেখুন"
            else -> "কান্জির আকার পুরোপুরি মেলেনি — নিচের সঠিক উত্তর দেখুন"
        }

        return KanjiWriteEvaluation(
            isCorrect = isCorrect,
            score = f1,
            precision = precision,
            recall = recall,
            reason = reason
        )
    }

    private data class DirectionalProfile(
        val horizRatio: Float,
        val vertRatio: Float
    )

    private fun computeDirectionalProfile(mask: BooleanArray, gridSize: Int): DirectionalProfile {
        var horizEdges = 0
        var vertEdges = 0
        var totalEdges = 0

        for (y in 1 until gridSize - 1) {
            val row = y * gridSize
            for (x in 1 until gridSize - 1) {
                val left = if (mask[row + x - 1]) 1 else 0
                val right = if (mask[row + x + 1]) 1 else 0
                val up = if (mask[row - gridSize + x]) 1 else 0
                val down = if (mask[row + gridSize + x]) 1 else 0

                val gx = abs(right - left) // horizontal gradient -> vertical stroke boundary
                val gy = abs(down - up)    // vertical gradient -> horizontal stroke boundary

                if (gx > 0 || gy > 0) {
                    totalEdges++
                    if (gy > gx) horizEdges++
                    if (gx > gy) vertEdges++
                }
            }
        }

        if (totalEdges == 0) return DirectionalProfile(0f, 0f)
        return DirectionalProfile(
            horizRatio = horizEdges.toFloat() / totalEdges,
            vertRatio = vertEdges.toFloat() / totalEdges
        )
    }

    private fun distanceWeight(d: Float): Float = when {
        d <= 2.8f -> 1.0f
        d <= 5.8f -> 1.0f - (d - 2.8f) / 3.4f
        else -> 0f
    }

    private fun computeChamferDistance(mask: BooleanArray, gridSize: Int): IntArray {
        val n = gridSize * gridSize
        val dist = IntArray(n) { if (mask[it]) 0 else 9999 }

        for (y in 0 until gridSize) {
            val row = y * gridSize
            for (x in 0 until gridSize) {
                val idx = row + x
                var d = dist[idx]
                if (d == 0) continue
                if (x > 0) d = min(d, dist[idx - 1] + 3)
                if (y > 0) {
                    d = min(d, dist[idx - gridSize] + 3)
                    if (x > 0) d = min(d, dist[idx - gridSize - 1] + 4)
                    if (x < gridSize - 1) d = min(d, dist[idx - gridSize + 1] + 4)
                }
                dist[idx] = d
            }
        }

        for (y in gridSize - 1 downTo 0) {
            val row = y * gridSize
            for (x in gridSize - 1 downTo 0) {
                val idx = row + x
                var d = dist[idx]
                if (x < gridSize - 1) d = min(d, dist[idx + 1] + 3)
                if (y < gridSize - 1) {
                    d = min(d, dist[idx + gridSize] + 3)
                    if (x > 0) d = min(d, dist[idx + gridSize - 1] + 4)
                    if (x < gridSize - 1) d = min(d, dist[idx + gridSize + 1] + 4)
                }
                dist[idx] = d
            }
        }

        return dist
    }
}
