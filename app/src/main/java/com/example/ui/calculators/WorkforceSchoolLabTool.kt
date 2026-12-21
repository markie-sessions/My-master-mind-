package com.example.ui.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcademyProgress
import com.example.model.CrewCutSheet
import com.example.model.CutItem
import com.example.model.FieldUiCopy
import com.example.model.Localization
import com.example.model.ToolId
import com.example.model.TranslatedClassroomLabs
import com.example.model.TranslatedOshaAndDrillsBank
import com.example.model.TranslatedQuizBank
import com.example.ui.components.LocalLanguageCode
import com.example.ui.components.LocalProAccess
import com.example.ui.components.LocalSendCutSheetToCrewQr
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ClassroomLabUnit(
    val unitTitle: String,
    val tradeFocus: String,
    val scenarioPrompt: String,
    val problems: List<Pair<String, String>>, // Question ->Worked Answer
    val qrSheet: CrewCutSheet
)

private val CLASSROOM_LABS = listOf(
    ClassroomLabUnit(
        unitTitle = "Lab 1: Concrete Slab & Footing Takeoff",
        tradeFocus = "Concrete & Site Foundations",
        scenarioPrompt = "Your crew is pouring a 24' × 30' detached garage slab at 4\" thick with thickened 12\"×12\" perimeter edges. Allow 10% waste.",
        problems = listOf(
            "Calculate flat slab concrete volume (cu yd) before waste" to "24 × 30 × (4/12) = 240 cu ft ÷ 27 = 8.89 cu yd",
            "Add 10% field/spillage waste and round up to nearest 1/2 yard" to "8.89 × 1.10 = 9.78 → Order 10.0 cu yd",
            "Find 3-4-5 diagonal squareness check across the 24' × 30' corners" to "√(24² + 30²) = √1476 = 38.42 ft = 38' 5\"",
            "How many 20' sticks of #4 rebar are needed for a 24\" OC grid (12\" lap, 3\" edge clear)?" to "13 runs @ 29' 6\" (383.5') + 16 runs @ 23' 6\" (376') = 759.5' + 29' laps (29 splices × 12\") = 788.5' ÷ 20' = 40 sticks"
        ),
        qrSheet = CrewCutSheet(
            id = 99001L,
            title = "SHOP LAB 1: 24x30 Slab Forms & Rebar",
            sourceTool = "Trade School & Workforce Lab",
            instructions = "Pull 38' 5\" corner-to-corner diagonal before staking forms tight. Set rebar chairs at 24\" OC.",
            createdAtMillis = 1L,
            isReceived = false,
            cuts = listOf(
                CutItem(1L, "North/South Form Boards", "30' 0\"", 2, "Square 90°", "Set top at finish grade"),
                CutItem(2L, "East/West Form Boards", "24' 0\"", 2, "Square 90°", "Check 38' 5\" diagonal"),
                CutItem(3L, "Longitudinal #4 Rebar (24\" OC)", "29' 6\"", 13, "Lap 12\"", "3\" edge clearance; tie at crossings"),
                CutItem(4L, "Transverse #4 Rebar (24\" OC)", "23' 6\"", 16, "Lap 12\"", "Order 40 × 20' sticks total")
            )
        )
    ),
    ClassroomLabUnit(
        unitTitle = "Lab 2: Wall Framing, Studs & Stair Rise/Run",
        tradeFocus = "Carpentry & Residential Framing",
        scenarioPrompt = "Frame a 16'-0\" exterior wall (9' plate height, 16\" OC) with one 36\" entry door, plus lay out stringers for a 108\" total floor-to-floor rise.",
        problems = listOf(
            "Base 16\" OC stud count for the 16' run (excluding kings/jacks/corners)" to "(16 × 12) ÷ 16 + 1 = 13 studs (+ double top & 1 bottom plate = 48 lin ft plate)",
            "Standard rough opening (R.O.) width & height for a 3'-0\" × 6'-8\" prehung door" to "Width: 38\" (door + 2\") · Height: 82\" to 82-1/2\" above subfloor",
            "How many risers & exact riser height for a 108\" floor-to-floor total rise?" to "108 ÷ 7.5 = 14.4 → 15 risers @ 7.20\" (7-3/16\" — safely under 7-3/4\" IRC max)",
            "Calculate total stair run using 10\" unit tread depth (15 risers = 14 treads)" to "14 treads × 10\" = 140\" = 11' 8\" total horizontal run"
        ),
        qrSheet = CrewCutSheet(
            id = 99002L,
            title = "SHOP LAB 2: 16' Wall & Stair Layout",
            sourceTool = "Trade School & Workforce Lab",
            instructions = "Lay out 16\" OC marks from left end with X on pull side. Verify 7-3/16\" risers (15 rises).",
            createdAtMillis = 2L,
            isReceived = false,
            cuts = listOf(
                CutItem(1L, "Top/Bottom Plates (2x4)", "16' 0\"", 3, "90°", "2 top + 1 bottom treated/SPF"),
                CutItem(2L, "Common Wall Studs", "104 5/8\"", 13, "90°", "9 ft precut wall height"),
                CutItem(3L, "Door Header (2-ply 2x8)", "41\"", 2, "90°", "Spans 38\" R.O. + two 1.5\" jacks"),
                CutItem(4L, "Stair Stringer Cut", "15 Rises", 3, "7-3/16\" R / 10\" T", "2x12 SYP, drop bottom cut 1-1/2\"")
            )
        )
    ),
    ClassroomLabUnit(
        unitTitle = "Lab 3: Roof Rafters & Shingle Estimating",
        tradeFocus = "Roof Framing & Exterior Shell",
        scenarioPrompt = "Build a 24' wide × 32' long gable roof with a 6/12 pitch and 12\" horizontal eave & gable overhangs.",
        problems = listOf(
            "Find common rafter slope factor (inches of rafter per foot of run) at 6/12" to "√(12² + 6²) = √180 = 13.42\" per ft of run",
            "Calculate overall common rafter length (12' run + 1' overhang = 13' total run)" to "13 × 13.416\" = 174.4\" = 14' 6-3/8\" overall (deduct half ridge)",
            "Count total common rafters at 24\" OC along both 32' sides" to "(32 ÷ 2 + 1) × 2 sides = 17 × 2 = 34 common rafters",
            "Calculate roof surface area and shingle bundles (3 bundles/sq + 10% waste)" to "Slope length 14.53' × 34' rake (w/ 12\" gable overhangs) × 2 sides = 988 sq ft + 10% = 1,087 sq ft (10.87 sq) → 33 bundles"
        ),
        qrSheet = CrewCutSheet(
            id = 99003L,
            title = "SHOP LAB 3: 6/12 Gable Roof Framing",
            sourceTool = "Trade School & Workforce Lab",
            instructions = "Set speed square to 6/12 common plumb cut (26.6°). Birdsmouth seat cut = 3-1/2\".",
            createdAtMillis = 3L,
            isReceived = false,
            cuts = listOf(
                CutItem(1L, "Common Rafter (2x8)", "14' 6 3/8\"", 34, "26.6° Plumb/Seat", "Includes 12\" tail overhang"),
                CutItem(2L, "Ridge Board (2x10)", "34' 0\"", 1, "90°", "32' building + 12\" gable overhangs")
            )
        )
    ),
    ClassroomLabUnit(
        unitTitle = "Lab 4: EMT Conduit Offset & 90° Stub-Up",
        tradeFocus = "Electrical Apprenticeship (MEP)",
        scenarioPrompt = "Run 3/4\" EMT along a block wall, clear a 5\" obstruction 30\" from the panel box, then pull an 18\" vertical 90° stub-up.",
        problems = listOf(
            "Using 30° bends (mult = 2.00, shrink = 1/4\"/in), what is bend-to-bend spacing?" to "5\" × 2.00 = 10\" center-to-center between Bend #1 and Bend #2",
            "What is total conduit shrink for a 5\" offset at 30°?" to "5\" × 0.25\" = 1-1/4\" total shrink",
            "Where is Bend Mark #1 measured from the box connector end?" to "30\" + 1-1/4\" (shrink) − 10\" (spacing) = 21-1/4\"",
            "Standard 3/4\" EMT bender take-up is 6\". Where do you mark for an 18\" 90° stub?" to "18\" − 6\" = 12\" hook-to-arrow mark"
        ),
        qrSheet = CrewCutSheet(
            id = 99004L,
            title = "SHOP LAB 4: 3/4\" EMT 30° Offset & 90°",
            sourceTool = "Trade School & Workforce Lab",
            instructions = "Pull 30° bends on arrow mark; check bubble level for no dog-leg before tightening.",
            createdAtMillis = 4L,
            isReceived = false,
            cuts = listOf(
                CutItem(1L, "30° Offset Mark #1", "21 1/4\"", 1, "30°", "From box end"),
                CutItem(2L, "30° Offset Mark #2", "31 1/4\"", 1, "30° Reverse", "10\" spacing, 1-1/4\" shrink"),
                CutItem(3L, "90° Stub-Up Mark", "12\"", 1, "90° Stub", "6\" bender take-up → 18\" finished")
            )
        )
    ),
    ClassroomLabUnit(
        unitTitle = "Lab 5: Job Costing, Labor Burden & Margin Analysis",
        tradeFocus = "Construction Management (College)",
        scenarioPrompt = "Estimate a $12,400 materials package with a 3-person crew working 3 days (8 hr/day) at $34/hr base wage plus 28% payroll burden (workers comp, FICA, insurance). Target a 25% gross profit margin.",
        problems = listOf(
            "Calculate the burdened hourly labor rate per worker ($34 × 1.28)" to "$34.00 × 1.28 = $43.52 / hr loaded rate per worker",
            "Compute total crew labor cost (3 workers × 24 hrs × $43.52)" to "72 crew-hrs × $43.52 = $3,133.44 total labor cost",
            "Find total direct job cost (materials + burdened crew labor)" to "$12,400.00 + $3,133.44 = $15,533.44 break-even direct cost",
            "Calculate client bid price for a 25% GROSS MARGIN (Cost ÷ (1 − 0.25)) vs. 25% markup" to "25% Margin Bid = $15,533.44 ÷ 0.75 = $20,711.25 (25% markup only yields $19,416.80 = 20% margin!)"
        ),
        qrSheet = CrewCutSheet(
            id = 99005L,
            title = "COLLEGE LAB 5: Job Cost & Margin Audit",
            sourceTool = "Trade School & Workforce Lab",
            instructions = "Remember: Margin % = (Bid − Cost) ÷ Bid. Markup % = (Bid − Cost) ÷ Cost. Never confuse the two when bidding!",
            createdAtMillis = 5L,
            isReceived = false,
            cuts = listOf(
                CutItem(1L, "Loaded Crew Rate (34 × 1.28)", "$43.52/hr", 3, "28% Burden", "FICA, WC, GL insurance"),
                CutItem(2L, "Total Direct Cost", "$15,533.44", 1, "Break-Even", "$12,400 mat + $3,133.44 labor"),
                CutItem(3L, "25% Margin Client Bid", "$20,711.25", 1, "Cost ÷ 0.75", "Net gross profit = $5,177.81")
            )
        )
    ),
    ClassroomLabUnit(
        unitTitle = "Lab 6: Floor Joist Span & Stair Code Verification",
        tradeFocus = "Structural Framing & Building Codes",
        scenarioPrompt = "Frame a 28' × 36' residential floor deck (28' span supported by a center steel beam at 14') using #2 SPF 2×10 joists at 16\" OC (max span 15'-5\" per IRC R502.3.1), plus inspect a 105\" stair rise.",
        problems = listOf(
            "Verify whether #2 SPF 2×10 @ 16\" OC passes a 14'-0\" clear span (40 psf live / 10 psf dead)" to "PASS — 14'-0\" span is safely under the 15'-5\" IRC R502.3.1(2) maximum",
            "How many joists are needed for both 14' halves along the 36' building length (16\" OC)?" to "((36 × 12) ÷ 16 + 1) × 2 halves = 28 × 2 = 56 joists (+ 72' rim board)",
            "Calculate 4'×8' subfloor tongue-and-groove sheets for 28' × 36' + 10% waste" to "1,008 sq ft ÷ 32 = 31.5 sheets → × 1.10 = 35 sheets (4x8 T&G OSB)",
            "Check stair code for 105\" total rise with 14 risers vs. 13 treads at 10-1/4\" unit run" to "105\" ÷ 14 = 7.50\" riser (≤ 7-3/4\" IRC max PASS) · 10-1/4\" tread (≥ 10\" min PASS) · Total run = 13 × 10.25\" = 133.25\" (11' 1-1/4\")"
        ),
        qrSheet = CrewCutSheet(
            id = 99006L,
            title = "COLLEGE LAB 6: Floor Joist & Stair Code",
            sourceTool = "Trade School & Workforce Lab",
            instructions = "Crown joists UP before nailing rim board. Verify 7-1/2\" stair risers and 10-1/4\" treads meet IRC R311.7.",
            createdAtMillis = 6L,
            isReceived = false,
            cuts = listOf(
                CutItem(1L, "Floor Joist (2x10 #2 SPF)", "14' 0\"", 56, "Crown UP", "16\" OC across 36' length"),
                CutItem(2L, "Rim / Band Joist (2x10)", "36' 0\"", 2, "Square 90°", "Plus 28' end joists each end"),
                CutItem(3L, "Stair Stringer (2x12)", "14 Rises", 3, "7-1/2\" R / 10-1/4\" T", "Total horizontal run = 11' 1-1/4\"")
            )
        )
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkforceSchoolLabTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    academyProgress: AcademyProgress = AcademyProgress(),
    onRecordQuizAnswer: (Boolean) -> Unit = {},
    onMarkXyChallengeSolved: (Int) -> Unit = {},
    onResetAcademyProgress: () -> Unit = {},
    onOpenInviteQr: () -> Unit = {}
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val sendCutSheetToQr = LocalSendCutSheetToCrewQr.current

    var subTabIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = Quiz Drill, 1 = X-Y Algebra & Geometry, 2 = Instructor Lab & QR
    var filterCatIdx by rememberSaveable { mutableIntStateOf(0) }
    var qIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedChoice by rememberSaveable { mutableIntStateOf(-1) }
    var examMode by rememberSaveable { mutableStateOf(false) }
    var studentNameTxt by rememberSaveable { mutableStateOf("") }

    var labUnitIdx by rememberSaveable { mutableIntStateOf(0) }
    var customLabMode by rememberSaveable { mutableStateOf(false) }
    var schoolCourseTxt by rememberSaveable { mutableStateOf("Construction Trades 101 — Fall Lab") }
    var instructorNameTxt by rememberSaveable { mutableStateOf("Instructor / Shop Bay 1") }

    var customTitleTxt by rememberSaveable { mutableStateOf("Period 1 — Slope & Framing Check") }
    var customScenarioTxt by rememberSaveable {
        mutableStateOf("Solve each jobsite math problem below. Show all steps and round decimals to 2 places.")
    }
    var customEncodedProblems by rememberSaveable {
        mutableStateOf(
            listOf(
                "Find the slope (m) and pitch (/12) between roof points A(0, 2) and B(8, 6)." to "Slope m = (6 − 2) / (8 − 0) = 4/8 = 0.50 → 6/12 roof pitch",
                "Write y = mx + b through A(0, 2) with m = 0.50, and find y at x = 12." to "y = 0.50x + 2 → at x = 12, y = 0.50(12) + 2 = 8 ft",
                "Use Pythagorean theorem to find the hypotenuse c for run 8 ft and rise 4 ft." to "c = √(8² + 4²) = √80 = 8.94 ft (8' 11-5/16\")"
            ).joinToString("\u001E") { (q, a) -> "$q\u001F$a" }
        )
    }

    val customProblems = customEncodedProblems
        .split("\u001E")
        .filter { it.isNotEmpty() }
        .map { rec ->
            val parts = rec.split("\u001F")
            (parts.getOrNull(0) ?: "") to (parts.getOrNull(1) ?: "")
        }
        .ifEmpty { listOf("" to "") }

    val saveCustomProblems: (List<Pair<String, String>>) -> Unit = { list ->
        customEncodedProblems = list.take(5).joinToString("\u001E") { (q, a) ->
            val cleanQ = q.replace("\u001E", " ").replace("\u001F", " ")
            val cleanA = a.replace("\u001E", " ").replace("\u001F", " ")
            "$cleanQ\u001F$cleanA"
        }
    }

    val langCode = LocalLanguageCode.current
    val categoryPairs = TranslatedQuizBank.categoriesFor(langCode)
    val allQuizQuestions = TranslatedQuizBank.questionsFor(langCode)
    val activeCategoryPair = categoryPairs.getOrElse(filterCatIdx) { categoryPairs.first() }
    val filteredQuiz = if (activeCategoryPair.first == "all") {
        allQuizQuestions
    } else {
        allQuizQuestions.filter { it.categoryId == activeCategoryPair.first }.ifEmpty { allQuizQuestions }
    }
    val activeQ = filteredQuiz.getOrElse(qIndex % filteredQuiz.size.coerceAtLeast(1)) { allQuizQuestions.first() }
    val localizedLabs = TranslatedClassroomLabs.labsFor(langCode)
    val activeLabLocalized = localizedLabs[labUnitIdx.coerceIn(0, localizedLabs.lastIndex)]
    val activeLab = CLASSROOM_LABS[labUnitIdx.coerceIn(0, CLASSROOM_LABS.lastIndex)]

    ToolCard(
        tool = ToolId.WORKFORCE_LAB,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Built for High School Algebra, Geometry & CTE Shop Classes, Community Colleges, Union Halls & Apprentices. Explore live X-Y coordinate graphs, project QR cut sheets to student phones, or print Student Worksheets + Answer Keys.",
        onAddToBasket = null
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(
                TranslatedOshaAndDrillsBank.label("QUIZ_TAB", langCode),
                TranslatedOshaAndDrillsBank.label("XY_TAB", langCode),
                TranslatedOshaAndDrillsBank.label("LAB_TAB", langCode),
                Localization.ui("CODE_DRILLS_TAB", langCode)
            ).forEachIndexed { idx, label ->
                val sel = subTabIdx == idx
                OutlinedButton(
                    onClick = { subTabIdx = idx },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.2.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("workforce_tab_$idx")
                ) {
                    Text(label, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (subTabIdx == 0) {
            // LIVE LAB SCORE & CATEGORY PICKER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SelectField(
                        label = FieldUiCopy.text("TOPIC_LBL", langCode),
                        options = categoryPairs.map { it.second },
                        selectedIndex = filterCatIdx.coerceIn(0, categoryPairs.lastIndex),
                        onSelect = {
                            filterCatIdx = it
                            qIndex = 0
                            selectedChoice = -1
                        }
                    )
                }
                Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MastermindColors.Accent2.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, MastermindColors.Accent2)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(TranslatedOshaAndDrillsBank.label("SAVED_SCORE", langCode), color = MastermindColors.Accent2, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "${academyProgress.quizCorrect} / ${academyProgress.quizTotal}",
                            color = MastermindColors.Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { examMode = !examMode },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(
                    1.2.dp,
                    if (examMode) MastermindColors.Accent else MastermindColors.BlueprintBlue
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (examMode) MastermindColors.Accent.copy(alpha = 0.16f) else MastermindColors.InputBg,
                    contentColor = if (examMode) MastermindColors.Accent else MastermindColors.BlueprintBlue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("workforce_exam_mode_toggle")
            ) {
                Text(
                    text = if (examMode) {
                        TranslatedOshaAndDrillsBank.label("EXAM_ON", langCode)
                    } else {
                        TranslatedOshaAndDrillsBank.label("EXAM_OFF", langCode)
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${activeQ.categoryLabel.uppercase()} · #${(qIndex % filteredQuiz.size) + 1} / ${filteredQuiz.size}",
                        color = MastermindColors.Accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeQ.prompt,
                        color = MastermindColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    activeQ.choices.forEachIndexed { idx, choice ->
                        val answered = selectedChoice != -1
                        val isCorrect = idx == activeQ.correctIndex
                        val isPicked = idx == selectedChoice
                        val borderColor = when {
                            !answered -> MastermindColors.Line
                            examMode && isPicked -> MastermindColors.Accent
                            examMode -> MastermindColors.Line
                            isCorrect -> MastermindColors.Accent2
                            isPicked -> MastermindColors.CoralError
                            else -> MastermindColors.Line
                        }
                        val bgColor = when {
                            !answered -> MastermindColors.Card
                            examMode && isPicked -> MastermindColors.Accent.copy(alpha = 0.16f)
                            examMode -> MastermindColors.Card
                            isCorrect -> MastermindColors.Accent2.copy(alpha = 0.16f)
                            isPicked -> MastermindColors.CoralError.copy(alpha = 0.16f)
                            else -> MastermindColors.Card
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable(enabled = !answered) {
                                    selectedChoice = idx
                                    onRecordQuizAnswer(idx == activeQ.correctIndex)
                                },
                            shape = RoundedCornerShape(9.dp),
                            color = bgColor,
                            border = BorderStroke(1.2.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${'A' + idx}.  $choice",
                                    color = MastermindColors.Ink,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp
                                )
                                if (answered && examMode && isPicked) {
                                    Text("RECORDED ✓", color = MastermindColors.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                } else if (answered && !examMode && isCorrect) {
                                    Text("✓ CORRECT", color = MastermindColors.Accent2, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                } else if (answered && !examMode && isPicked) {
                                    Text("✕ CHECK MATH", color = MastermindColors.CoralError, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (selectedChoice != -1) {
                        if (!examMode) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(9.dp),
                                color = MastermindColors.Card,
                                border = BorderStroke(1.dp, MastermindColors.BlueprintBlue.copy(alpha = 0.55f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        TranslatedOshaAndDrillsBank.label("WORKED_FORMULA", langCode),
                                        color = MastermindColors.BlueprintBlue,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        activeQ.formulaBreakdown,
                                        color = MastermindColors.Ink,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                qIndex = (qIndex + 1) % filteredQuiz.size
                                selectedChoice = -1
                            },
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.Accent,
                                contentColor = MastermindColors.AccentDarkInk
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("workforce_next_q_btn")
                        ) {
                            Text(FieldUiCopy.text("NEXT_PROBLEM", langCode), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            val accuracyPct = if (academyProgress.quizTotal > 0) {
                (academyProgress.quizCorrect * 100) / academyProgress.quizTotal
            } else 0
            val xySolvedCount = academyProgress.solvedChallenges.size
            val masteryRank = when {
                academyProgress.quizCorrect >= 10 && xySolvedCount >= 3 -> "🏆 Master Builder"
                academyProgress.quizCorrect >= 5 || xySolvedCount >= 2 -> "⭐ Lead Hand"
                else -> "🔨 Apprentice"
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("academy_mastery_certificate_card"),
                shape = RoundedCornerShape(12.dp),
                color = MastermindColors.InputBg,
                border = BorderStroke(1.2.dp, MastermindColors.Accent2.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                FieldUiCopy.text("MASTERY_HDR", langCode),
                                color = MastermindColors.Accent2,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            )
                            Text(
                                "$masteryRank · ${academyProgress.quizCorrect}/${academyProgress.quizTotal} ($accuracyPct%) · X-Y: $xySolvedCount/4",
                                color = MastermindColors.Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    TapeMeasureField(
                        label = FieldUiCopy.text("STUDENT_NAME_LBL", langCode),
                        value = studentNameTxt,
                        onValueChange = { studentNameTxt = it },
                        placeholder = "..."
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
                                val escStudent = PrintAndShare.escapeHtml(studentNameTxt.ifBlank { "Trade Apprentice / Student" })
                                val escCourse = PrintAndShare.escapeHtml(schoolCourseTxt)
                                val escInst = PrintAndShare.escapeHtml(instructorNameTxt)
                                val lh = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                                val html = """
                                    $lh
                                    <div style="border:4px double #191B1F;padding:24px;border-radius:10px;text-align:center;">
                                      <div style="font-size:13px;font-weight:800;color:#B46B0D;letter-spacing:1.5px;">CERTIFICATE OF TRADE &amp; MATH MASTERY</div>
                                      <h1 style="margin:10px 0 4px;font-size:28px;color:#191B1F;">$escStudent</h1>
                                      <div style="font-size:14px;color:#444;margin-bottom:16px;">has demonstrated verified jobsite &amp; algebra proficiency in <strong>My Mastermind Academy</strong></div>
                                      <table style="margin:12px auto;max-width:520px;text-align:left;">
                                        <tr><td><strong>Earned Rank</strong></td><td class="val">${PrintAndShare.escapeHtml(masteryRank)}</td></tr>
                                        <tr><td><strong>Trade Math &amp; Code Drills</strong></td><td class="val">${academyProgress.quizCorrect} / ${academyProgress.quizTotal} correct ($accuracyPct%)</td></tr>
                                        <tr><td><strong>Interactive X-Y Grid Challenges</strong></td><td class="val">$xySolvedCount / 4 solved</td></tr>
                                        <tr><td><strong>Course / Program</strong></td><td class="val">$escCourse</td></tr>
                                      </table>
                                      <div style="margin-top:24px;display:flex;justify-content:space-between;gap:24px;text-align:left;">
                                        <div style="flex:1;border-top:1px solid #333;padding-top:6px;font-size:12px;">Instructor / Foreman: $escInst</div>
                                        <div style="flex:1;border-top:1px solid #333;padding-top:6px;font-size:12px;">Date Issued: $today</div>
                                      </div>
                                    </div>
                                """.trimIndent()
                                PrintAndShare.printHtml(context, "Mastermind_Progress_Certificate", html)
                            },
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.Accent,
                                contentColor = MastermindColors.AccentDarkInk
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("academy_print_certificate_btn")
                        ) {
                            Text(FieldUiCopy.text("PRINT_CERT", langCode), fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = {
                                val badgeMsg = buildString {
                                    appendLine("MY MASTERMIND ACADEMY")
                                    if (studentNameTxt.isNotBlank()) appendLine(studentNameTxt)
                                    appendLine("$masteryRank · ${academyProgress.quizCorrect}/${academyProgress.quizTotal} ($accuracyPct%) · X-Y: $xySolvedCount/4")
                                }
                                PrintAndShare.shareText(context, FieldUiCopy.text("SHARE_BADGE", langCode), badgeMsg)
                            },
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, MastermindColors.Accent2),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("academy_share_badge_btn")
                        ) {
                            Text(FieldUiCopy.text("SHARE_BADGE", langCode), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
                                val slip = buildString {
                                    appendLine(FieldUiCopy.text("MASTERY_HDR", langCode))
                                    appendLine("Student: ${studentNameTxt.ifBlank { "Unlisted Student" }}")
                                    appendLine("Course: $schoolCourseTxt")
                                    appendLine("Instructor: $instructorNameTxt")
                                    appendLine("Session Mode: ${if (examMode) "Exam Verification Mode" else "Practice Mode"}")
                                    appendLine("Quiz Score: ${academyProgress.quizCorrect} / ${academyProgress.quizTotal} ($accuracyPct%)")
                                    appendLine("X-Y Labs Completed: $xySolvedCount / 4")
                                    appendLine("Mastery Rank: $masteryRank")
                                    appendLine("Timestamp: $stamp")
                                }
                                PrintAndShare.shareText(context, FieldUiCopy.text("GRADE_SLIP", langCode), slip)
                            },
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("academy_grade_slip_btn")
                        ) {
                            Text(FieldUiCopy.text("GRADE_SLIP", langCode), color = MastermindColors.BlueprintBlue, fontWeight = FontWeight.Bold)
                        }
                        if (academyProgress.quizTotal > 0 || xySolvedCount > 0) {
                            OutlinedButton(
                                onClick = onResetAcademyProgress,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, MastermindColors.Line),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("↺ ${FieldUiCopy.text("RESET_BTN", langCode)}", color = MastermindColors.Muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else if (subTabIdx == 1) {
            CoordinateGeometryLabCard(
                solvedChallenges = academyProgress.solvedChallenges,
                onChallengeSolved = onMarkXyChallengeSolved
            )
        } else if (subTabIdx == 3) {
            SpotViolationLabSection(
                academyProgress = academyProgress,
                courseTitle = schoolCourseTxt
            )
        } else {
            // INSTRUCTOR CLASSROOM PACKET & QR BOARD
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(
                    false to FieldUiCopy.text("BUILTIN_LABS", langCode),
                    true to FieldUiCopy.text("CUSTOM_LAB_QR", langCode)
                ).forEach { (isCustom, lbl) ->
                    val sel = customLabMode == isCustom
                    OutlinedButton(
                        onClick = { customLabMode = isCustom },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.2.dp, if (sel) MastermindColors.Accent2 else MastermindColors.Line),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (sel) MastermindColors.Accent2.copy(alpha = 0.16f) else MastermindColors.InputBg,
                            contentColor = if (sel) MastermindColors.Accent2 else MastermindColors.Ink
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag(if (isCustom) "instructor_custom_mode_btn" else "instructor_builtin_mode_btn")
                    ) {
                        Text(lbl, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
                OutlinedButton(
                    onClick = onOpenInviteQr,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, MastermindColors.Line),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("instructor_share_class_app_qr_btn")
                ) {
                    Text(FieldUiCopy.text("CLASS_APP_QR", langCode), color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            TapeMeasureField("Course / Program Name", schoolCourseTxt, { schoolCourseTxt = it })
            Spacer(modifier = Modifier.height(8.dp))
            TapeMeasureField("Instructor / Shop Room", instructorNameTxt, { instructorNameTxt = it })
            Spacer(modifier = Modifier.height(10.dp))

            if (!customLabMode) {
                SelectField(
                    label = FieldUiCopy.text("TOPIC_LBL", langCode),
                    options = localizedLabs.map { it.unitTitle },
                    selectedIndex = labUnitIdx,
                    onSelect = { labUnitIdx = it }
                )

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(activeLabLocalized.tradeFocus.uppercase(), color = MastermindColors.Accent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(activeLabLocalized.scenarioPrompt, color = MastermindColors.Ink, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        activeLabLocalized.problems.forEachIndexed { idx, (q, _) ->
                            Text("${idx + 1}. $q", color = MastermindColors.Muted, fontSize = 12.5.sp, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            sendCutSheetToQr?.invoke(activeLab.qrSheet.copy(id = System.currentTimeMillis(), title = activeLabLocalized.unitTitle))
                        },
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent,
                            contentColor = MastermindColors.AccentDarkInk
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("workforce_qr_board_btn")
                    ) {
                        Text(FieldUiCopy.text("PROJECT_QR", langCode), fontWeight = FontWeight.ExtraBold)
                    }

                    OutlinedButton(
                        onClick = {
                            val escCourse = PrintAndShare.escapeHtml(schoolCourseTxt)
                            val escInst = PrintAndShare.escapeHtml(instructorNameTxt)
                            val escTitle = PrintAndShare.escapeHtml(activeLabLocalized.unitTitle)
                            val escScenario = PrintAndShare.escapeHtml(activeLabLocalized.scenarioPrompt)
                            val rows = activeLabLocalized.problems.mapIndexed { idx, (q, _) ->
                                """
                                <div style="border:1px solid #bbb;border-radius:6px;padding:10px;margin-bottom:10px;">
                                  <strong>${idx + 1}. ${PrintAndShare.escapeHtml(q)}</strong>
                                  <div style="height:44px;border-bottom:1px dashed #aaa;margin-top:8px;"></div>
                                  <div style="font-size:11px;color:#666;margin-top:4px;">Student Answer &amp; Work:</div>
                                </div>
                                """.trimIndent()
                            }.joinToString("")
                            val html = """
                                <h2>$escTitle — Student Shop Worksheet</h2>
                                <div class="meta">$escCourse · $escInst · Student Name: ________________________ · Date: ____________</div>
                                <p><strong>Shop Scenario:</strong> $escScenario</p>
                                $rows
                                <div class="foot">My Mastermind Workforce Lab · Free Student Worksheet</div>
                            """.trimIndent()
                            PrintAndShare.printHtml(context, "Student_Worksheet_${labUnitIdx + 1}", html)
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("workforce_print_student_btn")
                    ) {
                        Text(FieldUiCopy.text("WORKSHEET_BTN", langCode), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (!pro.isProUnlocked) {
                                pro.onRequirePro()
                            } else {
                                val lh = PrintAndShare.letterheadHtml(pro.companyProfile, true)
                                val escCourse = PrintAndShare.escapeHtml(schoolCourseTxt)
                                val escInst = PrintAndShare.escapeHtml(instructorNameTxt)
                                val escTitle = PrintAndShare.escapeHtml(activeLabLocalized.unitTitle)
                                val rows = activeLabLocalized.problems.mapIndexed { idx, (q, a) ->
                                    """
                                    <tr>
                                      <td><strong>${idx + 1}. ${PrintAndShare.escapeHtml(q)}</strong></td>
                                      <td class="val" style="color:#0D6E3B;">${PrintAndShare.escapeHtml(a)}</td>
                                    </tr>
                                    """.trimIndent()
                                }.joinToString("")
                                val html = """
                                    $lh
                                    <h2>INSTRUCTOR ANSWER KEY — $escTitle</h2>
                                    <div class="meta">$escCourse · $escInst · CONFIDENTIAL INSTRUCTOR COPY</div>
                                    <table>$rows</table>
                                    <div class="foot">My Mastermind Pro · Trade School &amp; Workforce Edition</div>
                                """.trimIndent()
                                PrintAndShare.printHtml(context, "Instructor_Key_${labUnitIdx + 1}", html)
                            }
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("workforce_print_key_btn")
                    ) {
                        Text(
                            text = if (pro.isProUnlocked) FieldUiCopy.text("ANSWER_KEY_BTN", langCode) else "${FieldUiCopy.text("ANSWER_KEY_BTN", langCode)} · PRO",
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val lh = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                            val escCourse = PrintAndShare.escapeHtml(schoolCourseTxt)
                            val escInst = PrintAndShare.escapeHtml(instructorNameTxt)
                            val escTitle = PrintAndShare.escapeHtml(activeLabLocalized.unitTitle)
                            val escFocus = PrintAndShare.escapeHtml(activeLabLocalized.tradeFocus)
                            val html = """
                                $lh
                                <h2>COLLEGE &amp; CTE SHOP GRADING RUBRIC</h2>
                                <div class="meta">$escCourse · $escInst · Unit: $escTitle ($escFocus)</div>
                                <div style="margin:8px 0;font-size:13px;">Student Name: __________________________________ &nbsp;&nbsp; Date: ______________ &nbsp;&nbsp; Total: ______ / 100</div>
                                <table>
                                  <tr><th>Competency Area</th><th>Exemplary (Full Marks)</th><th>Developing</th><th>Pts</th></tr>
                                  <tr><td><strong>1. Takeoff &amp; Layout Accuracy</strong></td><td>Exact measurements, waste % &amp; unit conversions match field specs within 1/16"</td><td>Minor rounding or unit error; core quantity close</td><td class="val">____ / 40</td></tr>
                                  <tr><td><strong>2. Building Code &amp; Spec Compliance</strong></td><td>Meets IRC / NEC / IPC minimums (span, riser/tread, slope, clearance)</td><td>Missed 1 secondary code check or tolerance note</td><td class="val">____ / 25</td></tr>
                                  <tr><td><strong>3. Shop Safety, PPE &amp; Crew Handoff</strong></td><td>Proper PPE, QR cut sheet verified, zero-waste staging plan</td><td>Partial handoff notes or sequence gap</td><td class="val">____ / 15</td></tr>
                                  <tr><td><strong>4. Show-Work, Formulas &amp; Units</strong></td><td>All steps shown clearly with correct units (sq ft, cu yd, lin ft, $)</td><td>Final answer only; steps or units missing</td><td class="val">____ / 20</td></tr>
                                </table>
                                <div style="margin-top:18px;border-top:1px solid #444;padding-top:8px;font-size:12px;">Instructor Notes &amp; Sign-Off: __________________________________________________________________</div>
                                <div class="foot">My Mastermind Trade &amp; College Lab · Grading Rubric</div>
                            """.trimIndent()
                            PrintAndShare.printHtml(context, "College_Grading_Rubric_${labUnitIdx + 1}", html)
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("workforce_print_rubric_btn")
                    ) {
                        Text(FieldUiCopy.text("RUBRIC_BTN", langCode), color = MastermindColors.BlueprintBlue, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // CUSTOM TEACHER ASSIGNMENT QR BUILDER
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MastermindColors.InputBg,
                    unfocusedContainerColor = MastermindColors.InputBg,
                    focusedBorderColor = MastermindColors.Accent,
                    unfocusedBorderColor = MastermindColors.Line,
                    focusedTextColor = MastermindColors.Ink,
                    unfocusedTextColor = MastermindColors.Ink,
                    cursorColor = MastermindColors.Accent
                )

                Text(
                    text = "Quick-Load Lesson Starter (or edit anything below):",
                    color = MastermindColors.Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            customTitleTxt = "Algebra X-Y Slope & Pitch Quiz"
                            customScenarioTxt = "Plot points A and B on the X-Y grid, find slope m, y-intercept b, and diagonal c."
                            saveCustomProblems(
                                listOf(
                                    "Find the slope (m) and pitch (/12) between roof points A(0, 2) and B(8, 6)." to "Slope m = (6 − 2) / (8 − 0) = 4/8 = 0.50 → 6/12 roof pitch",
                                    "Write y = mx + b through A(0, 2) with m = 0.50, and find y at x = 12." to "y = 0.50x + 2 → at x = 12, y = 0.50(12) + 2 = 8 ft",
                                    "Use Pythagorean theorem to find hypotenuse c for run 8 ft and rise 4 ft." to "c = √(8² + 4²) = √80 = 8.94 ft (8' 11-5/16\")"
                                )
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("📐 Algebra X-Y Slope", color = MastermindColors.BlueprintBlue, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            customTitleTxt = "Shop Framing & Tape Math Drill"
                            customScenarioTxt = "Complete each shop-floor calculation. Show work and include units."
                            saveCustomProblems(
                                listOf(
                                    "How many 16\" OC studs are needed for a 20 ft straight wall (starter stud included)?" to "(20 × 12) ÷ 16 + 1 = 15 + 1 = 16 studs (+ plates & corners)",
                                    "What is the 3-4-5 diagonal check across a 9' × 12' deck frame?" to "√(9² + 12²) = √225 = 15'-0\" diagonal",
                                    "Subtract 3' 8-3/4\" from 10' 2-1/2\" on a standard tape measure." to "9' 14-1/2\" − 3' 8-3/4\" = 6' 5-3/4\""
                                )
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("🔨 Framing & Tape", color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            customTitleTxt = "Custom Shop / Math Quiz"
                            customScenarioTxt = "Read carefully and show all calculation steps."
                            saveCustomProblems(listOf("" to "", "" to "", "" to ""))
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("📝 Blank 3-Set", color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = customTitleTxt,
                    onValueChange = { customTitleTxt = it },
                    label = { Text("Assignment Title", color = MastermindColors.Muted) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth().testTag("custom_assignment_title_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customScenarioTxt,
                    onValueChange = { customScenarioTxt = it },
                    label = { Text("Instructions / Scenario for Students", color = MastermindColors.Muted) },
                    colors = fieldColors,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth().testTag("custom_assignment_scenario_input")
                )

                Spacer(modifier = Modifier.height(10.dp))
                customProblems.forEachIndexed { idx, (qText, aText) ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MastermindColors.InputBg,
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PROBLEM #${idx + 1}",
                                    color = MastermindColors.Accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                                if (customProblems.size > 1) {
                                    OutlinedButton(
                                        onClick = {
                                            saveCustomProblems(customProblems.filterIndexed { i, _ -> i != idx })
                                        },
                                        shape = RoundedCornerShape(7.dp),
                                        border = BorderStroke(1.dp, MastermindColors.CoralError.copy(alpha = 0.6f)),
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Remove", color = MastermindColors.CoralError, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = qText,
                                onValueChange = { nextQ ->
                                    saveCustomProblems(customProblems.mapIndexed { i, pair ->
                                        if (i == idx) nextQ to pair.second else pair
                                    })
                                },
                                label = { Text("Student Question #${idx + 1}", color = MastermindColors.Muted) },
                                colors = fieldColors,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("custom_q_input_$idx")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = aText,
                                onValueChange = { nextA ->
                                    saveCustomProblems(customProblems.mapIndexed { i, pair ->
                                        if (i == idx) pair.first to nextA else pair
                                    })
                                },
                                label = { Text("Teacher Answer Key #${idx + 1} (stays private)", color = MastermindColors.Accent2) },
                                colors = fieldColors,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("custom_a_input_$idx")
                            )
                        }
                    }
                }

                if (customProblems.size < 5) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { saveCustomProblems(customProblems + ("" to "")) },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("custom_add_problem_btn")
                    ) {
                        Text("+ Add Problem (${customProblems.size}/5)", color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                    }
                }

                val activeProblems = customProblems.filter { it.first.isNotBlank() }
                val assignmentTitle = customTitleTxt.trim().ifBlank { "Custom Class Assignment" }
                val assignmentScenario = customScenarioTxt.trim().ifBlank { "Solve each problem and show all steps." }

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            val now = System.currentTimeMillis()
                            val problemList = if (activeProblems.isEmpty()) listOf("Problem 1" to "") else activeProblems
                            val qrInstructions = buildString {
                                append(assignmentScenario)
                                append("\n\n")
                                problemList.forEachIndexed { idx, (q, _) ->
                                    append("${idx + 1}. $q\n")
                                }
                            }.trim()
                            val sheet = CrewCutSheet(
                                id = now,
                                title = assignmentTitle.take(80),
                                sourceTool = "Custom Teacher Assignment",
                                foreman = instructorNameTxt.trim().take(40),
                                material = schoolCourseTxt.trim().take(90),
                                instructions = qrInstructions.take(500),
                                createdAtMillis = now,
                                isReceived = false,
                                cuts = problemList.mapIndexed { idx, (q, _) ->
                                    CutItem(
                                        id = now + idx + 1L,
                                        label = "Problem #${idx + 1}: ${q.take(36)}",
                                        length = "Solve #${idx + 1}",
                                        qty = 1,
                                        angle = "Show Work",
                                        note = q.drop(36).take(75).ifBlank { "Check units & round to 2 decimals" }
                                    )
                                }
                            )
                            sendCutSheetToQr?.invoke(sheet)
                        },
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent,
                            contentColor = MastermindColors.AccentDarkInk
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("custom_qr_project_btn")
                    ) {
                        Text("📲 Project Custom QR to Class", fontWeight = FontWeight.ExtraBold)
                    }

                    OutlinedButton(
                        onClick = {
                            val problemList = if (activeProblems.isEmpty()) listOf("Blank Problem #1" to "") else activeProblems
                            val escCourse = PrintAndShare.escapeHtml(schoolCourseTxt)
                            val escInst = PrintAndShare.escapeHtml(instructorNameTxt)
                            val escTitle = PrintAndShare.escapeHtml(assignmentTitle)
                            val escScenario = PrintAndShare.escapeHtml(assignmentScenario)
                            val rows = problemList.mapIndexed { idx, (q, _) ->
                                """
                                <div style="border:1px solid #bbb;border-radius:6px;padding:10px;margin-bottom:10px;">
                                  <strong>${idx + 1}. ${PrintAndShare.escapeHtml(q)}</strong>
                                  <div style="height:48px;border-bottom:1px dashed #aaa;margin-top:8px;"></div>
                                  <div style="font-size:11px;color:#666;margin-top:4px;">Student Answer &amp; Work:</div>
                                </div>
                                """.trimIndent()
                            }.joinToString("")
                            val html = """
                                <h2>$escTitle — Student Worksheet</h2>
                                <div class="meta">$escCourse · $escInst · Student Name: ________________________ · Date: ____________</div>
                                <p><strong>Instructions:</strong> $escScenario</p>
                                $rows
                                <div class="foot">My Mastermind Workforce Lab · Free Custom Student Worksheet</div>
                            """.trimIndent()
                            PrintAndShare.printHtml(context, "Custom_Student_Worksheet", html)
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("custom_print_student_btn")
                    ) {
                        Text("🖨️ Print Student Worksheet", color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (!pro.isProUnlocked) {
                                pro.onRequirePro()
                            } else {
                                val problemList = if (activeProblems.isEmpty()) listOf("Blank Problem #1" to "—") else activeProblems
                                val lh = PrintAndShare.letterheadHtml(pro.companyProfile, true)
                                val escCourse = PrintAndShare.escapeHtml(schoolCourseTxt)
                                val escInst = PrintAndShare.escapeHtml(instructorNameTxt)
                                val escTitle = PrintAndShare.escapeHtml(assignmentTitle)
                                val rows = problemList.mapIndexed { idx, (q, a) ->
                                    """
                                    <tr>
                                      <td><strong>${idx + 1}. ${PrintAndShare.escapeHtml(q)}</strong></td>
                                      <td class="val" style="color:#0D6E3B;">${PrintAndShare.escapeHtml(a.ifBlank { "(Teacher check)" })}</td>
                                    </tr>
                                    """.trimIndent()
                                }.joinToString("")
                                val html = """
                                    $lh
                                    <h2>🔑 INSTRUCTOR ANSWER KEY — $escTitle</h2>
                                    <div class="meta">$escCourse · $escInst · CONFIDENTIAL INSTRUCTOR COPY</div>
                                    <table>$rows</table>
                                    <div class="foot">My Mastermind Pro · Custom Teacher Assignment Key</div>
                                """.trimIndent()
                                PrintAndShare.printHtml(context, "Custom_Answer_Key", html)
                            }
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("custom_print_key_btn")
                    ) {
                        Text(
                            text = if (pro.isProUnlocked) "🔑 Print Custom Answer Key" else "🔑 Custom Answer Key · PRO",
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
