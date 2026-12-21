package cn.lux.music.android.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object LuxDimens {
    val pageGutter = 22.dp
    val topBarMarginTop = 10.dp
    val h1AfterTop = 18.dp
    val ruleGap = 34.dp
    val ruleGapCompact = 22.dp
    val ruleToSection = 12.dp
    val sectionToList = 6.dp
    val settingRowMinHeight = 62.dp
    val optionRowMinHeight = 58.dp
    val iconBlock = 34.dp
    val playerButtonTap = 48.dp
    val dockBottomClearance = 168.dp
}

object LuxType {
    val displayNum =
        TextStyle(
            fontSize = 56.sp,
            lineHeight = 56.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-2).sp,
            fontFeatureSettings = "tnum",
        )
    val h1 =
        TextStyle(
            fontSize = 40.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-1).sp,
        )
    val titleLarge =
        TextStyle(
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.8).sp,
        )
    val h2 =
        TextStyle(
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.8).sp,
        )
    val section =
        TextStyle(
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp,
        )
    val eyebrow =
        TextStyle(
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
    val sectionMeta =
        TextStyle(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
    val rowTitle =
        TextStyle(
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
        )
    val body =
        TextStyle(
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
        )
    val meta =
        TextStyle(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Normal,
        )
    val timecode =
        TextStyle(
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
        )
    val tab =
        TextStyle(
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
}
