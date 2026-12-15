package com.amaro.vitatrack.core.designsystem.icons

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions

private fun buildIcon(
    name: String,
    vararg paths: String
): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
    paths.forEach { pathData ->
        builder.addPath(
            pathData = PathParser().parsePathString(pathData).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }
    return builder.build()
}

object VitaIcons {

    val Home by lazy {
        buildIcon(
            "home",
            "M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
            "M9 22V12h6v10"
        )
    }

    val Dumbbell by lazy {
        buildIcon(
            "dumbbell",
            "M8 12h8",
            "M6 7v10",
            "M4 10v4",
            "M18 7v10",
            "M20 10v4"
        )
    }

    val ClipboardList by lazy {
        buildIcon(
            "clipboard_list",
            "M8 2h8a1 1 0 0 1 1 1v2H7V3a1 1 0 0 1 1-1z",
            "M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2",
            "M12 11h4",
            "M12 16h4",
            "M8 11h.01",
            "M8 16h.01"
        )
    }

    val ChartColumn by lazy {
        buildIcon(
            "chart_column",
            "M3 3v18h18",
            "M18 17V9",
            "M13 17V5",
            "M8 17v-3"
        )
    }

    val User by lazy {
        buildIcon(
            "user",
            "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2",
            "M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0z"
        )
    }

    val ArrowLeft by lazy {
        buildIcon(
            "arrow_left",
            "m12 19-7-7 7-7",
            "M19 12H5"
        )
    }

    val ArrowRight by lazy {
        buildIcon(
            "arrow_right",
            "M5 12h14",
            "m12 5 7 7-7 7"
        )
    }

    val ChevronRight by lazy {
        buildIcon("chevron_right", "m9 18 6-6-6-6")
    }

    val ChevronLeft by lazy {
        buildIcon("chevron_left", "m15 18-6-6 6-6")
    }

    val ChevronDown by lazy {
        buildIcon("chevron_down", "m6 9 6 6 6-6")
    }

    val Plus by lazy {
        buildIcon("plus", "M5 12h14", "M12 5v14")
    }

    val Minus by lazy {
        buildIcon("minus", "M5 12h14")
    }

    val Search by lazy {
        buildIcon(
            "search",
            "M19 11a8 8 0 1 1-16 0 8 8 0 0 1 16 0z",
            "m21 21-4.3-4.3"
        )
    }

    val Bell by lazy {
        buildIcon(
            "bell",
            "M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9",
            "M10.3 21a1.94 1.94 0 0 0 3.4 0"
        )
    }

    val Calendar by lazy {
        buildIcon(
            "calendar",
            "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M16 2v4",
            "M8 2v4",
            "M3 10h18"
        )
    }

    val Clock by lazy {
        buildIcon(
            "clock",
            "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0z",
            "M12 6v6l4 2"
        )
    }

    val Sliders by lazy {
        buildIcon(
            "sliders",
            "M4 21v-7",
            "M4 10V3",
            "M12 21v-9",
            "M12 8V3",
            "M20 21v-5",
            "M20 12V3",
            "M1 14h6",
            "M9 8h6",
            "M17 16h6"
        )
    }

    val Shield by lazy {
        buildIcon(
            "shield",
            "M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z"
        )
    }

    val Trash by lazy {
        buildIcon(
            "trash",
            "M3 6h18",
            "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6",
            "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2",
            "M10 11v6",
            "M14 11v6"
        )
    }

    val Pencil by lazy {
        buildIcon(
            "pencil",
            "M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z",
            "m15 5 4 4"
        )
    }

    val Heart by lazy {
        buildIcon(
            "heart",
            "M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z"
        )
    }

    val Flame by lazy {
        buildIcon(
            "flame",
            "M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z"
        )
    }

    val Scale by lazy {
        buildIcon(
            "scale",
            "m16 16 3-8 3 8c-.87.65-1.92 1-3 1s-2.13-.35-3-1Z",
            "m2 16 3-8 3 8c-.87.65-1.92 1-3 1s-2.13-.35-3-1Z",
            "M7 21h10",
            "M12 3v18",
            "M3 7h2c2 0 5-1 7-2 2 1 5 2 7 2h2"
        )
    }

    val TrendingDown by lazy {
        buildIcon(
            "trending_down",
            "M16 17h6v-6",
            "m22 17-8.5-8.5-5 5L2 7"
        )
    }

    val TrendingUp by lazy {
        buildIcon(
            "trending_up",
            "M16 7h6v6",
            "m22 7-8.5 8.5-5-5L2 17"
        )
    }

    val Check by lazy {
        buildIcon("check", "M20 6 9 17l-5-5")
    }

    val Close by lazy {
        buildIcon("close", "M18 6 6 18", "m6 6 12 12")
    }

    val Play by lazy {
        buildIcon("play", "m6 3 14 9-14 9V3z")
    }

    val Pause by lazy {
        buildIcon(
            "pause",
            "M6 4h4v16H6z",
            "M14 4h4v16h-4z"
        )
    }

    val Filter by lazy {
        buildIcon(
            "filter",
            "M22 3H2l8 9.46V19l4 2v-8.54L22 3z"
        )
    }

    val Activity by lazy {
        buildIcon(
            "activity",
            "M22 12h-4l-3 9L9 3l-3 9H2"
        )
    }

    val Moon by lazy {
        buildIcon(
            "moon",
            "M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"
        )
    }

    val Download by lazy {
        buildIcon(
            "download",
            "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4",
            "m7 10 5 5 5-5",
            "M12 15V3"
        )
    }

    val Info by lazy {
        buildIcon(
            "info",
            "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0z",
            "M12 16v-4",
            "M12 8h.01"
        )
    }

    val Zap by lazy {
        buildIcon(
            "zap",
            "M4 14a1 1 0 0 1-.78-1.63l9.9-10.2a.5.5 0 0 1 .86.46l-1.92 6.02A1 1 0 0 0 13 10h7a1 1 0 0 1 .78 1.63l-9.9 10.2a.5.5 0 0 1-.86-.46l1.92-6.02A1 1 0 0 0 11 14z"
        )
    }

    val Trophy by lazy {
        buildIcon(
            "trophy",
            "M6 9H4.5a2.5 2.5 0 0 1 0-5H6",
            "M18 9h1.5a2.5 2.5 0 0 0 0-5H18",
            "M4 22h16",
            "M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22",
            "M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22",
            "M18 2H6v7a6 6 0 0 0 12 0V2Z"
        )
    }

    val PersonStanding by lazy {
        buildIcon(
            "person_standing",
            "M13 5a1 1 0 1 1-2 0 1 1 0 0 1 2 0z",
            "m9 20 3-6 3 6",
            "m6 8 6 2 6-2",
            "M12 10v4"
        )
    }

    val MoreHorizontal by lazy {
        buildIcon(
            "more_horizontal",
            "M5 12h.01",
            "M12 12h.01",
            "M19 12h.01"
        )
    }

    val RefreshCw by lazy {
        buildIcon(
            "refresh_cw",
            "M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8",
            "M21 3v5h-5",
            "M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16",
            "M8 16H3v5"
        )
    }

    val Repeat by lazy {
        buildIcon(
            "repeat",
            "m17 2 4 4-4 4",
            "M3 11v-1a4 4 0 0 1 4-4h14",
            "m7 22-4-4 4-4",
            "M21 13v1a4 4 0 0 1-4 4H3"
        )
    }

    val Layers by lazy {
        buildIcon(
            "layers",
            "m12.83 2.18a2 2 0 0 0-1.66 0L2.6 6.08a1 1 0 0 0 0 1.83l8.58 3.91a2 2 0 0 0 1.66 0l8.58-3.9a1 1 0 0 0 0-1.83Z",
            "m22 17.65-9.17 4.16a2 2 0 0 1-1.66 0L2 17.65",
            "m22 12.65-9.17 4.16a2 2 0 0 1-1.66 0L2 12.65"
        )
    }

    val Smile by lazy {
        buildIcon(
            "smile",
            "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0z",
            "M8 14s1.5 2 4 2 4-2 4-2",
            "M9 9h.01",
            "M15 9h.01"
        )
    }

    val Droplet by lazy {
        buildIcon(
            "droplet",
            "M12 22a7 7 0 0 0 7-7c0-2-1-3.9-3-5.5s-3.5-4-4-6.5c-.5 2.5-2 4.9-4 6.5C6 11.1 5 13 5 15a7 7 0 0 0 7 7z"
        )
    }

    val StickyNote by lazy {
        buildIcon(
            "sticky_note",
            "M16 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V8Z",
            "M15 3v5h5"
        )
    }

    val ArrowUp by lazy {
        buildIcon("arrow_up", "M12 19V5", "m5 12 7-7 7 7")
    }

    val ArrowDown by lazy {
        buildIcon("arrow_down", "M12 5v14", "m19 12-7 7-7-7")
    }

    val ListChecks by lazy {
        buildIcon(
            "list_checks",
            "m3 17 2 2 4-4",
            "m3 7 2 2 4-4",
            "M13 6h8",
            "M13 12h8",
            "M13 18h8"
        )
    }
}

@Composable
fun VitaIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    size: Dp = VitaDimensions.iconLarge
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint
    )
}
