package com.example.data

import com.example.R
import com.example.model.AppliedCoupon
import com.example.model.AvailabilityFilter
import com.example.model.CategoryFilter
import com.example.model.DramaticPopup
import com.example.model.MoodTag
import com.example.model.Product

object StoreCatalog {

    val products: List<Product> = listOf(
        Product(
            id = "hoodie",
            name = "The Commitment Issues Hoodie",
            price = 999,
            description = "Warm enough to hide from responsibilities.",
            badge = "BEST REGRET",
            annotation = "400 GSM denial",
            marathiNote = "Kharedi karaychi hoti na?",
            mood = MoodTag.EMOTIONALLY_ATTACHED,
            category = CategoryFilter.WEARABLE_EXCUSES,
            availability = AvailabilityFilter.PROBABLY,
            popularityRank = 6,
            confusionScore = 4,
            regretScore = 92,
            tiltDegrees = -1.2f,
            imageRes = R.drawable.img_product_hoodie_1797659685424,
            stageTwoPrompt = "Why do you want this?",
            stageThreePrompt = "Are you emotionally prepared?",
            addToast = "Wah! Kay selection aahe! Another hoodie.",
            mascotComment = "You really needed another hoodie?"
        ),
        Product(
            id = "mug",
            name = "The Mug That Judges You",
            price = 299,
            description = "Contains coffee. Cannot contain your problems.",
            badge = "SIDE-EYE EDITION",
            annotation = "Microwave safe-ish",
            marathiNote = "Thamba zara! Tea first?",
            mood = MoodTag.CONFUSED,
            category = CategoryFilter.DESK_CHAOS,
            availability = AvailabilityFilter.EMOTIONALLY,
            popularityRank = 4,
            confusionScore = 7,
            regretScore = 64,
            tiltDegrees = 1.0f,
            imageRes = R.drawable.img_product_mug_1797659684968,
            stageTwoPrompt = "Will it fix your sleep?",
            stageThreePrompt = "Proceed with caffeine?",
            addToast = "Interesting choice. Questionable, but interesting.",
            mascotComment = "Great, now both of us will stare at you."
        ),
        Product(
            id = "notebook",
            name = "Notebook of Unfinished Plans",
            price = 199,
            description = "Buy now. Never write in it.",
            badge = "0% COMPLETED",
            annotation = "200 empty promises",
            marathiNote = "Udya pasun pakka!",
            mood = MoodTag.DELUSIONAL,
            category = CategoryFilter.DESK_CHAOS,
            availability = AvailabilityFilter.MAYBE_TOMORROW,
            popularityRank = 5,
            confusionScore = 6,
            regretScore = 88,
            tiltDegrees = -0.8f,
            imageRes = R.drawable.img_product_notebook_1797659684040,
            stageTwoPrompt = "Like the other 6 at home?",
            stageThreePrompt = "Swear you'll write page 2?",
            addToast = "Item added. Your desk drawer just sighed.",
            mascotComment = "A brave purchase for someone who opens Notes app instead."
        ),
        Product(
            id = "tote",
            name = "CEO of Overthinking Tote Bag",
            price = 399,
            description = "Carries your stuff and your emotional baggage.",
            badge = "HEAVY LOAD",
            annotation = "Fits 12 what-ifs",
            marathiNote = "Aata kay pahije?",
            mood = MoodTag.EMOTIONALLY_ATTACHED,
            category = CategoryFilter.EMOTIONAL_CARGO,
            availability = AvailabilityFilter.PROBABLY,
            popularityRank = 2,
            confusionScore = 8,
            regretScore = 71,
            tiltDegrees = 1.3f,
            imageRes = R.drawable.img_product_tote_1797659700569,
            stageTwoPrompt = "Can your shoulders cope?",
            stageThreePrompt = "Pack extra drama too?",
            addToast = "Item added. Your bank account has been informed.",
            mascotComment = "Finally, luggage matching your inner monologue."
        ),
        Product(
            id = "kit",
            name = "Emergency Procrastination Kit",
            price = 499,
            description = "Includes absolutely no solutions.",
            badge = "DO NOT RUSH",
            annotation = "Deadline certified",
            marathiNote = "Tumcha decision, aamchi headache.",
            mood = MoodTag.DELUSIONAL,
            category = CategoryFilter.EMOTIONAL_CARGO,
            availability = AvailabilityFilter.EMOTIONALLY,
            popularityRank = 1,
            confusionScore = 10,
            regretScore = 97,
            tiltDegrees = -1.1f,
            imageRes = R.drawable.img_product_kit_1797659702306,
            stageTwoPrompt = "Aren't you due somewhere?",
            stageThreePrompt = "Officially delaying life?",
            addToast = "You have successfully made another unnecessary decision.",
            mascotComment = "You are literally using this app to avoid work."
        ),
        Product(
            id = "cap",
            name = "The Existential Crisis Cap",
            price = 599,
            description = "Because your thoughts are already too loud.",
            badge = "LOW VOLUME",
            annotation = "Adjustable panic",
            marathiNote = "Barobar aahe, gheun taak!",
            mood = MoodTag.CONFUSED,
            category = CategoryFilter.WEARABLE_EXCUSES,
            availability = AvailabilityFilter.MAYBE_TOMORROW,
            popularityRank = 3,
            confusionScore = 9,
            regretScore = 81,
            tiltDegrees = 0.9f,
            imageRes = R.drawable.img_product_cap_1797659702594,
            stageTwoPrompt = "Hiding a bad hair day?",
            stageThreePrompt = "Wear the void proudly?",
            addToast = "Added. Even the cap looks confused.",
            mascotComment = "Stylish way to stare quietly at the ceiling."
        )
    )

    val validCoupons: Map<String, AppliedCoupon> = mapOf(
        "REGRET100" to AppliedCoupon(
            code = "REGRET100",
            discountPercent = 100,
            message = "Coupon accepted. Your discount is emotionally significant."
        ),
        "WHYNOT" to AppliedCoupon(
            code = "WHYNOT",
            discountPercent = 25,
            message = "25% off applied. Because we also lack willpower."
        ),
        "NOREFUNDS" to AppliedCoupon(
            code = "NOREFUNDS",
            discountPercent = 40,
            message = "40% off granted. Bold of you to trust us."
        )
    )

    val loadingMessages = listOf(
        "Consulting our emotionally unavailable servers...",
        "Asking the hoodie for permission...",
        "Negotiating with the shopping bag...",
        "Calculating your questionable decisions...",
        "Double-checking if you really meant that...",
        "Waking up the imaginary warehouse cat..."
    )

    val randomMascotQuips = listOf(
        "Still scrolling? Bold strategy.",
        "I am programmed to judge, not to help.",
        "Aata kay pahije? Closure?",
        "Your wallet called. It sounded disappointed.",
        "Our checkout takes 3 steps because we enjoy drama.",
        "Tip: Try tapping our store logo five times. Or don't."
    )

    val dramaticPopupTemplates = listOf(
        DramaticPopup(
            id = 1L,
            title = "WAIT. YOU'RE ACTUALLY BUYING THIS?",
            body = "Our management team is concerned about your choices. There is still time to pretend you were only browsing.",
            dismissLabel = "Yes, I insist",
            secondaryLabel = "Escape your responsibilities"
        ),
        DramaticPopup(
            id = 2L,
            title = "Are you sure this is your final answer?",
            body = "No lifelines left. Phone-a-friend would probably tell you to drink water instead.",
            dismissLabel = "Continue if you must",
            secondaryLabel = "Giving up already?"
        ),
        DramaticPopup(
            id = 3L,
            title = "Emergency Board Meeting Called.",
            body = "Three interns just stared at your bag in complete silence. Proceed with theatrical confidence.",
            dismissLabel = "Ignore management",
            secondaryLabel = "Close & reflect"
        )
    )

    val receiptClosings = listOf(
        "Thank you for shopping with us. Your wallet is safe. Your time is not.",
        "Zero rupees spent, maximum emotional cardio achieved. See you next crisis.",
        "Kharedi complete! Delivery date: sometime between Tuesday and never."
    )
}
