package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppliedCoupon
import com.example.model.CartItem
import com.example.model.CouponStatus
import com.example.model.ReactionFace
import com.example.ui.theme.HandwrittenNoteStyle
import com.example.ui.theme.StoreTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingBagSheet(
    cartItems: List<CartItem>,
    couponInput: String,
    couponStatus: CouponStatus,
    appliedCoupon: AppliedCoupon?,
    couponFeedback: String?,
    subtotal: Int,
    discountAmount: Int,
    finalTotal: Int,
    onDismiss: () -> Unit,
    onIncreaseQty: (String) -> Unit,
    onDecreaseQty: (String) -> Unit,
    onRemove: (String) -> Unit,
    onCouponInputChange: (String) -> Unit,
    onApplyCoupon: () -> Unit,
    onCheckout: () -> Unit
) {
    val colors = StoreTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val panelBounce = remember { Animatable(0.86f) }

    LaunchedEffect(Unit) {
        panelBounce.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 360f))
    }

    // Dark Plum Black dramatic Shopping Bag panel with Warm Cream typography and Coral/Mustard buttons!
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.plumBlack,
        contentColor = colors.warmCream,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { scaleY = panelBounce.value }
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ReactionSticker(
                        face = if (cartItems.isEmpty()) ReactionFace.DEADPAN else ReactionFace.SIDE_EYE,
                        size = 46.dp
                    )
                    Column {
                        Text(
                            text = "YOUR BAG",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.warmCream
                        )
                        Text(
                            text = "Questionable decisions: ${cartItems.sumOf { it.quantity }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.burntCoral
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_bag_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Escape your responsibilities",
                        tint = colors.warmCream
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mustard Shipping Strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.mustard,
                border = BorderStroke(1.6.dp, colors.warmCream),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalShipping,
                        contentDescription = null,
                        tint = colors.plumBlack,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Free imaginary shipping unlocked (₹0 forever).",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.plumBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (cartItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.plumElevated,
                    border = BorderStroke(2.dp, colors.mochaBrown),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ReactionSticker(face = ReactionFace.DRAMATIC_FAINTING, size = 60.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Surprisingly responsible.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.warmCream
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your bag is completely empty. You cannot checkout with dreams alone.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.warmCream.copy(alpha = 0.8f)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    cartItems.forEach { item ->
                        CartItemRow(
                            item = item,
                            onIncrease = { onIncreaseQty(item.product.id) },
                            onDecrease = { onDecreaseQty(item.product.id) },
                            onRemove = { onRemove(item.product.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "HAVE A SUSPICIOUS COUPON?",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mustard
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = couponInput,
                        onValueChange = onCouponInputChange,
                        placeholder = {
                            Text(
                                text = "REGRET100 / WHYNOT / NOREFUNDS",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.warmCream.copy(alpha = 0.55f)
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.mustard,
                            unfocusedBorderColor = colors.warmCream.copy(alpha = 0.45f),
                            focusedTextColor = colors.warmCream,
                            unfocusedTextColor = colors.warmCream,
                            focusedContainerColor = colors.plumElevated,
                            unfocusedContainerColor = colors.plumElevated
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("coupon_input")
                    )
                    Surface(
                        onClick = onApplyCoupon,
                        shape = RoundedCornerShape(12.dp),
                        color = colors.mustard,
                        contentColor = colors.plumBlack,
                        border = BorderStroke(2.dp, colors.warmCream),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("apply_coupon_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Apply",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                if (couponFeedback != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = couponFeedback,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (couponStatus == CouponStatus.APPLIED) colors.oliveGreen else colors.burntCoral
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = colors.warmCream.copy(alpha = 0.25f), thickness = 1.2.dp)
                Spacer(modifier = Modifier.height(10.dp))

                SummaryLine("Subtotal", "₹$subtotal", colors.warmCream)
                if (appliedCoupon != null && discountAmount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    SummaryLine(
                        "Discount (${appliedCoupon.code} · ${appliedCoupon.discountPercent}%)",
                        "-₹$discountAmount",
                        colors.oliveGreen
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                SummaryLine("Imaginary Shipping", "FREE", colors.mutedTeal)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pretend Total",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.warmCream
                    )
                    Text(
                        text = "₹$finalTotal",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                        color = colors.mustard
                    )
                }
                Text(
                    text = "(spoiler: payable at step 3 is literally ₹0)",
                    style = HandwrittenNoteStyle.copy(fontSize = 21.sp),
                    color = colors.burntCoral
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val canCheckout = cartItems.isNotEmpty()
            Surface(
                onClick = onCheckout,
                enabled = canCheckout,
                shape = RoundedCornerShape(14.dp),
                color = if (canCheckout) colors.burntCoral else colors.plumElevated,
                contentColor = if (canCheckout) colors.plumBlack else colors.warmCream.copy(alpha = 0.45f),
                border = BorderStroke(2.2.dp, if (canCheckout) colors.warmCream else colors.warmCream.copy(alpha = 0.2f)),
                shadowElevation = if (canCheckout) 4.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .rotate(if (canCheckout) -0.8f else 0f)
                    .testTag("checkout_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (canCheckout) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (canCheckout) "Enter the danger zone (Checkout)" else "Bag Empty — Cannot Checkout",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = StoreTheme.colors

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.plumElevated,
        border = BorderStroke(1.6.dp, colors.mochaBrown),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bag_item_${item.product.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = item.product.imageRes),
                    contentDescription = item.product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.warmCream)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.warmCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "₹${item.product.price} × ${item.quantity} = ₹${item.product.price * item.quantity}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mustard
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_${item.product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove ${item.product.name}",
                        tint = colors.burntCoral
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDecrease,
                    shape = RoundedCornerShape(10.dp),
                    color = colors.mutedTeal,
                    contentColor = colors.plumBlack,
                    border = BorderStroke(1.6.dp, colors.warmCream),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .rotate(-0.9f)
                        .testTag("decrease_${item.product.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Less regret",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Less regret", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.mustard),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.quantity.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.plumBlack
                    )
                }

                Surface(
                    onClick = onIncrease,
                    shape = RoundedCornerShape(10.dp),
                    color = colors.burntCoral,
                    contentColor = colors.plumBlack,
                    border = BorderStroke(1.6.dp, colors.warmCream),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .rotate(0.9f)
                        .testTag("increase_${item.product.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "More problems",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "More problems", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String, valueColor: Color) {
    val colors = StoreTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.warmCream.copy(alpha = 0.78f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}
