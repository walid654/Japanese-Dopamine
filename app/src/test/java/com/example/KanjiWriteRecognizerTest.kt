package com.example

import com.example.util.KanjiWriteRecognizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class KanjiWriteRecognizerTest {

    @Test
    fun parseRangeInput_parsesSequentialRange() {
        val result = KanjiWriteRecognizer.parseKanjiSelectionInput("1-10", 110)
        assertEquals((1..10).toList(), result)
    }

    @Test
    fun parseCommaInput_preservesCustomOrder() {
        val result = KanjiWriteRecognizer.parseKanjiSelectionInput("38, 34", 110)
        assertEquals(listOf(38, 34), result)
    }

    @Test
    fun parseMixedAndBengaliDigits_parsesCorrectly() {
        val result = KanjiWriteRecognizer.parseKanjiSelectionInput("1-3, ৩৮, ৩৪, ১০-১২", 110)
        assertEquals(listOf(1, 2, 3, 38, 34, 10, 11, 12), result)
    }

    @Test
    fun parseOutOfBounds_filtersInvalidNumbers() {
        val result = KanjiWriteRecognizer.parseKanjiSelectionInput("0, 115, abc", 110)
        assertTrue(result.isEmpty())
    }

    @Test
    fun splitKanjiReadings_separatesKunyomiAndOnyomi() {
        val split = KanjiWriteRecognizer.splitKanjiReadings("やま • さん")
        assertEquals("やま", split.kunyomi)
        assertEquals("さん", split.onyomi)

        val single = KanjiWriteRecognizer.splitKanjiReadings("いち")
        assertNull(single.kunyomi)
        assertNull(single.onyomi)
        assertEquals("いち", single.combined)
    }

    @Test
    fun scoreMasks_acceptsMessyHandwriting_andRejectsWrongKanji() {
        val n = KanjiWriteRecognizer.GRID_SIZE

        fun blank() = BooleanArray(n * n)
        fun drawLine(mask: BooleanArray, x0: Int, y0: Int, x1: Int, y1: Int, radius: Int = 2) {
            val steps = maxOf(abs(x1 - x0), abs(y1 - y0), 1) * 2
            for (s in 0..steps) {
                val t = s.toFloat() / steps
                val cx = (x0 + (x1 - x0) * t).toInt()
                val cy = (y0 + (y1 - y0) * t).toInt()
                for (dy in -radius..radius) {
                    for (dx in -radius..radius) {
                        val px = cx + dx
                        val py = cy + dy
                        if (px in 0 until n && py in 0 until n) {
                            mask[py * n + px] = true
                        }
                    }
                }
            }
        }

        // Target '山': center tall vertical, left vertical, right vertical, bottom bar
        val targetMountain = blank().apply {
            drawLine(this, 32, 8, 32, 54)
            drawLine(this, 10, 22, 10, 54)
            drawLine(this, 54, 22, 54, 54)
            drawLine(this, 10, 54, 54, 54)
        }

        // Messy '山': shifted by 3-4 px, slanted slightly
        val messyMountain = blank().apply {
            drawLine(this, 34, 10, 31, 51)
            drawLine(this, 13, 24, 11, 52)
            drawLine(this, 51, 20, 53, 52)
            drawLine(this, 11, 52, 53, 50)
        }
        val mountainEval = KanjiWriteRecognizer.scoreMasks(targetMountain, messyMountain, n)
        assertTrue("Messy 山 should pass: $mountainEval", mountainEval.isCorrect)

        // Wrong '川' drawn for '山' (missing bottom bar, different vertical distribution)
        val riverDrawing = blank().apply {
            drawLine(this, 14, 10, 12, 54)
            drawLine(this, 32, 12, 32, 50)
            drawLine(this, 52, 10, 52, 56)
        }
        val riverOnMountainEval = KanjiWriteRecognizer.scoreMasks(targetMountain, riverDrawing, n)
        assertFalse("川 should fail on 山: $riverOnMountainEval", riverOnMountainEval.isCorrect)

        // Target '田': box + cross
        val targetField = blank().apply {
            drawLine(this, 10, 10, 54, 10)
            drawLine(this, 10, 54, 54, 54)
            drawLine(this, 10, 10, 10, 54)
            drawLine(this, 54, 10, 54, 54)
            drawLine(this, 32, 10, 32, 54)
            drawLine(this, 10, 32, 54, 32)
        }
        // User draws '口' (box only, missing inner cross)
        val boxOnly = blank().apply {
            drawLine(this, 10, 10, 54, 10)
            drawLine(this, 10, 54, 54, 54)
            drawLine(this, 10, 10, 10, 54)
            drawLine(this, 54, 10, 54, 54)
        }
        val boxOnFieldEval = KanjiWriteRecognizer.scoreMasks(targetField, boxOnly, n)
        assertFalse("口 should fail on 田: $boxOnFieldEval", boxOnFieldEval.isCorrect)

        // Reverse: User draws '田' when target is '口'
        val fieldOnBoxEval = KanjiWriteRecognizer.scoreMasks(boxOnly, targetField, n)
        assertFalse("田 should fail on 口: $fieldOnBoxEval", fieldOnBoxEval.isCorrect)

        // Messy '田' on '田'
        val messyField = blank().apply {
            drawLine(this, 12, 12, 52, 11)
            drawLine(this, 11, 52, 53, 53)
            drawLine(this, 12, 12, 11, 52)
            drawLine(this, 52, 11, 53, 53)
            drawLine(this, 30, 12, 33, 52)
            drawLine(this, 12, 30, 52, 33)
        }
        val messyFieldEval = KanjiWriteRecognizer.scoreMasks(targetField, messyField, n)
        assertTrue("Messy 田 should pass: $messyFieldEval", messyFieldEval.isCorrect)
    }
}
