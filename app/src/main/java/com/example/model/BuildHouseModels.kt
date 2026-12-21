package com.example.model

import kotlinx.serialization.Serializable

enum class BuildHousePhase(
    val index: Int,
    val emoji: String,
    val shortTitle: String,
    val fullTitle: String,
    val photoTag: String,
    val summaryHint: String
) {
    FOOTPRINT_PERMITS(
        index = 0,
        emoji = "📋",
        shortTitle = "Footprint",
        fullTitle = "1. Footprint & Permits",
        photoTag = "🏠 P1: Footprint & Permits",
        summaryHint = "Lot setbacks, living dimensions, layout options, 811 locate & permit checklist."
    ),
    FOUNDATION(
        index = 1,
        emoji = "🧱",
        shortTitle = "Foundation",
        fullTitle = "2. Foundation",
        photoTag = "🏠 P2: Foundation",
        summaryHint = "Perimeter footings below frost, 4\" slab, #4 rebar grid, vapor barrier & anchor bolts."
    ),
    FRAMING(
        index = 2,
        emoji = "🔨",
        shortTitle = "Framing",
        fullTitle = "3. Framing",
        photoTag = "🏠 P3: Framing",
        summaryHint = "Exterior & partition walls, plates, floor joists, sheathing, house wrap & rafters."
    ),
    ROOF_EXTERIOR(
        index = 3,
        emoji = "🏠",
        shortTitle = "Roof & Shell",
        fullTitle = "4. Roof & Exterior",
        photoTag = "🏠 P4: Roof & Exterior",
        summaryHint = "Shingles, underlayment, siding net of openings, soffit/fascia, windows, doors & gutters."
    ),
    MEP_ROUGH_INS(
        index = 4,
        emoji = "⚡",
        shortTitle = "Rough-Ins",
        fullTitle = "5. Rough-Ins (Elec / Plumb / HVAC)",
        photoTag = "🏠 P5: MEP Rough-Ins",
        summaryHint = "Service panel & circuits, DFU/WSFU plumbing drains & supply, furnace/AC tonnage."
    ),
    INTERIOR_FINISHES(
        index = 5,
        emoji = "🎨",
        shortTitle = "Finishes",
        fullTitle = "6. Interior Finishes",
        photoTag = "🏠 P6: Interior Finishes",
        summaryHint = "Insulation, drywall, flooring, paint, interior doors, trim, cabinets & fixtures."
    ),
    FINAL_GRADING_LANDSCAPING(
        index = 6,
        emoji = "🌱",
        shortTitle = "Grading & Sod",
        fullTitle = "7. Final Grading & Landscaping",
        photoTag = "🏠 P7: Final Grading & Sod",
        summaryHint = "Foundation drainage slope (6\"+ in 10 ft), driveway, topsoil, beds, walkway & sod — no tree work."
    );

    companion object {
        fun byIndex(idx: Int): BuildHousePhase = entries.getOrElse(idx.coerceIn(0, entries.lastIndex)) { FOOTPRINT_PERMITS }
    }
}

object BuildHousePermitChecks {
    val ITEMS = listOf(
        "811" to "Call 811 underground utility locate (electric, gas, water, fiber) & mark lines",
        "setbacks" to "Verify front, side (10 ft) & rear (25 ft) setback lines & easements",
        "frost" to "Confirm footing depth below local frost line before trenching",
        "plans" to "Building permit, stamped plan set & energy code check approved",
        "utilities" to "Temporary power pole, water tap / well & sewer/septic permit ready"
    )
}

@Serializable
data class BuildHousePlanState(
    val styleIdx: Int = 0,
    val lengthFt: String = "44",
    val widthFt: String = "28",
    val stories: Int = 1,
    val ceilFt: String = "9",
    val bedrooms: Int = 3,
    val bathrooms: Int = 2,
    val hasGarage: Boolean = false,
    val hasPorch: Boolean = true,
    val hasPatio: Boolean = true,
    val hasIsland: Boolean = true,
    val pitch: String = "6",
    val roofIdx: Int = 0,
    val winCount: String = "14",
    val doorCount: String = "2",
    val lotLengthFt: String = "130",
    val lotWidthFt: String = "90",
    val frontSetbackFt: String = "25",
    val finishLevelIdx: Int = 1,
    val climateZoneIdx: Int = 2,
    val driveSurfaceIdx: Int = 0,
    val driveWidthFt: String = "14",
    val permitJurisdiction: String = "",
    val permitChecksDone: List<String> = emptyList(),
    val currentPhaseIdx: Int = 0,
    val phaseCompleted: Map<Int, Boolean> = emptyMap(),
    val phaseBudgetOverrides: Map<Int, String> = emptyMap(),
    val phaseNotes: Map<Int, String> = emptyMap()
)
