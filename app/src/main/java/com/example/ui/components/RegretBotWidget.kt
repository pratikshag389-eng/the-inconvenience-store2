package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MascotMessage
import com.example.model.MascotMood
import com.example.ui.theme.StoreTheme

@Composable
fun RegretBotWidget(
    mood: MascotMood,
    bubbleText: String,
    isPanelOpen: Boolean,
    messages: List<MascotMessage>,
    onTogglePanel: () -> Unit,
    onAskPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors
    val infinite = rememberInfiniteTransition(label = "regret_bot_anim")
    val bob by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "antenna_bob"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        // Expandable Sarcastic Conversation Panel
        AnimatedVisibility(
            visible = isPanelOpen,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.cream,
                border = BorderStroke(1.8.dp, colors.charcoal),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .widthIn(max = 310.dp)
                    .testTag("regret_bot_panel")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.plumBlack)
                            .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(colors.burntCoral)
                            )
                            Column {
                                Text(
                                    text = "REGRET BOT v0.4",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.warmCream
                                )
                                Text(
                                    text = "Judgemental Shopping Assistant",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mustard
                                )
                            }
                        }
                        IconButton(
                            onClick = onTogglePanel,
                            modifier = Modifier.testTag("close_mascot_panel_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Regret Bot panel",
                                tint = colors.warmCream,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Messages
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 170.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        messages.forEach { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.senderIsBot) Arrangement.Start else Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (msg.senderIsBot) colors.tealWash else colors.softCoral,
                                    border = BorderStroke(1.dp, colors.charcoal.copy(alpha = 0.25f)),
                                    modifier = Modifier.widthIn(max = 240.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.charcoal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick sarcastic prompts
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.parchment)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val quickPrompts = listOf(
                            "Judge my bag",
                            "Any coupon?",
                            "Why 3 steps?",
                            "Check rage"
                        )
                        quickPrompts.forEach { prompt ->
                            Surface(
                                onClick = { onAskPrompt(prompt) },
                                shape = RoundedCornerShape(10.dp),
                                color = colors.cream,
                                border = BorderStroke(1.dp, colors.charcoal),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("mascot_prompt_${prompt.lowercase().replace(" ", "_").replace("?", "")}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.charcoal,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Corner Mascot + Speech Bubble Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(
                visible = !isPanelOpen && bubbleText.isNotBlank(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    onClick = onTogglePanel,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.cream,
                    border = BorderStroke(1.5.dp, colors.charcoal),
                    shadowElevation = 4.dp,
                    modifier = Modifier.widthIn(max = 200.dp)
                ) {
                    Text(
                        text = bubbleText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.charcoal,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            // Custom Canvas Mascot Button (58.dp > 48.dp min target)
            Surface(
                onClick = onTogglePanel,
                shape = CircleShape,
                color = colors.oceanTeal,
                border = BorderStroke(2.dp, colors.charcoal),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(58.dp)
                    .testTag("regret_bot_fab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    RegretBotFaceCanvas(
                        mood = mood,
                        antennaOffset = bob,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RegretBotFaceCanvas(
    mood: MascotMood,
    antennaOffset: Float,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Bobbing Coral Antenna
        drawLine(
            color = colors.charcoal,
            start = Offset(w * 0.5f, h * 0.25f),
            end = Offset(w * 0.5f, h * 0.12f + antennaOffset),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = if (mood == MascotMood.SHOCKED) colors.brickRed else colors.softCoral,
            radius = w * 0.09f,
            center = Offset(w * 0.5f, h * 0.1f + antennaOffset)
        )
        drawCircle(
            color = colors.charcoal,
            radius = w * 0.09f,
            center = Offset(w * 0.5f, h * 0.1f + antennaOffset),
            style = Stroke(width = w * 0.035f)
        )

        // Retro CRT Head Shell
        drawRoundRect(
            color = colors.cream,
            topLeft = Offset(w * 0.1f, h * 0.25f),
            size = Size(w * 0.8f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawRoundRect(
            color = colors.charcoal,
            topLeft = Offset(w * 0.1f, h * 0.25f),
            size = Size(w * 0.8f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = w * 0.055f)
        )

        // Cheeks
        drawCircle(
            color = colors.softCoral.copy(alpha = 0.7f),
            radius = w * 0.065f,
            center = Offset(w * 0.25f, h * 0.64f)
        )
        drawCircle(
            color = colors.softCoral.copy(alpha = 0.7f),
            radius = w * 0.065f,
            center = Offset(w * 0.75f, h * 0.64f)
        )

        // Expressive Eyes based on mood
        when (mood) {
            MascotMood.JUDGEMENTAL, MascotMood.DEADPAN -> {
                // Half-lidded unimpressed eyes
                drawLine(
                    color = colors.charcoal,
                    start = Offset(w * 0.26f, h * 0.48f),
                    end = Offset(w * 0.42f, h * 0.48f),
                    strokeWidth = w * 0.065f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = colors.charcoal,
                    start = Offset(w * 0.58f, h * 0.48f),
                    end = Offset(w * 0.74f, h * 0.48f),
                    strokeWidth = w * 0.065f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = colors.charcoal,
                    radius = w * 0.045f,
                    center = Offset(w * 0.36f, h * 0.53f)
                )
                drawCircle(
                    color = colors.charcoal,
                    radius = w * 0.045f,
                    center = Offset(w * 0.68f, h * 0.53f)
                )
            }
            MascotMood.SHOCKED -> {
                drawCircle(
                    color = colors.brickRed,
                    radius = w * 0.085f,
                    center = Offset(w * 0.35f, h * 0.5f)
                )
                drawCircle(
                    color = colors.brickRed,
                    radius = w * 0.085f,
                    center = Offset(w * 0.65f, h * 0.5f)
                )
                drawCircle(
                    color = colors.cream,
                    radius = w * 0.03f,
                    center = Offset(w * 0.33f, h * 0.48f)
                )
                drawCircle(
                    color = colors.cream,
                    radius = w * 0.03f,
                    center = Offset(w * 0.63f, h * 0.48f)
                )
            }
            MascotMood.CELEBRATING -> {
                val left = Path().apply {
                    moveTo(w * 0.27f, h * 0.53f)
                    quadraticTo(w * 0.35f, h * 0.4f, w * 0.43f, h * 0.53f)
                }
                val right = Path().apply {
                    moveTo(w * 0.57f, h * 0.53f)
                    quadraticTo(w * 0.65f, h * 0.4f, w * 0.73f, h * 0.53f)
                }
                drawPath(left, colors.charcoal, style = Stroke(w * 0.06f, cap = StrokeCap.Round))
                drawPath(right, colors.charcoal, style = Stroke(w * 0.06f, cap = StrokeCap.Round))
            }
            else -> {
                drawCircle(
                    color = colors.charcoal,
                    radius = w * 0.06f,
                    center = Offset(w * 0.35f, h * 0.5f)
                )
                drawCircle(
                    color = colors.charcoal,
                    radius = w * 0.06f,
                    center = Offset(w * 0.65f, h * 0.5f)
                )
            }
        }

        // Mouth
        when (mood) {
            MascotMood.SHOCKED -> {
                drawCircle(
                    color = colors.charcoal,
                    radius = w * 0.07f,
                    center = Offset(w * 0.5f, h * 0.7f),
                    style = Stroke(width = w * 0.045f)
                )
            }
            MascotMood.CELEBRATING -> {
                val smile = Path().apply {
                    moveTo(w * 0.36f, h * 0.68f)
                    quadraticTo(w * 0.5f, h * 0.8f, w * 0.64f, h * 0.68f)
                }
                drawPath(smile, colors.brickRed, style = Stroke(w * 0.055f, cap = StrokeCap.Round))
            }
            MascotMood.DISAPPOINTED -> {
                val frown = Path().apply {
                    moveTo(w * 0.38f, h * 0.74f)
                    quadraticTo(w * 0.5f, h * 0.64f, w * 0.62f, h * 0.74f)
                }
                drawPath(frown, colors.charcoal, style = Stroke(w * 0.05f, cap = StrokeCap.Round))
            }
            else -> {
                // Deadpan crooked line
                drawLine(
                    color = colors.charcoal,
                    start = Offset(w * 0.39f, h * 0.72f),
                    end = Offset(w * 0.61f, h * 0.69f),
                    strokeWidth = w * 0.05f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
