package cn.lux.music.android.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class LyricPreviewLayoutMathTest {
    private val delta = 1e-4f

    @Test
    fun lockedSlotHeightIsConservedAcrossViewportGapAndControls() {
        assertEquals(160f, LyricPreviewMetrics.SLOT_HEIGHT_DP, delta)
        assertEquals(
            LyricPreviewMetrics.SLOT_HEIGHT_DP,
            LyricPreviewMetrics.LINES_HEIGHT_DP +
                LyricPreviewMetrics.CONTROLS_GAP_DP +
                LyricPreviewMetrics.CONTROLS_HEIGHT_DP,
            delta,
        )
    }

    @Test
    fun integerExtraTiersMatchFinalizedHeightsFontsAndLinesBudget() {
        val zero = LyricPreviewMetrics.tierMetrics(0f)
        assertEquals(32f, zero.neighborHeightDp, delta)
        assertEquals(44f, zero.currentHeightDp, delta)
        assertEquals(17f, zero.neighborFontSp, delta)
        assertEquals(24f, zero.currentFontSp, delta)
        assertEquals(0f, zero.extraHeightDp, delta)
        assertEquals(108f, zero.linesViewportHeightDp, delta)

        val one = LyricPreviewMetrics.tierMetrics(1f)
        assertEquals(27f, one.neighborHeightDp, delta)
        assertEquals(36f, one.currentHeightDp, delta)
        assertEquals(16f, one.neighborFontSp, delta)
        assertEquals(22f, one.currentFontSp, delta)
        assertEquals(18f, one.extraHeightDp, delta)
        assertEquals(108f, one.linesViewportHeightDp, delta)

        val two = LyricPreviewMetrics.tierMetrics(2f)
        assertEquals(22f, two.neighborHeightDp, delta)
        assertEquals(28f, two.currentHeightDp, delta)
        assertEquals(14f, two.neighborFontSp, delta)
        assertEquals(19f, two.currentFontSp, delta)
        assertEquals(36f, two.extraHeightDp, delta)
        assertEquals(108f, two.linesViewportHeightDp, delta)
    }

    @Test
    fun fractionalWeightsInterpolateAndConserve108DpBudget() {
        val weights = listOf(-1f, 0f, 0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 3.5f)
        for (weight in weights) {
            val spec = LyricPreviewMetrics.tierMetrics(weight)
            val clampedExtras = weight.coerceIn(0f, 2f)
            assertEquals(clampedExtras * 18f, spec.extraHeightDp, delta)
            assertEquals(
                108f,
                spec.neighborHeightDp * 2f + spec.currentHeightDp + clampedExtras * 18f,
                delta,
            )
            assertEquals(108f, spec.linesViewportHeightDp, delta)
        }

        val half = LyricPreviewMetrics.tierMetrics(0.5f)
        assertEquals(29.5f, half.neighborHeightDp, delta)
        assertEquals(40f, half.currentHeightDp, delta)
        assertEquals(16.5f, half.neighborFontSp, delta)
        assertEquals(23f, half.currentFontSp, delta)

        val oneAndHalf = LyricPreviewMetrics.tierMetrics(1.5f)
        assertEquals(24.5f, oneAndHalf.neighborHeightDp, delta)
        assertEquals(32f, oneAndHalf.currentHeightDp, delta)
        assertEquals(15f, oneAndHalf.neighborFontSp, delta)
        assertEquals(20.5f, oneAndHalf.currentFontSp, delta)
    }

    @Test
    fun lineTransitionStepMatchesExpectedTierSteps() {
        val zero = LyricPreviewMetrics.tierMetrics(0f)
        val one = LyricPreviewMetrics.tierMetrics(1f)
        val two = LyricPreviewMetrics.tierMetrics(2f)

        assertEquals(
            38f,
            LyricPreviewMetrics.lineTransitionStep(zero.neighborHeightDp, zero.currentHeightDp),
            delta,
        )
        assertEquals(
            31.5f,
            LyricPreviewMetrics.lineTransitionStep(one.neighborHeightDp, one.currentHeightDp),
            delta,
        )
        assertEquals(
            25f,
            LyricPreviewMetrics.lineTransitionStep(two.neighborHeightDp, two.currentHeightDp),
            delta,
        )
    }
}
