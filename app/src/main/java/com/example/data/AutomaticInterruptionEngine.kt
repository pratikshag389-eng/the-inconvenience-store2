package com.example.data

import com.example.model.DramaticPopup
import com.example.model.ReactionFace

enum class PastelTone {
    PEACH,
    SKY_BLUE,
    BUTTER_YELLOW,
    LILAC,
    MINT,
    PISTACHIO,
    CORAL
}

data class AutoPopupTemplate(
    val title: String,
    val message: String,
    val primaryButton: String,
    val secondaryButton: String,
    val reaction: ReactionFace,
    val tone: PastelTone
)

/**
 * Automatic Interruption Engine for THE INCONVENIENCE STORE™.
 * Fires unrequested, funny, easily dismissible popups while the user browses.
 */
object AutomaticInterruptionEngine {

    const val FIRST_DELAY_MS: Long = 13_000L
    const val REPEAT_MIN_MS: Long = 22_000L
    const val REPEAT_MAX_MS: Long = 30_000L

    val templates: List<AutoPopupTemplate> = listOf(
        AutoPopupTemplate(
            title = "ARE YOU STILL ALIVE???",
            message = "You have been browsing for a while. We are getting concerned about your posture and your priorities.",
            primaryButton = "Unfortunately, yes.",
            secondaryButton = "I'm thriving, stop asking",
            reaction = ReactionFace.SHOCKED,
            tone = PastelTone.PEACH
        ),
        AutoPopupTemplate(
            title = "BREAKING NEWS!!!",
            message = "Someone just added a mug to their bag. This is historic. We have alerted zero journalists.",
            primaryButton = "Iconic, continue",
            secondaryButton = "Was it me?",
            reaction = ReactionFace.CELEBRATION,
            tone = PastelTone.SKY_BLUE
        ),
        AutoPopupTemplate(
            title = "ATTENDANCE CHECK",
            message = "Present ma'am? Please confirm your existence so we can keep wasting your time responsibly.",
            primaryButton = "Present! (barely)",
            secondaryButton = "Marked absent mentally",
            reaction = ReactionFace.SIDE_EYE,
            tone = PastelTone.BUTTER_YELLOW
        ),
        AutoPopupTemplate(
            title = "IMPORTANT CUSTOMER SURVEY",
            message = "On a scale of 1 to 10, how deeply do you regret opening this app instead of finishing your work?",
            primaryButton = "11 (Send help)",
            secondaryButton = "Skip my feelings",
            reaction = ReactionFace.CONFUSED,
            tone = PastelTone.LILAC
        ),
        AutoPopupTemplate(
            title = "HYDRATION & CHAI ALERT",
            message = "Our emotionally unavailable servers noticed you haven't blinked since the Hoodie card. Go sip something.",
            primaryButton = "Chai acquired",
            secondaryButton = "I live on chaos",
            reaction = ReactionFace.DRAMATIC_FAINTING,
            tone = PastelTone.MINT
        ),
        AutoPopupTemplate(
            title = "TERMS & CONDITIONS UPDATE",
            message = "We just invented Rule #42: by closing this popup, you owe us one dramatic sigh. No refunds on sighs.",
            primaryButton = "I accept reluctantly",
            secondaryButton = "Fine, here's a sigh",
            reaction = ReactionFace.EVIL_GRIN,
            tone = PastelTone.PISTACHIO
        ),
        AutoPopupTemplate(
            title = "MANAGEMENT INTERVENTION",
            message = "Two interns just whispered 'Kharedi karaychi hoti na?' while staring at your screen. Carry on.",
            primaryButton = "Mind your business",
            secondaryButton = "Tell them hi",
            reaction = ReactionFace.LAUGHING,
            tone = PastelTone.CORAL
        )
    )

    fun buildPopup(id: Long, index: Int): DramaticPopup {
        val t = templates[index % templates.size]
        return DramaticPopup(
            id = id,
            title = t.title,
            body = t.message,
            dismissLabel = t.primaryButton,
            secondaryLabel = t.secondaryButton,
            reaction = t.reaction,
            isAutomatic = true,
            tone = t.tone
        )
    }
}
