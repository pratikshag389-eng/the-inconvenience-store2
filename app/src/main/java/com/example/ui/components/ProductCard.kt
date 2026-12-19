package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.model.ReactionFace
import com.example.ui.theme.HandwrittenNoteStyle
import com.example.ui.theme.StoreTheme

@Composable
fun ProductCard(
    product: Product,
    buttonStage: Int,
    shakeTrigger: Int,
    isAdding: Boolean,
    quantityInBag: Int,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors

    // Strategic alternating dark & vibrant cards: Plum, Mustard, Muted Teal, Burnt Coral, Plum, Olive
    val isDarkCard = product.id == "hoodie" || product.id == "kit"
    val cardBg: Color = when (product.id) {
        "hoodie" -> colors.plumBlack
        "mug" -> colors.mustard
        "notebook" -> colors.mutedTeal
        "tote" -> colors.burntCoral
        "kit" -> colors.plumBlack
        else -> colors.oliveGreen
    }
    val primaryText: Color = if (isDarkCard) colors.warmCream else colors.plumBlack
    val secondaryText: Color = if (isDarkCard) colors.warmCream.copy(alpha = 0.85f) else colors.plumBlack.copy(alpha = 0.82f)
    val noteText: Color = if (isDarkCard) colors.mustard else colors.mochaBrown
    val borderColor: Color = if (isDarkCard) colors.mochaBrown else colors.plumBlack
    val shadowColor: Color = if (isDarkCard) colors.burntCoral else colors.mochaBrown

    val badgeBg: Color = when (product.id) {
        "hoodie" -> colors.burntCoral
        "mug" -> colors.plumBlack
        "notebook" -> colors.mustard
        "tote" -> colors.plumBlack
        "kit" -> colors.mustard
        else -> colors.dustyLilac
    }
    val badgeFg: Color = if (badgeBg == colors.plumBlack) colors.warmCream else colors.plumBlack

    val stageReaction: ReactionFace = when {
        quantityInBag > 1 -> ReactionFace.EVIL_GRIN
        buttonStage == 2 -> ReactionFace.SHOCKED
        buttonStage == 1 -> ReactionFace.SIDE_EYE
        product.regretScore > 90 -> ReactionFace.CRYING
        else -> ReactionFace.CONFUSED
    }

    // Per-card dramatic shake/jolt physics
    val shakeRotation = remember { Animatable(0f) }
    val shakeOffsetX = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            val dir = if (shakeTrigger % 2 == 0) 1f else -1f
            shakeRotation.snapTo(dir * 3.8f)
            shakeOffsetX.snapTo(dir * 12f)
            shakeOffsetX.animateTo(0f, spring(dampingRatio = 0.28f, stiffness = 620f))
            shakeRotation.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = 420f))
        }
    }

    val activeTilt by animateFloatAsState(
        targetValue = if (buttonStage > 0) -product.tiltDegrees * 1.1f else product.tiltDegrees,
        animationSpec = spring(dampingRatio = 0.52f),
        label = "card_tilt"
    )
    val buttonDropY by animateDpAsState(
        targetValue = when (buttonStage) {
            1 -> 5.dp
            2 -> 8.dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f),
        label = "btn_drop"
    )
    val buttonTilt by animateFloatAsState(
        targetValue = when (buttonStage) {
            1 -> -2.2f
            2 -> 2.6f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.45f),
        label = "btn_tilt"
    )

    val ctaContainer by animateColorAsState(
        targetValue = when {
            isAdding -> colors.warmCream
            buttonStage == 2 -> if (isDarkCard) colors.burntCoral else colors.mochaBrown
            buttonStage == 1 -> colors.mustard
            isDarkCard -> colors.burntCoral
            else -> colors.plumBlack
        },
        label = "cta_bg"
    )
    val ctaContent by animateColorAsState(
        targetValue = when {
            isAdding || buttonStage == 1 -> colors.plumBlack
            isDarkCard -> colors.plumBlack
            else -> colors.warmCream
        },
        label = "cta_fg"
    )

    val ctaLabel = when {
        isAdding -> "Consulting bag..."
        buttonStage == 1 -> product.stageTwoPrompt
        buttonStage == 2 -> product.stageThreePrompt
        else -> "Add to Bag"
    }

    val ctaIcon = when {
        buttonStage == 1 -> Icons.Rounded.HelpOutline
        buttonStage == 2 -> Icons.Rounded.Psychology
        else -> Icons.Rounded.AddShoppingCart
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationZ = activeTilt + shakeRotation.value
                translationX = shakeOffsetX.value
            }
    ) {
        // Bold offset retro-brutalist shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(start = 7.dp, top = 7.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(shadowColor)
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = cardBg,
            border = BorderStroke(2.5.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 7.dp, bottom = 7.dp)
                .testTag("product_card_${product.id}")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.warmCream)
                    ) {
                        Image(
                            painter = painterResource(id = product.imageRes),
                            contentDescription = product.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeBg,
                            contentColor = badgeFg,
                            border = BorderStroke(1.8.dp, colors.plumBlack),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .rotate(-4f)
                        ) {
                            Text(
                                text = product.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.warmCream,
                            contentColor = colors.plumBlack,
                            border = BorderStroke(2.dp, colors.plumBlack),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .rotate(3f)
                        ) {
                            Text(
                                text = "₹${product.price}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        if (quantityInBag > 0) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = colors.oliveGreen,
                                contentColor = colors.plumBlack,
                                border = BorderStroke(1.8.dp, colors.plumBlack),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "In bag",
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "$quantityInBag IN BAG",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }

                    if (buttonStage > 0 || quantityInBag > 0) {
                        ReactionSticker(
                            face = stageReaction,
                            size = 46.dp,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = (-2).dp, y = 12.dp)
                                .rotate(-8f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 18.dp, top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isDarkCard) colors.plumElevated else colors.warmCream,
                            border = BorderStroke(1.2.dp, if (isDarkCard) colors.mutedTeal else colors.plumBlack)
                        ) {
                            Text(
                                text = product.mood.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDarkCard) colors.mutedTeal else colors.plumBlack,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "REGRET ${product.regretScore}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDarkCard) colors.burntCoral else colors.mochaBrown
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = primaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(8.dp)
                    ) {
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.6f)
                            quadraticTo(size.width * 0.25f, 0f, size.width * 0.5f, size.height * 0.75f)
                            quadraticTo(size.width * 0.75f, size.height, size.width, size.height * 0.3f)
                        }
                        drawPath(
                            path = path,
                            color = if (isDarkCard) colors.mustard else colors.plumBlack,
                            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                        )
                        drawCircle(
                            color = if (isDarkCard) colors.burntCoral else colors.warmCream,
                            radius = 4f,
                            center = Offset(size.width, size.height * 0.3f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = secondaryText
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✦ ${product.annotation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDarkCard) colors.dustyLilac else colors.plumBlack.copy(alpha = 0.75f)
                        )
                        Text(
                            text = "\"${product.marathiNote}\"",
                            style = HandwrittenNoteStyle.copy(fontSize = 22.sp),
                            color = noteText
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        onClick = onActionClick,
                        enabled = !isAdding,
                        shape = RoundedCornerShape(12.dp),
                        color = ctaContainer,
                        contentColor = ctaContent,
                        border = BorderStroke(2.2.dp, if (isDarkCard) colors.warmCream else colors.plumBlack),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .offset(y = buttonDropY)
                            .rotate(buttonTilt)
                            .testTag("add_to_bag_${product.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isAdding) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                    color = colors.plumBlack
                                )
                            } else {
                                Icon(
                                    imageVector = ctaIcon,
                                    contentDescription = ctaLabel,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = ctaLabel,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (buttonStage > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (buttonStage == 1) "Tap again if you dare (Step 2/3)"
                            else "Final tap actually adds it! (Step 3/3)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDarkCard) colors.mustard else colors.plumBlack
                        )
                    }
                }
            }
        }
    }
}
