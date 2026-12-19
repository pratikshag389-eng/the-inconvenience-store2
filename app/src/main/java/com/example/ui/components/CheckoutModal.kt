package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CartItem
import com.example.model.CheckoutStep
import com.example.model.ReactionFace
import com.example.model.Receipt
import com.example.ui.theme.HandwrittenNoteStyle
import com.example.ui.theme.StoreTheme

@Composable
fun CheckoutChainDialog(
    step: CheckoutStep,
    cartItems: List<CartItem>,
    subtotal: Int,
    discountAmount: Int,
    discountedTotal: Int,
    couponCode: String?,
    step1Swapped: Boolean,
    step1ConfirmLabel: String,
    step1CancelLabel: String,
    customerName: String,
    customerEmail: String,
    checkboxChecked: Boolean,
    step2Error: String?,
    onStep1Confirm: () -> Unit,
    onStep1Cancel: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onCheckboxToggle: (Boolean) -> Unit,
    onStep2Confirm: () -> Unit,
    onCancelAll: () -> Unit,
    onPlaceOrder: () -> Unit
) {
    if (step is CheckoutStep.Closed) return
    val colors = StoreTheme.colors

    val stepNumber = when (step) {
        CheckoutStep.Step1Confirm -> 1
        CheckoutStep.Step2EmotionalCheck -> 2
        CheckoutStep.Step3FinalDecision -> 3
        CheckoutStep.Closed -> 0
    }

    // Alternating Dark -> Light -> Dark across the 3 steps!
    val isDarkStep = stepNumber == 1 || stepNumber == 3
    val modalBg = if (isDarkStep) colors.plumBlack else colors.warmCream
    val headerBg = when (stepNumber) {
        1 -> colors.mochaBrown
        2 -> colors.dustyLilac
        else -> colors.burntCoral
    }
    val headerText = if (stepNumber == 1) colors.warmCream else colors.plumBlack
    val bodyInk = if (isDarkStep) colors.warmCream else colors.plumBlack
    val mutedInk = if (isDarkStep) colors.warmCream.copy(alpha = 0.78f) else colors.mochaBrown
    val borderColor = if (isDarkStep) colors.mustard else colors.plumBlack

    val stepSticker = when (stepNumber) {
        1 -> ReactionFace.SHOCKED
        2 -> ReactionFace.SIDE_EYE
        else -> ReactionFace.DRAMATIC_FAINTING
    }

    Dialog(
        onDismissRequest = onCancelAll,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = modalBg,
            border = BorderStroke(3.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .rotate(if (stepNumber == 2) 0.6f else -0.6f)
                .testTag("checkout_modal_step_$stepNumber")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReactionSticker(face = stepSticker, size = 40.dp)
                        Column {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.mustard,
                                border = BorderStroke(1.5.dp, colors.plumBlack)
                            ) {
                                Text(
                                    text = "STEP $stepNumber / 3",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = colors.plumBlack,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = when (stepNumber) {
                                    1 -> "Confirm Decisions"
                                    2 -> "Emotional Verification"
                                    else -> "Final Ultimatum"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = headerText
                            )
                        }
                    }
                    IconButton(onClick = onCancelAll) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close checkout",
                            tint = headerText
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 530.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    when (step) {
                        CheckoutStep.Step1Confirm -> {
                            Text(
                                text = "WAIT. YOU WANT TO BUY THESE?",
                                style = MaterialTheme.typography.headlineLarge,
                                color = bodyInk
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Staring at this list might save you from yourself.",
                                style = HandwrittenNoteStyle,
                                color = colors.mustard
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            CheckoutItemSummary(cartItems, subtotal, discountAmount, couponCode, isDark = true)

                            Spacer(modifier = Modifier.height(18.dp))

                            val confirmBtn: @Composable (Modifier) -> Unit = { mod ->
                                Surface(
                                    onClick = onStep1Confirm,
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.mustard,
                                    contentColor = colors.plumBlack,
                                    border = BorderStroke(2.2.dp, colors.warmCream),
                                    modifier = mod
                                        .height(54.dp)
                                        .rotate(-1.2f)
                                        .testTag("checkout_step1_confirm")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = step1ConfirmLabel, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                            val cancelBtn: @Composable (Modifier) -> Unit = { mod ->
                                Surface(
                                    onClick = onStep1Cancel,
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.burntCoral,
                                    contentColor = colors.plumBlack,
                                    border = BorderStroke(2.dp, colors.warmCream),
                                    modifier = mod
                                        .height(54.dp)
                                        .rotate(1.4f)
                                        .testTag("checkout_step1_cancel")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = step1CancelLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (step1Swapped) {
                                    cancelBtn(Modifier.weight(1f))
                                    confirmBtn(Modifier.weight(1f))
                                } else {
                                    confirmBtn(Modifier.weight(1f))
                                    cancelBtn(Modifier.weight(1f))
                                }
                            }
                        }

                        CheckoutStep.Step2EmotionalCheck -> {
                            Text(
                                text = "ARE YOU ABSOLUTELY, RIDICULOUSLY SURE?",
                                style = MaterialTheme.typography.headlineLarge,
                                color = bodyInk
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Fill this tiny form so we know who to blame. Notice we swapped the buttons below just to keep you awake.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = mutedInk
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = customerName,
                                onValueChange = onNameChange,
                                label = { Text("Your Name (required for blame)") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.plumBlack,
                                    unfocusedBorderColor = colors.mochaBrown,
                                    focusedContainerColor = colors.softPaper,
                                    unfocusedContainerColor = colors.softPaper
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_name_input")
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = customerEmail,
                                onValueChange = onEmailChange,
                                label = { Text("Optional Email (too lazy to spam)") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.plumBlack,
                                    unfocusedBorderColor = colors.mochaBrown,
                                    focusedContainerColor = colors.softPaper,
                                    unfocusedContainerColor = colors.softPaper
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_email_input")
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.oliveGreen.copy(alpha = 0.45f),
                                border = BorderStroke(1.8.dp, colors.plumBlack),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCheckboxToggle(!checkboxChecked) }
                                    .testTag("checkout_confession_checkbox")
                            ) {
                                Row(
                                    modifier = Modifier.padding(end = 12.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checkboxChecked,
                                        onCheckedChange = onCheckboxToggle,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = colors.plumBlack,
                                            uncheckedColor = colors.plumBlack
                                        )
                                    )
                                    Text(
                                        text = "I understand that I am buying things I probably don't need.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.plumBlack
                                    )
                                }
                            }

                            if (step2Error != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.plumBlack,
                                    border = BorderStroke(1.8.dp, colors.burntCoral),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WarningAmber,
                                            contentDescription = null,
                                            tint = colors.mustard,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = step2Error,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.warmCream
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    onClick = onCancelAll,
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.burntCoral,
                                    contentColor = colors.plumBlack,
                                    border = BorderStroke(2.dp, colors.plumBlack),
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .height(54.dp)
                                        .rotate(-1.2f)
                                        .testTag("checkout_step2_cancel")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "Giving up?", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                Surface(
                                    onClick = onStep2Confirm,
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.mutedTeal,
                                    contentColor = colors.plumBlack,
                                    border = BorderStroke(2.2.dp, colors.plumBlack),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(54.dp)
                                        .rotate(1.2f)
                                        .testTag("checkout_step2_confirm")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "Continue if you must", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }

                        CheckoutStep.Step3FinalDecision -> {
                            Text(
                                text = "THERE IS NO TURNING BACK. (Actually, there is.)",
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.mustard
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "No payment gateway. No cards. Just pure ceremonial commitment to ₹0.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = mutedInk
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            CheckoutItemSummary(cartItems, subtotal, discountAmount, couponCode, isDark = true)

                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.mutedTeal,
                                border = BorderStroke(2.2.dp, colors.warmCream),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "ORIGINAL TOTAL: ₹$discountedTotal",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.plumBlack.copy(alpha = 0.78f)
                                        )
                                        Text(
                                            text = "ACTUAL PAYABLE AMOUNT",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.plumBlack
                                        )
                                    }
                                    Text(
                                        text = "₹0",
                                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                                        color = colors.plumBlack
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    onClick = onPlaceOrder,
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.burntCoral,
                                    contentColor = colors.plumBlack,
                                    border = BorderStroke(2.4.dp, colors.warmCream),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .rotate(-1.2f)
                                        .testTag("place_order_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Place My Extremely Unnecessary Order",
                                            style = MaterialTheme.typography.labelLarge,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onCancelAll,
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.mustard,
                                    contentColor = colors.plumBlack,
                                    border = BorderStroke(2.dp, colors.warmCream),
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .align(Alignment.End)
                                        .height(50.dp)
                                        .rotate(1.4f)
                                        .testTag("cancel_everything_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "Cancel Everything", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }

                        CheckoutStep.Closed -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutItemSummary(
    items: List<CartItem>,
    subtotal: Int,
    discountAmount: Int,
    couponCode: String?,
    isDark: Boolean
) {
    val colors = StoreTheme.colors
    val cardColor = if (isDark) colors.plumElevated else colors.softPaper
    val textColor = if (isDark) colors.warmCream else colors.plumBlack
    val priceColor = if (isDark) colors.mustard else colors.mochaBrown

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardColor,
        border = BorderStroke(1.6.dp, if (isDark) colors.mochaBrown else colors.plumBlack),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.quantity}× ${item.product.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "₹${item.product.price * item.quantity}",
                        style = MaterialTheme.typography.labelMedium,
                        color = priceColor
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = textColor.copy(alpha = 0.2f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Subtotal", style = MaterialTheme.typography.labelMedium, color = textColor)
                Text(text = "₹$subtotal", style = MaterialTheme.typography.labelMedium, color = textColor)
            }
            if (discountAmount > 0 && couponCode != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Coupon $couponCode", style = MaterialTheme.typography.labelSmall, color = colors.oliveGreen)
                    Text(text = "-₹$discountAmount", style = MaterialTheme.typography.labelSmall, color = colors.oliveGreen)
                }
            }
        }
    }
}

@Composable
fun FinalReceiptDialog(
    receipt: Receipt,
    onResetStore: () -> Unit
) {
    val colors = StoreTheme.colors

    Dialog(
        onDismissRequest = onResetStore,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .heightIn(max = 650.dp)
                .verticalScroll(rememberScrollState())
                .testTag("final_receipt_dialog"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = colors.warmCream,
                border = BorderStroke(2.6.dp, colors.plumBlack),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ReactionSticker(face = ReactionFace.CELEBRATION, size = 54.dp, modifier = Modifier.rotate(-8f))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Fake order complete",
                            tint = colors.mutedTeal,
                            modifier = Modifier.size(40.dp)
                        )
                        ReactionSticker(face = ReactionFace.EVIL_GRIN, size = 48.dp, modifier = Modifier.rotate(8f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "THE INCONVENIENCE STORE™",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = colors.mochaBrown
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CONGRATULATIONS. YOU HAVE BOUGHT ABSOLUTELY NOTHING.",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.plumBlack,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.oliveGreen,
                        border = BorderStroke(2.dp, colors.plumBlack),
                        modifier = Modifier.rotate(-4f)
                    ) {
                        Text(
                            text = "STATUS: ${receipt.status.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.plumBlack,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = colors.plumBlack.copy(alpha = 0.35f), thickness = 1.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    ReceiptMetaRow("ORDER ID", receipt.orderId)
                    ReceiptMetaRow("CUSTOMER", receipt.customerName)
                    ReceiptMetaRow("EMAIL", receipt.customerEmail)

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = colors.plumBlack.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(10.dp))

                    receipt.items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.quantity}× ${item.product.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.plumBlack,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "₹${item.product.price * item.quantity}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.plumBlack
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = colors.plumBlack.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(10.dp))

                    ReceiptMetaRow("ORIGINAL SUBTOTAL", "₹${receipt.originalSubtotal}")
                    if (receipt.couponCode != null && receipt.discountAmount > 0) {
                        ReceiptMetaRow("COUPON (${receipt.couponCode})", "-₹${receipt.discountAmount}")
                    }
                    ReceiptMetaRow("DELIVERY FEE", "₹0 (FOREVER)")

                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.plumBlack,
                        border = BorderStroke(2.2.dp, colors.mochaBrown),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FINAL PAYABLE",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.burntCoral
                            )
                            Text(
                                text = "₹0",
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                                color = colors.mustard
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "\"${receipt.closingMessage}\"",
                        style = HandwrittenNoteStyle.copy(fontSize = 23.sp),
                        color = colors.mochaBrown,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        onClick = onResetStore,
                        shape = RoundedCornerShape(12.dp),
                        color = colors.mutedTeal,
                        contentColor = colors.plumBlack,
                        border = BorderStroke(2.2.dp, colors.plumBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("reset_store_button")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset Store",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "RESET STORE", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val toothCount = 22
                val toothW = size.width / toothCount
                val path = Path().apply {
                    moveTo(0f, 0f)
                    for (i in 0 until toothCount) {
                        lineTo(i * toothW + toothW / 2f, size.height)
                        lineTo((i + 1) * toothW, 0f)
                    }
                    close()
                }
                drawPath(path = path, color = colors.warmCream)
            }
        }
    }
}

@Composable
private fun ReceiptMetaRow(label: String, value: String) {
    val colors = StoreTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.mochaBrown)
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.plumBlack
        )
    }
}
