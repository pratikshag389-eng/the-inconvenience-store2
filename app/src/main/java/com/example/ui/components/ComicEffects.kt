package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ComicBurstEvent
import com.example.ui.theme.StoreTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Popping comic starburst explosion + expressive cartoon sticker triggered on dramatic clicks.
 */
@Composable
fun ComicExplosionBurst(
    burst: ComicBurstEvent?,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors

    AnimatedVisibility(
        visible = burst != null,
        enter = scaleIn(
            initialScale = 0.2f,
            animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f)
        ) + fadeIn(),
        exit = scaleOut(targetScale = 1.2f) + fadeOut(),
        modifier = modifier
    ) {
        if (burst != null) {
            val burstFill: Color = when (burst.word) {
                "POW!", "YIKES!", "NOPE!" -> colors.tomatoRed
                "OOPS!", "HUH?!", "WHOA!" -> colors.butterYellow
                "BOLD!", "CHAOS!" -> colors.lavender
                else -> colors.peachyCoral
            }
            val textColor = if (burstFill == colors.tomatoRed) colors.softPaper else colors.espresso

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(164.dp)
                    .rotate(if (burst.id % 2L == 0L) -9f else 8f)
            ) {
                Canvas(modifier = Modifier.size(156.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val spikes = 12
                    val outerR = size.minDimension * 0.48f
                    val innerR = size.minDimension * 0.31f

                    val shadowPath = buildStarburstPath(cx + 6f, cy + 7f, spikes, outerR, innerR)
                    val path = buildStarburstPath(cx, cy, spikes, outerR, innerR)
                    drawPath(shadowPath, colors.espresso)
                    drawPath(path, burstFill)
                    drawPath(path, colors.espresso, style = Stroke(width = 6f))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(12.dp)
                ) {
                    ReactionSticker(face = burst.reaction, size = 50.dp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = burst.word,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = textColor
                    )
                }
            }
        }
    }
}

private fun buildStarburstPath(
    cx: Float,
    cy: Float,
    spikes: Int,
    outerR: Float,
    innerR: Float
): Path {
    val path = Path()
    val totalPoints = spikes * 2
    for (i in 0 until totalPoints) {
        val angle = (i * Math.PI / spikes) - Math.PI / 2.0
        val radius = if (i % 2 == 0) outerR else innerR
        val x = cx + (cos(angle) * radius).toFloat()
        val y = cy + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
