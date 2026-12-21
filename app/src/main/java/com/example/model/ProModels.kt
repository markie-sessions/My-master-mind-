package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class CompanyProfile(
    val businessName: String = "",
    val phone: String = "",
    val emailOrWeb: String = "",
    val licenseNumber: String = "",
    val tagline: String = ""
) {
    fun hasAnyInfo(): Boolean =
        businessName.isNotBlank() || phone.isNotBlank() || emailOrWeb.isNotBlank() || licenseNumber.isNotBlank()
}

object ProProductIds {
    // Configure these matching product IDs in Google Play Console before publishing:
    // • mastermind_pro_yearly   (Subscription — attach your 1-month or 2-month Free Trial offer in Play Console)
    // • mastermind_pro_monthly  (Subscription — monthly option)
    // • mastermind_pro_lifetime (One-Time In-App Product — higher one-time lifetime unlock)
    const val SUB_YEARLY = "mastermind_pro_yearly"
    const val SUB_MONTHLY = "mastermind_pro_monthly"
    const val INAPP_LIFETIME = "mastermind_pro_lifetime"
}

data class ProOfferPlan(
    val productId: String,
    val title: String,
    val badge: String,
    val priceText: String,
    val trialText: String = "",
    val isSubscription: Boolean,
    val offerToken: String? = null,
    val isReadyForPlayBilling: Boolean = false
)

object ProLimits {
    const val FREE_MAX_SAVED_JOBS = 1
    const val FREE_MAX_AUTHORED_CUT_SHEETS = 2
    const val FREE_MAX_EXPENSES_PER_JOB = 2
    const val FREE_MAX_JOB_PHOTOS = 3
}

@Serializable
data class ChecklistItemState(
    val id: String,
    val phase: String,
    val text: String,
    val done: Boolean = false,
    val isCustom: Boolean = false
)

@Serializable
data class AcademyProgress(
    val quizCorrect: Int = 0,
    val quizTotal: Int = 0,
    val solvedChallenges: List<Int> = emptyList()
)

fun nextBasketDeliveryStatus(current: String): String = when (current) {
    "needed" -> "ordered"
    "ordered" -> "delivered"
    else -> "needed"
}

object JobsiteChecklists {
    val PHASES = listOf(
        "🧱 Pre-Pour Concrete",
        "🔨 Framing & Pre-Cover",
        "🪜 Deck Safety & Footings",
        "⚡ Rough-In MEP",
        "🔑 Final Punch List"
    )

    fun defaultItems(): List<ChecklistItemState> = listOf(
        // Phase 0: Pre-Pour Concrete
        ChecklistItemState("con_1", PHASES[0], "811 locates cleared & soil/sub-base compacted flat"),
        ChecklistItemState("con_2", PHASES[0], "Forms square (3-4-5 diagonal match), staked tight & oiled"),
        ChecklistItemState("con_3", PHASES[0], "Vapor barrier (6-mil/10-mil) laid & seams taped (if slab)"),
        ChecklistItemState("con_4", PHASES[0], "Rebar/mesh sitting on chairs/dobies — NEVER on the dirt"),
        ChecklistItemState("con_5", PHASES[0], "1/2\" expansion felt against existing walls / footings"),
        ChecklistItemState("con_6", PHASES[0], "Anchor bolts, wet-set J-bolts & control joint tool staged"),
        ChecklistItemState("con_7", PHASES[0], "Pitch slope verified away from building (1/8\" to 1/4\" per ft)"),

        // Phase 1: Framing & Pre-Cover
        ChecklistItemState("frm_1", PHASES[1], "Treated sill plate on sill seal; anchor nuts & washers tight"),
        ChecklistItemState("frm_2", PHASES[1], "Double top plates overlap >= 48\" at corners & intersections"),
        ChecklistItemState("frm_3", PHASES[1], "Every joist hanger filled 100% with Simpson hanger nails (NO drywall screws)"),
        ChecklistItemState("frm_4", PHASES[1], "Hurricane ties / uplift straps installed at every rafter/truss"),
        ChecklistItemState("frm_5", PHASES[1], "Fireblocking sealed at soffits, stair stringers & wall chases"),
        ChecklistItemState("frm_6", PHASES[1], "Headers properly supported by king + jack studs; plumb & level checked"),
        ChecklistItemState("frm_7", PHASES[1], "Wall bracing / sheathing nail pattern (6\" edge / 12\" field) verified"),

        // Phase 2: Deck Safety & Footings
        ChecklistItemState("dck_1", PHASES[2], "Footing holes inspected below local frost depth & belled clean"),
        ChecklistItemState("dck_2", PHASES[2], "House ledger flashed cleanly + staggered LedgerLOK / 1/2\" bolts"),
        ChecklistItemState("dck_3", PHASES[2], "Lateral tension ties installed at ledger/joist bays per IRC"),
        ChecklistItemState("dck_4", PHASES[2], "Girders/beams seated directly in post notches or approved caps"),
        ChecklistItemState("dck_5", PHASES[2], "Guards >= 36\" high; balusters spaced < 4\" clear (4\" sphere test)"),
        ChecklistItemState("dck_6", PHASES[2], "Stair risers & treads even within 3/8\"; graspable handrail ready"),

        // Phase 3: Rough-In MEP & Insulation
        ChecklistItemState("mep_1", PHASES[3], "Steel nail plates protecting every wire/pipe within 1-1/4\" of stud face"),
        ChecklistItemState("mep_2", PHASES[3], "NM cables stapled within 12\" of boxes & every 4-1/2 ft; 6\" tails"),
        ChecklistItemState("mep_3", PHASES[3], "DWV drain fall checked (1/4\" per ft on 1-1/2\"–2\", >= 1/8\" on 3\"–4\")"),
        ChecklistItemState("mep_4", PHASES[3], "Water & DWV rough-in test gauge holding pressure cleanly"),
        ChecklistItemState("mep_5", PHASES[3], "Bathroom exhaust fans ducted to exterior (NOT dumped into attic)"),
        ChecklistItemState("mep_6", PHASES[3], "Roof/eave insulation baffles installed before drywall or blown fill"),

        // Phase 4: Final Walkthrough & Punch List
        ChecklistItemState("fin_1", PHASES[4], "All GFCI / AFCI outlets, breakers, smoke & CO alarms tested"),
        ChecklistItemState("fin_2", PHASES[4], "Doors & windows latch smoothly with even reveals"),
        ChecklistItemState("fin_3", PHASES[4], "Plumbing traps dry/leak-free under sink & tub fills drained"),
        ChecklistItemState("fin_4", PHASES[4], "Trim caulked, nail holes puttied & paint touch-ups complete"),
        ChecklistItemState("fin_5", PHASES[4], "Jobsite swept, yard magnet-swept for nails, haul-off clear"),
        ChecklistItemState("fin_6", PHASES[4], "Customer walkthrough completed & final invoice/balance collected")
    )
}

