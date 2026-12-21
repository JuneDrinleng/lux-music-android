package cn.lux.music.android.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class LuxThemeId(val label: String) {
    Lime("黄绿"),
    MistBlue("雾蓝"),
    Sakura("樱粉"),
    Lavender("薰衣草"),
    OatMilk("暖米"),
    InkNight("墨夜"),
}

@Immutable
data class LuxPalette(
    val isDark: Boolean,
    val paper: Color,
    val paperRaised: Color,
    val display: Color,
    val ink: Color,
    val list: Color,
    val muted: Color,
    val eyebrow: Color,
    val option: Color,
    val quiet: Color,
    val hairline: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentInk: Color,
    val onAccent: Color,
    val onInk: Color,
    val placeholder: Color,
    val iconOrange: Color,
    val iconGreen: Color,
    val glassTint: Color,
    val glassIndicator: Color,
)

private val LimePalette =
    LuxPalette(
        isDark = false,
        paper = Color(0xFFEEF0FB),
        paperRaised = Color(0xFFFFFFFF),
        display = Color(0xFF16181F),
        ink = Color(0xFF111827),
        list = Color(0xFF20242D),
        muted = Color(0xFF767D89),
        eyebrow = Color(0xFF838995),
        option = Color(0xFF5F6572),
        quiet = Color(0xFF9AA1AE),
        hairline = Color(0xFFE1E6EF),
        accent = Color(0xFFC8E600),
        accentSoft = Color(0xFFDBEB92),
        accentInk = Color(0xFF58651B),
        onAccent = Color(0xFF111827),
        onInk = Color(0xFFFFFFFF),
        placeholder = Color(0xFFE8EAEF),
        iconOrange = Color(0xFFFFEDD5),
        iconGreen = Color(0xFFD1FAE5),
        glassTint = Color(0x66FFFFFF),
        glassIndicator = Color(0x52C8E600),
    )

private val MistBluePalette =
    LimePalette.copy(
        paper = Color(0xFFEBF2FA),
        hairline = Color(0xFFD5E1EE),
        accent = Color(0xFF4A90D9),
        accentSoft = Color(0xFFD2E5FA),
        accentInk = Color(0xFF1E538C),
        onAccent = Color(0xFFFFFFFF),
        glassIndicator = Color(0x404A90D9),
    )

private val SakuraPalette =
    LimePalette.copy(
        paper = Color(0xFFFAF0F4),
        hairline = Color(0xFFEAD7E0),
        accent = Color(0xFFE06D94),
        accentSoft = Color(0xFFF9DCE6),
        accentInk = Color(0xFF932F54),
        onAccent = Color(0xFFFFFFFF),
        glassIndicator = Color(0x40E06D94),
    )

private val LavenderPalette =
    LimePalette.copy(
        paper = Color(0xFFF2EFFA),
        hairline = Color(0xFFDFD8EE),
        accent = Color(0xFF7E6BC4),
        accentSoft = Color(0xFFE2DCF7),
        accentInk = Color(0xFF463587),
        onAccent = Color(0xFFFFFFFF),
        glassIndicator = Color(0x407E6BC4),
    )

private val OatMilkPalette =
    LimePalette.copy(
        paper = Color(0xFFF6F2EB),
        hairline = Color(0xFFE4DDD1),
        accent = Color(0xFFC48B4B),
        accentSoft = Color(0xFFEEE0CC),
        accentInk = Color(0xFF754A1C),
        onAccent = Color(0xFFFFFFFF),
        glassIndicator = Color(0x40C48B4B),
    )

private val InkNightPalette =
    LuxPalette(
        isDark = true,
        paper = Color(0xFF111319),
        paperRaised = Color(0xFF1B1F29),
        display = Color(0xFFF3F5FA),
        ink = Color(0xFFF3F4F6),
        list = Color(0xFFE5E7EB),
        muted = Color(0xFF9CA3AF),
        eyebrow = Color(0xFF8B93A3),
        option = Color(0xFFB4BBC8),
        quiet = Color(0xFF6B7280),
        hairline = Color(0xFF282E3B),
        accent = Color(0xFFC8E600),
        accentSoft = Color(0xFF2F3814),
        accentInk = Color(0xFFD8F244),
        onAccent = Color(0xFF111827),
        onInk = Color(0xFF111827),
        placeholder = Color(0xFF222733),
        iconOrange = Color(0xFF3E2B1E),
        iconGreen = Color(0xFF1B352D),
        glassTint = Color(0x521B1F29),
        glassIndicator = Color(0x4DC8E600),
    )

fun luxPalette(id: LuxThemeId): LuxPalette = when (id) {
    LuxThemeId.Lime -> LimePalette
    LuxThemeId.MistBlue -> MistBluePalette
    LuxThemeId.Sakura -> SakuraPalette
    LuxThemeId.Lavender -> LavenderPalette
    LuxThemeId.OatMilk -> OatMilkPalette
    LuxThemeId.InkNight -> InkNightPalette
}

val LocalLuxPalette = staticCompositionLocalOf { LimePalette }
