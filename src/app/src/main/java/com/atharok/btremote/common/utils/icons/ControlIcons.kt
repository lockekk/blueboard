package com.atharok.btremote.common.utils.icons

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
    val Keyboard = stroke("Keyboard", "M3 7h18v10H3zM7 11h.01M11 11h.01M15 11h.01M8 14h8")
}
