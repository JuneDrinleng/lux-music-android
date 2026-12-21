package cn.lux.music.android.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class SeekBarMathTest {
    private val delta = 1e-6f

    @Test
    fun clampSeekProgressClampsNanNegativeAndOutOfRangeValues() {
        assertEquals(0f, clampSeekProgress(Float.NaN), delta)
        assertEquals(0f, clampSeekProgress(-0.5f), delta)
        assertEquals(0f, clampSeekProgress(0f), delta)
        assertEquals(0.5f, clampSeekProgress(0.5f), delta)
        assertEquals(1f, clampSeekProgress(1f), delta)
        assertEquals(1f, clampSeekProgress(1.5f), delta)
    }

    @Test
    fun formatTimecodeFormatsZeroNegativeSubMinuteAndOverHour() {
        assertEquals("00:00", formatTimecode(-100L))
        assertEquals("00:00", formatTimecode(0L))
        assertEquals("00:09", formatTimecode(9_500L))
        assertEquals("01:05", formatTimecode(65_000L))
        assertEquals("61:01", formatTimecode(3_661_000L))
    }
}
