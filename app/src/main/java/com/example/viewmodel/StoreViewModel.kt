package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AutomaticInterruptionEngine
import com.example.data.PersistedStoreSnapshot
import com.example.data.StoreCatalog
import com.example.data.StorePersistence
import com.example.model.AvailabilityFilter
import com.example.model.CartItem
import com.example.model.CategoryFilter
import com.example.model.CheckoutStep
import com.example.model.ComicBurstEvent
import com.example.model.CouponStatus
import com.example.model.LoadingOverlayState
import com.example.model.MascotMessage
import com.example.model.MascotMood
import com.example.model.MoodTag
import com.example.model.PriceFilter
import com.example.model.Product
import com.example.model.ReactionFace
import com.example.model.Receipt
import com.example.model.SortOption
import com.example.model.StoreUiState
import com.example.model.ToastCorner
import com.example.model.ToastNotification
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class StoreViewModel(
    private val persistence: StorePersistence
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var burstJob: Job? = null
    private var interruptionJob: Job? = null
    private var eventCounter = 1L

    init {
        startAutomaticInterruptionEngine()
    }

    private fun startAutomaticInterruptionEngine() {
        interruptionJob?.cancel()
        interruptionJob = viewModelScope.launch {
            var remainingSeconds = (AutomaticInterruptionEngine.FIRST_DELAY_MS / 1000L).toInt()
            _uiState.update { it.copy(secondsToNextPopup = remainingSeconds) }
            while (true) {
                delay(1_000L)
                val s = _uiState.value
                val canInterrupt = s.dramaticPopup == null &&
                    !s.showSecretDialog &&
                    s.receipt == null &&
                    s.checkoutStep is CheckoutStep.Closed &&
                    s.loadingState == null &&
                    !s.isBagOpen

                if (!canInterrupt) continue

                remainingSeconds -= 1
                if (remainingSeconds <= 0) {
                    fireAutomaticPopup()
                    remainingSeconds = Random.nextInt(
                        (AutomaticInterruptionEngine.REPEAT_MIN_MS / 1000L).toInt(),
                        (AutomaticInterruptionEngine.REPEAT_MAX_MS / 1000L).toInt() + 1
                    )
                }
                _uiState.update { it.copy(secondsToNextPopup = remainingSeconds) }
            }
        }
    }

    private fun fireAutomaticPopup() {
        val state = _uiState.value
        val popup = AutomaticInterruptionEngine.buildPopup(nextId(), state.autoPopupIndex)
        _uiState.update {
            it.copy(
                dramaticPopup = popup,
                autoPopupIndex = it.autoPopupIndex + 1,
                autoPopupsTriggered = it.autoPopupsTriggered + 1,
                rageMeter = (it.rageMeter + 5).coerceAtMost(100),
                activeReaction = popup.reaction,
                mascotMood = MascotMood.SHOCKED,
                mascotBubble = "Oops, unrequested interruption!"
            )
        }
        addBotLine("Auto-popup triggered: \"${popup.title}\"")
        persistCurrentState()
    }

    fun triggerAutomaticPopupNow() {
        if (_uiState.value.dramaticPopup != null) return
        fireAutomaticPopup()
    }

    private fun initialState(): StoreUiState {
        val saved = persistence.load()
        val restoredCart = saved.cartQuantities.mapNotNull { (id, qty) ->
            StoreCatalog.products.find { it.id == id }?.let { CartItem(it, qty) }
        }
        val restoredCoupon = saved.appliedCouponCode?.let { StoreCatalog.validCoupons[it] }
        return StoreUiState(
            products = StoreCatalog.products,
            cartItems = restoredCart,
            appliedCoupon = restoredCoupon,
            couponInput = restoredCoupon?.code ?: "",
            couponStatus = if (restoredCoupon != null) CouponStatus.APPLIED else CouponStatus.NONE,
            couponFeedback = restoredCoupon?.message,
            rageMeter = saved.rageMeter,
            activeReaction = ReactionFace.SIDE_EYE,
            secretUnlocked = saved.secretUnlocked,
            mascotMessages = listOf(
                MascotMessage(
                    id = nextId(),
                    senderIsBot = true,
                    text = "Oh. Another customer. Welcome to bad decisions in high definition."
                )
            )
        )
    }

    private fun nextId(): Long = eventCounter++

    private fun fireBurst(word: String, reaction: ReactionFace, productId: String? = null) {
        burstJob?.cancel()
        val event = ComicBurstEvent(
            id = nextId(),
            word = word,
            reaction = reaction,
            productId = productId
        )
        _uiState.update {
            it.copy(
                activeReaction = reaction,
                reactionTriggerId = nextId(),
                comicBurst = event
            )
        }
        burstJob = viewModelScope.launch {
            delay(850)
            _uiState.update { current ->
                if (current.comicBurst?.id == event.id) current.copy(comicBurst = null) else current
            }
        }
    }

    private fun bumpShake(productId: String) {
        _uiState.update { state ->
            val current = state.productShakeCounter[productId] ?: 0
            state.copy(
                productShakeCounter = state.productShakeCounter + (productId to (current + 1))
            )
        }
    }

    private fun persistCurrentState() {
        val state = _uiState.value
        persistence.save(
            PersistedStoreSnapshot(
                cartQuantities = state.cartItems.associate { it.product.id to it.quantity },
                appliedCouponCode = state.appliedCoupon?.code,
                rageMeter = state.rageMeter,
                secretUnlocked = state.secretUnlocked
            )
        )
    }

    fun filteredAndSortedProducts(state: StoreUiState): List<Product> {
        val filtered = state.products.filter { product ->
            val priceOk = when (state.priceFilter) {
                PriceFilter.ALL -> true
                PriceFilter.MILD_REGRET -> product.price < 399
                PriceFilter.SERIOUS_COMMITMENT -> product.price in 399..599
                PriceFilter.FINANCIAL_DRAMA -> product.price > 599
            }
            val moodOk = state.moodFilter == MoodTag.ALL || product.mood == state.moodFilter
            val catOk = state.categoryFilter == CategoryFilter.ALL || product.category == state.categoryFilter
            val availOk = when (state.availabilityFilter) {
                AvailabilityFilter.PROBABLY -> true
                AvailabilityFilter.EMOTIONALLY -> product.availability == AvailabilityFilter.EMOTIONALLY
                AvailabilityFilter.MAYBE_TOMORROW -> product.availability == AvailabilityFilter.MAYBE_TOMORROW ||
                    product.availability == AvailabilityFilter.PROBABLY
            }
            priceOk && moodOk && catOk && availOk
        }

        return when (state.sortOption) {
            SortOption.LEAST_POPULAR -> filtered.sortedByDescending { it.popularityRank }
            SortOption.MOST_CONFUSING -> filtered.sortedByDescending { it.confusionScore }
            SortOption.REGRET_INDEX -> filtered.sortedByDescending { it.regretScore }
            SortOption.REVERSE_ALPHA -> filtered.sortedByDescending { it.name }
            SortOption.RANDOM_DAMAGE -> filtered.shuffled(Random(state.shuffleSeed))
        }
    }

    fun onNavSelect(section: String) {
        _uiState.update {
            it.copy(
                activeNavSection = section,
                scrollTargetEvent = nextId() to section,
                activeReaction = if (section == "About Our Bad Decisions") ReactionFace.DEADPAN else ReactionFace.SIDE_EYE
            )
        }
        if (section == "About Our Bad Decisions") {
            addBotLine("Ah, reading our manifesto. Respectable procrastination.")
            showToast("Scrolling to our questionable origins...", reaction = ReactionFace.DEADPAN, corner = ToastCorner.TOP_END)
        }
    }

    fun onLogoTap() {
        val current = _uiState.value
        val nextTap = current.logoTapCount + 1
        if (nextTap >= 5) {
            _uiState.update {
                it.copy(
                    logoTapCount = 0,
                    secretUnlocked = true,
                    showSecretDialog = true,
                    mascotMood = MascotMood.SHOCKED,
                    mascotBubble = "Hey! Stop poking the logo!"
                )
            }
            fireBurst("BINGO!", ReactionFace.LAUGHING)
            addBotLine("Congratulations! You found the secret Easter egg. We are disappointed.")
            persistCurrentState()
        } else {
            val remaining = 5 - nextTap
            _uiState.update {
                it.copy(
                    logoTapCount = nextTap,
                    rageMeter = (it.rageMeter + 2).coerceAtMost(100),
                    activeReaction = ReactionFace.CONFUSED
                )
            }
            if (nextTap >= 3) {
                fireBurst("STOP!", ReactionFace.SIDE_EYE)
                showToast(
                    "Why are you tapping our logo? ($remaining more? No, stop.)",
                    reaction = ReactionFace.CONFUSED,
                    corner = ToastCorner.TOP_START
                )
            }
            persistCurrentState()
        }
    }

    fun dismissSecretDialog() {
        _uiState.update { it.copy(showSecretDialog = false) }
    }

    private fun triggerFilterConfusion(toastMsg: String) {
        _uiState.update {
            it.copy(
                filterConfusionPulse = it.filterConfusionPulse + 1,
                dropdownFlipRight = !it.dropdownFlipRight,
                rageMeter = (it.rageMeter + 3).coerceAtMost(100),
                mascotMood = MascotMood.SMUG,
                mascotBubble = "Filters are emotionally confused."
            )
        }
        fireBurst("HUH?!", ReactionFace.CONFUSED)
        showToast(toastMsg, reaction = ReactionFace.CONFUSED)
        persistCurrentState()
    }

    fun selectSort(option: SortOption) {
        _uiState.update {
            it.copy(
                sortOption = option,
                shuffleSeed = it.shuffleSeed + 17
            )
        }
        triggerFilterConfusion("Sorted by ${option.label}. Still unhelpful.")
    }

    fun selectPriceFilter(filter: PriceFilter) {
        _uiState.update { it.copy(priceFilter = filter) }
        triggerFilterConfusion("Price filter confusedly updated.")
    }

    fun selectAvailabilityFilter(filter: AvailabilityFilter) {
        _uiState.update { it.copy(availabilityFilter = filter) }
        triggerFilterConfusion("Availability now: '${filter.label}'. Allegedly.")
    }

    fun selectMoodFilter(filter: MoodTag) {
        _uiState.update { it.copy(moodFilter = filter) }
        triggerFilterConfusion("Mood set to ${filter.label}. Relatable.")
    }

    fun selectCategoryFilter(filter: CategoryFilter) {
        _uiState.update { it.copy(categoryFilter = filter) }
        triggerFilterConfusion("Filtering ${filter.label}...")
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                priceFilter = PriceFilter.ALL,
                availabilityFilter = AvailabilityFilter.PROBABLY,
                moodFilter = MoodTag.ALL,
                categoryFilter = CategoryFilter.ALL,
                sortOption = SortOption.LEAST_POPULAR,
                filterConfusionPulse = it.filterConfusionPulse + 1
            )
        }
        fireBurst("PHEW!", ReactionFace.LAUGHING)
        showToast("Filters reset. Starting fresh with fresh bad decisions.", reaction = ReactionFace.LAUGHING)
    }

    fun onProductButtonClicked(product: Product) {
        val currentState = _uiState.value
        if (currentState.addingProductId != null) return

        bumpShake(product.id)
        val stage = currentState.productButtonStage[product.id] ?: 0
        when (stage) {
            0 -> {
                _uiState.update {
                    it.copy(
                        productButtonStage = it.productButtonStage + (product.id to 1),
                        mascotMood = MascotMood.JUDGEMENTAL,
                        mascotBubble = "Whoa, eyeing ${product.name.substringBefore(" ")}?"
                    )
                }
                fireBurst("WHOA!", ReactionFace.SIDE_EYE, product.id)
            }
            1 -> {
                _uiState.update {
                    it.copy(
                        productButtonStage = it.productButtonStage + (product.id to 2),
                        rageMeter = (it.rageMeter + 4).coerceAtMost(100),
                        mascotMood = MascotMood.SHOCKED,
                        mascotBubble = "One more click and I'm telling management."
                    )
                }
                fireBurst("BOLD!", ReactionFace.EVIL_GRIN, product.id)
                persistCurrentState()
            }
            else -> {
                actuallyAddProduct(product)
            }
        }
    }

    private fun actuallyAddProduct(product: Product) {
        viewModelScope.launch {
            val loadingMsg = StoreCatalog.loadingMessages.random()
            _uiState.update {
                it.copy(
                    addingProductId = product.id,
                    loadingState = LoadingOverlayState(loadingMsg, 0.25f)
                )
            }
            delay(210)
            _uiState.update { it.copy(loadingState = LoadingOverlayState(loadingMsg, 0.72f)) }
            delay(220)
            _uiState.update { it.copy(loadingState = LoadingOverlayState(loadingMsg, 1.0f)) }
            delay(130)

            var shouldTriggerPopup = false
            var newTotalItems = 0
            _uiState.update { state ->
                val existing = state.cartItems.find { it.product.id == product.id }
                val updatedCart = if (existing != null) {
                    state.cartItems.map {
                        if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
                    }
                } else {
                    state.cartItems + CartItem(product, 1)
                }
                newTotalItems = updatedCart.sumOf { it.quantity }
                val botComment = if (newTotalItems > 3) {
                    "Budget? Never heard of her?"
                } else {
                    product.mascotComment
                }
                shouldTriggerPopup = (newTotalItems == 2 || newTotalItems == 4) && state.popupShownCount < 2
                state.copy(
                    cartItems = updatedCart,
                    addingProductId = null,
                    loadingState = null,
                    productButtonStage = state.productButtonStage - product.id,
                    rageMeter = (state.rageMeter + 9).coerceAtMost(100),
                    mascotMood = if (newTotalItems > 3) MascotMood.SHOCKED else MascotMood.JUDGEMENTAL,
                    mascotBubble = botComment
                )
            }

            val reaction = when {
                newTotalItems >= 3 -> ReactionFace.CRYING
                newTotalItems == 2 -> ReactionFace.EVIL_GRIN
                else -> ReactionFace.SHOCKED
            }
            val word = when {
                newTotalItems >= 3 -> "YIKES!"
                newTotalItems == 2 -> "CHAOS!"
                else -> "POW!"
            }
            fireBurst(word, reaction, product.id)
            addBotLine(
                if (newTotalItems > 3) "Budget? Never heard of her? ($newTotalItems items now!)"
                else product.mascotComment
            )
            showToast(product.addToast, reaction = reaction)
            persistCurrentState()

            if (shouldTriggerPopup) {
                triggerDramaticPopup()
            }
        }
    }

    private fun triggerDramaticPopup() {
        val state = _uiState.value
        val template = StoreCatalog.dramaticPopupTemplates[
            state.popupShownCount % StoreCatalog.dramaticPopupTemplates.size
        ]
        _uiState.update {
            it.copy(
                dramaticPopup = template.copy(
                    id = nextId(),
                    reaction = if (it.popupShownCount % 2 == 0) ReactionFace.SHOCKED else ReactionFace.DRAMATIC_FAINTING
                ),
                popupShownCount = it.popupShownCount + 1
            )
        }
    }

    fun dismissDramaticPopup(gaveUp: Boolean) {
        _uiState.update {
            it.copy(
                dramaticPopup = null,
                rageMeter = (it.rageMeter + if (gaveUp) 3 else 5).coerceAtMost(100)
            )
        }
        val reaction = if (gaveUp) ReactionFace.DEADPAN else ReactionFace.LAUGHING
        fireBurst(if (gaveUp) "SMART." else "BRAVE!", reaction)
        showToast(
            if (gaveUp) "Wise choice. Temporarily." else "Confidence noted. Proceeding reluctantly.",
            reaction = reaction
        )
        persistCurrentState()
    }

    fun toggleBag(open: Boolean) {
        _uiState.update {
            it.copy(
                isBagOpen = open,
                isMascotPanelOpen = if (open) false else it.isMascotPanelOpen,
                mascotMood = if (open) MascotMood.JUDGEMENTAL else it.mascotMood,
                mascotBubble = if (open) "Let's review your questionable decisions." else it.mascotBubble,
                activeReaction = if (open) ReactionFace.SIDE_EYE else it.activeReaction
            )
        }
        if (open) {
            addBotLine("Let's review your questionable decisions.")
            fireBurst("HMM...", ReactionFace.SIDE_EYE)
        }
    }

    fun increaseQuantity(productId: String) {
        var total = 0
        _uiState.update { state ->
            val updated = state.cartItems.map {
                if (it.product.id == productId) it.copy(quantity = it.quantity + 1) else it
            }
            total = updated.sumOf { it.quantity }
            state.copy(
                cartItems = updated,
                rageMeter = (state.rageMeter + 5).coerceAtMost(100),
                mascotMood = if (total > 3) MascotMood.SHOCKED else MascotMood.SMUG,
                mascotBubble = if (total > 3) "Budget? Never heard of her?" else "More problems added."
            )
        }
        val reaction = if (total >= 3) ReactionFace.CRYING else ReactionFace.EVIL_GRIN
        fireBurst("MORE!", reaction)
        showToast("More problems confirmed.", reaction = reaction)
        persistCurrentState()
    }

    fun decreaseQuantity(productId: String) {
        var removed = false
        _uiState.update { state ->
            val updated = state.cartItems.mapNotNull {
                if (it.product.id == productId) {
                    if (it.quantity <= 1) {
                        removed = true
                        null
                    } else it.copy(quantity = it.quantity - 1)
                } else it
            }
            state.copy(
                cartItems = updated,
                rageMeter = (state.rageMeter + 3).coerceAtMost(100),
                mascotMood = MascotMood.SMUG,
                mascotBubble = if (removed) "Dramatic abandonment detected." else "Slightly less regret. Proud of you."
            )
        }
        val reaction = if (removed) ReactionFace.DRAMATIC_FAINTING else ReactionFace.LAUGHING
        fireBurst(if (removed) "NOOO!" else "PHEW!", reaction)
        showToast("Less regret achieved.", reaction = reaction)
        persistCurrentState()
    }

    fun removeFromBag(productId: String) {
        val removedName = _uiState.value.cartItems.find { it.product.id == productId }?.product?.name
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.filterNot { it.product.id == productId },
                rageMeter = (state.rageMeter + 4).coerceAtMost(100),
                mascotMood = MascotMood.DISAPPOINTED,
                mascotBubble = "Commitment issues spotted."
            )
        }
        fireBurst("WAAAH!", ReactionFace.CRYING)
        showToast("${removedName ?: "Item"} abandoned dramatically.", reaction = ReactionFace.DRAMATIC_FAINTING)
        persistCurrentState()
    }

    fun updateCouponInput(text: String) {
        _uiState.update {
            it.copy(
                couponInput = text.uppercase(),
                couponStatus = if (it.appliedCoupon != null) CouponStatus.APPLIED else CouponStatus.NONE,
                couponFeedback = if (it.appliedCoupon != null) it.couponFeedback else null
            )
        }
    }

    fun applyCoupon() {
        val code = _uiState.value.couponInput.trim().uppercase()
        if (code.isEmpty()) {
            _uiState.update {
                it.copy(
                    couponStatus = CouponStatus.INVALID,
                    couponFeedback = "You literally typed nothing. Even our interns are puzzled.",
                    rageMeter = (it.rageMeter + 6).coerceAtMost(100)
                )
            }
            fireBurst("NOPE!", ReactionFace.ANGRY)
            showToast("Blank coupon? Bold.", isWarning = true, reaction = ReactionFace.ANGRY)
            persistCurrentState()
            return
        }

        val coupon = StoreCatalog.validCoupons[code]
        if (coupon != null) {
            _uiState.update {
                it.copy(
                    appliedCoupon = coupon,
                    couponStatus = CouponStatus.APPLIED,
                    couponFeedback = coupon.message,
                    mascotMood = MascotMood.CELEBRATING,
                    mascotBubble = "Coupon ${coupon.code} worked! Miracles exist."
                )
            }
            fireBurst("YES!", ReactionFace.CELEBRATION)
            showToast(coupon.message, reaction = ReactionFace.CELEBRATION)
        } else {
            _uiState.update {
                it.copy(
                    appliedCoupon = null,
                    couponStatus = CouponStatus.INVALID,
                    couponFeedback = "Even our confused system understood that '$code' is fake. Try REGRET100, WHYNOT, or NOREFUNDS.",
                    rageMeter = (it.rageMeter + 7).coerceAtMost(100),
                    mascotMood = MascotMood.JUDGEMENTAL,
                    mascotBubble = "Nice try inventing discounts."
                )
            }
            fireBurst("FAKE!", ReactionFace.ANGRY)
            showToast("Coupon rejected with mild sarcasm.", isWarning = true, reaction = ReactionFace.ANGRY)
        }
        persistCurrentState()
    }

    fun startCheckout() {
        val state = _uiState.value
        if (state.cartItems.isEmpty()) {
            _uiState.update {
                it.copy(
                    rageMeter = (it.rageMeter + 8).coerceAtMost(100),
                    mascotMood = MascotMood.DISAPPOINTED,
                    mascotBubble = "You cannot checkout with dreams alone."
                )
            }
            fireBurst("NOPE!", ReactionFace.ANGRY)
            showToast("You cannot checkout with dreams alone.", isWarning = true, reaction = ReactionFace.ANGRY)
            persistCurrentState()
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isBagOpen = false,
                    loadingState = LoadingOverlayState("Negotiating with the shopping bag...", 0.35f)
                )
            }
            delay(250)
            _uiState.update {
                it.copy(loadingState = LoadingOverlayState("Calculating your questionable decisions...", 0.85f))
            }
            delay(250)
            _uiState.update {
                it.copy(
                    loadingState = null,
                    checkoutStep = CheckoutStep.Step1Confirm,
                    step1ButtonsSwapped = false,
                    step1ConfirmLabel = "Confirm",
                    step1CancelLabel = "Cancel",
                    rageMeter = (it.rageMeter + 8).coerceAtMost(100),
                    mascotMood = MascotMood.SHOCKED,
                    mascotBubble = "Already? We just met.",
                    activeReaction = ReactionFace.SHOCKED
                )
            }
            addBotLine("Already checking out? We just met.")
            persistCurrentState()
        }
    }

    fun onStep1Cancel() {
        val state = _uiState.value
        if (!state.step1ButtonsSwapped) {
            _uiState.update {
                it.copy(
                    step1ButtonsSwapped = true,
                    step1CancelLabel = "Okay fine, cancel",
                    step1ConfirmLabel = "Continue if you must",
                    rageMeter = (it.rageMeter + 6).coerceAtMost(100)
                )
            }
            fireBurst("SWAPPED!", ReactionFace.LAUGHING)
            showToast("Giving up already? We swapped the buttons for drama.", reaction = ReactionFace.LAUGHING)
            persistCurrentState()
        } else {
            _uiState.update { it.copy(checkoutStep = CheckoutStep.Closed) }
            fireBurst("BYE!", ReactionFace.CRYING)
            showToast("Checkout aborted. Peace temporarily restored.", reaction = ReactionFace.CRYING)
        }
    }

    fun onStep1Confirm() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loadingState = LoadingOverlayState("Consulting our emotionally unavailable servers...", 0.45f)
                )
            }
            delay(290)
            _uiState.update {
                it.copy(
                    loadingState = null,
                    checkoutStep = CheckoutStep.Step2EmotionalCheck,
                    step2ValidationError = null,
                    step2ButtonsFlipped = true,
                    rageMeter = (it.rageMeter + 9).coerceAtMost(100),
                    mascotMood = MascotMood.JUDGEMENTAL,
                    mascotBubble = "Step 2: emotional paperwork.",
                    activeReaction = ReactionFace.SIDE_EYE
                )
            }
            persistCurrentState()
        }
    }

    fun updateCustomerName(name: String) {
        _uiState.update { it.copy(customerName = name, step2ValidationError = null) }
    }

    fun updateCustomerEmail(email: String) {
        _uiState.update { it.copy(customerEmail = email, step2ValidationError = null) }
    }

    fun toggleEmotionalCheckbox(checked: Boolean) {
        _uiState.update { it.copy(emotionalCheckboxChecked = checked, step2ValidationError = null) }
        if (checked) fireBurst("HONEST!", ReactionFace.LAUGHING)
    }

    fun onStep2Confirm() {
        val state = _uiState.value
        val trimmedName = state.customerName.trim()
        val trimmedEmail = state.customerEmail.trim()
        val validationError = when {
            trimmedName.isEmpty() -> "We need to know who to blame."
            trimmedEmail.isNotEmpty() && (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) ->
                "Even our confused system understood that this email is incorrect."
            !state.emotionalCheckboxChecked ->
                "Tick the confession box before continuing."
            else -> null
        }

        if (validationError != null) {
            _uiState.update {
                it.copy(
                    step2ValidationError = validationError,
                    rageMeter = (it.rageMeter + 7).coerceAtMost(100),
                    activeReaction = ReactionFace.ANGRY
                )
            }
            fireBurst("OOPS!", ReactionFace.ANGRY)
            showToast(validationError, isWarning = true, reaction = ReactionFace.ANGRY)
            persistCurrentState()
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loadingState = LoadingOverlayState("Preparing final dramatic ultimatum...", 0.6f)
                )
            }
            delay(290)
            _uiState.update {
                it.copy(
                    loadingState = null,
                    checkoutStep = CheckoutStep.Step3FinalDecision,
                    step3ButtonNudge = !it.step3ButtonNudge,
                    rageMeter = (it.rageMeter + 10).coerceAtMost(100),
                    mascotMood = MascotMood.SHOCKED,
                    mascotBubble = "Deep breaths. It's literally ₹0.",
                    activeReaction = ReactionFace.DRAMATIC_FAINTING
                )
            }
            persistCurrentState()
        }
    }

    fun cancelCheckout() {
        _uiState.update {
            it.copy(
                checkoutStep = CheckoutStep.Closed,
                step2ValidationError = null,
                mascotMood = MascotMood.SMUG,
                mascotBubble = "Giving up already? Fair."
            )
        }
        fireBurst("SIGH...", ReactionFace.CRYING)
        showToast("Checkout cancelled. Your cart remains emotionally clingy.", reaction = ReactionFace.CRYING)
    }

    fun placeFinalFakeOrder() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(loadingState = LoadingOverlayState("Charging you exactly ₹0...", 0.35f))
            }
            delay(260)
            _uiState.update {
                it.copy(loadingState = LoadingOverlayState("Printing imaginary thermal receipt...", 0.88f))
            }
            delay(280)
            val state = _uiState.value
            val orderNum = (1000..9999).random()
            val receipt = Receipt(
                orderId = "INC-$orderNum-NO",
                customerName = state.customerName.trim().ifEmpty { "Anonymous Brave Soul" },
                customerEmail = state.customerEmail.trim().ifEmpty { "not-provided@regret.local" },
                items = state.cartItems,
                originalSubtotal = state.subtotal,
                couponCode = state.appliedCoupon?.code,
                discountAmount = state.discountAmount,
                finalPayable = 0,
                status = "Emotionally Processed",
                closingMessage = StoreCatalog.receiptClosings.random()
            )
            _uiState.update {
                it.copy(
                    loadingState = null,
                    checkoutStep = CheckoutStep.Closed,
                    receipt = receipt,
                    rageMeter = 100,
                    activeReaction = ReactionFace.CELEBRATION,
                    mascotMood = MascotMood.CELEBRATING,
                    mascotBubble = "I hope you enjoyed absolutely nothing."
                )
            }
            fireBurst("YAY ₹0!", ReactionFace.CELEBRATION)
            addBotLine("I hope you enjoyed absolutely nothing. Receipt ready!")
            showToast("Congratulations. You survived the checkout.", reaction = ReactionFace.CELEBRATION)
            persistCurrentState()
        }
    }

    fun resetEntireStore() {
        persistence.clear()
        _uiState.value = StoreUiState(
            products = StoreCatalog.products,
            activeReaction = ReactionFace.SIDE_EYE,
            mascotMessages = listOf(
                MascotMessage(
                    id = nextId(),
                    senderIsBot = true,
                    text = "Store wiped clean! Ready to make the same mistakes again?"
                )
            )
        )
        fireBurst("RESET!", ReactionFace.SIDE_EYE)
        showToast("Store reset. Everything forgotten, including your dignity.", reaction = ReactionFace.LAUGHING)
        startAutomaticInterruptionEngine()
    }

    fun toggleMascotPanel() {
        _uiState.update { it.copy(isMascotPanelOpen = !it.isMascotPanelOpen) }
    }

    fun askMascot(userPrompt: String) {
        val reply = when {
            userPrompt.contains("coupon", ignoreCase = true) ->
                "Try REGRET100, WHYNOT, or NOREFUNDS in your bag. Don't tell management."
            userPrompt.contains("checkout", ignoreCase = true) ->
                "Yes, there are 3 unnecessary steps. And yes, you still pay ₹0."
            userPrompt.contains("rage", ignoreCase = true) ->
                "You are at ${_uiState.value.rageMeter}% (${_uiState.value.rageTier.status}). Deep breaths."
            else -> StoreCatalog.randomMascotQuips.random()
        }
        val userMsg = MascotMessage(nextId(), senderIsBot = false, text = userPrompt)
        val botMsg = MascotMessage(nextId(), senderIsBot = true, text = reply)
        _uiState.update {
            it.copy(
                mascotMessages = (it.mascotMessages + userMsg + botMsg).takeLast(12),
                mascotMood = MascotMood.SMUG,
                mascotBubble = reply,
                activeReaction = ReactionFace.LAUGHING
            )
        }
        fireBurst("SASSY!", ReactionFace.EVIL_GRIN)
    }

    fun showToast(
        message: String,
        isWarning: Boolean = false,
        reaction: ReactionFace = if (isWarning) ReactionFace.ANGRY else ReactionFace.SIDE_EYE,
        corner: ToastCorner? = null
    ) {
        toastJob?.cancel()
        val chosenCorner = corner ?: ToastCorner.entries.random()
        val tilt = if (chosenCorner == ToastCorner.TOP_START || chosenCorner == ToastCorner.BOTTOM_START) -1.8f else 1.8f
        val toast = ToastNotification(
            id = nextId(),
            message = message,
            isWarning = isWarning,
            corner = chosenCorner,
            reaction = reaction,
            tiltDegrees = tilt
        )
        _uiState.update { it.copy(toast = toast) }
        toastJob = viewModelScope.launch {
            delay(3000)
            _uiState.update { current ->
                if (current.toast?.id == toast.id) current.copy(toast = null) else current
            }
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        _uiState.update { it.copy(toast = null) }
    }

    private fun addBotLine(text: String) {
        _uiState.update {
            it.copy(
                mascotMessages = (it.mascotMessages + MascotMessage(nextId(), true, text)).takeLast(12)
            )
        }
    }

    fun clearScrollTarget() {
        _uiState.update { it.copy(scrollTargetEvent = null) }
    }

    class Factory(private val persistence: StorePersistence) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StoreViewModel(persistence) as T
        }
    }
}
