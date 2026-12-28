package com.example.ui.calculators

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import com.example.model.BuildHousePhase
import com.example.model.BuildHousePlanState
import com.example.model.CrewCutSheet
import com.example.model.CutItem
import com.example.model.PriceBook
import com.example.model.TapeMeasureParser
import com.example.model.ceilDiv
import com.example.model.formatInt
import com.example.model.formatNumber
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt
import com.example.ui.components.tr

internal data class BuildHousePresetSpec(
    val id: String,
    val label: String,
    val lengthFt: String,
    val widthFt: String,
    val stories: Int,
    val ceilFt: String,
    val pitch: String,
    val roofIdx: Int,
    val bedrooms: Int,
    val bathrooms: Int,
    val hasGarage: Boolean,
    val hasPorch: Boolean,
    val hasPatio: Boolean,
    val hasIsland: Boolean
)

internal val BUILD_HOUSE_PRESETS = listOf(
    BuildHousePresetSpec("ranch", "🏡 Open Ranch", "44", "28", 1, "9", "6", 0, 3, 2, false, true, true, true),
    BuildHousePresetSpec("l_garage", "🚗 L-Shape + Garage", "48", "30", 1, "9", "7", 1, 3, 2, true, true, false, true),
    BuildHousePresetSpec("craftsman", "🪵 Craftsman 2-Story", "40", "32", 2, "9", "8", 0, 4, 3, true, true, true, true),
    BuildHousePresetSpec("barndo", "🏚️ Barndominium", "60", "36", 1, "10", "4", 0, 3, 2, true, true, true, true)
)

internal data class PhaseReport(
    val phase: BuildHousePhase,
    val drawingTitle: String,
    val aspectRatio: Float,
    val drawBlock: (Canvas) -> Unit,
    val materialRows: List<Pair<String, String>>,
    val basketLines: List<Pair<String, String>>,
    val estimatedMaterialCost: Double,
    val estimatedLaborAndSubCost: Double,
    val crewCutSheet: CrewCutSheet? = null,
    val inspectionNote: String
) {
    val autoEstimatedTotal: Double
        get() = estimatedMaterialCost + estimatedLaborAndSubCost
}

internal val BUILD_HOUSE_EXCLUDED_SCOPE = listOf(
    "Stairs & landings",
    "Structural headers, beams & engineered lumber",
    "Excavation, heavy earthwork & site prep",
    "Septic system & well",
    "Kitchen & laundry appliances",
    "Permits, surveys, engineering & impact fees",
    "Tree work & lot clearing"
)

internal data class BuildHouseCalculated(
    val valid: Boolean,
    val styleLabel: String,
    val l: Double,
    val w: Double,
    val stories: Int,
    val ceilH: Double,
    val wallH: Double,
    val pitch: Double,
    val roofStyle: String,
    val bedrooms: Int,
    val bathrooms: Int,
    val hasGarage: Boolean,
    val hasPorch: Boolean,
    val hasPatio: Boolean,
    val hasIsland: Boolean,
    val livingSqFt: Double,
    val lotL: Double,
    val lotW: Double,
    val setF: Double,
    val lotValidationError: String?,
    val tierLabel: String,
    val tierRatePerSqFt: Double,
    val tierBenchmarkTotal: Double,
    val heatBtuRaw: Double,
    val hvacExceedsResidentialClass: Boolean,
    val excludedScope: List<String>,
    val phases: List<PhaseReport>
)

internal fun calculateBuildHousePlan(
    st: BuildHousePlanState,
    pb: PriceBook
): BuildHouseCalculated {
    val preset = BUILD_HOUSE_PRESETS[st.styleIdx.coerceIn(0, BUILD_HOUSE_PRESETS.lastIndex)]
    val l = max(12.0, TapeMeasureParser.parseOrZero(st.lengthFt, true))
    val w = max(12.0, TapeMeasureParser.parseOrZero(st.widthFt, true))
    val stories = st.stories.coerceIn(1, 2)
    val ceilH = max(7.0, TapeMeasureParser.parseOrZero(st.ceilFt, true))
    val pitch = st.pitch.toDoubleOrNull()?.coerceIn(2.0, 14.0) ?: 6.0
    val roofStyle = if (st.roofIdx == 0) "gable" else "hip"
    val win = max(2, TapeMeasureParser.parseOrZero(st.winCount, false).toInt())
    val door = max(1, TapeMeasureParser.parseOrZero(st.doorCount, false).toInt())
    val rawLotL = TapeMeasureParser.parseOrZero(st.lotLengthFt, true)
    val rawLotW = TapeMeasureParser.parseOrZero(st.lotWidthFt, true)
    val rawSetF = TapeMeasureParser.parseOrZero(st.frontSetbackFt, true)
    val garW = if (st.hasGarage) 22.0 else 0.0
    val minLotL = l + garW + 20.0
    val minLotW = w + rawSetF + 25.0
    val lotValidationError = when {
        rawSetF < 0.0 -> "Front setback cannot be negative (entered ${formatNumber(rawSetF, 0)} ft)."
        rawLotL < minLotL || rawLotW < minLotW -> buildString {
            append("Lot too small for this footprint + setbacks: entered ${formatNumber(rawLotL, 0)}×${formatNumber(rawLotW, 0)} ft. ")
            append("Need at least ${formatNumber(minLotL, 0)} ft long (house ${l.toInt()} ft")
            if (garW > 0.0) append(" + 22 ft garage")
            append(" + 10 ft side setbacks × 2) × ${formatNumber(minLotW, 0)} ft deep (house ${w.toInt()} ft + ${formatNumber(rawSetF, 0)} ft front + 25 ft rear setback).")
        }
        else -> null
    }
    val lotL = rawLotL
    val lotW = rawLotW
    val setF = rawSetF
    val driveW = max(9.0, TapeMeasureParser.parseOrZero(st.driveWidthFt, true))
    val finishLabels = listOf("Builder Basic", "Mid-Range", "Custom High")
    val finishRates = listOf(155.0, 205.0, 275.0)
    val tierIdx = st.finishLevelIdx.coerceIn(0, finishRates.lastIndex)
    val tierLabel = finishLabels[tierIdx]
    val baseRate = finishRates[tierIdx]
    val rateScale = baseRate / 205.0

    val valid = TapeMeasureParser.parseOrZero(st.lengthFt, true) > 0 && TapeMeasureParser.parseOrZero(st.widthFt, true) > 0
    val wallH = stories * ceilH
    val perim = 2.0 * (l + w)
    val livingSqFt = l * w * stories
    val tierBenchmarkTotal = livingSqFt * baseRate
    val sf = sqrt(1.0 + (pitch / 12.0) * (pitch / 12.0))
    val rise = (w / 2.0) * (pitch / 12.0)
    val gableArea = if (roofStyle == "gable") w * rise else 0.0
    val garagePerim = if (st.hasGarage) 66.0 else 0.0
    val garageArea = if (st.hasGarage) 484.0 else 0.0
    val porchArea = if (st.hasPorch) 160.0 else 0.0
    val patioArea = if (st.hasPatio) 192.0 else 0.0

    // Phase 1: Footprint & Permits
    val p1Rows = buildList {
        add("House footprint" to "${l.toInt()}×${w.toInt()} ft ($stories-story, ${formatNumber(livingSqFt, 0)} sq ft)")
        add("Rooms & features" to "${st.bedrooms} Bed / ${st.bathrooms} Bath${if (st.hasGarage) " + 22×22 Garage" else ""}${if (st.hasIsland) " + Island" else ""}")
        add(
            "Lot & setbacks" to if (lotValidationError == null) {
                "${formatNumber(lotL, 0)}×${formatNumber(lotW, 0)} ft lot (front ${formatNumber(setF, 0)} ft · sides 10 ft · rear 25 ft)"
            } else {
                "INVALID — need ≥ ${formatNumber(minLotL, 0)}×${formatNumber(minLotW, 0)} ft"
            }
        )
        add("Batter boards & string" to "${ceilDiv(perim + 32.0, 12.0)} stakes + 2×4 batter boards + mason line")
        add("Permit checklist progress" to "${st.permitChecksDone.size} / 5 pre-dig & permit items cleared (NO tree work)")
    }
    val p1Mat = 320.0
    val p1Labor = (2800.0 + livingSqFt * 1.45) * rateScale

    // Phase 2: Foundation
    val mainSlabYd = ((l * w + garageArea) * (4.0 / 12.0)) / 27.0 * 1.10
    val outdoorSlabYd = ((porchArea + patioArea) * (4.0 / 12.0)) / 27.0 * 1.10
    val footingYd = (perim + garagePerim) * 0.033 * 1.10
    val totalConcYd = mainSlabYd + outdoorSlabYd + footingYd
    val rebarLf = ((l * (w / 1.5 + 1.0)) + (w * (l / 1.5 + 1.0))) * 1.08 + (perim + garagePerim) * 2.0
    val rebarSticks = ceilDiv(rebarLf, 18.0) // 20' sticks w/ 2' overlap
    val vaporRolls = max(1, ceilDiv((l * w + garageArea), 1800.0))
    val anchorBolts = ceilDiv(perim + garagePerim, 4.0)
    val p2Rows = buildList {
        add("Main${if (st.hasGarage) " + Garage" else ""} 4\" Slab" to "${formatNumber(mainSlabYd, 1)} cu yd concrete")
        if (st.hasPorch || st.hasPatio) {
            add("Porch & Patio 4\" Concrete" to "${formatNumber(outdoorSlabYd, 1)} cu yd")
        }
        add("Perimeter Frost Footing" to "${formatNumber(footingYd, 1)} cu yd concrete (total ${formatNumber(totalConcYd, 1)} cu yd)")
        add("#4 Rebar (18\" grid + 2× footing bars)" to "$rebarSticks sticks (20 ft w/ lap) · ~${formatNumber(rebarLf, 0)} lin ft")
        add("Vapor Barrier & Anchors" to "$vaporRolls roll(s) 6-mil/10-mil poly · $anchorBolts J-bolts + sill seal")
    }
    val p2Mat = totalConcYd * pb.yd + rebarSticks * pb.stick + vaporRolls * 95.0 + anchorBolts * 3.5
    val p2Labor = (5400.0 + (l * w + garageArea) * 6.8) * rateScale

    // Phase 3: Framing
    val extStuds = (ceilDiv(perim, 16.0 / 12.0) + 8) * stories + (win + door) * 2 +
        (if (st.hasGarage) ceilDiv(garagePerim, 16.0 / 12.0) + 10 else 0)
    val roomFactor = 1.6 + (st.bedrooms * 0.25) + (st.bathrooms * 0.18)
    val partLF = (l + w) * roomFactor * stories
    val partStuds = ceilDiv(partLF, 16.0 / 12.0)
    val platesLF = perim * 3.0 * stories + garagePerim * 3.0 + partLF * 3.0
    val grossWallArea = perim * wallH + gableArea + (garagePerim * ceilH)
    val sheathSheets = ceilDiv(grossWallArea * 1.08, 32.0)
    val wrapRolls = max(1, ceilDiv(grossWallArea, 850.0))
    val slopeLen = (w / 2.0 + 1.0) * sf
    val rafterPairs = ceilDiv(l + (if (st.hasGarage) 22.0 else 0.0), 16.0 / 12.0) + 1
    val rafterStock = ceilDiv(slopeLen, 2.0) * 2
    val floorsUp = stories - 1
    val upperJoists = if (floorsUp > 0) (ceilDiv(l, 16.0 / 12.0) + 1) * floorsUp else 0
    val subfloorSheets = if (floorsUp > 0) ceilDiv(l * w * 1.05, 32.0) * floorsUp else 0
    val ceilingJoists = ceilDiv(l, 16.0 / 12.0) + 1
    val totalStuds = extStuds + partStuds
    val p3Rows = buildList {
        add("Exterior + Partition Studs (16\" o.c.)" to "$totalStuds studs ($extStuds ext + $partStuds int)")
        add("Top & Bottom Plates" to "${formatNumber(platesLF, 0)} lin ft (~${ceilDiv(platesLF, 12.0)} 12-ft plates)")
        if (floorsUp > 0) {
            add("2nd-Story Floor System" to "$upperJoists floor joists + $subfloorSheets 3/4\" T&G subfloor sheets")
        }
        add("Wall Sheathing & House Wrap" to "$sheathSheets 4×8 OSB sheets · $wrapRolls wrap roll(s)")
        add("Roof Rafters & Ceiling Joists" to "${rafterPairs * 2} rafters at $rafterStock ft · ridge ${l.toInt()} lin ft · $ceilingJoists ceiling joists")
        add("Hardware & Fasteners" to "${ceilDiv((totalStuds + rafterPairs * 2).toDouble(), 50.0)} boxes framing nails + ${rafterPairs * 2} hurricane ties")
    }
    val p3Mat = totalStuds * pb.stud + ceilDiv(platesLF, 12.0) * pb.board +
        (rafterPairs * 2 + upperJoists + ceilingJoists) * (pb.board * 2.15) +
        (sheathSheets + subfloorSheets) * pb.sheet + wrapRolls * pb.rollWrap + 650.0
    val p3Labor = (livingSqFt * 16.5 + if (st.hasGarage) 4800.0 else 0.0) * rateScale
    val nowTs = System.currentTimeMillis()
    val framingCutSheet = CrewCutSheet(
        id = nowTs,
        title = "Phase 3 Framing — ${l.toInt()}×${w.toInt()} ${preset.label}",
        sourceTool = "Build-a-House Mode",
        material = "$stories story · ${ceilH.toInt()} ft walls · $roofStyle roof ($pitch/12)",
        instructions = "16\" o.c. layout. Crown studs & rafters up. Overlap double top plates >= 24\" min per IRC R602.3.2 (48\" best practice).",
        cuts = listOfNotNull(
            CutItem(nowTs + 1, "Wall Studs (less 3 plates)", "${formatNumber(ceilH - 0.375, 2)} ft", totalStuds, "90° Square", "16\" OC + jack/king pairs"),
            if (floorsUp > 0) CutItem(nowTs + 2, "2nd Floor Joists", "${w.toInt()} ft", upperJoists, "90° Square", "16\" OC") else null,
            CutItem(nowTs + 3, "Common Rafters ($pitch/12)", "${formatNumber(slopeLen, 1)} ft", rafterPairs * 2, "Plumb + Seat", "Match overhang tail")
        )
    )

    // Phase 4: Roof & Exterior
    val garageRoofArea = if (st.hasGarage) 24.0 * (12.0 * sf) * 2.0 else 0.0
    val porchRoofArea = if (st.hasPorch) 22.0 * 10.0 * sf else 0.0
    val roofArea = (l + 2.0) * slopeLen * 2.0 + garageRoofArea + porchRoofArea
    val roofSquares = roofArea / 100.0
    val shingleBundles = ceilDiv(roofSquares * 1.10 * 3.0, 1.0)
    val underRolls = max(1, ceilDiv(roofArea, 900.0))
    val openingsArea = win * 15.0 + door * 21.0 + (if (st.hasGarage) 126.0 else 0.0)
    val netWallArea = max(0.0, grossWallArea - openingsArea)
    val sidingSquares = netWallArea / 100.0
    val soffitSqFt = 2.0 * l + (if (st.hasGarage) 44.0 else 0.0)
    val fasciaLF = 2.0 * l + 4.0 * slopeLen + (if (st.hasGarage) 48.0 else 0.0)
    val gutterLF = 2.0 * l + (if (st.hasGarage) 44.0 else 0.0)
    val downspouts = max(4, ceilDiv(gutterLF, 32.0))
    val p4Rows = buildList {
        add("Roof Shingles & Underlayment" to "$shingleBundles bundles (${formatNumber(roofSquares, 1)} sq) · $underRolls rolls + ridge vent")
        add("Siding (net of openings)" to "${formatNumber(sidingSquares, 1)} squares · soffit ${formatNumber(soffitSqFt, 0)} sq ft · fascia ${formatNumber(fasciaLF, 0)} lin ft")
        add("Windows & Exterior Doors" to "$win windows · $door exterior doors${if (st.hasGarage) " + 2 garage doors (9×7)" else ""}")
        add("Gutters & Downspouts" to "${formatNumber(gutterLF, 0)} lin ft seamless gutter + $downspouts downspouts")
    }
    val p4Mat = shingleBundles * pb.bundle + underRolls * pb.roll + sidingSquares * pb.square +
        win * pb.window + door * pb.door + (if (st.hasGarage) 2600.0 else 0.0) + gutterLF * (pb.linFt * 2.5)
    val p4Labor = (livingSqFt * 14.0 + roofSquares * 195.0) * rateScale

    // Phase 5: Rough-Ins (Electrical, Plumbing & HVAC)
    val genLoad = livingSqFt * 3.0 + 4500.0
    val genDemand = min(genLoad, 3000.0) + max(0.0, genLoad - 3000.0) * 0.35
    val totalVa = genDemand + 8000.0 + 5000.0 + 4500.0 + (max(1.5, livingSqFt / 600.0) * 1400.0)
    val ampsDemand = (totalVa / 240.0).roundToInt()
    val panelAmps = listOf(150, 200, 225, 400).firstOrNull { it >= ampsDemand } ?: 400
    val branchCircuits = ceilDiv(livingSqFt * 3.0, 1440.0) + 7 + (if (st.hasGarage) 2 else 0) + (if (st.hasIsland) 2 else 0)
    val romexCoils = max(3, ceilDiv(livingSqFt * 1.45, 250.0))

    val toilets = st.bathrooms
    val tubs = st.bathrooms
    val lavs = st.bathrooms + 1
    val kitSinks = if (st.hasIsland) 2 else 1
    val dfu = toilets * 3 + tubs * 2 + lavs * 1 + kitSinks * 2 + 2 + 2
    val wsfu = toilets * 2.2 + tubs * 1.4 + lavs * 0.7 + kitSinks * 1.4 + 2.8
    val mainDrain = if (dfu <= 42) "3 in PVC" else "4 in PVC"
    val waterService = if (wsfu <= 12.0) "¾ in" else "1 in"

    val zoneHeatingFactor = listOf(50.0, 42.0, 32.0, 25.0)[st.climateZoneIdx.coerceIn(0, 3)]
    val zoneCoolingSqPerTon = listOf(700.0, 625.0, 600.0, 525.0)[st.climateZoneIdx.coerceIn(0, 3)]
    // Neutral ×1.0 average envelope factor (run Manual J for code-specific tight/leaky adjustments)
    val tightAdj = ceilH / 8.0
    val heatBtu = livingSqFt * zoneHeatingFactor * tightAdj
    val acTons = max(1.5, ((livingSqFt / zoneCoolingSqPerTon) * tightAdj * 2.0).roundToInt() / 2.0)
    val furnBtuClass = listOf(40000, 60000, 80000, 100000, 120000).firstOrNull { it >= heatBtu }
    val hvacExceedsResidentialClass = furnBtuClass == null
    val hvacDisplayText = if (furnBtuClass != null) {
        "≈${formatInt(heatBtu.roundToInt())} BTU/hr load → ${formatInt(furnBtuClass)} BTU class · $acTons-Ton AC (${formatInt((acTons * 400).roundToInt())} CFM) · ${st.bedrooms + 4} drops"
    } else {
        "≈${formatInt(heatBtu.roundToInt())} BTU/hr load (EXCEEDS 120k residential class — dual/commercial Manual J needed) · $acTons-Ton AC"
    }
    val p5Rows = buildList {
        add("Electrical Service & Branch Wire" to "$panelAmps-Amp Panel (~$ampsDemand A simplified est.) · $branchCircuits circuits · $romexCoils coils (250 ft) NM-B")
        add("Electrical Boxes & Rough Hardware" to "${branchCircuits * 4} outlet/switch boxes + GFCI/AFCI rough-in + nail plates")
        add("Plumbing DWV & Supply Sizing" to "$dfu DFU -> $mainDrain main drain · ${formatNumber(wsfu, 1)} WSFU -> $waterService PEX service")
        add("Plumbing Fixtures & Venting" to "$toilets toilets, $tubs tubs/showers, $lavs lavs, $kitSinks kit/prep sinks, DW & washer")
        add("HVAC Sizing (avg ×1.0 envelope)" to hvacDisplayText)
    }
    val p5Mat = 2200.0 + branchCircuits * pb.circuit * 0.55 + romexCoils * 145.0 + st.bathrooms * 1150.0 + acTons * 1950.0
    val p5Labor = (livingSqFt * 17.5 + st.bathrooms * 2900.0) * rateScale

    // Phase 6: Interior Finishes
    val battRolls = ceilDiv(netWallArea, 40.0)
    val atticBags = ceilDiv(l * w, 23.0)
    val dryArea = perim * wallH + partLF * ceilH * 2.0 + livingSqFt + (if (st.hasGarage) garagePerim * ceilH + garageArea else 0.0)
    val drySheets = ceilDiv(dryArea * 1.10, 32.0)
    val mudBuckets = max(2, ceilDiv(drySheets.toDouble(), 16.0))
    val floorSqFt = livingSqFt * 1.10
    val paintWallsSq = (perim * wallH + partLF * ceilH * 2.0) * 2.0
    val paintGal = ceilDiv(paintWallsSq, 350.0) + ceilDiv(livingSqFt, 400.0)
    val interiorDoors = st.bedrooms + st.bathrooms + 2
    val trimLF = ceil((perim * stories + partLF * 2.0 + interiorDoors * 17.0 + win * 14.0) * 1.10).toInt()
    val cabLF = max(14, (l * 0.42).roundToInt()) + (if (st.hasIsland) 7 else 0)
    val p6Rows = buildList {
        add("Insulation (Walls + Attic R-38)" to "$battRolls batt rolls (15\"×32') · $atticBags cellulose bags")
        add("Drywall & Finishing" to "$drySheets 4×8 sheets · $mudBuckets buckets joint compound + tape")
        add("Flooring (+10% waste)" to "${formatNumber(floorSqFt, 0)} sq ft")
        add("Paint (Walls + Ceilings)" to "$paintGal gallons (2 coats walls + 1 ceiling)")
        add("Doors & Interior Trim" to "$interiorDoors interior pre-hung doors · $trimLF lin ft baseboard & casing")
        add("Kitchen & Bath Finishes" to "$cabLF lin ft cabinets${if (st.hasIsland) " (incl. island)" else ""} · ${st.bathrooms} bath vanities & trim")
    }
    val p6Mat = battRolls * pb.rollBatt + atticBags * 14.0 + drySheets * pb.sheetDry + mudBuckets * 22.0 +
        floorSqFt * pb.sqFtFinish * rateScale + paintGal * pb.gallon + interiorDoors * pb.door + trimLF * pb.linFt +
        cabLF * pb.cabinetLf * rateScale + st.bathrooms * 1850.0 * rateScale
    val p6Labor = (livingSqFt * 23.0 + st.bathrooms * 2200.0 + (if (st.hasIsland) 1400.0 else 0.0)) * rateScale

    // Phase 7: Final Grading & Landscaping (STRICTLY NO TREE WORK)
    val houseA = l * w + garageArea
    val driveLen = setF
    val driveSqFt = driveW * driveLen
    val driveGravelYd = driveSqFt * (4.0 / 12.0) / 27.0 * 1.10
    val driveGravelTons = driveGravelYd * 1.35
    val driveConcYd = driveSqFt * (4.0 / 12.0) / 27.0 * 1.10
    val walkSqFt = max(36.0, setF * 3.5)
    val walkConcYd = walkSqFt * (4.0 / 12.0) / 27.0 * 1.10
    val bedArea = l * 4.0 * 2.0
    val mulchYd = bedArea * (3.0 / 12.0) / 27.0
    val bedEdgingLF = 2.0 * (l + 8.0)
    // Finish grading topsoil band (first 10 ft around perimeter @ 3 in avg lift to ensure >= 6 in fall away from foundation)
    val gradeRingSqFt = (perim + 40.0) * 10.0
    val topsoilYd = gradeRingSqFt * (3.0 / 12.0) / 27.0 * 1.10
    val sodSqFt = max(400.0, (lotL * lotW - houseA - driveSqFt - porchArea - patioArea - walkSqFt - bedArea) * 1.08)
    val sodPallets = ceilDiv(sodSqFt, 500.0)
    val p7Rows = buildList {
        add("Finish Grade & Positive Slope" to "${formatNumber(topsoilYd, 1)} cu yd screened topsoil (6\"+ fall in first 10 ft away from slab)")
        if (st.driveSurfaceIdx == 0) {
            add("Driveway — Crushed Stone (${driveW.toInt()}×${driveLen.toInt()}')" to "${formatNumber(driveGravelTons, 1)} tons (${formatNumber(driveGravelYd, 1)} cu yd @ 4\" compacted)")
        } else {
            add("Driveway — 4\" Concrete (${driveW.toInt()}×${driveLen.toInt()}')" to "${formatNumber(driveConcYd, 1)} cu yd concrete + control joints")
        }
        add("Front Entry Walkway" to "${formatNumber(walkConcYd, 1)} cu yd concrete (${formatNumber(walkSqFt, 0)} sq ft)")
        add("Foundation Beds & Edging" to "${formatNumber(mulchYd, 1)} cu yd mulch (3\" deep) · ${formatNumber(bedEdgingLF, 0)} lin ft edging")
        add("Lawn Turf / Sod Coverage" to "${formatInt(sodSqFt.roundToInt())} sq ft (~$sodPallets pallets @ 500 sq ft/pallet)")
    }
    val p7Mat = topsoilYd * 36.0 +
        (if (st.driveSurfaceIdx == 0) driveGravelTons * pb.ton else driveConcYd * pb.yd) +
        walkConcYd * pb.yd + mulchYd * 42.0 + bedEdgingLF * pb.linFt + sodPallets * pb.pallet
    val p7Labor = (2600.0 + sodSqFt * 0.35 + driveSqFt * if (st.driveSurfaceIdx == 0) 1.8 else 5.2) * rateScale

    val ctxData = BuildCanvasCtx(
        styleLabel = preset.label,
        L = l, W = w, stories = stories, ceilH = ceilH, wallH = wallH,
        pitch = pitch, roof = roofStyle, win = win, door = door,
        rise = rise, slopeLen = slopeLen, roofArea = roofArea,
        lotL = lotL, lotW = lotW, setF = setF,
        bedrooms = st.bedrooms, bathrooms = st.bathrooms,
        hasGarage = st.hasGarage, hasPorch = st.hasPorch, hasPatio = st.hasPatio, hasIsland = st.hasIsland,
        driveW = driveW, driveConcrete = st.driveSurfaceIdx == 1,
        sodSqFt = sodSqFt, acTons = acTons, panelAmps = panelAmps,
        mainDrain = mainDrain, dfu = dfu
    )

    val phaseReports = listOf(
        PhaseReport(
            phase = BuildHousePhase.FOOTPRINT_PERMITS,
            drawingTitle = "Lot Footprint, Setbacks & 811 Zone",
            aspectRatio = 760f / 420f,
            drawBlock = { c -> drawBuildPhaseSitePermits(c, ctxData) },
            materialRows = p1Rows,
            basketLines = listOf(
                "Layout Batter Boards & Stakes" to "${ceilDiv(perim + 32.0, 12.0)} stakes + batter boards",
                "Permit & 811 Locate Package" to "${l.toInt()}×${w.toInt()} ft footprint (${lotL.toInt()}×${lotW.toInt()} ft lot)"
            ),
            estimatedMaterialCost = p1Mat,
            estimatedLaborAndSubCost = p1Labor,
            inspectionNote = "Clear 811 locates & confirm local setbacks and frost depth before digging. No tree clearing work included."
        ),
        PhaseReport(
            phase = BuildHousePhase.FOUNDATION,
            drawingTitle = "Foundation Footings, 4\" Slab & Rebar Grid",
            aspectRatio = 760f / 390f,
            drawBlock = { c -> drawBuildPhaseFoundation(c, ctxData) },
            materialRows = p2Rows,
            basketLines = listOf(
                "Foundation Slab & Footing Concrete" to "${formatNumber(totalConcYd, 1)} cu yd",
                "#4 Rebar 20' Sticks (Grid & Footing)" to "$rebarSticks sticks",
                "Vapor Barrier Poly Rolls" to "$vaporRolls rolls"
            ),
            estimatedMaterialCost = p2Mat,
            estimatedLaborAndSubCost = p2Labor,
            inspectionNote = "Verify 3-4-5 diagonal square, rebar elevated on chairs/dobies, vapor barrier seams taped & J-bolts staged."
        ),
        PhaseReport(
            phase = BuildHousePhase.FRAMING,
            drawingTitle = "Structural Framing Section & Roof Triangle",
            aspectRatio = 760f / 400f,
            drawBlock = { c -> drawBuildPhaseFraming(c, ctxData) },
            materialRows = p3Rows,
            basketLines = listOf(
                "Wall & Partition Studs (16\" o.c.)" to "$totalStuds studs",
                "Wall Plates (top + bottom)" to "${ceilDiv(platesLF, 12.0)} boards (12 ft)",
                "Wall Sheathing + Subfloor 4×8" to "${sheathSheets + subfloorSheets} sheets",
                "House Wrap 9×100 Rolls" to "$wrapRolls rolls",
                "Rafters & Ceiling Joists" to "${rafterPairs * 2 + ceilingJoists + upperJoists} boards"
            ),
            estimatedMaterialCost = p3Mat,
            estimatedLaborAndSubCost = p3Labor,
            crewCutSheet = framingCutSheet,
            inspectionNote = "Check sill seal, >=24\" double-top plate overlaps (IRC R602.3.2; 48\" best practice), king/jack studs at openings, and hurricane ties at every rafter."
        ),
        PhaseReport(
            phase = BuildHousePhase.ROOF_EXTERIOR,
            drawingTitle = "Roof Slope & Front Exterior Elevation",
            aspectRatio = 760f / 390f,
            drawBlock = { c -> drawBuildPhaseRoofExterior(c, ctxData) },
            materialRows = p4Rows,
            basketLines = listOf(
                "Roof Shingles (${formatNumber(roofSquares, 1)} sq)" to "$shingleBundles bundles",
                "Roof Synthetic Underlayment" to "$underRolls rolls",
                "Exterior Siding (net)" to "${formatNumber(sidingSquares, 1)} squares",
                "Seamless Gutters" to "${formatNumber(gutterLF, 0)} lin ft + $downspouts downspouts"
            ),
            estimatedMaterialCost = p4Mat,
            estimatedLaborAndSubCost = p4Labor,
            inspectionNote = "Install ice & water shield at eaves/valleys, flash step walls cleanly, and seal window/door flanges."
        ),
        PhaseReport(
            phase = BuildHousePhase.MEP_ROUGH_INS,
            drawingTitle = "MEP Rough-In Plan (Panel, DWV & HVAC Ducts)",
            aspectRatio = 760f / 420f,
            drawBlock = { c -> drawBuildPhaseMepRoughIn(c, ctxData) },
            materialRows = p5Rows,
            basketLines = listOf(
                "Main Electrical Panel (${panelAmps}A)" to "1 panel + $branchCircuits circuits · $romexCoils coils Romex",
                "Plumbing DWV ($mainDrain) & Supply ($waterService)" to "$dfu DFU rough-in + manifolds",
                "HVAC Rough-In (${acTons}-Ton / ${formatInt(heatBtu.roundToInt())} BTU load)" to if (hvacExceedsResidentialClass) "Exceeds 120k residential class — dual/commercial Manual J" else "1 air handler + trunk & drops"
            ),
            estimatedMaterialCost = p5Mat,
            estimatedLaborAndSubCost = p5Labor,
            inspectionNote = "Add steel nail plates on wires/pipes within 1¼\" of nearest wood edge (NEC 300.4(A)(1)), verify DWV 1/4\" per ft slope & duct bathroom fans outside."
        ),
        PhaseReport(
            phase = BuildHousePhase.INTERIOR_FINISHES,
            drawingTitle = "Interior Room Finishes & Cabinet Layout",
            aspectRatio = 760f / 420f,
            drawBlock = { c -> drawBuildPhaseInteriorFinishes(c, ctxData) },
            materialRows = p6Rows,
            basketLines = listOf(
                "Wall Batt Insulation Rolls" to "$battRolls rolls",
                "Drywall 4×8 Sheets" to "$drySheets sheets",
                "Interior Wall Paint" to "$paintGal gallons",
                "Flooring (+10% waste)" to "${formatNumber(floorSqFt, 0)} sq ft"
            ),
            estimatedMaterialCost = p6Mat,
            estimatedLaborAndSubCost = p6Labor,
            inspectionNote = "Install eave baffles before insulation, verify drywall screw depth, and test GFCI/AFCI & latches on final trim."
        ),
        PhaseReport(
            phase = BuildHousePhase.FINAL_GRADING_LANDSCAPING,
            drawingTitle = "Final Grade Drainage Slope, Drive & Sod",
            aspectRatio = 760f / 440f,
            drawBlock = { c -> drawBuildPhaseFinalGrading(c, ctxData) },
            materialRows = p7Rows,
            basketLines = listOf(
                "Finish Grade Topsoil (6\"+ slope)" to "${formatNumber(topsoilYd, 1)} cu yd",
                if (st.driveSurfaceIdx == 0) "Driveway Crushed Stone" to "${formatNumber(driveGravelTons, 1)} tons"
                else "Driveway 4\" Concrete" to "${formatNumber(driveConcYd, 1)} cu yd",
                "Bed Mulch (3\" deep)" to "${formatNumber(mulchYd, 1)} cu yd",
                "Lawn Sod (${formatInt(sodSqFt.roundToInt())} sq ft)" to "$sodPallets pallets"
            ),
            estimatedMaterialCost = p7Mat,
            estimatedLaborAndSubCost = p7Labor,
            inspectionNote = "Slope final grade >= 6 in over first 10 ft away from all foundation walls. No tree work or clearing included."
        )
    )

    return BuildHouseCalculated(
        valid = valid,
        styleLabel = preset.label,
        l = l,
        w = w,
        stories = stories,
        ceilH = ceilH,
        wallH = wallH,
        pitch = pitch,
        roofStyle = roofStyle,
        bedrooms = st.bedrooms,
        bathrooms = st.bathrooms,
        hasGarage = st.hasGarage,
        hasPorch = st.hasPorch,
        hasPatio = st.hasPatio,
        hasIsland = st.hasIsland,
        livingSqFt = livingSqFt,
        lotL = lotL,
        lotW = lotW,
        setF = setF,
        lotValidationError = lotValidationError,
        tierLabel = tierLabel,
        tierRatePerSqFt = baseRate,
        tierBenchmarkTotal = tierBenchmarkTotal,
        heatBtuRaw = heatBtu,
        hvacExceedsResidentialClass = hvacExceedsResidentialClass,
        excludedScope = BUILD_HOUSE_EXCLUDED_SCOPE,
        phases = phaseReports
    )
}

internal data class BuildCanvasCtx(
    val styleLabel: String,
    val L: Double,
    val W: Double,
    val stories: Int,
    val ceilH: Double,
    val wallH: Double,
    val pitch: Double,
    val roof: String,
    val win: Int,
    val door: Int,
    val rise: Double,
    val slopeLen: Double,
    val roofArea: Double,
    val lotL: Double,
    val lotW: Double,
    val setF: Double,
    val bedrooms: Int,
    val bathrooms: Int,
    val hasGarage: Boolean,
    val hasPorch: Boolean,
    val hasPatio: Boolean,
    val hasIsland: Boolean,
    val driveW: Double,
    val driveConcrete: Boolean,
    val sodSqFt: Double,
    val acTons: Double,
    val panelAmps: Int,
    val mainDrain: String,
    val dfu: Int
)

private fun drawBuildPhaseSitePermits(c: Canvas, d: BuildCanvasCtx) {
    val safeLotL = max(1f, d.lotL.toFloat())
    val safeLotW = max(1f, d.lotW.toFloat())
    val s = min(650f / safeLotL, 290f / safeLotW)
    val w = safeLotL * s
    val h = safeLotW * s
    val x = (760f - w) / 2f
    val y = 30f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.muted, 2.5f))
    val si = 10f * s
    val sf2 = d.setF.toFloat() * s
    val sr = 25f * s
    c.drawRect(x + si, y + sr, x + w - si, y + h - sf2, strokePaint(BpPaintColors.amberGrid, 2f, dashed = true))
    val garW = if (d.hasGarage) 22f * s else 0f
    val hw = d.L.toFloat() * s
    val hh = d.W.toFloat() * s
    val hx = x + (w - (hw + garW)) / 2f
    val hy = y + h - sf2 - hh
    c.drawRect(hx, hy, hx + hw, hy + hh, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(hx, hy, hx + hw, hy + hh, strokePaint(BpPaintColors.amber, 3f))
    if (d.hasGarage) {
        val gh = min(hh, 22f * s)
        c.drawRect(hx + hw, hy + hh - gh, hx + hw + garW, hy + hh, fillPaint(BpPaintColors.greenSoft))
        c.drawRect(hx + hw, hy + hh - gh, hx + hw + garW, hy + hh, strokePaint(BpPaintColors.green, 2.5f))
        c.drawText(tr("GARAGE"), hx + hw + garW / 2f, hy + hh - gh / 2f + 4f, textPaint(BpPaintColors.ink, 11f))
    }
    // 811 Utility Corridor line from street
    val ux = hx + hw * 0.25f
    c.drawLine(ux, y + h, ux, hy + hh, strokePaint(BpPaintColors.blue, 3f, dashed = true))
    c.drawText(tr("811 UTIL"), ux + 32f, (hy + hh + y + h) / 2f, textPaint(BpPaintColors.blue, 11f))
    c.drawText("${d.L.toInt()}×${d.W.toInt()} FT", hx + hw / 2f, hy + hh / 2f + 5f, textPaint(BpPaintColors.ink, 14f))
    c.drawText("Lot ${d.lotL.toInt()}×${d.lotW.toInt()} ft · Front setback ${d.setF.toInt()} ft · Sides 10 ft · Rear 25 ft", 380f, y + h + 26f, textPaint(BpPaintColors.muted, 13f, false))
    c.drawText(tr("— STREET & 811 SERVICE —"), 380f, y + h + 52f, textPaint(BpPaintColors.ink, 15.5f))
    c.drawText(tr("N ↑"), x + w - 16f, y - 10f, textPaint(BpPaintColors.ink, 15f))
}

private fun drawBuildPhaseFoundation(c: Canvas, d: BuildCanvasCtx) {
    val garL = if (d.hasGarage) 22f else 0f
    val s = min(610f / (d.L.toFloat() + garL), 255f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val garPx = garL * s
    val x = (760f - (w + garPx)) / 2f
    val y = 40f
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))
    c.drawRect(x + 9f, y + 9f, x + w - 9f, y + h - 9f, strokePaint(BpPaintColors.amberGrid, 2f))
    // Rebar grid inside main slab
    val pRebar = strokePaint(BpPaintColors.blue, 1.4f, dashed = true)
    var rx = x + 28f
    while (rx < x + w - 16f) {
        c.drawLine(rx, y + 10f, rx, y + h - 10f, pRebar)
        rx += 34f
    }
    var ry = y + 28f
    while (ry < y + h - 16f) {
        c.drawLine(x + 10f, ry, x + w - 10f, ry, pRebar)
        ry += 34f
    }
    if (d.hasGarage) {
        val gh = min(h, 22f * s)
        c.drawRect(x + w, y + h - gh, x + w + garPx, y + h, fillPaint(BpPaintColors.greenSoft))
        c.drawRect(x + w, y + h - gh, x + w + garPx, y + h, strokePaint(BpPaintColors.green, 2.8f))
        c.drawText(tr("GARAGE SLAB"), x + w + garPx / 2f, y + h - gh / 2f + 4f, textPaint(BpPaintColors.green, 11.5f))
    }
    c.drawText(tr("16\" Perimeter Footing · 4\" Slab · #4 Rebar Grid (18\" o.c.)"), 380f, y + h + 30f, textPaint(BpPaintColors.ink, 14.5f))
    c.drawText("${d.L.toInt()}×${d.W.toInt()} ft${if (d.hasGarage) " + 22×22 garage" else ""} · Anchor J-bolts @ 4 ft o.c.", x + (w + garPx) / 2f, y - 14f, textPaint(BpPaintColors.blue, 14f))
}

private fun drawBuildPhaseFraming(c: Canvas, d: BuildCanvasCtx) {
    val gy = 315f
    val sc = min(420f / d.W.toFloat(), 210f / (d.wallH + d.rise).toFloat())
    val wPx = d.W.toFloat() * sc
    val x0 = (760f - wPx) / 2f
    val wallPx = d.wallH.toFloat() * sc
    val risePx = d.rise.toFloat() * sc
    c.drawLine(40f, gy, 720f, gy, strokePaint(BpPaintColors.muted, 2f))
    val pAmber = strokePaint(BpPaintColors.amber, 3f)
    val wallPath = Path().apply {
        moveTo(x0, gy); lineTo(x0, gy - wallPx); lineTo(x0 + wPx, gy - wallPx); lineTo(x0 + wPx, gy)
    }
    c.drawPath(wallPath, pAmber)
    // Stud ticks along cross section base
    val pStud = strokePaint(BpPaintColors.amberGrid, 1.5f)
    var sx = x0 + 20f
    while (sx < x0 + wPx - 12f) {
        c.drawLine(sx, gy - 4f, sx, gy - wallPx, pStud)
        sx += 28f
    }
    val roofPath = Path()
    if (d.roof == "gable") {
        roofPath.moveTo(x0 - 12f, gy - wallPx)
        roofPath.lineTo(x0 + wPx / 2f, gy - wallPx - risePx)
        roofPath.lineTo(x0 + wPx + 12f, gy - wallPx)
    } else {
        roofPath.moveTo(x0 - 12f, gy - wallPx)
        roofPath.lineTo(x0 + wPx * 0.2f, gy - wallPx - risePx)
        roofPath.lineTo(x0 + wPx * 0.8f, gy - wallPx - risePx)
        roofPath.lineTo(x0 + wPx + 12f, gy - wallPx)
    }
    c.drawPath(roofPath, strokePaint(BpPaintColors.green, 3f))
    for (st in 1 until d.stories) {
        val ly = gy - (d.ceilH.toFloat() * sc) * st
        c.drawLine(x0, ly, x0 + wPx, ly, strokePaint(BpPaintColors.blue, 2.5f))
    }
    val pLeft = textPaint(BpPaintColors.ink, 13.5f, true, Paint.Align.LEFT)
    c.drawText("ridge ≈ ${formatNumber(d.wallH + d.rise, 1)} ft (${d.pitch.toInt()}/12)", x0 + wPx + 16f, gy - wallPx - risePx + 4f, pLeft)
    c.drawText("${d.stories} story walls = ${d.wallH.toInt()} ft", x0 + wPx + 16f, gy - wallPx / 2f, pLeft)
    c.drawText(tr("sheathing + house wrap"), x0 + wPx + 16f, gy - 6f, textPaint(BpPaintColors.blue, 13f, true, Paint.Align.LEFT))
    c.drawText("Structural Section (${d.W.toInt()} ft span) · 16\" o.c. framing", 380f, 368f, textPaint(BpPaintColors.ink, 14.5f))
}

private fun drawBuildPhaseRoofExterior(c: Canvas, d: BuildCanvasCtx) {
    val sc = min(560f / d.L.toFloat(), 185f / d.wallH.toFloat())
    val w2 = d.L.toFloat() * sc
    val h2 = d.wallH.toFloat() * sc
    val gy = 292f
    val x2 = (760f - w2) / 2f
    val top = gy - h2
    c.drawLine(30f, gy, 730f, gy, strokePaint(BpPaintColors.muted, 2f))
    c.drawRect(x2, top, x2 + w2, top + h2, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(x2, top, x2 + w2, top + h2, strokePaint(BpPaintColors.amber, 3f))
    val rH = min(h2 * 0.55f, (d.rise.toFloat() * 0.5f) * sc)
    val roofPath = Path().apply {
        moveTo(x2 - 14f, top)
        lineTo(x2 + 12f, top - rH)
        lineTo(x2 + w2 - 12f, top - rH)
        lineTo(x2 + w2 + 14f, top)
        close()
    }
    c.drawPath(roofPath, fillPaint(BpPaintColors.greenSoft))
    c.drawPath(roofPath, strokePaint(BpPaintColors.green, 3f))
    val nw = max(2, (d.win / 3.0).roundToInt())
    val pWinFill = fillPaint(BpPaintColors.blueSoft)
    val pWinStroke = strokePaint(BpPaintColors.blue, 2f)
    for (st in 0 until d.stories) {
        val wy = gy - (st + 0.35f) * (d.ceilH.toFloat() * sc) - 24f
        for (i in 0 until nw) {
            val wx = x2 + (i + 1) * (w2 / (nw + 1)) - 14f
            c.drawRect(wx, wy, wx + 28f, wy + 40f, pWinFill)
            c.drawRect(wx, wy, wx + 28f, wy + 40f, pWinStroke)
        }
    }
    c.drawRect(x2 + w2 / 2f - 18f, gy - 72f, x2 + w2 / 2f + 18f, gy, fillPaint(BpPaintColors.greenSoft))
    c.drawRect(x2 + w2 / 2f - 18f, gy - 72f, x2 + w2 / 2f + 18f, gy, strokePaint(BpPaintColors.green, 2.5f))
    c.drawText(
        "Roof ${formatNumber(d.roofArea, 0)} sq ft (${d.pitch.toInt()}/12 ${d.roof}) · ${d.win} windows · ${d.door} doors",
        380f,
        345f,
        textPaint(BpPaintColors.ink, 14.5f)
    )
}

private fun drawBuildPhaseMepRoughIn(c: Canvas, d: BuildCanvasCtx) {
    val s = min(610f / d.L.toFloat(), 250f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val x = (760f - w) / 2f
    val y = 46f

    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.muted, 2.5f))
    val splitX = x + w * 0.50f
    c.drawLine(splitX, y, splitX, y + h, strokePaint(BpPaintColors.mutedSoft, 1.5f))
    c.drawLine(x, y + h * 0.54f, splitX, y + h * 0.54f, strokePaint(BpPaintColors.mutedSoft, 1.5f))
    c.drawLine(splitX, y + h * 0.62f, x + w, y + h * 0.62f, strokePaint(BpPaintColors.mutedSoft, 1.5f))

    // Electrical Service Panel (Amber) + Home Run Loops
    val pElec = strokePaint(BpPaintColors.amber, 2.5f)
    c.drawRect(x + 6f, y + h - 26f, x + 36f, y + h - 6f, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(x + 6f, y + h - 26f, x + 36f, y + h - 6f, pElec)
    c.drawText("${d.panelAmps}A", x + 21f, y + h - 12f, textPaint(BpPaintColors.amber, 10.5f))
    c.drawLine(x + 21f, y + h - 26f, x + 21f, y + 18f, strokePaint(BpPaintColors.amberGrid, 2f, dashed = true))
    c.drawLine(x + 21f, y + 18f, x + w - 18f, y + 18f, strokePaint(BpPaintColors.amberGrid, 2f, dashed = true))

    // Plumbing Wet Wall & Main Drain (Blue)
    val wetY = y + h * 0.68f
    val pPlumb = strokePaint(BpPaintColors.blue, 3.5f)
    c.drawLine(x + w * 0.25f, wetY, x + w * 0.88f, wetY, pPlumb)
    c.drawCircle(x + w * 0.25f, wetY, 6f, fillPaint(BpPaintColors.blue))
    c.drawText(tr("KIT WET"), x + w * 0.25f, wetY - 11f, textPaint(BpPaintColors.blue, 10.5f))
    c.drawText("BATHS (${d.dfu} DFU · ${d.mainDrain})", x + w * 0.72f, wetY - 11f, textPaint(BpPaintColors.blue, 10.5f))

    // HVAC Central Trunk & Drops (Green)
    val trunkY = y + h * 0.42f
    val pHvac = strokePaint(BpPaintColors.green, 3.2f)
    c.drawLine(x + w * 0.14f, trunkY, x + w * 0.88f, trunkY, pHvac)
    c.drawRect(x + w * 0.08f, trunkY - 12f, x + w * 0.22f, trunkY + 12f, fillPaint(BpPaintColors.greenSoft))
    c.drawRect(x + w * 0.08f, trunkY - 12f, x + w * 0.22f, trunkY + 12f, pHvac)
    c.drawText("HVAC ${d.acTons}T", x + w * 0.15f, trunkY + 4f, textPaint(BpPaintColors.green, 10f))
    listOf(0.32f, 0.58f, 0.78f).forEach { f ->
        val dx = x + w * f
        c.drawLine(dx, trunkY, dx, y + h * 0.22f, strokePaint(BpPaintColors.green, 2f))
        c.drawLine(dx, trunkY, dx, y + h * 0.82f, strokePaint(BpPaintColors.green, 2f))
    }

    c.drawText(
        "Amber = ${d.panelAmps}A Electric · Blue = ${d.mainDrain} DWV Plumbing · Green = ${d.acTons}-Ton HVAC",
        380f,
        y + h + 34f,
        textPaint(BpPaintColors.ink, 13.5f)
    )
}

private fun drawBuildPhaseInteriorFinishes(c: Canvas, d: BuildCanvasCtx) {
    val s = min(610f / d.L.toFloat(), 245f / d.W.toFloat())
    val w = d.L.toFloat() * s
    val h = d.W.toFloat() * s
    val x = (760f - w) / 2f
    val y = 44f
    c.drawRect(x, y, x + w, y + h, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.amber, 3f))
    val pWall = strokePaint(BpPaintColors.ink, 2f)
    val splitX = x + w * 0.50f
    c.drawLine(splitX, y, splitX, y + h, pWall)
    c.drawLine(x, y + h * 0.54f, splitX, y + h * 0.54f, pWall)
    c.drawText(tr("LIVING (DRYWALL / FLOOR)"), x + w * 0.25f, y + h * 0.28f, textPaint(BpPaintColors.ink, 11.5f))
    c.drawText(tr("KITCHEN & CABINETS"), x + w * 0.25f, y + h * 0.70f, textPaint(BpPaintColors.ink, 11.5f))
    if (d.hasIsland) {
        val islW = w * 0.22f
        val islH = max(14f, h * 0.14f)
        c.drawRect(x + w * 0.25f - islW / 2f, y + h * 0.78f, x + w * 0.25f + islW / 2f, y + h * 0.78f + islH, fillPaint(BpPaintColors.blueSoft))
        c.drawRect(x + w * 0.25f - islW / 2f, y + h * 0.78f, x + w * 0.25f + islW / 2f, y + h * 0.78f + islH, strokePaint(BpPaintColors.blue, 2f))
        c.drawText(tr("ISLAND"), x + w * 0.25f, y + h * 0.78f + islH * 0.68f, textPaint(BpPaintColors.blue, 10f))
    }
    val bedAreaH = h * 0.64f
    c.drawLine(splitX, y + bedAreaH, x + w, y + bedAreaH, pWall)
    val bedCols = d.bedrooms.coerceIn(1, 5)
    val bedCellW = (w * 0.50f) / bedCols
    for (i in 0 until bedCols) {
        if (i > 0) c.drawLine(splitX + i * bedCellW, y, splitX + i * bedCellW, y + bedAreaH, pWall)
        c.drawText(if (i == 0) "PRIMARY" else "BED ${i + 1}", splitX + (i + 0.5f) * bedCellW, y + bedAreaH * 0.54f, textPaint(BpPaintColors.ink, 10.5f))
    }
    val bathCols = d.bathrooms.coerceIn(1, 4)
    val bathCellW = (w * 0.50f) / bathCols
    for (j in 0 until bathCols) {
        if (j > 0) c.drawLine(splitX + j * bathCellW, y + bedAreaH, splitX + j * bathCellW, y + h, pWall)
        c.drawText("BATH ${j + 1}", splitX + (j + 0.5f) * bathCellW, y + bedAreaH + (h - bedAreaH) * 0.58f, textPaint(BpPaintColors.blue, 10.5f))
    }
    c.drawText(
        "R-38 Insulation · Drywall · Paint · Trim · ${formatNumber(d.L * d.W * d.stories, 0)} sq ft Flooring",
        380f,
        y + h + 34f,
        textPaint(BpPaintColors.muted, 13.5f, false)
    )
}

// STRICTLY NO TREE WORK: shows finish grade slope arrows away from house, driveway, mulch beds, walkway & sod only.
private fun drawBuildPhaseFinalGrading(c: Canvas, d: BuildCanvasCtx) {
    val safeLotL = max(1f, d.lotL.toFloat())
    val safeLotW = max(1f, d.lotW.toFloat())
    val s = min(660f / safeLotL, 310f / safeLotW)
    val w = safeLotL * s
    val h = safeLotW * s
    val x = (760f - w) / 2f
    val y = 28f
    c.drawRect(x, y, x + w, y + h, fillPaint(BpPaintColors.greenLawn))
    c.drawRect(x, y, x + w, y + h, strokePaint(BpPaintColors.muted, 2f))

    val garW = if (d.hasGarage) 22f * s else 0f
    val hw = d.L.toFloat() * s
    val hh = d.W.toFloat() * s
    val hx = x + (w - (hw + garW)) / 2f
    val hy = y + h - d.setF.toFloat() * s - hh

    // Mulch beds hugging front & back
    val bw = 4f * s
    c.drawRect(hx, hy - bw, hx + hw, hy, fillPaint(BpPaintColors.brownBed))
    c.drawRect(hx, hy + hh, hx + hw, hy + hh + bw, fillPaint(BpPaintColors.brownBed))

    // Driveway (Gravel or Concrete)
    val dw = d.driveW.toFloat() * s
    val dx = if (d.hasGarage) hx + hw + (garW - dw) / 2f else x + 8f * s
    c.drawRect(dx, hy + hh, dx + dw, y + h, fillPaint(if (d.driveConcrete) BpPaintColors.blueSoft else BpPaintColors.mutedSoft))
    c.drawRect(dx, hy + hh, dx + dw, y + h, strokePaint(BpPaintColors.ink, 1.8f))

    // House footprint
    c.drawRect(hx, hy, hx + hw + garW, hy + hh, fillPaint(BpPaintColors.amberSoft))
    c.drawRect(hx, hy, hx + hw + garW, hy + hh, strokePaint(BpPaintColors.amber, 3f))
    c.drawText(tr("HOUSE"), hx + hw / 2f, hy + hh / 2f + 5f, textPaint(BpPaintColors.ink, 13.5f))

    // Positive drainage slope arrows pointing AWAY from all 4 foundation sides
    val pSlope = strokePaint(BpPaintColors.blue, 2.5f)
    val midX = hx + (hw + garW) / 2f
    val midY = hy + hh / 2f
    // North/Rear arrow
    c.drawLine(midX, hy - bw - 4f, midX, hy - bw - 22f, pSlope)
    c.drawText(tr("↑ 6\" FALL"), midX, hy - bw - 26f, textPaint(BpPaintColors.blue, 10.5f))
    // West/Left arrow
    c.drawLine(hx - 6f, midY, hx - 26f, midY, pSlope)
    c.drawText("←", hx - 32f, midY + 4f, textPaint(BpPaintColors.blue, 13f))
    // East/Right arrow
    c.drawLine(hx + hw + garW + 6f, midY, hx + hw + garW + 26f, midY, pSlope)
    c.drawText("→", hx + hw + garW + 32f, midY + 4f, textPaint(BpPaintColors.blue, 13f))

    c.drawText(
        "Blue arrows = 6\"+ finish grade drainage fall · Brown = mulch beds · Green = ${formatInt(d.sodSqFt.roundToInt())} sq ft sod (NO tree work)",
        380f,
        y + h + 26f,
        textPaint(BpPaintColors.muted, 12.5f, false)
    )
    c.drawText(tr("— STREET & DRIVEWAY APRON —"), 380f, y + h + 50f, textPaint(BpPaintColors.ink, 15.5f))
}
