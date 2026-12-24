package com.example.model

import kotlinx.serialization.Serializable
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

enum class WorkspaceTab(
    val id: String,
    val title: String,
    val badgeEmoji: String
) {
    BUILD("build", "Build", "🛠️"),
    PLANS("plans", "Plans", "🗺️"),
    JOB_HUB("jobhub", "Job Hub", "🧺"),
    ACADEMY("academy", "Academy", "🎓")
}

enum class UserRole(
    val id: String,
    val label: String,
    val shortLabel: String,
    val hint: String
) {
    BUILDER(
        id = "builder",
        label = "👷 Builder & Crew",
        shortLabel = "👷 Builder",
        hint = "Full 64-tool trade deck, Build-a-House, customizable houses, cupboards, Crew QR & bids"
    ),
    HOMEOWNER(
        id = "homeowner",
        label = "🏠 Homeowner",
        shortLabel = "🏠 Homeowner",
        hint = "Quote Check, kitchen/bath planning, house ideas & outdoor yard tools"
    ),
    SCHOOL(
        id = "school",
        label = "🎓 School & Math",
        shortLabel = "🎓 School",
        hint = "Interactive X-Y algebra/geometry grid, shop quizzes & printable worksheets"
    );

    fun curatedTrades(): List<TradeCategory> = when (this) {
        BUILDER -> listOf(
            TradeCategory.FRAMING,
            TradeCategory.CONCRETE,
            TradeCategory.ROOF_SHELL,
            TradeCategory.BLUEPRINT,
            TradeCategory.KITCHEN_BATH,
            TradeCategory.FINISH,
            TradeCategory.FLOORING,
            TradeCategory.SITE,
            TradeCategory.MEP,
            TradeCategory.FENCE,
            TradeCategory.BARN,
            TradeCategory.LANDSCAPING,
            TradeCategory.FIELD_KIT,
            TradeCategory.BID,
            TradeCategory.BUDGET
        )
        HOMEOWNER -> listOf(
            TradeCategory.QUOTE_CHECK,
            TradeCategory.BUDGET,
            TradeCategory.KITCHEN_BATH,
            TradeCategory.BLUEPRINT,
            TradeCategory.FLOORING,
            TradeCategory.FINISH,
            TradeCategory.LANDSCAPING,
            TradeCategory.FENCE,
            TradeCategory.SITE,
            TradeCategory.CONCRETE,
            TradeCategory.ROOF_SHELL
        )
        SCHOOL -> listOf(
            TradeCategory.FIELD_KIT,
            TradeCategory.FRAMING,
            TradeCategory.BLUEPRINT,
            TradeCategory.CONCRETE,
            TradeCategory.ROOF_SHELL,
            TradeCategory.KITCHEN_BATH,
            TradeCategory.FLOORING
        )
    }
}

enum class TradeCategory(
    val id: String,
    val emoji: String,
    val titleEn: String,
    val titleEs: String
) {
    ALL("all", "📋", "All Tools", "Todas las Herramientas"),
    CONCRETE("concrete", "🧱", "Concrete", "Concreto"),
    FENCE("fence", "🚧", "Fence", "Cerca"),
    LANDSCAPING("landscaping", "🌱", "Landscaping", "Jardinería"),
    FRAMING("framing", "🔨", "Framing", "Estructura"),
    FLOORING("flooring", "📐", "Flooring", "Pisos"),
    FINISH("finish", "🪟", "Finish Work", "Acabados"),
    KITCHEN_BATH("kitchenbath", "🛁", "Kitchen & Bath", "Cocina y Baño"),
    BARN("barn", "🏚️", "Pole Barn", "Granero"),
    BLUEPRINT("blueprint", "🗺️", "Blueprint Studio", "Planos"),
    ROOF_SHELL("roofshell", "🏠", "Roof & Shell", "Techo y Exterior"),
    SITE("site", "🚜", "Site & Deck", "Terreno y Terraza"),
    MEP("mep", "⚡", "MEP", "Sistemas"),
    BUDGET("budget", "💰", "Budget", "Presupuesto"),
    QUOTE_CHECK("quotecheck", "✅", "Quote Check", "Revisar Cotización"),
    BASKET("basket", "🧺", "Project Basket", "Lista del Proyecto"),
    CREW_QR("crewqr", "📲", "Crew QR", "QR Equipo"),
    FIELD_KIT("fieldkit", "🧰", "Field Kit", "Kit de Obra"),
    BID("bid", "💼", "Bid & Pro", "Cotizar y Pro");

    fun label(isSpanish: Boolean): String = if (isSpanish) "$emoji $titleEs" else "$emoji $titleEn"
}

enum class ToolId(
    val trade: TradeCategory,
    val titleEn: String,
    val subEn: String,
    val supportsBasketAndCheck: Boolean = true
) {
    CONCRETE_SLAB(TradeCategory.CONCRETE, "Concrete Slab", "Bags or yards — with the slab drawn to scale."),
    CONCRETE_WALL(TradeCategory.CONCRETE, "Concrete Wall / Footing", "A straight run — foundation wall, footing, or curb."),
    BLOCK_WALL(TradeCategory.CONCRETE, "Block Wall — CMU & Mortar", "Concrete block count, mortar bags, and grout if you're filling cells."),
    REBAR_GRID(TradeCategory.CONCRETE, "Rebar — Slab Grid", "Bars both ways, total footage, 20 ft sticks with laps, and weight."),
    ROUND_CONCRETE_ARCH(TradeCategory.CONCRETE, "Sonotubes, Round Slabs & Arches", "Pier footings, circular patios/forms, and exact arch radius & layout points — drawn to scale."),

    FENCE_RUN(TradeCategory.FENCE, "Fence Run — Panels or Pickets", "Posts, panels or pickets, rails (picket style), and post concrete — schematic layout."),

    MULCH_GRAVEL(TradeCategory.LANDSCAPING, "Mulch, Gravel & Topsoil", "Cubic yards for the truck, bags for the car — bed drawn to scale."),
    SOD(TradeCategory.LANDSCAPING, "Sod", "Rolls or pallets for the yard — measured, not guessed."),
    PAVER_PATIO(TradeCategory.LANDSCAPING, "Paver Patio", "Pavers, base gravel, and bedding sand — the whole sandwich."),

    STUD_WALL(TradeCategory.FRAMING, "Stud Wall", "Studs, plates, and sheathing — wall drawn with every stud."),
    STAIR_STRINGER(TradeCategory.FRAMING, "Stair Stringer & Step Layout", "Risers, treads, and stringers — drawn and checked to IRC."),
    BOARD_FEET(TradeCategory.FRAMING, "Board Feet", "For the lumber yard run — schematic board diagram."),
    FLOOR_FRAMING(TradeCategory.FRAMING, "Floor Framing — Joists & Subfloor", "Joist count with a span check, rim board, center beam if the span needs one, and subfloor sheets."),
    SQUARE_UP_RAKE(TradeCategory.FRAMING, "Square-Up 3-4-5 & Gable Rake Wall", "Corner-to-corner diagonal check plus every decreasing gable rake stud cut length — drawn and ready for Crew QR."),

    FLOORING_LAYOUT(TradeCategory.FLOORING, "Flooring Layout", "The room, the rows, the waste — drawn. Straight lay at 10% waste."),
    ON_THE_45(TradeCategory.FLOORING, "On The 45 — Diagonal Floor Planner ⭐", "The flagship. A 45° diagonal strip layout across your room — boards, boxes, and the waste figured honestly."),
    TILE(TradeCategory.FLOORING, "Tile", "Tiles, thinset, and grout for floors and showers."),

    KITCHEN_CABINETS(TradeCategory.FINISH, "Kitchen Cabinets & Countertop", "Cabinet count from your runs — base, wall, tall — plus countertop square feet."),
    TRIM(TradeCategory.FINISH, "Trim — Baseboard & Casing", "Linear feet for the room, with the cuts figured in."),
    PAINT(TradeCategory.FINISH, "Paint", "Gallons for the walls, ceiling figured separate."),
    DRYWALL(TradeCategory.FINISH, "Drywall", "Sheets for walls and ceiling."),

    BACKSPLASH(TradeCategory.KITCHEN_BATH, "Kitchen Backsplash", "Tiles and grout for the wall between counter and cabinets."),
    SHOWER_SURROUND(TradeCategory.KITCHEN_BATH, "Shower / Tub Surround Tile", "Tile for the wet walls — tub surround or walk-in shower."),
    BATH_FLOOR_VANITY(TradeCategory.KITCHEN_BATH, "Bathroom Floor & Vanity Top", "Floor tile plus the vanity top size to order."),
    KITCHEN_CUPBOARD_INSTALL(TradeCategory.KITCHEN_BATH, "Kitchen Cupboard Install Planner", "Straight, L-shape, U-shape & island cupboard layout — 54\" wall ledger, ceiling crown gap, stud screw X-marks, hardware & Crew QR."),

    POLE_BARN(TradeCategory.BARN, "Pole Barn Estimator", "Posts, girts, purlins, and metal — a planning list for the whole shell."),

    BUILD_A_HOUSE(TradeCategory.BLUEPRINT, "Build-a-House Mode", "Guided 7-phase build from footprint & permits through foundation, framing, roof, MEP rough-ins, finishes & final grading — with drawn plans, materials, rolling budget & photo log.", false),
    BLUEPRINT_POLE_BARN(TradeCategory.BLUEPRINT, "Blueprint Studio — Pole Building", "Design the whole building: floor plan, both elevations, roof plan, and the full materials list.", false),
    BLUEPRINT_HOUSE(TradeCategory.BLUEPRINT, "Blueprint Studio — House", "Design a whole house: floor plan, all four elevations, roof plan, and a whole-house materials rollup — foundation to finishes.", false),
    BLUEPRINT_LANDSCAPING(TradeCategory.BLUEPRINT, "Blueprint Studio — Landscaping", "Lay out the whole lot: house, driveway, patio, beds and fence on one plan — with the full materials list.", false),

    ROOFING_SHINGLES(TradeCategory.ROOF_SHELL, "Roofing — Shingles", "Squares, bundles, underlayment, ice & water, ridge cap and drip edge — roof diagram is schematic, not to scale."),
    RAFTER_FRAMING(TradeCategory.ROOF_SHELL, "Rafter & Roof Framing", "Common rafter length with the tail, rafter count, ridge board and ceiling joists — triangle drawn true."),
    HIP_VALLEY_RAFTERS(TradeCategory.ROOF_SHELL, "Hip, Valley & Jack Rafters", "Hip/valley runs, plumb/seat/cheek angles, and every decreasing jack rafter cut length — drawn and ready for Crew QR."),
    WALL_SHEATHING(TradeCategory.ROOF_SHELL, "Wall Sheathing & House Wrap", "Sheets for the outside walls, gables included, plus wrap rolls."),
    SIDING_SOFFIT(TradeCategory.ROOF_SHELL, "Siding & Soffit", "Squares of siding with the openings taken out, plus soffit, fascia and J-channel."),
    INSULATION(TradeCategory.ROOF_SHELL, "Insulation — Walls & Attic", "Batts for the walls, blown-in for the attic, openings taken out."),
    METAL_ROOFING(TradeCategory.ROOF_SHELL, "Metal Roofing — Panels", "Panel count and lengths, trim, and screws for a standing-seam or ag-panel roof."),
    GUTTERS(TradeCategory.ROOF_SHELL, "Gutters & Downspouts", "Gutter footage, sections, downspouts, elbows and hangers for the eaves."),

    EXCAVATION(TradeCategory.SITE, "Excavation & Earthwork", "Dig volume, swelled loose yards, and truck loads — dirt grows when you dig it."),
    DECK_BUILDER(TradeCategory.SITE, "Deck Builder", "Decking boards drawn row by row, joists, beams, posts, footing concrete and railing."),
    DRIVEWAY(TradeCategory.SITE, "Driveway — Gravel, Concrete or Asphalt", "Tons or yards for the whole drive, drawn to scale."),
    LASER_GRADE_CUT_FILL(TradeCategory.SITE, "Laser Transit Grade & Cut/Fill Sheet", "Shoot rod readings across corners & stations — instant cut/fill in inches and pad yards/tons."),

    ELECTRICAL_LOAD(TradeCategory.MEP, "Electrical — Service Load Estimate", "Planning-level NEC-style load math: what size panel the house wants."),
    CONDUIT_BEND_OFFSET(TradeCategory.MEP, "Conduit Offset, Saddle & 90° Stub-Up", "Exact bend multipliers, shrink, 3-point saddles & stub-up take-ups with scale marks for Crew QR."),
    PLUMBING_DFU(TradeCategory.MEP, "Plumbing — Fixture Units & Pipe Size", "Count the fixtures, get the drainage fixture units and the planning pipe sizes."),
    HVAC_SIZE(TradeCategory.MEP, "HVAC — Size Estimate", "Rule-of-thumb furnace and AC sizing by climate and insulation."),
    SEPTIC(TradeCategory.MEP, "Septic — Tank & Field Size", "Tank gallons and drain-field trench length by bedrooms and soil."),

    BUDGET_ESTIMATOR(TradeCategory.BUDGET, "Whole-House Budget Estimator", "The whole build, phase by phase — so a homeowner can see where a quote's money is supposed to go, and a builder can sanity-check his own bid."),

    QUOTE_CHECK(TradeCategory.QUOTE_CHECK, "Quote Check — for Homeowners", "Got a contractor's quote? Put the job measurements in, then the quantity from his line item. Checks materials math only.", false),

    PROJECT_BASKET(TradeCategory.BASKET, "Project Basket — the Whole Job, One List", "Run any tools you need, tap “Add to Basket” on each one, and they pile up here as a single lumber-yard list.", false),
    PRICE_BOOK(TradeCategory.BASKET, "Your Price Book — Dollar Totals", "Set what YOU pay for the common stuff. When you add a tool's list to the basket, My Mastermind estimates that line's cost from your prices.", false),
    MID_JOB_SHORT(TradeCategory.BASKET, "Mid-Job: What Am I Short?", "The second-trip calculator. The job needs it, you already bought some — here's what's actually left to get.", false),

    CREW_QR(TradeCategory.CREW_QR, "Crew QR — Cut Sheet & Blueprint Handoff", "Snap the foreman's QR code for instant cuts & instructions — or generate a QR from any layout or blueprint for your saw crew.", false),

    DIGITAL_LEVEL_PITCH(TradeCategory.FIELD_KIT, "Digital Level, Plumb & Pitch Finder", "Live sensor bubble level, vertical plumb check, and instant x/12 roof pitch reader — with Hold and Zero.", false),
    TAPE_MATH_SPACER(TradeCategory.FIELD_KIT, "Tape-Measure Math & Equal Spacer", "Add, subtract, multiply or divide feet-inch fractions — or split any span into equal centers/gaps for balusters, shelves & lights.", false),
    UNIT_CONVERTER(TradeCategory.FIELD_KIT, "Jobsite Unit & Metric Converter", "Convert metric specs (mm/cm/m) to exact 1/16\" tape fractions, plus area, volume, slope and weight.", false),
    FIELD_REFERENCE(TradeCategory.FIELD_KIT, "Pocket Trade Cheat Sheets", "No-signal quick reference: wire & breaker sizes, drill bits & anchors, nails & saw blades, drain slope and mix ratios.", false),
    JOBSITE_CHECKLIST(TradeCategory.FIELD_KIT, "Inspection & Punch-List Sign-Off", "Pre-pour, framing, deck safety, rough-in MEP & final walkthrough checklists plus custom punch items — printable with Pro letterhead.", false),
    JOB_PHOTO_LOG(TradeCategory.FIELD_KIT, "Pre-Cover Photo Proof & Job Log", "Timestamped rebar, rough-in, before/after & walkthrough photos saved per job — export Pro Photo Proof PDFs.", false),
    WORKFORCE_LAB(TradeCategory.FIELD_KIT, "Trade School & Workforce Lab", "Interactive jobsite math drills, worked-out formulas, printable student shop worksheets & instructor answer keys.", false),

    LABOR_BID(TradeCategory.BID, "Labor & Bid Calculator", "Turns a quantity into man-hours, a loaded labor cost, and a bid price with your overhead & profit on top.", false),
    JOB_EXPENSES(TradeCategory.BID, "Receipt & Profit Tracker", "Log supply house receipts, subs & dump fees per job and watch live profit margin against your bid.", false),
    SHORT_LOAD_PACK(TradeCategory.BID, "Short-Load & Pack Helper", "The supply yard charges for how they sell it, not how you need it. Check the load before you call.", false),
    PERMIT_FROST_811(TradeCategory.BID, "Permit, Frost & 811 Checklist", "Before you dig or order: footings above the frost line, a missing permit, and buried lines.", false);
}

@Serializable
data class BasketItem(
    val id: Long,
    val title: String,
    val text: String,
    val costText: String = "",
    val checked: Boolean = false,
    val deliveryStatus: String = "needed",
    val vendor: String = "",
    val etaLabel: String = "",
    val deliveryNote: String = ""
) {
    fun effectiveDeliveryStatus(): String = when {
        deliveryStatus.equals("delivered", ignoreCase = true) || checked -> "delivered"
        deliveryStatus.equals("ordered", ignoreCase = true) -> "ordered"
        else -> "needed"
    }
}

@Serializable
data class JobExpense(
    val id: Long,
    val vendor: String,
    val category: String,
    val amount: Double,
    val dateLabel: String = ""
)

@Serializable
data class JobPhotoEntry(
    val id: Long,
    val phaseTag: String,
    val caption: String,
    val timestampLabel: String,
    val filePath: String,
    val timestampSource: String = "saved" // "exif_capture" or "saved"
)

@Serializable
data class ProgressInvoice(
    val id: Long,
    val title: String,
    val milestoneType: String = "Progress Draw",
    val amount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val status: String = "unpaid", // unpaid, partial, paid
    val dueDateLabel: String = "Due on receipt",
    val notes: String = "",
    val createdLabel: String = ""
)

@Serializable
data class CrewTimeLog(
    val id: Long,
    val dateLabel: String = "",
    val crewName: String = "Crew",
    val workers: Int = 2,
    val hours: Double = 8.0,
    val loadedRate: Double = 35.0,
    val note: String = ""
) {
    val totalLaborCost: Double
        get() = (workers.coerceAtLeast(1) * hours.coerceAtLeast(0.0) * loadedRate.coerceAtLeast(0.0))
}

@Serializable
data class SafetySignOff(
    val id: Long,
    val topicTitle: String,
    val tradeTag: String = "General Jobsite",
    val crewNames: String = "",
    val dateLabel: String = "",
    val notes: String = ""
)

@Serializable
data class JobTimerEntry(
    val id: Long,
    val title: String,
    val category: String = "Concrete Cure",
    val startedAtMillis: Long = 0L,
    val targetHours: Double = 24.0,
    val note: String = ""
)

@Serializable
data class PunchSignOffRecord(
    val phase: String,
    val signerName: String = "",
    val signatureBase64: String = "",
    val signedDateLabel: String = ""
)

@Serializable
data class ChangeOrderRecord(
    val id: Long,
    val number: Int,
    val dateLabel: String,
    val title: String,
    val description: String,
    val amount: Double,
    val clientInitials: String = "",
    val initialsTimestampLabel: String = "",
    val status: String = "pending" // "pending", "approved", "declined"
) {
    val displayCode: String get() = "CO-${number.toString().padStart(3, '0')}"
}

@Serializable
data class SavedProject(
    val id: Long,
    val name: String,
    val items: List<BasketItem> = emptyList(),
    val expenses: List<JobExpense> = emptyList(),
    val quotedBidAmount: String = "",
    val photoLog: List<JobPhotoEntry> = emptyList(),
    val clientName: String = "",
    val clientPhone: String = "",
    val jobAddress: String = "",
    val gateNote: String = "",
    val invoices: List<ProgressInvoice> = emptyList(),
    val crewLogs: List<CrewTimeLog> = emptyList(),
    val housePlan: BuildHousePlanState? = null,
    val safetySignOffs: List<SafetySignOff> = emptyList(),
    val timers: List<JobTimerEntry> = emptyList(),
    val clientSignatureBase64: String = "",
    val checklistItems: List<ChecklistItemState> = emptyList(),
    val punchSignOffs: List<PunchSignOffRecord> = emptyList(),
    val changeOrders: List<ChangeOrderRecord> = emptyList()
)

@Serializable
data class PriceBook(
    val yd: Double = 165.0,
    val bag: Double = 6.0,
    val bundle: Double = 38.0,
    val sheet: Double = 18.0,
    val sheetDry: Double = 14.0,
    val stud: Double = 4.50,
    val board: Double = 12.0,
    val block: Double = 2.60,
    val rollWrap: Double = 120.0,
    val rollBatt: Double = 55.0,
    val roll: Double = 95.0,
    val square: Double = 180.0,
    val gallon: Double = 38.0,
    val panel: Double = 65.0,
    val post: Double = 14.0,
    val box: Double = 45.0,
    val ton: Double = 28.0,
    val stick: Double = 9.0,
    val linFt: Double = 2.60,
    val door: Double = 320.0,
    val window: Double = 390.0,
    val pallet: Double = 265.0,
    val sqFtFinish: Double = 4.25,
    val cabinetLf: Double = 285.0,
    val circuit: Double = 145.0
)

/**
 * Tape-measure & fraction parser matching v19 in index.html:
 * Supports decimals ("12.5"), fractions ("3/4", "7 1/4", "7-1/4"), and feet+inches ("12' 6 1/2\"").
 */
object TapeMeasureParser {
    private fun parseFrac(raw: String): Double? {
        val s = raw.trim().replace("-", " ")
        if (s.isEmpty()) return null
        val parts = s.split(Regex("\\s+"))
        if (parts.size == 1) {
            val p = parts[0]
            if ('/' in p) {
                val ab = p.split('/')
                if (ab.size != 2) return null
                val a = ab[0].toDoubleOrNull() ?: return null
                val b = ab[1].toDoubleOrNull() ?: return null
                if (b == 0.0) return null
                return a / b
            }
            return p.toDoubleOrNull()
        }
        if (parts.size == 2) {
            val whole = parts[0].toDoubleOrNull() ?: return null
            val ab = parts[1].split('/')
            if (ab.size != 2) return null
            val a = ab[0].toDoubleOrNull() ?: return null
            val b = ab[1].toDoubleOrNull() ?: return null
            if (b == 0.0) return null
            return whole + a / b
        }
        return null
    }

    fun parseMeasure(raw: String, isFeetField: Boolean): Double? {
        val cleaned = raw.trim()
            .replace("\u2033", "")
            .replace("\"", "")
            .replace(",", "")
        if (cleaned.isEmpty()) return null
        val ftMatch = Regex("^(\\d+(?:\\.\\d+)?)\\s*'\\s*(.*)$").find(cleaned)
        if (ftMatch != null) {
            if (!isFeetField) return null
            val f = ftMatch.groupValues[1].toDoubleOrNull() ?: return null
            val rest = ftMatch.groupValues[2].trim()
            if (rest.isEmpty()) return f
            val inches = parseFrac(rest) ?: return null
            return f + inches / 12.0
        }
        return parseFrac(cleaned)
    }

    fun parseOrZero(raw: String, isFeetField: Boolean = false): Double {
        val v = parseMeasure(raw, isFeetField) ?: raw.trim().toDoubleOrNull() ?: 0.0
        return if (v.isFinite() && v >= 0.0) v else 0.0
    }
}

data class QuantityPair(val qty: Double, val unit: String)

object MaterialEstimator {
    private val priceRegex = Regex(
        """([\d,]+(?:\.\d+)?)\s*(cu yd|bags|bundles|sheets|studs|boards|blocks|rolls|squares|gallons|panels|posts|boxes|tons|sticks|lin ft|doors|door|windows|window|pallets|pallet|sq ft|circuits|circuit)\b""",
        RegexOption.IGNORE_CASE
    )

    private val pairRegex = Regex(
        """([\d,]+(?:\.\d+)?)\s*(cu yd|cu ft|sq ft|lin ft|bundles|rolls|sheets|bags|blocks|boards|posts|panels|studs|gallons|gal|tons|loads|pieces|pcs|lb|squares|doors|windows|pallets|circuits)\b""",
        RegexOption.IGNORE_CASE
    )

    fun estimateCost(title: String, text: String, pb: PriceBook): String {
        val isCabinet = "Cabinet" in title || "Cupboard" in title || "Cabinet" in text
        val prices = mapOf(
            "cu yd" to pb.yd,
            "bags" to pb.bag,
            "bundles" to pb.bundle,
            "sheets" to if ("Drywall" in title) pb.sheetDry else pb.sheet,
            "studs" to pb.stud,
            "boards" to pb.board,
            "blocks" to pb.block,
            "rolls" to when {
                "Insulation" in title -> pb.rollBatt
                "Sheathing" in title -> pb.rollWrap
                else -> pb.roll
            },
            "squares" to pb.square,
            "gallons" to pb.gallon,
            "panels" to pb.panel,
            "posts" to pb.post,
            "boxes" to pb.box,
            "tons" to if ("Excavation" in title) 0.0 else pb.ton,
            "sticks" to pb.stick,
            "lin ft" to if (isCabinet) pb.cabinetLf else pb.linFt,
            "doors" to pb.door,
            "windows" to pb.window,
            "pallets" to pb.pallet,
            "sq ft" to pb.sqFtFinish,
            "circuits" to pb.circuit
        )
        val seen = mutableMapOf<String, Double>()
        for (m in priceRegex.findAll(text)) {
            val q = m.groupValues[1].replace(",", "").toDoubleOrNull() ?: continue
            val rawUnit = m.groupValues[2].lowercase()
            val u = when (rawUnit) {
                "door" -> "doors"
                "window" -> "windows"
                "pallet" -> "pallets"
                "circuit" -> "circuits"
                else -> rawUnit
            }
            if ((seen[u] ?: 0.0) < q) seen[u] = q
        }
        val hasStructuralOrPackagedLin = listOf("boards", "studs", "panels", "posts", "sticks").any { it in seen }
        val hasPackagedArea = listOf("boxes", "bundles", "sheets", "cu yd", "gallons", "squares", "pallets", "boards", "rolls").any { it in seen }
        val hasBulkOrPack = listOf("bundles", "bags").any { it in seen }

        var total = 0.0
        for ((u, q) in seen) {
            if (u == "lin ft" && hasStructuralOrPackagedLin && !isCabinet) continue
            if (u == "sq ft" && hasPackagedArea) continue
            if (u == "pallets" && hasBulkOrPack) continue
            val p = prices[u] ?: 0.0
            if (p > 0) total += q * p
        }
        return if (total > 0.0) total.roundToInt().toString() else ""
    }

    fun extractPairs(text: String): List<QuantityPair> {
        val best = linkedMapOf<String, Double>()
        for (m in pairRegex.findAll(text)) {
            val v = m.groupValues[1].replace(",", "").toDoubleOrNull() ?: continue
            val u = m.groupValues[2].lowercase()
            if (v.isFinite() && ((best[u] ?: 0.0) < v)) {
                best[u] = v
            }
        }
        return best.map { (u, q) -> QuantityPair(q, u) }
    }

    fun judgeInlineQuote(expected: Double, unit: String, quoted: Double): Triple<String, Boolean, Double>? {
        if (expected <= 0.0 || quoted <= 0.0) return null
        val isBulk = unit in listOf("cu yd", "cu ft", "tons", "loads", "gal", "gallons", "lb")
        val isSheet = unit in listOf("sheets", "rolls")
        val cat = if (isBulk) 0.15 else if (isSheet) 0.12 else 0.10
        val top = expected * (1.0 + cat)
        val status = when {
            quoted < expected * 0.85 -> "UNDER THE MATH"
            quoted <= top -> "IN RANGE"
            quoted <= top * 1.15 -> "A LITTLE HIGH"
            else -> "WELL ABOVE RANGE"
        }
        return Triple(status, status == "IN RANGE", (top * 10.0).roundToInt() / 10.0)
    }
}

fun formatNumber(value: Double, decimals: Int = 2): String {
    if (!value.isFinite()) return "0"
    val rounded = when (decimals) {
        0 -> value.roundToInt().toDouble()
        1 -> (value * 10.0).roundToInt() / 10.0
        else -> (value * 100.0).roundToInt() / 100.0
    }
    return if (decimals == 0) {
        String.format(java.util.Locale.US, "%,d", rounded.roundToInt())
    } else {
        val str = String.format(java.util.Locale.US, "%,.${decimals}f", rounded)
        str
    }
}

fun formatInt(value: Int): String = String.format(java.util.Locale.US, "%,d", value)
fun formatInt(value: Long): String = String.format(java.util.Locale.US, "%,d", value)
fun ceilDiv(num: Double, den: Double): Int = if (den <= 0) 0 else ceil(num / den).toInt()
fun floorDiv(num: Double, den: Double): Int = if (den <= 0) 0 else floor(num / den).toInt()
