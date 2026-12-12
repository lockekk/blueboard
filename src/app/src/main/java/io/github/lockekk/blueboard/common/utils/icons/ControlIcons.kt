package io.github.lockekk.blueboard.common.utils.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** The 2 px outline icons of the remote control row. Each is a 24x24 stroke drawing. */
object ControlIcons {
    private fun stroke(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            addPath(
                pathData = addPathNodes(paths.joinToString("")),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }.build()

    private const val SPEAKER = "M4 9v6h4l5 4V5L8 9z"

    val Previous = stroke("Previous", "M6 5v14M19 5L9 12l10 7z")
    val PlayPause = stroke("PlayPause", "M4 5l9 7-9 7zM16 5v14M20 5v14")
    val Next = stroke("Next", "M18 5v14M5 5l10 7-10 7z")
    val Mute = stroke("Mute", SPEAKER, "M17 9l4 6M21 9l-4 6")
    val VolumeDown = stroke("VolumeDown", SPEAKER, "M16 10a3 3 0 010 4")
    val VolumeUp = stroke("VolumeUp", SPEAKER, "M16 9a4 4 0 010 6M18.5 6.5a8 8 0 010 11")
    val BrightnessDown = stroke(
        "BrightnessDown",
        "M8.5 12a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0",
        "M12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6l1.4 1.4M17 17l1.4 1.4M5.6 18.4L7 17M17 7l1.4-1.4"
    )
    val BrightnessUp = stroke(
        "BrightnessUp",
        "M7 12a5 5 0 1 0 10 0a5 5 0 1 0 -10 0",
        "M12 1v2M12 21v2M1 12h2M21 12h2M4.2 4.2l1.4 1.4M18.4 18.4l1.4 1.4M4.2 19.8l1.4-1.4M18.4 5.6l1.4-1.4"
    )
    val Home = stroke("Home", "M4 11l8-7 8 7v9h-5v-6H9v6H4z")
    val Apps = stroke("Apps", "M4 8h11v11H4zM9 4h11v11")

    // Top bar and typing sheet
    val Tablet = stroke("Tablet", "M7 3h10a2 2 0 012 2v14a2 2 0 01-2 2H7a2 2 0 01-2-2V5a2 2 0 012-2z", "M12 18h.01")
    val Keyboard = stroke("Keyboard", "M3 7h18v10H3zM7 11h.01M11 11h.01M15 11h.01M8 14h8")
    val DirectInput = stroke("DirectInput", "M10 17l5-5-5-5M15 12H3M13 3h6a2 2 0 012 2v14a2 2 0 01-2 2h-6")
    val Send = stroke("Send", "M21 3L3 10.5l7 3 3 7zM10 13.5L21 3")
    val History = stroke("History", "M3 12a9 9 0 109-9 9 9 0 00-6.4 2.6L3 8M3 3v5h5M12 7v5l3 2")
    val ChevronDown = stroke("ChevronDown", "M6 9l6 6 6-6")

    // Arrows and edit shortcuts of the key panel
    val ArrowLeft = stroke("ArrowLeft", "M15 5l-7 7 7 7")
    val ArrowRight = stroke("ArrowRight", "M9 5l7 7-7 7")
    val ArrowUp = stroke("ArrowUp", "M5 15l7-7 7 7")
    val ArrowDown = stroke("ArrowDown", "M5 9l7 7 7-7")
    val Copy = stroke("Copy", "M9 9h10v10H9zM5 15V5h10")
    val Cut = stroke(
        "Cut",
        "M3.5 6a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0",
        "M3.5 18a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0",
        "M8 7.5l12 9M8 16.5l12-9"
    )
    val Paste = stroke("Paste", "M9 4h6v3H9zM7 5.5H5v15h14v-15h-2")
    val SelectAll = stroke(
        "SelectAll",
        "M4 8V6a2 2 0 012-2h2M16 4h2a2 2 0 012 2v2M20 16v2a2 2 0 01-2 2h-2M8 20H6a2 2 0 01-2-2v-2",
        "M9 9h6v6H9z"
    )
    val Undo = stroke("Undo", "M9 14L4 9l5-5M4 9h10a6 6 0 010 12h-3")
    val Redo = stroke("Redo", "M15 14l5-5-5-5M20 9H10a6 6 0 000 12h3")
    val LineStart = stroke("LineStart", "M5 5v14M20 12H9m4-5l-5 5 5 5")
    val LineEnd = stroke("LineEnd", "M19 5v14M4 12h11m-4-5l5 5-5 5")
}
