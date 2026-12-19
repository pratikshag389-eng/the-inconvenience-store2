package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ReactionFace
import com.example.ui.theme.StoreTheme

/**
 * 10 expressive cartoon reaction stickers drawn with chunky Espresso outlines
 * and thick die-cut Vanilla Cream sticker borders.
 */
@Composable
fun ReactionSticker(
    face: ReactionFace,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors

    val faceFill: Color = when (face) {
        ReactionFace.SIDE_EYE -> colors.butterYellow
        ReactionFace.SHOCKED -> colors.peachyCoral
        ReactionFace.CRYING -> colors.mintTeal
        ReactionFace.LAUGHING -> colors.pistachio
        ReactionFace.ANGRY -> colors.tomatoRed
        ReactionFace.CONFUSED -> colors.lavender
        ReactionFace.EVIL_GRIN -> colors.lavender
        ReactionFace.DEADPAN -> colors.vanillaCream
        ReactionFace.CELEBRATION -> colors.butterYellow
        ReactionFace.DRAMATIC_FAINTING -> colors.peachyCoral
    }

    Box(modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.42f

            // Hard comic drop shadow in Espresso
            drawCircle(
                color = colors.espresso,
                radius = r + w * 0.06f,
                center = Offset(cx + w * 0.04f, cy + h * 0.05f)
            )
            // Die-cut sticker border
            drawCircle(
                color = colors.softPaper,
                radius = r + w * 0.06f,
                center = Offset(cx, cy)
            )
            // Main face fill
            drawCircle(
                color = faceFill,
                radius = r,
                center = Offset(cx, cy)
            )
            // Thick comic ink outline
            drawCircle(
                color = colors.espresso,
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.055f)
            )

            // Cheek blush for extra charm
            drawCircle(
                color = colors.tomatoRed.copy(alpha = 0.28f),
                radius = r * 0.16f,
                center = Offset(cx - r * 0.56f, cy + r * 0.2f)
            )
            drawCircle(
                color = colors.tomatoRed.copy(alpha = 0.28f),
                radius = r * 0.16f,
                center = Offset(cx + r * 0.56f, cy + r * 0.2f)
            )

            val strokeW = w * 0.05f
            val eyeY = cy - r * 0.16f
            val eyeDX = r * 0.36f

            when (face) {
                ReactionFace.SIDE_EYE -> {
                    // Half-lidded side-looking eyes
                    drawCircle(colors.softPaper, r * 0.19f, Offset(cx - eyeDX, eyeY))
                    drawCircle(colors.softPaper, r * 0.19f, Offset(cx + eyeDX, eyeY))
                    drawCircle(colors.espresso, r * 0.09f, Offset(cx - eyeDX + r * 0.09f, eyeY))
                    drawCircle(colors.espresso, r * 0.09f, Offset(cx + eyeDX + r * 0.09f, eyeY))
                    drawLine(
                        colors.espresso,
                        Offset(cx - eyeDX - r * 0.22f, eyeY - r * 0.1f),
                        Offset(cx - eyeDX + r * 0.22f, eyeY - r * 0.1f),
                        strokeW,
                        StrokeCap.Round
                    )
                    drawLine(
                        colors.espresso,
                        Offset(cx + eyeDX - r * 0.22f, eyeY - r * 0.1f),
                        Offset(cx + eyeDX + r * 0.22f, eyeY - r * 0.1f),
                        strokeW,
                        StrokeCap.Round
                    )
                    drawLine(
                        colors.espresso,
                        Offset(cx - r * 0.26f, cy + r * 0.42f),
                        Offset(cx + r * 0.26f, cy + r * 0.34f),
                        strokeW,
                        StrokeCap.Round
                    )
                }

                ReactionFace.SHOCKED -> {
                    drawCircle(colors.softPaper, r * 0.22f, Offset(cx - eyeDX, eyeY))
                    drawCircle(colors.softPaper, r * 0.22f, Offset(cx + eyeDX, eyeY))
                    drawCircle(colors.espresso, r * 0.22f, Offset(cx - eyeDX, eyeY), style = Stroke(strokeW * 0.8f))
                    drawCircle(colors.espresso, r * 0.22f, Offset(cx + eyeDX, eyeY), style = Stroke(strokeW * 0.8f))
                    drawCircle(colors.espresso, r * 0.08f, Offset(cx - eyeDX, eyeY))
                    drawCircle(colors.espresso, r * 0.08f, Offset(cx + eyeDX, eyeY))
                    // Big O mouth
                    drawOval(
                        color = colors.espresso,
                        topLeft = Offset(cx - r * 0.2f, cy + r * 0.18f),
                        size = Size(r * 0.4f, r * 0.48f)
                    )
                    drawOval(
                        color = colors.tomatoRed,
                        topLeft = Offset(cx - r * 0.12f, cy + r * 0.46f),
                        size = Size(r * 0.24f, r * 0.15f)
                    )
                }

                ReactionFace.CRYING -> {
                    // Waterfall tears
                    drawRoundRect(
                        color = colors.softPaper,
                        topLeft = Offset(cx - eyeDX - r * 0.09f, eyeY + r * 0.06f),
                        size = Size(r * 0.18f, r * 0.72f)
                    )
                    drawRoundRect(
                        color = colors.softPaper,
                        topLeft = Offset(cx + eyeDX - r * 0.09f, eyeY + r * 0.06f),
                        size = Size(r * 0.18f, r * 0.72f)
                    )
                    drawLine(
                        colors.espresso,
                        Offset(cx - eyeDX - r * 0.18f, eyeY),
                        Offset(cx - eyeDX + r * 0.18f, eyeY + r * 0.08f),
                        strokeW,
                        StrokeCap.Round
                    )
                    drawLine(
                        colors.espresso,
                        Offset(cx + eyeDX - r * 0.18f, eyeY + r * 0.08f),
                        Offset(cx + eyeDX + r * 0.18f, eyeY),
                        strokeW,
                        StrokeCap.Round
                    )
                    val wail = Path().apply {
                        moveTo(cx - r * 0.3f, cy + r * 0.5f)
                        quadraticTo(cx, cy + r * 0.2f, cx + r * 0.3f, cy + r * 0.5f)
                        close()
                    }
                    drawPath(wail, colors.espresso)
                }

                ReactionFace.LAUGHING -> {
                    val leftEye = Path().apply {
                        moveTo(cx - eyeDX - r * 0.18f, eyeY + r * 0.06f)
                        quadraticTo(cx - eyeDX, eyeY - r * 0.22f, cx - eyeDX + r * 0.18f, eyeY + r * 0.06f)
                    }
                    val rightEye = Path().apply {
                        moveTo(cx + eyeDX - r * 0.18f, eyeY + r * 0.06f)
                        quadraticTo(cx + eyeDX, eyeY - r * 0.22f, cx + eyeDX + r * 0.18f, eyeY + r * 0.06f)
                    }
                    drawPath(leftEye, colors.espresso, style = Stroke(strokeW, cap = StrokeCap.Round))
                    drawPath(rightEye, colors.espresso, style = Stroke(strokeW, cap = StrokeCap.Round))
                    // Big laughing D mouth
                    val grin = Path().apply {
                        moveTo(cx - r * 0.42f, cy + r * 0.15f)
                        lineTo(cx + r * 0.42f, cy + r * 0.15f)
                        quadraticTo(cx, cy + r * 0.85f, cx - r * 0.42f, cy + r * 0.15f)
                        close()
                    }
                    drawPath(grin, colors.espresso)
                    drawLine(
                        colors.softPaper,
                        Offset(cx - r * 0.28f, cy + r * 0.24f),
                        Offset(cx + r * 0.28f, cy + r * 0.24f),
                        strokeW * 0.9f,
                        StrokeCap.Round
                    )
                }

                ReactionFace.ANGRY -> {
                    // Fierce V brows
                    drawLine(
                        colors.espresso,
                        Offset(cx - eyeDX - r * 0.2f, eyeY - r * 0.28f),
                        Offset(cx - eyeDX + r * 0.18f, eyeY - r * 0.06f),
                        strokeW * 1.1f,
                        StrokeCap.Round
                    )
                    drawLine(
                        colors.espresso,
                        Offset(cx + eyeDX + r * 0.2f, eyeY - r * 0.28f),
                        Offset(cx + eyeDX - r * 0.18f, eyeY - r * 0.06f),
                        strokeW * 1.1f,
                        StrokeCap.Round
                    )
                    drawCircle(colors.espresso, r * 0.1f, Offset(cx - eyeDX, eyeY + r * 0.08f))
                    drawCircle(colors.espresso, r * 0.1f, Offset(cx + eyeDX, eyeY + r * 0.08f))
                    val grr = Path().apply {
                        moveTo(cx - r * 0.34f, cy + r * 0.52f)
                        lineTo(cx - r * 0.12f, cy + r * 0.36f)
                        lineTo(cx + r * 0.12f, cy + r * 0.5f)
                        lineTo(cx + r * 0.34f, cy + r * 0.36f)
                    }
                    drawPath(grr, colors.espresso, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }

                ReactionFace.CONFUSED -> {
                    // Asymmetric brows & squiggly mouth
                    drawLine(
                        colors.espresso,
                        Offset(cx - eyeDX - r * 0.18f, eyeY - r * 0.22f),
                        Offset(cx - eyeDX + r * 0.18f, eyeY - r * 0.32f),
                        strokeW,
                        StrokeCap.Round
                    )
                    drawLine(
                        colors.espresso,
                        Offset(cx + eyeDX - r * 0.18f, eyeY - r * 0.16f),
                        Offset(cx + eyeDX + r * 0.18f, eyeY - r * 0.08f),
                        strokeW,
                        StrokeCap.Round
                    )
                    drawCircle(colors.espresso, r * 0.12f, Offset(cx - eyeDX, eyeY + r * 0.04f))
                    drawCircle(colors.espresso, r * 0.07f, Offset(cx + eyeDX, eyeY + r * 0.06f))
                    val squiggle = Path().apply {
                        moveTo(cx - r * 0.34f, cy + r * 0.42f)
                        quadraticTo(cx - r * 0.14f, cy + r * 0.22f, cx, cy + r * 0.42f)
                        quadraticTo(cx + r * 0.18f, cy + r * 0.6f, cx + r * 0.34f, cy + r * 0.34f)
                    }
                    drawPath(squiggle, colors.espresso, style = Stroke(strokeW, cap = StrokeCap.Round))
                }

                ReactionFace.EVIL_GRIN -> {
                    // Sharp eyebrows + wide mischievous smirk
                    drawLine(
                        colors.espresso,
                        Offset(cx - eyeDX - r * 0.18f, eyeY - r * 0.22f),
                        Offset(cx - eyeDX + r * 0.16f, eyeY - r * 0.02f),
                        strokeW,
                        StrokeCap.Round
                    )
                    drawLine(
                        colors.espresso,
                        Offset(cx + eyeDX + r * 0.18f, eyeY - r * 0.22f),
                        Offset(cx + eyeDX - r * 0.16f, eyeY - r * 0.02f),
                        strokeW,
                        StrokeCap.Round
                    )
                    drawCircle(colors.butterYellow, r * 0.11f, Offset(cx - eyeDX, eyeY + r * 0.08f))
                    drawCircle(colors.butterYellow, r * 0.11f, Offset(cx + eyeDX, eyeY + r * 0.08f))
                    drawCircle(colors.espresso, r * 0.055f, Offset(cx - eyeDX, eyeY + r * 0.08f))
                    drawCircle(colors.espresso, r * 0.055f, Offset(cx + eyeDX, eyeY + r * 0.08f))
                    val smirk = Path().apply {
                        moveTo(cx - r * 0.45f, cy + r * 0.24f)
                        quadraticTo(cx, cy + r * 0.72f, cx + r * 0.45f, cy + r * 0.16f)
                    }
                    drawPath(smirk, colors.espresso, style = Stroke(strokeW * 1.1f, cap = StrokeCap.Round))
                }

                ReactionFace.DEADPAN -> {
                    drawCircle(colors.espresso, r * 0.09f, Offset(cx - eyeDX, eyeY))
                    drawCircle(colors.espresso, r * 0.09f, Offset(cx + eyeDX, eyeY))
                    drawLine(
                        colors.espresso,
                        Offset(cx - r * 0.28f, cy + r * 0.36f),
                        Offset(cx + r * 0.28f, cy + r * 0.36f),
                        strokeW,
                        StrokeCap.Round
                    )
                }

                ReactionFace.CELEBRATION -> {
                    // Starry happy eyes + confetti dots
                    val starL = Path().apply {
                        moveTo(cx - eyeDX, eyeY - r * 0.18f)
                        lineTo(cx - eyeDX + r * 0.08f, eyeY)
                        lineTo(cx - eyeDX, eyeY + r * 0.18f)
                        lineTo(cx - eyeDX - r * 0.08f, eyeY)
                        close()
                    }
                    val starR = Path().apply {
                        moveTo(cx + eyeDX, eyeY - r * 0.18f)
                        lineTo(cx + eyeDX + r * 0.08f, eyeY)
                        lineTo(cx + eyeDX, eyeY + r * 0.18f)
                        lineTo(cx + eyeDX - r * 0.08f, eyeY)
                        close()
                    }
                    drawPath(starL, colors.tomatoRed)
                    drawPath(starR, colors.tomatoRed)
                    val smile = Path().apply {
                        moveTo(cx - r * 0.4f, cy + r * 0.2f)
                        quadraticTo(cx, cy + r * 0.72f, cx + r * 0.4f, cy + r * 0.2f)
                    }
                    drawPath(smile, colors.espresso, style = Stroke(strokeW * 1.1f, cap = StrokeCap.Round))
                    drawCircle(colors.mintTeal, r * 0.1f, Offset(cx - r * 0.72f, cy - r * 0.56f))
                    drawCircle(colors.lavender, r * 0.1f, Offset(cx + r * 0.72f, cy - r * 0.5f))
                }

                ReactionFace.DRAMATIC_FAINTING -> {
                    // X X eyes + dizzy wave mouth
                    val s = r * 0.15f
                    drawLine(colors.espresso, Offset(cx - eyeDX - s, eyeY - s), Offset(cx - eyeDX + s, eyeY + s), strokeW, StrokeCap.Round)
                    drawLine(colors.espresso, Offset(cx - eyeDX + s, eyeY - s), Offset(cx - eyeDX - s, eyeY + s), strokeW, StrokeCap.Round)
                    drawLine(colors.espresso, Offset(cx + eyeDX - s, eyeY - s), Offset(cx + eyeDX + s, eyeY + s), strokeW, StrokeCap.Round)
                    drawLine(colors.espresso, Offset(cx + eyeDX + s, eyeY - s), Offset(cx + eyeDX - s, eyeY + s), strokeW, StrokeCap.Round)
                    drawOval(
                        color = colors.espresso,
                        topLeft = Offset(cx - r * 0.16f, cy + r * 0.24f),
                        size = Size(r * 0.32f, r * 0.28f),
                        style = Stroke(strokeW)
                    )
                    drawLine(
                        colors.tomatoRed,
                        Offset(cx, cy + r * 0.52f),
                        Offset(cx + r * 0.14f, cy + r * 0.66f),
                        strokeW * 1.2f,
                        StrokeCap.Round
                    )
                }
            }
        }
    }
}
