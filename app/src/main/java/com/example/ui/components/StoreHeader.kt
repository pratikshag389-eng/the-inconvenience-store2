package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.RageTier
import com.example.model.ReactionFace
import com.example.ui.theme.StoreTheme

@Composable
fun StoreHeader(
    bagCount: Int,
    rageMeter: Int,
    rageTier: RageTier,
    activeReaction: ReactionFace,
    secondsToNextPopup: Int,
    logoTapCount: Int,
    activeNavSection: String,
    onLogoTap: () -> Unit,
    onNavSelect: (String) -> Unit,
    onOpenBag: () -> Unit,
    onTriggerPopupNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors

    val bagTilt by animateFloatAsState(
        targetValue = if (bagCount > 0) -2.2f else 1.2f,
        animationSpec = spring(dampingRatio = 0.48f),
        label = "bag_tilt"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Bold Mustard Yellow Retro Announcement Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.mustard)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "★ FREE SHIPPING FOREVER — WE HAVE NO IDEA HOW TO CHARGE YOU ★",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.plumBlack,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Deep Plum Black Editorial Header for strong contrast against Warm Cream body
        Surface(
            color = colors.plumBlack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onLogoTap)
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("store_logo_button")
                    ) {
                        ReactionSticker(
                            face = activeReaction,
                            size = 44.dp,
                            modifier = Modifier.rotate(-6f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "THE INCONVENIENCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.burntCoral,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "STORE™",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = colors.warmCream
                                )
                                if (logoTapCount in 1..4) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "($logoTapCount/5)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mustard
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Muted Teal Bag Button
                    Surface(
                        onClick = onOpenBag,
                        shape = RoundedCornerShape(12.dp),
                        color = colors.mutedTeal,
                        contentColor = colors.plumBlack,
                        border = BorderStroke(2.dp, colors.warmCream),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .height(50.dp)
                            .rotate(bagTilt)
                            .testTag("open_bag_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = "Open shopping bag",
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Bag",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (bagCount > 0) colors.burntCoral else colors.plumBlack),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = bagCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (bagCount > 0) colors.plumBlack else colors.warmCream
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Strategic Navigation Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val navSpecs = listOf(
                        "Home" to colors.mustard,
                        "Products" to colors.burntCoral,
                        "About Our Bad Decisions" to colors.oliveGreen
                    )
                    navSpecs.forEachIndexed { idx, (item, accent) ->
                        val isSelected = activeNavSection == item
                        Surface(
                            onClick = { onNavSelect(item) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) accent else colors.plumElevated,
                            contentColor = if (isSelected) colors.plumBlack else colors.warmCream,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.2.dp,
                                color = if (isSelected) colors.warmCream else colors.warmCream.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .rotate(if (isSelected) (if (idx % 2 == 0) -1.2f else 1.2f) else 0f)
                                .testTag("nav_${item.lowercase().replace(" ", "_")}")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cream / Mocha Rage Meter + Interruption Countdown Strip
        RageAndInterruptionStrip(
            rageMeter = rageMeter,
            rageTier = rageTier,
            secondsToNextPopup = secondsToNextPopup,
            onTriggerPopupNow = onTriggerPopupNow
        )
    }
}

@Composable
private fun RageAndInterruptionStrip(
    rageMeter: Int,
    rageTier: RageTier,
    secondsToNextPopup: Int,
    onTriggerPopupNow: () -> Unit
) {
    val colors = StoreTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = (rageMeter / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.62f),
        label = "rage_progress"
    )
    val barColor by animateColorAsState(
        targetValue = when {
            rageMeter >= 76 -> colors.burntCoral
            rageMeter >= 51 -> colors.mustard
            rageMeter >= 26 -> colors.dustyLilac
            else -> colors.mutedTeal
        },
        label = "rage_color"
    )

    Surface(
        color = colors.creamTint,
        border = BorderStroke(1.8.dp, colors.plumBlack),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rage_meter_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (rageMeter >= 76) Icons.Rounded.WarningAmber else Icons.Rounded.LocalFireDepartment,
                        contentDescription = "Rage meter indicator",
                        tint = if (rageMeter >= 76) colors.mochaBrown else colors.plumBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "RAGE $rageMeter% · ${rageTier.status}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.plumBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = onTriggerPopupNow,
                    shape = RoundedCornerShape(99.dp),
                    color = colors.mochaBrown,
                    contentColor = colors.warmCream,
                    border = BorderStroke(1.5.dp, colors.plumBlack),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("auto_popup_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Trigger random popup now",
                            tint = colors.mustard,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "POPUP ${secondsToNextPopup}s",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(colors.plumBlack.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(barColor)
                )
            }
        }
    }
}
