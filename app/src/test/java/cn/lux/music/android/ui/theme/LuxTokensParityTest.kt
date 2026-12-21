package cn.lux.music.android.ui.theme

import androidx.compose.ui.graphics.Color
import cn.lux.music.android.domain.model.TrackSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LuxTokensParityTest {
    @Test
    fun limePaletteMatchesExactLockedHexTokens() {
        val lime = luxPalette(LuxThemeId.Lime)
        assertFalse(lime.isDark)
        assertEquals(Color(0xFFEEF0FB), lime.paper)
        assertEquals(Color(0xFFFFFFFF), lime.paperRaised)
        assertEquals(Color(0xFF16181F), lime.display)
        assertEquals(Color(0xFF111827), lime.ink)
        assertEquals(Color(0xFF20242D), lime.list)
        assertEquals(Color(0xFF767D89), lime.muted)
        assertEquals(Color(0xFF838995), lime.eyebrow)
        assertEquals(Color(0xFF5F6572), lime.option)
        assertEquals(Color(0xFF9CA3AF), lime.faint)
        assertEquals(Color(0xFF9AA1AE), lime.quiet)
        assertEquals(Color(0xFFE1E6EF), lime.hairline)
        assertEquals(Color(0xFFC8E600), lime.accent)
        assertEquals(Color(0xFFDBEB92), lime.accentSoft)
        assertEquals(Color(0xFF58651B), lime.accentInk)
        assertEquals(Color(0xFF111827), lime.onAccent)
        assertEquals(Color(0xFFFFFFFF), lime.onInk)
        assertEquals(Color(0xFFFA5252), lime.like)
        assertEquals(Color(0xFFEF4444), lime.danger)
        assertEquals(Color(0xFFE8EAEF), lime.placeholder)
        assertEquals(Color(0xFFFFEDD5), lime.iconOrange)
        assertEquals(Color(0xFFD1FAE5), lime.iconGreen)
        assertEquals(Color(0xFF111111), lime.vinyl)
        assertEquals(Color(0x140F172A), lime.vinylRing)
        assertEquals(Color(0x8C0F172A), lime.vinylInner)
        assertEquals(Color(0x52111827), lime.scrim)
        assertEquals(Color(0x66FFFFFF), lime.glassTint)
        assertEquals(Color(0x52C8E600), lime.glassIndicator)
        assertEquals(Color(0xCCFFFFFF), lime.sheetGlassTint)
    }

    @Test
    fun allSixThemesMatchLabelsAndDarkModeFlags() {
        val expected =
            listOf(
                Triple(LuxThemeId.Lime, "黄绿", false),
                Triple(LuxThemeId.MistBlue, "雾蓝", false),
                Triple(LuxThemeId.Sakura, "樱粉", false),
                Triple(LuxThemeId.Lavender, "薰衣草紫", false),
                Triple(LuxThemeId.OatMilk, "暖米", false),
                Triple(LuxThemeId.InkNight, "墨夜", true),
            )
        assertEquals(expected.map { it.first }, LuxThemeId.entries)
        for ((themeId, label, isDark) in expected) {
            assertEquals(label, themeId.label)
            assertEquals(isDark, luxPalette(themeId).isDark)
        }
        assertTrue(luxPalette(LuxThemeId.InkNight).isDark)
    }

    @Test
    fun sourceTagColorMatchesLightAndDarkParityIncludingLocalUnspecified() {
        val lightExpected =
            mapOf(
                TrackSource.TX to Color(0xFF31C27C),
                TrackSource.WY to Color(0xFFD81E06),
                TrackSource.KG to Color(0xFF2F88FF),
                TrackSource.KW to Color(0xFFF59E0B),
                TrackSource.MG to Color(0xFFE11D8D),
                TrackSource.CUSTOM to Color(0xFF111827),
                TrackSource.LOCAL to Color.Unspecified,
            )
        val darkExpected =
            mapOf(
                TrackSource.TX to Color(0xFF31C27C),
                TrackSource.WY to Color(0xFFF07167),
                TrackSource.KG to Color(0xFF60A5FA),
                TrackSource.KW to Color(0xFFFBBF24),
                TrackSource.MG to Color(0xFFF472B6),
                TrackSource.CUSTOM to Color(0xFFF3F4F8),
                TrackSource.LOCAL to Color.Unspecified,
            )
        for (source in TrackSource.entries) {
            assertEquals(lightExpected[source], sourceTagColor(source, isDark = false))
            assertEquals(darkExpected[source], sourceTagColor(source, isDark = true))
        }
    }
}
