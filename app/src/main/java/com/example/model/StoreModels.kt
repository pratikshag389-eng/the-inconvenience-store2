package com.example.model

import androidx.annotation.DrawableRes

enum class MoodTag(val label: String) {
    ALL("Any Mood (Brave)"),
    CONFUSED("Confused"),
    DELUSIONAL("Delusional"),
    EMOTIONALLY_ATTACHED("Emotionally Attached")
}

enum class PriceFilter(val label: String) {
    ALL("Somewhere Between Cheap & Expensive"),
    MILD_REGRET("Under ₹399 (Mild Regret)"),
    SERIOUS_COMMITMENT("₹399 – ₹599 (Bold Move)"),
    FINANCIAL_DRAMA("Over ₹599 (Tell Mom)")
}

enum class AvailabilityFilter(val label: String) {
    PROBABLY("Probably Available"),
    EMOTIONALLY("Emotionally Unavailable"),
    MAYBE_TOMORROW("Shippable (Allegedly)")
}

enum class CategoryFilter(val label: String) {
    ALL("Things You Don't Need"),
    WEARABLE_EXCUSES("Wearable Excuses"),
    DESK_CHAOS("Desk Chaos"),
    EMOTIONAL_CARGO("Emotional Cargo")
}

enum class SortOption(val label: String, val helper: String) {
    LEAST_POPULAR("Least Popular", "Ranked by how loudly people walked past these."),
    MOST_CONFUSING("Most Confusing", "Sorted strictly by vibes and mild panic."),
    REGRET_INDEX("Products You'll Regret", "Our highest-confidence bad recommendations."),
    REVERSE_ALPHA("Alphabetically Backwards", "Because Z deserves a chance too."),
    RANDOM_DAMAGE("Random Emotional Damage", "We shuffled this with zero accountability.")
}

enum class ReactionFace(val caption: String) {
    SIDE_EYE("SIDE-EYE"),
    SHOCKED("SHOCKED!"),
    CRYING("WAAAH!"),
    LAUGHING("HAHAHA"),
    ANGRY("GRRR!"),
    CONFUSED("HUH?!"),
    EVIL_GRIN("HEHE..."),
    DEADPAN("OH."),
    CELEBRATION("YAY ₹0!"),
    DRAMATIC_FAINTING("FAINTED!")
}

enum class ToastCorner {
    TOP_START,
    TOP_END,
    TOP_CENTER,
    BOTTOM_START
}

data class ComicBurstEvent(
    val id: Long,
    val word: String,
    val reaction: ReactionFace,
    val productId: String? = null
)

data class Product(
    val id: String,
    val name: String,
    val price: Int,
    val description: String,
    val badge: String,
    val annotation: String,
    val marathiNote: String,
    val mood: MoodTag,
    val category: CategoryFilter,
    val availability: AvailabilityFilter,
    val popularityRank: Int,
    val confusionScore: Int,
    val regretScore: Int,
    val tiltDegrees: Float,
    @DrawableRes val imageRes: Int,
    val stageTwoPrompt: String,
    val stageThreePrompt: String,
    val addToast: String,
    val mascotComment: String
)

data class CartItem(
    val product: Product,
    val quantity: Int
)

enum class CouponStatus {
    NONE,
    APPLIED,
    INVALID
}

data class AppliedCoupon(
    val code: String,
    val discountPercent: Int,
    val message: String
)

enum class MascotMood {
    DEADPAN,
    JUDGEMENTAL,
    SHOCKED,
    SMUG,
    DISAPPOINTED,
    CELEBRATING
}

data class MascotMessage(
    val id: Long,
    val senderIsBot: Boolean,
    val text: String
)

enum class RageTier(val rangeLabel: String, val status: String) {
    HOPEFUL("0–25%", "Still Hopeful."),
    CONCERNED("26–50%", "Slightly Concerned."),
    LOSING_PATIENCE("51–75%", "Losing Patience."),
    SUPPORT_REQUIRED("76–99%", "Customer Support Required."),
    SURVIVED("100%", "Congratulations. You Survived.")
}

sealed interface CheckoutStep {
    data object Closed : CheckoutStep
    data object Step1Confirm : CheckoutStep
    data object Step2EmotionalCheck : CheckoutStep
    data object Step3FinalDecision : CheckoutStep
}

data class Receipt(
    val orderId: String,
    val customerName: String,
    val customerEmail: String,
    val items: List<CartItem>,
    val originalSubtotal: Int,
    val couponCode: String?,
    val discountAmount: Int,
    val finalPayable: Int = 0,
    val status: String = "Emotionally Processed",
    val closingMessage: String
)

data class ToastNotification(
    val id: Long,
    val message: String,
    val isWarning: Boolean = false,
    val corner: ToastCorner = ToastCorner.TOP_CENTER,
    val reaction: ReactionFace = ReactionFace.SIDE_EYE,
    val tiltDegrees: Float = -1.5f
)

data class DramaticPopup(
    val id: Long,
    val title: String,
    val body: String,
    val dismissLabel: String,
    val secondaryLabel: String,
    val reaction: ReactionFace = ReactionFace.SHOCKED,
    val isAutomatic: Boolean = false,
    val tone: com.example.data.PastelTone = com.example.data.PastelTone.PEACH
)

data class LoadingOverlayState(
    val message: String,
    val progress: Float
)

data class StoreUiState(
    val products: List<Product> = emptyList(),
    val sortOption: SortOption = SortOption.LEAST_POPULAR,
    val priceFilter: PriceFilter = PriceFilter.ALL,
    val availabilityFilter: AvailabilityFilter = AvailabilityFilter.PROBABLY,
    val moodFilter: MoodTag = MoodTag.ALL,
    val categoryFilter: CategoryFilter = CategoryFilter.ALL,
    val shuffleSeed: Int = 0,
    val filterConfusionPulse: Int = 0,
    val dropdownFlipRight: Boolean = false,
    val cartItems: List<CartItem> = emptyList(),
    val productButtonStage: Map<String, Int> = emptyMap(),
    val productShakeCounter: Map<String, Int> = emptyMap(),
    val addingProductId: String? = null,
    val isBagOpen: Boolean = false,
    val couponInput: String = "",
    val couponStatus: CouponStatus = CouponStatus.NONE,
    val appliedCoupon: AppliedCoupon? = null,
    val couponFeedback: String? = null,
    val checkoutStep: CheckoutStep = CheckoutStep.Closed,
    val step1ButtonsSwapped: Boolean = false,
    val step1ConfirmLabel: String = "Confirm",
    val step1CancelLabel: String = "Cancel",
    val customerName: String = "",
    val customerEmail: String = "",
    val emotionalCheckboxChecked: Boolean = false,
    val step2ValidationError: String? = null,
    val step2ButtonsFlipped: Boolean = true,
    val step3ButtonNudge: Boolean = false,
    val receipt: Receipt? = null,
    val rageMeter: Int = 8,
    val activeReaction: ReactionFace = ReactionFace.SIDE_EYE,
    val reactionTriggerId: Long = 0L,
    val comicBurst: ComicBurstEvent? = null,
    val mascotMood: MascotMood = MascotMood.DEADPAN,
    val mascotBubble: String = "Oh. Another customer.",
    val isMascotPanelOpen: Boolean = false,
    val mascotMessages: List<MascotMessage> = emptyList(),
    val toast: ToastNotification? = null,
    val dramaticPopup: DramaticPopup? = null,
    val popupShownCount: Int = 0,
    val autoPopupIndex: Int = 0,
    val autoPopupsTriggered: Int = 0,
    val secondsToNextPopup: Int = 13,
    val loadingState: LoadingOverlayState? = null,
    val logoTapCount: Int = 0,
    val secretUnlocked: Boolean = false,
    val showSecretDialog: Boolean = false,
    val activeNavSection: String = "Home",
    val scrollTargetEvent: Pair<Long, String>? = null
) {
    val totalItemCount: Int get() = cartItems.sumOf { it.quantity }
    val subtotal: Int get() = cartItems.sumOf { it.product.price * it.quantity }
    val discountAmount: Int
        get() = appliedCoupon?.let { (subtotal * it.discountPercent) / 100 } ?: 0
    val discountedTotal: Int get() = (subtotal - discountAmount).coerceAtLeast(0)
    val rageTier: RageTier
        get() = when {
            rageMeter >= 100 -> RageTier.SURVIVED
            rageMeter >= 76 -> RageTier.SUPPORT_REQUIRED
            rageMeter >= 51 -> RageTier.LOSING_PATIENCE
            rageMeter >= 26 -> RageTier.CONCERNED
            else -> RageTier.HOPEFUL
        }
}
