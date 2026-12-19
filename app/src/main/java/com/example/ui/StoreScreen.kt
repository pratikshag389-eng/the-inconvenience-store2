package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.CheckoutStep
import com.example.model.ReactionFace
import com.example.model.ToastCorner
import com.example.ui.components.AboutBadDecisionsSection
import com.example.ui.components.CheckoutChainDialog
import com.example.ui.components.ComicExplosionBurst
import com.example.ui.components.DramaticLoadingBar
import com.example.ui.components.DramaticPopupDialog
import com.example.ui.components.EditorialHeroSection
import com.example.ui.components.FilterSortBar
import com.example.ui.components.FinalReceiptDialog
import com.example.ui.components.ProductCard
import com.example.ui.components.ReactionSticker
import com.example.ui.components.RegretBotWidget
import com.example.ui.components.SecretUnlockedDialog
import com.example.ui.components.ShoppingBagSheet
import com.example.ui.components.StoreHeader
import com.example.ui.components.ToastBannerOverlay
import com.example.ui.theme.StoreTheme
import com.example.viewmodel.StoreViewModel

@Composable
fun StoreScreen(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = StoreTheme.colors
    val listState = rememberLazyListState()

    val displayedProducts = remember(
        state.products,
        state.sortOption,
        state.priceFilter,
        state.availabilityFilter,
        state.moodFilter,
        state.categoryFilter,
        state.shuffleSeed
    ) {
        viewModel.filteredAndSortedProducts(state)
    }

    BackHandler(
        enabled = state.isMascotPanelOpen ||
            state.isBagOpen ||
            state.checkoutStep !is CheckoutStep.Closed ||
            state.dramaticPopup != null ||
            state.showSecretDialog
    ) {
        when {
            state.showSecretDialog -> viewModel.dismissSecretDialog()
            state.dramaticPopup != null -> viewModel.dismissDramaticPopup(gaveUp = true)
            state.checkoutStep !is CheckoutStep.Closed -> viewModel.cancelCheckout()
            state.isBagOpen -> viewModel.toggleBag(false)
            state.isMascotPanelOpen -> viewModel.toggleMascotPanel()
        }
    }

    LaunchedEffect(state.scrollTargetEvent) {
        val target = state.scrollTargetEvent?.second ?: return@LaunchedEffect
        val index = when (target) {
            "Home" -> 0
            "Products" -> 1
            "About Our Bad Decisions" -> 4
            else -> 0
        }
        val safeIndex = index.coerceAtMost((listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
        listState.animateScrollToItem(safeIndex)
        viewModel.clearScrollTarget()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.vanillaCream)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            StoreHeader(
                bagCount = state.totalItemCount,
                rageMeter = state.rageMeter,
                rageTier = state.rageTier,
                activeReaction = state.activeReaction,
                secondsToNextPopup = state.secondsToNextPopup,
                logoTapCount = state.logoTapCount,
                activeNavSection = state.activeNavSection,
                onLogoTap = viewModel::onLogoTap,
                onNavSelect = viewModel::onNavSelect,
                onOpenBag = { viewModel.toggleBag(true) },
                onTriggerPopupNow = viewModel::triggerAutomaticPopupNow
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val columns = when {
                    maxWidth >= 920.dp -> 3
                    maxWidth >= 600.dp -> 2
                    else -> 1
                }
                val productRows = remember(displayedProducts, columns) {
                    displayedProducts.chunked(columns)
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 18.dp,
                        bottom = 120.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Item 0: Maximalist Hero Collage
                    item(key = "hero") {
                        EditorialHeroSection(
                            onExploreClick = { viewModel.onNavSelect("Products") },
                            secretUnlocked = state.secretUnlocked,
                            activeReaction = state.activeReaction,
                            modifier = Modifier.widthIn(max = 1040.dp)
                        )
                    }

                    // Item 1: Section Heading + Confused Filter & Sort Panel
                    item(key = "controls") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 1040.dp)
                        ) {
                            Text(
                                text = "CURATED INCONVENIENCES",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.tomatoRed
                            )
                            Text(
                                text = "6 Objects You Didn't Need",
                                style = MaterialTheme.typography.displayMedium,
                                color = colors.midnightPlum
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            FilterSortBar(
                                sortOption = state.sortOption,
                                priceFilter = state.priceFilter,
                                availabilityFilter = state.availabilityFilter,
                                moodFilter = state.moodFilter,
                                categoryFilter = state.categoryFilter,
                                visibleCount = displayedProducts.size,
                                confusionPulse = state.filterConfusionPulse,
                                dropdownFlipRight = state.dropdownFlipRight,
                                onSelectSort = viewModel::selectSort,
                                onSelectPrice = viewModel::selectPriceFilter,
                                onSelectAvailability = viewModel::selectAvailabilityFilter,
                                onSelectMood = viewModel::selectMoodFilter,
                                onSelectCategory = viewModel::selectCategoryFilter,
                                onResetFilters = viewModel::resetFilters
                            )
                        }
                    }

                    // Item 2: Colorful Asymmetrical Product Grid
                    if (displayedProducts.isEmpty()) {
                        item(key = "empty_products") {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = colors.butterWash,
                                border = BorderStroke(2.5.dp, colors.espresso),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    ReactionSticker(face = ReactionFace.CONFUSED, size = 60.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Congratulations, you filtered out everything.",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = colors.midnightPlum,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Even our imaginary warehouse is empty for that combination.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.mutedEspresso,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Surface(
                                        onClick = viewModel::resetFilters,
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.mintTeal,
                                        contentColor = colors.espresso,
                                        border = BorderStroke(2.dp, colors.espresso),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("empty_reset_filters")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 22.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Reset my bad filters",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            count = productRows.size,
                            key = { rowIndex -> "row_${productRows[rowIndex].joinToString("_") { it.id }}" }
                        ) { rowIndex ->
                            val rowProducts = productRows[rowIndex]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 1040.dp),
                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                rowProducts.forEach { product ->
                                    val qty = state.cartItems.find { it.product.id == product.id }?.quantity ?: 0
                                    ProductCard(
                                        product = product,
                                        buttonStage = state.productButtonStage[product.id] ?: 0,
                                        shakeTrigger = state.productShakeCounter[product.id] ?: 0,
                                        isAdding = state.addingProductId == product.id,
                                        quantityInBag = qty,
                                        onActionClick = { viewModel.onProductButtonClicked(product) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowProducts.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    item(key = "about_divider") {
                        Text(
                            text = "✦ END OF QUESTIONABLE MERCHANDISE ✦",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = colors.mutedEspresso
                        )
                    }

                    item(key = "about") {
                        AboutBadDecisionsSection(
                            onBackToTop = { viewModel.onNavSelect("Home") },
                            modifier = Modifier.widthIn(max = 1040.dp)
                        )
                    }

                    item(key = "footer") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(top = 8.dp)
                        ) {
                            Text(
                                text = "THE INCONVENIENCE STORE™ · BUG_02 WORST_UI",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.espresso
                            )
                            Text(
                                text = "No payments collected. No feelings spared. Fictional demo only.",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedEspresso
                            )
                        }
                    }
                }
            }
        }

        // Contextual Floating Mascot: REGRET BOT
        RegretBotWidget(
            mood = state.mascotMood,
            bubbleText = state.mascotBubble,
            isPanelOpen = state.isMascotPanelOpen,
            messages = state.mascotMessages,
            onTogglePanel = viewModel::toggleMascotPanel,
            onAskPrompt = viewModel::askMascot,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 16.dp)
        )

        // Popping Comic Starburst Explosion + Reaction Sticker Overlay
        ComicExplosionBurst(
            burst = state.comicBurst,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 60.dp)
        )

        // Unexpected Corner Toast Banner!
        val toastAlignment = when (state.toast?.corner) {
            ToastCorner.TOP_START -> Alignment.TopStart
            ToastCorner.TOP_END -> Alignment.TopEnd
            ToastCorner.BOTTOM_START -> Alignment.BottomStart
            else -> Alignment.TopCenter
        }
        ToastBannerOverlay(
            toast = state.toast,
            onDismiss = viewModel::dismissToast,
            modifier = Modifier
                .align(toastAlignment)
                .then(
                    if (toastAlignment == Alignment.BottomStart) {
                        Modifier
                            .navigationBarsPadding()
                            .padding(bottom = 86.dp)
                    } else {
                        Modifier
                            .statusBarsPadding()
                            .padding(top = 56.dp)
                    }
                )
        )

        DramaticLoadingBar(
            loadingState = state.loadingState,
            modifier = Modifier.align(Alignment.Center)
        )

        if (state.isBagOpen) {
            ShoppingBagSheet(
                cartItems = state.cartItems,
                couponInput = state.couponInput,
                couponStatus = state.couponStatus,
                appliedCoupon = state.appliedCoupon,
                couponFeedback = state.couponFeedback,
                subtotal = state.subtotal,
                discountAmount = state.discountAmount,
                finalTotal = state.discountedTotal,
                onDismiss = { viewModel.toggleBag(false) },
                onIncreaseQty = viewModel::increaseQuantity,
                onDecreaseQty = viewModel::decreaseQuantity,
                onRemove = viewModel::removeFromBag,
                onCouponInputChange = viewModel::updateCouponInput,
                onApplyCoupon = viewModel::applyCoupon,
                onCheckout = viewModel::startCheckout
            )
        }

        CheckoutChainDialog(
            step = state.checkoutStep,
            cartItems = state.cartItems,
            subtotal = state.subtotal,
            discountAmount = state.discountAmount,
            discountedTotal = state.discountedTotal,
            couponCode = state.appliedCoupon?.code,
            step1Swapped = state.step1ButtonsSwapped,
            step1ConfirmLabel = state.step1ConfirmLabel,
            step1CancelLabel = state.step1CancelLabel,
            customerName = state.customerName,
            customerEmail = state.customerEmail,
            checkboxChecked = state.emotionalCheckboxChecked,
            step2Error = state.step2ValidationError,
            onStep1Confirm = viewModel::onStep1Confirm,
            onStep1Cancel = viewModel::onStep1Cancel,
            onNameChange = viewModel::updateCustomerName,
            onEmailChange = viewModel::updateCustomerEmail,
            onCheckboxToggle = viewModel::toggleEmotionalCheckbox,
            onStep2Confirm = viewModel::onStep2Confirm,
            onCancelAll = viewModel::cancelCheckout,
            onPlaceOrder = viewModel::placeFinalFakeOrder
        )

        state.receipt?.let { receipt ->
            FinalReceiptDialog(
                receipt = receipt,
                onResetStore = viewModel::resetEntireStore
            )
        }

        state.dramaticPopup?.let { popup ->
            DramaticPopupDialog(
                popup = popup,
                onDismiss = viewModel::dismissDramaticPopup
            )
        }

        if (state.showSecretDialog) {
            SecretUnlockedDialog(onDismiss = viewModel::dismissSecretDialog)
        }
    }
}
