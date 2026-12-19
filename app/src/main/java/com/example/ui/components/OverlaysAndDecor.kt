package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PastelTone
import com.example.model.DramaticPopup
import com.example.model.LoadingOverlayState
import com.example.model.ReactionFace
import com.example.model.ToastNotification
import com.example.ui.theme.HandwrittenNoteStyle
import com.example.ui.theme.StoreTheme

@Composable
fun EditorialHeroSection(
    onExploreClick: () -> Unit,
    secretUnlocked: Boolean,
    activeReaction: ReactionFace,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(start = 7.dp, top = 7.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(colors.burntCoral)
        )

        // Deep Plum Black dramatic editorial hero
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = colors.plumBlack,
            border = BorderStroke(2.5.dp, colors.mochaBrown),
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 7.dp, bottom = 7.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(14.dp)
                ) {
                    drawCircle(
                        color = colors.dustyLilac.copy(alpha = 0.2f),
                        radius = size.minDimension * 0.38f,
                        center = Offset(size.width * 0.94f, size.height * 0.16f)
                    )
                    drawCircle(
                        color = colors.mutedTeal.copy(alpha = 0.16f),
                        radius = size.minDimension * 0.32f,
                        center = Offset(size.width * 0.08f, size.height * 0.96f)
                    )
                    val cx = size.width * 0.85f
                    val cy = size.height * 0.78f
                    for (i in 0 until 8) {
                        val angle = i * (Math.PI / 4.0)
                        drawLine(
                            color = colors.mustard.copy(alpha = 0.42f),
                            start = Offset(
                                cx + (Math.cos(angle) * 14f).toFloat(),
                                cy + (Math.sin(angle) * 14f).toFloat()
                            ),
                            end = Offset(
                                cx + (Math.cos(angle) * 34f).toFloat(),
                                cy + (Math.sin(angle) * 34f).toFloat()
                            ),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.mustard,
                                contentColor = colors.plumBlack,
                                border = BorderStroke(1.8.dp, colors.warmCream),
                                modifier = Modifier.rotate(-3f)
                            ) {
                                Text(
                                    text = "BUG_02 · WORST_UI",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (secretUnlocked) colors.oliveGreen else colors.burntCoral,
                                contentColor = colors.plumBlack,
                                border = BorderStroke(1.8.dp, colors.warmCream),
                                modifier = Modifier.rotate(2.2f)
                            ) {
                                Text(
                                    text = if (secretUnlocked) "SECRET FOUND!" else "AUTO-POPUPS ON",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        ReactionSticker(
                            face = activeReaction,
                            size = 58.dp,
                            modifier = Modifier.rotate(7f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Shopping made unnecessarily complicated.",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 44.sp,
                            lineHeight = 47.sp
                        ),
                        color = colors.warmCream
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "We sell things. You lose patience. Everybody wins.",
                        style = HandwrittenNoteStyle.copy(fontSize = 27.sp, lineHeight = 30.sp),
                        color = colors.mustard
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Six bold objects trapped inside an overdramatic, retro-editorial storefront that interrupts you uninvited before charging you ₹0.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.warmCream.copy(alpha = 0.88f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(12.dp),
                        color = colors.burntCoral,
                        contentColor = colors.plumBlack,
                        border = BorderStroke(2.2.dp, colors.warmCream),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .height(54.dp)
                            .rotate(-1.2f)
                            .testTag("hero_browse_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 22.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Browse Bad Decisions →",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "psst… tap the logo 5× for disappointment",
                        style = HandwrittenNoteStyle.copy(fontSize = 22.sp),
                        color = colors.mutedTeal
                    )
                }
            }
        }
    }
}

@Composable
fun AboutBadDecisionsSection(
    onBackToTop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(start = 6.dp, top = 6.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.plumBlack)
        )

        // Earthy Mocha Brown manifesto block with Warm Cream ink & Olive Green highlight
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.mochaBrown,
            border = BorderStroke(2.4.dp, colors.plumBlack),
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 6.dp, bottom = 6.dp)
                .testTag("about_section")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ABOUT OUR BAD DECISIONS",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mustard
                    )
                    ReactionSticker(
                        face = ReactionFace.LAUGHING,
                        size = 46.dp,
                        modifier = Modifier.rotate(6f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "We are an imaginary store with very real commitment issues.",
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.warmCream
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "We believe shopping should take 3 minutes. We decided to make it take 30. Our buttons question your motives, our popups show up uninvited, and our checkout still charges you exactly ₹0.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.warmCream.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.oliveGreen,
                    border = BorderStroke(2.dp, colors.plumBlack),
                    modifier = Modifier.rotate(-1f)
                ) {
                    Text(
                        text = "\"Tumcha decision, aamchi headache.\" — Management (probably napping)",
                        style = HandwrittenNoteStyle.copy(fontSize = 24.sp),
                        color = colors.plumBlack,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    onClick = onBackToTop,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.warmCream,
                    contentColor = colors.plumBlack,
                    border = BorderStroke(2.dp, colors.plumBlack),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("back_to_top_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Return to the chaos ↑",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToastBannerOverlay(
    toast: ToastNotification?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors
    AnimatedVisibility(
        visible = toast != null,
        enter = fadeIn() + scaleIn(spring(dampingRatio = 0.55f)) + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        if (toast != null) {
            val isDarkToast = !toast.isWarning
            val bg = if (isDarkToast) colors.plumBlack else colors.burntCoral
            val fg = if (isDarkToast) colors.warmCream else colors.plumBlack
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = bg,
                contentColor = fg,
                border = BorderStroke(2.2.dp, if (isDarkToast) colors.mustard else colors.plumBlack),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .padding(horizontal = 14.dp)
                    .rotate(toast.tiltDegrees)
                    .testTag("toast_banner")
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReactionSticker(face = toast.reaction, size = 38.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = toast.message,
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss toast",
                            tint = if (isDarkToast) colors.mustard else colors.plumBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DramaticLoadingBar(
    loadingState: LoadingOverlayState?,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors
    AnimatedVisibility(
        visible = loadingState != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (loadingState != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.plumBlack.copy(alpha = 0.56f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.mustard,
                    border = BorderStroke(2.6.dp, colors.plumBlack),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .rotate(-1.2f)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ReactionSticker(face = ReactionFace.CONFUSED, size = 50.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "PLEASE HOLD DRAMATICALLY",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.mochaBrown
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = loadingState.message,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.plumBlack,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { loadingState.progress },
                            color = colors.plumBlack,
                            trackColor = colors.warmCream,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${(loadingState.progress * 100).toInt()}% genuinely accurate progress",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.plumBlack
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DramaticPopupDialog(
    popup: DramaticPopup,
    onDismiss: (gaveUp: Boolean) -> Unit
) {
    val colors = StoreTheme.colors

    // Mix of dramatic DARK (Plum Black / Mocha) and VIBRANT (Burnt Coral / Mustard / Muted Teal / Olive) popups!
    val isDarkPopup = popup.tone == PastelTone.PEACH || popup.tone == PastelTone.LILAC || popup.tone == PastelTone.CORAL
    val popupBg: Color = when (popup.tone) {
        PastelTone.PEACH -> colors.plumBlack
        PastelTone.SKY_BLUE -> colors.burntCoral
        PastelTone.BUTTER_YELLOW -> colors.mustard
        PastelTone.LILAC -> colors.plumBlack
        PastelTone.MINT -> colors.mutedTeal
        PastelTone.PISTACHIO -> colors.oliveGreen
        PastelTone.CORAL -> colors.mochaBrown
    }
    val textColor = if (isDarkPopup) colors.warmCream else colors.plumBlack
    val primaryBtnBg = if (isDarkPopup) colors.burntCoral else colors.plumBlack
    val primaryBtnFg = if (isDarkPopup) colors.plumBlack else colors.warmCream
    val secondaryBtnBg = if (isDarkPopup) colors.mustard else colors.warmCream

    Dialog(onDismissRequest = { onDismiss(true) }) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = popupBg,
            border = BorderStroke(3.dp, if (isDarkPopup) colors.mustard else colors.plumBlack),
            modifier = Modifier
                .fillMaxWidth()
                .rotate(if (popup.id % 2L == 0L) 1.2f else -1.2f)
                .testTag("dramatic_popup")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (isDarkPopup) colors.plumElevated else colors.warmCream,
                    border = BorderStroke(1.6.dp, if (isDarkPopup) colors.mustard else colors.plumBlack)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (popup.isAutomatic) Icons.Rounded.NotificationsActive else Icons.Rounded.WarningAmber,
                            contentDescription = "Interruption alert",
                            tint = if (isDarkPopup) colors.mustard else colors.mochaBrown,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (popup.isAutomatic) "UNREQUESTED INTERRUPTION" else "DRAMATIC ALERT",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDarkPopup) colors.warmCream else colors.plumBlack
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                ReactionSticker(face = popup.reaction, size = 62.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = popup.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = popup.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    onClick = { onDismiss(false) },
                    shape = RoundedCornerShape(12.dp),
                    color = primaryBtnBg,
                    contentColor = primaryBtnFg,
                    border = BorderStroke(2.dp, if (isDarkPopup) colors.warmCream else colors.plumBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("dramatic_popup_continue")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = popup.dismissLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = { onDismiss(true) },
                    shape = RoundedCornerShape(12.dp),
                    color = secondaryBtnBg,
                    contentColor = colors.plumBlack,
                    border = BorderStroke(1.8.dp, colors.plumBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("dramatic_popup_dismiss")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = popup.secondaryLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun SecretUnlockedDialog(onDismiss: () -> Unit) {
    val colors = StoreTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.plumBlack,
            border = BorderStroke(3.dp, colors.mustard),
            modifier = Modifier
                .fillMaxWidth()
                .rotate(1f)
                .testTag("secret_dialog")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Secret unlocked",
                        tint = colors.mustard,
                        modifier = Modifier.size(32.dp)
                    )
                    ReactionSticker(face = ReactionFace.LAUGHING, size = 56.dp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "SECRET UNLOCKED",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedTeal
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Congratulations! You found something useful. We are disappointed.",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.warmCream,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Bonus tip: Use coupon REGRET100 in the bag for 100% imaginary savings.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.burntCoral,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.mustard,
                    contentColor = colors.plumBlack,
                    border = BorderStroke(2.dp, colors.warmCream),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("secret_dialog_close")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "Back to nonsense", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
