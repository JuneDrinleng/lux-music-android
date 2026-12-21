package cn.lux.music.android.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import cn.lux.music.android.domain.model.PlayMode

private data class LuxStroke(
    val pathData: String,
    val width: Float = 1.8f,
    val cap: StrokeCap = StrokeCap.Round,
    val join: StrokeJoin = StrokeJoin.Round,
)

private data class LuxFill(
    val pathData: String,
    val alpha: Float = 1f,
)

internal object LuxIcons {
    private val HomeFilled: ImageVector by lazy {
        luxVector(
            name = "LuxHomeFilled",
            fills =
            listOf(
                LuxFill(
                    "M11.3 2.6a1 1 0 0 1 1.4 0l8 7.5a1 1 0 0 1-.7 1.7H18v7.7" +
                        "A1.5 1.5 0 0 1 16.5 21h-3.2a.8.8 0 0 1-.8-.8v-4.7" +
                        "a1 1 0 0 0-1-1h-.9a1 1 0 0 0-1 1v4.7a.8.8 0 0 1-.8.8" +
                        "H5.5A1.5 1.5 0 0 1 4 19.5v-7.7H2a1 1 0 0 1-.7-1.7l8-7.5Z",
                ),
            ),
        )
    }

    private val HomeOutline: ImageVector by lazy {
        luxVector(
            name = "LuxHomeOutline",
            strokes =
            listOf(
                LuxStroke("M3 10.5 L12 3 L21 10.5", width = 1.8f),
                LuxStroke(
                    "M5.5 9.5V19a1.5 1.5 0 0 0 1.5 1.5h10a1.5 1.5 0 0 0 1.5-1.5V9.5",
                    width = 1.8f,
                ),
            ),
        )
    }

    private val HallFilled: ImageVector by lazy {
        luxVector(
            name = "LuxHallFilled",
            fills =
            listOf(
                LuxFill(
                    "M12 3a9 9 0 1 0 9 9 9 9 0 0 0-9-9Zm2.9 6.6-1.9.5v4.3" +
                        "a2.6 2.6 0 1 1-1.5-2.3V8.2a1 1 0 0 1 .7-.96l2.4-.66" +
                        "a.8.8 0 0 1 1 .77v1.5a.8.8 0 0 1-.7.75Z",
                ),
            ),
        )
    }

    private val HallOutline: ImageVector by lazy {
        luxVector(
            name = "LuxHallOutline",
            strokes =
            listOf(
                LuxStroke(circlePath(12f, 12f, 8.8f), width = 1.8f),
                LuxStroke(
                    "M11 15a1.8 1.8 0 1 1-3.6 0 1.8 1.8 0 0 1 3.6 0Zm0 0V8.8l4.5-1.2",
                    width = 1.8f,
                ),
            ),
        )
    }

    private val RadarFilled: ImageVector by lazy {
        luxVector(
            name = "LuxRadarFilled",
            fills =
            listOf(
                LuxFill(circlePath(12f, 12f, 8.8f), alpha = 0.14f),
                LuxFill(circlePath(12f, 12f, 1.8f)),
            ),
            strokes =
            listOf(
                LuxStroke(circlePath(12f, 12f, 8.8f), width = 2f),
                LuxStroke(circlePath(12f, 12f, 4.8f), width = 2f),
                LuxStroke("M12 12 L17.2 6.8", width = 2f),
            ),
        )
    }

    private val RadarOutline: ImageVector by lazy {
        luxVector(
            name = "LuxRadarOutline",
            strokes =
            listOf(
                LuxStroke(circlePath(12f, 12f, 8.8f), width = 1.8f),
                LuxStroke(circlePath(12f, 12f, 4.5f), width = 1.8f),
                LuxStroke("M12 12 L17 7", width = 1.8f),
            ),
        )
    }

    private val MeFilled: ImageVector by lazy {
        luxVector(
            name = "LuxMeFilled",
            fills =
            listOf(
                LuxFill(circlePath(12f, 8.2f, 4.2f)),
                LuxFill(
                    "M4.5 19.6c0-3.3 3.4-5.6 7.5-5.6s7.5 2.3 7.5 5.6" +
                        "a1.4 1.4 0 0 1-1.4 1.4H5.9a1.4 1.4 0 0 1-1.4-1.4Z",
                ),
            ),
        )
    }

    private val MeOutline: ImageVector by lazy {
        luxVector(
            name = "LuxMeOutline",
            strokes =
            listOf(
                LuxStroke(circlePath(12f, 8.2f, 3.9f), width = 1.8f),
                LuxStroke(
                    "M4.8 19.8c0-3.1 3.2-5.3 7.2-5.3s7.2 2.2 7.2 5.3",
                    width = 1.8f,
                ),
            ),
        )
    }

    private val HeartFilled: ImageVector by lazy {
        luxVector(
            name = "LuxHeartFilled",
            fills =
            listOf(
                LuxFill(
                    "M12 20.6s-7.8-4.7-9.6-9.2C1.2 8.2 3.1 4.5 6.8 4.5" +
                        "c2.2 0 3.9 1.2 5.2 2.9 1.3-1.7 3-2.9 5.2-2.9" +
                        " 3.7 0 5.6 3.7 4.4 6.9-1.8 4.5-9.6 9.2-9.6 9.2Z",
                ),
            ),
        )
    }

    private val HeartOutline: ImageVector by lazy {
        luxVector(
            name = "LuxHeartOutline",
            strokes =
            listOf(
                LuxStroke(
                    "M12 20.4s-7.6-4.5-9.3-8.9C1.6 8.5 3.4 5 6.9 5" +
                        "c2.1 0 3.8 1.2 5.1 2.9C13.3 6.2 15 5 17.1 5" +
                        "c3.5 0 5.3 3.5 4.2 6.5-1.7 4.4-9.3 8.9-9.3 8.9Z",
                    width = 1.9f,
                ),
            ),
        )
    }

    private val LoopList: ImageVector by lazy {
        luxVector(
            name = "LuxLoopList",
            strokes =
            listOf(
                LuxStroke("M17 3.5 L20 6.5 L17 9.5", width = 1.8f),
                LuxStroke("M4 11V9a2.5 2.5 0 0 1 2.5-2.5H20", width = 1.8f),
                LuxStroke("M7 20.5 L4 17.5 L7 14.5", width = 1.8f),
                LuxStroke("M20 13v2a2.5 2.5 0 0 1-2.5 2.5H4", width = 1.8f),
            ),
        )
    }

    private val LoopShuffle: ImageVector by lazy {
        luxVector(
            name = "LuxLoopShuffle",
            strokes =
            listOf(
                LuxStroke("M17 4 L20 7 L17 10", width = 1.8f),
                LuxStroke("M4 7 H8 L16 17 H20", width = 1.8f),
                LuxStroke("M17 14 L20 17 L17 20", width = 1.8f),
                LuxStroke("M4 17 H8 L10.2 14.2", width = 1.8f),
                LuxStroke("M13.8 9.8 L16 7", width = 1.8f),
            ),
        )
    }

    private val LoopSingle: ImageVector by lazy {
        luxVector(
            name = "LuxLoopSingle",
            fills =
            listOf(
                LuxFill(
                    "M11.6 10.6 L10.5 11.4 L10.5 10.2 L12 9.1 L13.1 9.1 L13.1 15 L11.8 15 L11.8 10.6 Z",
                ),
            ),
            strokes =
            listOf(
                LuxStroke("M17 3.5 L20 6.5 L17 9.5", width = 1.8f),
                LuxStroke("M4 11V9a2.5 2.5 0 0 1 2.5-2.5H20", width = 1.8f),
                LuxStroke("M7 20.5 L4 17.5 L7 14.5", width = 1.8f),
                LuxStroke("M20 13v2a2.5 2.5 0 0 1-2.5 2.5H4", width = 1.8f),
            ),
        )
    }

    private val LoopOrder: ImageVector by lazy {
        luxVector(
            name = "LuxLoopOrder",
            strokes =
            listOf(
                LuxStroke("M4 7 H19 M4 12 H15 M4 17 H12", width = 1.8f),
                LuxStroke("M17 13 L20 16 L17 19", width = 1.8f),
                LuxStroke("M14 16 H20", width = 1.8f),
            ),
        )
    }

    private val LoopStop: ImageVector by lazy {
        luxVector(
            name = "LuxLoopStop",
            fills = listOf(LuxFill(roundedRectPath(9.5f, 9.5f, 5f, 5f, 1.1f))),
            strokes = listOf(LuxStroke(circlePath(12f, 12f, 8.2f), width = 1.8f)),
        )
    }

    val Search: ImageVector by lazy {
        luxVector(
            name = "LuxSearch",
            strokes =
            listOf(
                LuxStroke(circlePath(11f, 11f, 7f), width = 2f),
                LuxStroke("M20 20 L16.5 16.5", width = 2f),
            ),
        )
    }

    val Wave: ImageVector by lazy {
        luxVector(
            name = "LuxWave",
            strokes =
            listOf(
                LuxStroke("M4 10v4 M8 7v10 M12 4v16 M16 7v10 M20 10v4", width = 2f),
            ),
        )
    }

    val Menu: ImageVector by lazy {
        luxVector(
            name = "LuxMenu",
            strokes = listOf(LuxStroke("M4 7h16 M4 12h16 M4 17h12", width = 2f)),
        )
    }

    val Mic: ImageVector by lazy {
        luxVector(
            name = "LuxMic",
            strokes =
            listOf(
                LuxStroke(roundedRectPath(9f, 3f, 6f, 11f, 3f), width = 1.9f),
                LuxStroke("M5.5 11a6.5 6.5 0 0 0 13 0 M12 17.5V21", width = 1.9f),
            ),
        )
    }

    val Play: ImageVector by lazy {
        luxVector(
            name = "LuxPlay",
            fills =
            listOf(
                LuxFill(
                    "M7.5 4.8a1 1 0 0 1 1.5-.86l11.2 6.8a1 1 0 0 1 0 1.72" +
                        "L9 19.26a1 1 0 0 1-1.5-.86V4.8Z",
                ),
            ),
        )
    }

    val Pause: ImageVector by lazy {
        luxVector(
            name = "LuxPause",
            fills =
            listOf(
                LuxFill(roundedRectPath(6f, 4.5f, 4.2f, 15f, 1.4f)),
                LuxFill(roundedRectPath(13.8f, 4.5f, 4.2f, 15f, 1.4f)),
            ),
        )
    }

    val Prev: ImageVector by lazy {
        luxVector(
            name = "LuxPrev",
            fills =
            listOf(
                LuxFill(
                    "M6.5 5.2a1 1 0 0 1 1 1v11.6a1 1 0 1 1-2 0V6.2a1 1 0 0 1 1-1Z" +
                        "m11.7.6a1 1 0 0 1 1.5.86v10.68a1 1 0 0 1-1.5.86" +
                        "l-8.8-5.34a1 1 0 0 1 0-1.72l8.8-5.34Z",
                ),
            ),
        )
    }

    val Next: ImageVector by lazy {
        luxVector(
            name = "LuxNext",
            fills =
            listOf(
                LuxFill(
                    "M17.5 5.2a1 1 0 0 0-1 1v11.6a1 1 0 1 0 2 0V6.2a1 1 0 0 0-1-1Z" +
                        "M5.8 5.8a1 1 0 0 0-1.5.86v10.68a1 1 0 0 0 1.5.86" +
                        "l8.8-5.34a1 1 0 0 0 0-1.72L5.8 5.8Z",
                ),
            ),
        )
    }

    val Queue: ImageVector by lazy {
        luxVector(
            name = "LuxQueue",
            strokes =
            listOf(
                LuxStroke("M4 6h16 M4 11.5h11 M4 17h11", width = 1.9f),
                LuxStroke("M18.5 11v6.2a1.8 1.8 0 1 1-1.8-1.8h.8V11l3-1", width = 1.9f),
            ),
        )
    }

    val Comment: ImageVector by lazy {
        luxVector(
            name = "LuxComment",
            strokes =
            listOf(
                LuxStroke(
                    "M4.5 5.5h15a1.5 1.5 0 0 1 1.5 1.5v9a1.5 1.5 0 0 1-1.5 1.5" +
                        "H9l-4.5 3.2V7a1.5 1.5 0 0 1 1.5-1.5Z",
                    width = 1.8f,
                ),
            ),
        )
    }

    val Download: ImageVector by lazy {
        luxVector(
            name = "LuxDownload",
            strokes =
            listOf(
                LuxStroke("M12 4v11 M12 15 L8 11 M12 15 L16 11 M5 19h14", width = 1.8f),
            ),
        )
    }

    val Clock: ImageVector by lazy {
        luxVector(
            name = "LuxClock",
            strokes =
            listOf(
                LuxStroke(circlePath(12f, 12f, 8.5f), width = 1.8f),
                LuxStroke("M12 7.5V12l3 2", width = 1.8f),
            ),
        )
    }

    val Folder: ImageVector by lazy {
        luxVector(
            name = "LuxFolder",
            strokes =
            listOf(
                LuxStroke(
                    "M3.5 7.5A2 2 0 0 1 5.5 5.5H10l2 2h6.5a2 2 0 0 1 2 2v8" +
                        "a2 2 0 0 1-2 2h-13a2 2 0 0 1-2-2v-10Z",
                    width = 1.8f,
                ),
            ),
        )
    }

    val ChevronDown: ImageVector by lazy {
        luxVector(
            name = "LuxChevronDown",
            strokes = listOf(LuxStroke("M6 9 L12 15 L18 9", width = 2f)),
        )
    }

    val ChevronRight: ImageVector by lazy {
        luxVector(
            name = "LuxChevronRight",
            strokes = listOf(LuxStroke("M9 6 L15 12 L9 18", width = 2f)),
        )
    }

    val MoreVert: ImageVector by lazy {
        luxVector(
            name = "LuxMoreVert",
            fills =
            listOf(
                LuxFill(circlePath(12f, 5.5f, 1.7f)),
                LuxFill(circlePath(12f, 12f, 1.7f)),
                LuxFill(circlePath(12f, 18.5f, 1.7f)),
            ),
        )
    }

    val Equalizer: ImageVector by lazy {
        luxVector(
            name = "LuxEqualizer",
            strokes =
            listOf(
                LuxStroke("M6 5v4 M6 15v4 M12 5v8 M12 17v2 M18 5v2 M18 11v8", width = 1.8f),
                LuxStroke(circlePath(6f, 12f, 2.2f), width = 1.8f),
                LuxStroke(circlePath(12f, 15f, 2.2f), width = 1.8f),
                LuxStroke(circlePath(18f, 9f, 2.2f), width = 1.8f),
            ),
        )
    }

    val Share: ImageVector by lazy {
        luxVector(
            name = "LuxShare",
            strokes =
            listOf(
                LuxStroke("M14 5l6 6-6 6", width = 1.8f),
                LuxStroke("M20 11H10a6 6 0 0 0-6 6v2", width = 1.8f),
            ),
        )
    }

    val Plus: ImageVector by lazy {
        luxVector(
            name = "LuxPlus",
            strokes = listOf(LuxStroke("M12 5v14 M5 12h14", width = 2f)),
        )
    }

    val PlusCircle: ImageVector by lazy {
        luxVector(
            name = "LuxPlusCircle",
            strokes =
            listOf(
                LuxStroke(circlePath(12f, 12f, 9f), width = 1.8f),
                LuxStroke("M12 8.2v7.6 M8.2 12h7.6", width = 1.8f),
            ),
        )
    }

    val Close: ImageVector by lazy {
        luxVector(
            name = "LuxClose",
            strokes = listOf(LuxStroke("M6 6 L18 18 M18 6 L6 18", width = 2f)),
        )
    }

    val Check: ImageVector by lazy {
        luxVector(
            name = "LuxCheck",
            strokes = listOf(LuxStroke("M5 12.5 L9.8 17.2 L19 7.5", width = 2f)),
        )
    }

    val Gear: ImageVector by lazy {
        luxVector(
            name = "LuxGear",
            strokes =
            listOf(
                LuxStroke(circlePath(12f, 12f, 3f), width = 1.8f),
                LuxStroke(
                    "M19.4 15a1.6 1.6 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1" +
                        "a1.6 1.6 0 0 0-1.8-.3 1.6 1.6 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1" +
                        "a1.6 1.6 0 0 0-1-1.5 1.6 1.6 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8" +
                        "l.1-.1a1.6 1.6 0 0 0 .3-1.8 1.6 1.6 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1" +
                        "a1.6 1.6 0 0 0 1.5-1 1.6 1.6 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8" +
                        "l.1.1a1.6 1.6 0 0 0 1.8.3H9a1.6 1.6 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1" +
                        "a1.6 1.6 0 0 0 1 1.5 1.6 1.6 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8" +
                        "l-.1.1a1.6 1.6 0 0 0-.3 1.8V9a1.6 1.6 0 0 0 1.5 1H21a2 2 0 1 1 0 4" +
                        "h-.1a1.6 1.6 0 0 0-1.5 1Z",
                    width = 1.8f,
                ),
            ),
        )
    }

    val Chart: ImageVector by lazy {
        luxVector(
            name = "LuxChart",
            strokes = listOf(LuxStroke("M5 19V11 M12 19V5 M19 19v-8", width = 1.8f)),
        )
    }

    val Radio: ImageVector by lazy {
        luxVector(
            name = "LuxRadio",
            strokes =
            listOf(
                LuxStroke(circlePath(12f, 12f, 2.2f), width = 1.8f),
                LuxStroke("M7.8 16.2a6 6 0 0 1 0-8.4", width = 1.8f),
                LuxStroke("M16.2 7.8a6 6 0 0 1 0 8.4", width = 1.8f),
                LuxStroke("M5 19a10 10 0 0 1 0-14", width = 1.8f),
                LuxStroke("M19 5a10 10 0 0 1 0 14", width = 1.8f),
            ),
        )
    }

    val MusicNote: ImageVector by lazy {
        luxVector(
            name = "LuxMusicNote",
            strokes =
            listOf(
                LuxStroke(circlePath(8.5f, 17f, 2.6f), width = 1.9f),
                LuxStroke(circlePath(16.5f, 15.2f, 2.4f), width = 1.9f),
                LuxStroke("M11.1 17V6.6 L18.9 5V15.2", width = 1.9f),
            ),
        )
    }

    val PlaylistAdd: ImageVector by lazy {
        luxVector(
            name = "LuxPlaylistAdd",
            strokes =
            listOf(
                LuxStroke("M4 7h12 M4 12h12 M4 17h7", width = 1.8f),
                LuxStroke("M17 13.5v6 M14 16.5h6", width = 1.8f),
            ),
        )
    }

    val Upload: ImageVector by lazy {
        luxVector(
            name = "LuxUpload",
            strokes =
            listOf(
                LuxStroke("M12 15V4 M12 4 L8 8 M12 4 L16 8 M5 19h14", width = 1.8f),
            ),
        )
    }

    fun home(filled: Boolean): ImageVector = if (filled) HomeFilled else HomeOutline

    fun hall(filled: Boolean): ImageVector = if (filled) HallFilled else HallOutline

    fun radar(filled: Boolean): ImageVector = if (filled) RadarFilled else RadarOutline

    fun me(filled: Boolean): ImageVector = if (filled) MeFilled else MeOutline

    fun heart(filled: Boolean): ImageVector = if (filled) HeartFilled else HeartOutline

    fun loop(mode: PlayMode): ImageVector = when (mode) {
        PlayMode.LIST_LOOP -> LoopList
        PlayMode.RANDOM -> LoopShuffle
        PlayMode.SINGLE_LOOP -> LoopSingle
        PlayMode.LIST_ORDER -> LoopOrder
        PlayMode.SINGLE_STOP -> LoopStop
    }

    private fun luxVector(
        name: String,
        fills: List<LuxFill> = emptyList(),
        strokes: List<LuxStroke> = emptyList(),
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        val parser = PathParser()
        fills.forEach { fill ->
            addPath(
                pathData = parser.parsePathString(fill.pathData).toNodes(),
                fill = SolidColor(Color.Black),
                fillAlpha = fill.alpha,
            )
        }
        strokes.forEach { stroke ->
            addPath(
                pathData = parser.parsePathString(stroke.pathData).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = stroke.width,
                strokeLineCap = stroke.cap,
                strokeLineJoin = stroke.join,
            )
        }
    }.build()

    private fun circlePath(
        cx: Float,
        cy: Float,
        r: Float,
    ): String = "M${cx - r} $cy a$r $r 0 1 0 ${r * 2f} 0 a$r $r 0 1 0 ${-r * 2f} 0 Z"

    private fun roundedRectPath(
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        r: Float,
    ): String = "M${x + r} $y H${x + w - r} A$r $r 0 0 1 ${x + w} ${y + r} " +
        "V${y + h - r} A$r $r 0 0 1 ${x + w - r} ${y + h} H${x + r} " +
        "A$r $r 0 0 1 $x ${y + h - r} V${y + r} A$r $r 0 0 1 ${x + r} $y Z"
}
