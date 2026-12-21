package cn.lux.music.android.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import cn.lux.music.android.domain.model.TrackSource

enum class LuxThemeId(val label: String) {
    Lime("黄绿"),
    MistBlue("雾蓝"),
    Sakura("樱粉"),
    Lavender("薰衣草紫"),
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
    val faint: Color,
    val quiet: Color,
    val hairline: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentInk: Color,
    val onAccent: Color,
    val onInk: Color,
    val like: Color,
    val danger: Color,
    val placeholder: Color,
    val iconOrange: Color,
    val iconGreen: Color,
    val vinyl: Color,
    val vinylRing: Color,
    val vinylInner: Color,
    val scrim: Color,
    val glassTint: Color,
    val glassIndicator: Color,
    val sheetGlassTint: Color,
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
        faint = Color(0xFF9CA3AF),
        quiet = Color(0xFF9AA1AE),
        hairline = Color(0xFFE1E6EF),
        accent = Color(0xFFC8E600),
        accentSoft = Color(0xFFDBEB92),
        accentInk = Color(0xFF58651B),
        onAccent = Color(0xFF111827),
        onInk = Color(0xFFFFFFFF),
        like = Color(0xFFFA5252),
        danger = Color(0xFFEF4444),
        placeholder = Color(0xFFE8EAEF),
        iconOrange = Color(0xFFFFEDD5),
        iconGreen = Color(0xFFD1FAE5),
        vinyl = Color(0xFF111111),
        vinylRing = Color(0x140F172A),
        vinylInner = Color(0x8C0F172A),
        scrim = Color(0x52111827),
        glassTint = Color(0x66FFFFFF),
        glassIndicator = Color(0x52C8E600),
        sheetGlassTint = Color(0xCCFFFFFF),
    )

private val MistBluePalette =
    LuxPalette(
        isDark = false,
        paper = Color(0xFFEEF3F9),
        paperRaised = Color(0xFFFFFFFF),
        display = Color(0xFF131C2F),
        ink = Color(0xFF0F172A),
        list = Color(0xFF1E293B),
        muted = Color(0xFF556274),
        eyebrow = Color(0xFF64748B),
        option = Color(0xFF5B697D),
        faint = Color(0xFF94A3B8),
        quiet = Color(0xFF8393A8),
        hairline = Color(0xFFD9E2EC),
        accent = Color(0xFF2563EB),
        accentSoft = Color(0xFFBFDBFE),
        accentInk = Color(0xFF173473),
        onAccent = Color(0xFFFFFFFF),
        onInk = Color(0xFFFFFFFF),
        like = Color(0xFFFA5252),
        danger = Color(0xFFEF4444),
        placeholder = Color(0xFFE4EAF2),
        iconOrange = Color(0xFFFDEED3),
        iconGreen = Color(0xFFD4F2E8),
        vinyl = Color(0xFF010102),
        vinylRing = Color(0x140F172A),
        vinylInner = Color(0x8C0F172A),
        scrim = Color(0x520F172A),
        glassTint = Color(0x66FFFFFF),
        glassIndicator = Color(0x402563EB),
        sheetGlassTint = Color(0xCCFFFFFF),
    )

private val SakuraPalette =
    LuxPalette(
        isDark = false,
        paper = Color(0xFFFAF0F3),
        paperRaised = Color(0xFFFFFFFF),
        display = Color(0xFF21161A),
        ink = Color(0xFF1C1216),
        list = Color(0xFF2D1F25),
        muted = Color(0xFF7A646E),
        eyebrow = Color(0xFF8A747C),
        option = Color(0xFF806A74),
        faint = Color(0xFFA8929A),
        quiet = Color(0xFF9E8890),
        hairline = Color(0xFFEADDE3),
        accent = Color(0xFFDB2777),
        accentSoft = Color(0xFFF9C2D4),
        accentInk = Color(0xFF651A3B),
        onAccent = Color(0xFFFFFFFF),
        onInk = Color(0xFFFFFFFF),
        like = Color(0xFFE11D48),
        danger = Color(0xFFDC2626),
        placeholder = Color(0xFFEEE4E8),
        iconOrange = Color(0xFFFDEED3),
        iconGreen = Color(0xFFD4F2E8),
        vinyl = Color(0xFF010101),
        vinylRing = Color(0x141C1216),
        vinylInner = Color(0x8C1C1216),
        scrim = Color(0x521C1216),
        glassTint = Color(0x66FFFFFF),
        glassIndicator = Color(0x40DB2777),
        sheetGlassTint = Color(0xCCFFFFFF),
    )

private val LavenderPalette =
    LuxPalette(
        isDark = false,
        paper = Color(0xFFF3F0FB),
        paperRaised = Color(0xFFFFFFFF),
        display = Color(0xFF1A1725),
        ink = Color(0xFF16131F),
        list = Color(0xFF242033),
        muted = Color(0xFF716A82),
        eyebrow = Color(0xFF7D768F),
        option = Color(0xFF766F87),
        faint = Color(0xFF9A93A8),
        quiet = Color(0xFF90899F),
        hairline = Color(0xFFDDD7EB),
        accent = Color(0xFF7C5CBF),
        accentSoft = Color(0xFFDDD0F5),
        accentInk = Color(0xFF3D2F5C),
        onAccent = Color(0xFFFFFFFF),
        onInk = Color(0xFFFFFFFF),
        like = Color(0xFFFA5252),
        danger = Color(0xFFEF4444),
        placeholder = Color(0xFFE9E5F2),
        iconOrange = Color(0xFFFDEED3),
        iconGreen = Color(0xFFD4F2E8),
        vinyl = Color(0xFF010101),
        vinylRing = Color(0x1416131F),
        vinylInner = Color(0x8C16131F),
        scrim = Color(0x5216131F),
        glassTint = Color(0x66FFFFFF),
        glassIndicator = Color(0x407C5CBF),
        sheetGlassTint = Color(0xCCFFFFFF),
    )

private val OatMilkPalette =
    LuxPalette(
        isDark = false,
        paper = Color(0xFFF6F1EA),
        paperRaised = Color(0xFFFFFFFF),
        display = Color(0xFF201A15),
        ink = Color(0xFF1C1712),
        list = Color(0xFF2A231C),
        muted = Color(0xFF6F6458),
        eyebrow = Color(0xFF867A6D),
        option = Color(0xFF786D60),
        faint = Color(0xFFA3988B),
        quiet = Color(0xFF998E81),
        hairline = Color(0xFFE2D8CB),
        accent = Color(0xFFA65D28),
        accentSoft = Color(0xFFF0D5B8),
        accentInk = Color(0xFF50321A),
        onAccent = Color(0xFFFFFFFF),
        onInk = Color(0xFFFFFFFF),
        like = Color(0xFFE11D48),
        danger = Color(0xFFDC2626),
        placeholder = Color(0xFFEBE4DA),
        iconOrange = Color(0xFFFDEED3),
        iconGreen = Color(0xFFD4F2E8),
        vinyl = Color(0xFF010101),
        vinylRing = Color(0x141C1712),
        vinylInner = Color(0x8C1C1712),
        scrim = Color(0x521C1712),
        glassTint = Color(0x66FFFFFF),
        glassIndicator = Color(0x40A65D28),
        sheetGlassTint = Color(0xCCFFFFFF),
    )

private val InkNightPalette =
    LuxPalette(
        isDark = true,
        paper = Color(0xFF12141C),
        paperRaised = Color(0xFF1C1F2A),
        display = Color(0xFFEFF0F5),
        ink = Color(0xFFF3F4F8),
        list = Color(0xFFE5E7EF),
        muted = Color(0xFFA0A6B8),
        eyebrow = Color(0xFF8B92A5),
        option = Color(0xFF989EB0),
        faint = Color(0xFF6B7285),
        quiet = Color(0xFF767D90),
        hairline = Color(0xFF2F3444),
        accent = Color(0xFFC8E600),
        accentSoft = Color(0xFF3D4A1A),
        accentInk = Color(0xFFD1E932),
        onAccent = Color(0xFF111827),
        onInk = Color(0xFF12141C),
        like = Color(0xFFFB7185),
        danger = Color(0xFFF87171),
        placeholder = Color(0xFF2A2E3C),
        iconOrange = Color(0xFF6E4F1E),
        iconGreen = Color(0xFF175A4B),
        vinyl = Color(0xFF131414),
        vinylRing = Color(0x33000000),
        vinylInner = Color(0xB3000000),
        scrim = Color(0x9E000000),
        glassTint = Color(0x521C1F2A),
        glassIndicator = Color(0x4DC8E600),
        sheetGlassTint = Color(0xCC1C1F2A),
    )

fun luxPalette(id: LuxThemeId): LuxPalette = when (id) {
    LuxThemeId.Lime -> LimePalette
    LuxThemeId.MistBlue -> MistBluePalette
    LuxThemeId.Sakura -> SakuraPalette
    LuxThemeId.Lavender -> LavenderPalette
    LuxThemeId.OatMilk -> OatMilkPalette
    LuxThemeId.InkNight -> InkNightPalette
}

fun sourceTagColor(
    source: TrackSource,
    isDark: Boolean,
): Color = when (source) {
    TrackSource.TX -> Color(0xFF31C27C)
    TrackSource.WY -> if (isDark) Color(0xFFF07167) else Color(0xFFD81E06)
    TrackSource.KG -> if (isDark) Color(0xFF60A5FA) else Color(0xFF2F88FF)
    TrackSource.KW -> if (isDark) Color(0xFFFBBF24) else Color(0xFFF59E0B)
    TrackSource.MG -> if (isDark) Color(0xFFF472B6) else Color(0xFFE11D8D)
    TrackSource.CUSTOM -> if (isDark) Color(0xFFF3F4F8) else Color(0xFF111827)
    TrackSource.LOCAL -> Color.Unspecified
}

val LocalLuxPalette = staticCompositionLocalOf { LimePalette }
