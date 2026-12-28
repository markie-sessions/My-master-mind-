package com.example.ui.calculators

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TapeMeasureParser
import com.example.model.ToolId
import com.example.model.formatNumber
import com.example.ui.components.AnswerDisplay
import com.example.ui.components.InputRow
import com.example.ui.components.SelectField
import com.example.ui.components.TapeMeasureField
import com.example.ui.components.ToolCard
import com.example.ui.components.styledAnswer
import com.example.ui.theme.MastermindColors
import kotlin.math.PI
import kotlin.math.atan

/* ==================== 3. JOBSITE UNIT & METRIC CONVERTER ==================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnitConverterTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val cats = listOf("Length (ft/in ↔ mm/m)", "Area (sq ft ↔ m²)", "Volume (cu yd ↔ L/gal)", "Slope (x/12 ↔ ° / %)", "Weight (lb ↔ kg)")
    var catIdx by rememberSaveable { mutableIntStateOf(0) }
    var valTxt by rememberSaveable { mutableStateOf("600") }
    var unitIdx by rememberSaveable(catIdx) { mutableIntStateOf(if (catIdx == 0) 2 else 0) }

    val unitOpts = when (catIdx) {
        0 -> listOf("Inches (e.g. 23 5/8\")", "Feet (e.g. 12' 6\")", "Millimeters (mm)", "Centimeters (cm)", "Meters (m)")
        1 -> listOf("Square Feet (sq ft)", "Square Meters (m²)", "Squares (100 sq ft)", "Acres")
        2 -> listOf("Cubic Yards (cu yd)", "Cubic Feet (cu ft)", "Cubic Meters (m³)", "US Gallons", "Liters")
        3 -> listOf("Roof Pitch (x / 12)", "Angle Degrees (°)", "Grade Percent (%)", "Inches per Foot")
        else -> listOf("Pounds (lb)", "Kilograms (kg)", "Short Tons (2,000 lb)")
    }

    val rawVal = if (catIdx == 0 && unitIdx == 1) {
        TapeMeasureParser.parseOrZero(valTxt, true)
    } else {
        TapeMeasureParser.parseOrZero(valTxt, false)
    }

    val ans = when (catIdx) {
        0 -> {
            val totalInches = when (unitIdx) {
                0 -> rawVal
                1 -> rawVal * 12.0
                2 -> rawVal / 25.4
                3 -> rawVal / 2.54
                else -> rawVal * 39.3700787
            }
            val mm = totalInches * 25.4
            styledAnswer {
                text("Tape fraction: ").accent(formatSixteenth(totalInches))
                    .text(" · ").alt("${formatNumber(totalInches, 3)} in (${formatNumber(totalInches / 12.0, 3)} ft)")
                newline().text("Metric: ").bold("${formatNumber(mm, 1)} mm · ${formatNumber(mm / 10.0, 2)} cm · ${formatNumber(mm / 1000.0, 3)} m")
            }
        }
        1 -> {
            val sqFt = when (unitIdx) {
                0 -> rawVal
                1 -> rawVal * 10.76391
                2 -> rawVal * 100.0
                else -> rawVal * 43560.0
            }
            styledAnswer {
                accent("${formatNumber(sqFt, 1)} sq ft").text(" · ").alt("${formatNumber(sqFt / 10.76391, 2)} m²")
                newline().text("${formatNumber(sqFt / 100.0, 2)} roofing/siding squares · ${formatNumber(sqFt / 43560.0, 4)} acres")
            }
        }
        2 -> {
            val cuYd = when (unitIdx) {
                0 -> rawVal
                1 -> rawVal / 27.0
                2 -> rawVal * 1.30795
                3 -> rawVal / 201.974
                else -> rawVal / 764.555
            }
            styledAnswer {
                accent("${formatNumber(cuYd, 3)} cu yd").text(" · ").alt("${formatNumber(cuYd * 27.0, 1)} cu ft")
                newline().text("${formatNumber(cuYd / 1.30795, 2)} m³ · ${formatNumber(cuYd * 201.974, 1)} gal · ${formatNumber(cuYd * 764.555, 0)} L")
            }
        }
        3 -> {
            val risePer12 = when (unitIdx) {
                0 -> rawVal
                1 -> kotlin.math.tan(rawVal * PI / 180.0) * 12.0
                2 -> (rawVal / 100.0) * 12.0
                else -> rawVal
            }
            val deg = atan(risePer12 / 12.0) * 180.0 / PI
            val pct = (risePer12 / 12.0) * 100.0
            styledAnswer {
                accent("${formatNumber(risePer12, 2)} / 12 pitch").text(" · ").alt("${formatNumber(deg, 2)}°")
                newline().text("${formatNumber(pct, 2)}% grade · ${formatNumber(risePer12, 2)} in drop/rise per ft")
            }
        }
        else -> {
            val lb = when (unitIdx) {
                0 -> rawVal
                1 -> rawVal * 2.20462
                else -> rawVal * 2000.0
            }
            styledAnswer {
                accent("${formatNumber(lb, 1)} lb").text(" · ").alt("${formatNumber(lb / 2.20462, 1)} kg")
                newline().text("${formatNumber(lb / 2000.0, 3)} short tons")
            }
        }
    }

    ToolCard(
        tool = ToolId.UNIT_CONVERTER,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = ans.plain,
        canonicalAnswerPlain = ans.canonicalPlain,
        noteText = "Reads both metric specs (like Euro cabinets/tile in mm) and American tape-measure fractions cleanly to 1/16\".",
        onAddToBasket = null
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            cats.forEachIndexed { idx, lbl ->
                val sel = idx == catIdx
                OutlinedButton(
                    onClick = {
                        catIdx = idx
                        valTxt = when (idx) {
                            0 -> "600"
                            1 -> "250"
                            2 -> "5"
                            3 -> "6"
                            else -> "2000"
                        }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    )
                ) {
                    Text(lbl, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        InputRow {
            Box(Modifier.weight(1f)) {
                TapeMeasureField("Enter value", valTxt, { valTxt = it }, isFeetField = catIdx == 0 && unitIdx == 1)
            }
            Box(Modifier.weight(1.2f)) {
                SelectField("Input unit", unitOpts, unitIdx.coerceIn(0, unitOpts.lastIndex), { unitIdx = it })
            }
        }
        AnswerDisplay(ans)
    }
}

/* ==================== 4. POCKET TRADE CHEAT SHEETS ==================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FieldReferenceTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean
) {
    val tabs = listOf(
        "⚡ Wire & Amps",
        "🔩 Bits & Anchors",
        "🪚 Blades & Nails",
        "🚰 Drain & Pipe",
        "🪣 Mix Ratios"
    )
    var tabIdx by rememberSaveable { mutableIntStateOf(0) }

    val rows: List<Pair<String, String>> = when (tabIdx) {
        0 -> listOf(
            "14 AWG Copper · 15A Breaker" to "Lighting, smoke alarms, bedrooms (15A max)",
            "12 AWG Copper · 20A Breaker" to "Kitchen, bath, garage, outdoor GFCI (20A max)",
            "10 AWG Copper · 30A Breaker" to "Dryer, 240V water heater, 30A RV/subpanel",
            "8 AWG Copper · 40A Breaker" to "Ranges/ovens, 40A EV or mini-split",
            "6 AWG CU · 55A NM / 65A @ 75°C" to "50A stove/welder; 60A breaker on 65A 75°C THWN/THHN (THHN 90°C = 75A)",
            "1 AWG AL / 3 AWG CU · 100A" to "100A subpanel (2 AWG AL / 4 AWG CU only for full-load dwelling main, NEC 310.12)",
            "4/0 AL / 2/0 CU · 200A (dwelling)" to "200A single-phase dwelling service/feeder carrying full load (NEC 310.12)",
            "Voltage Drop (rule of thumb)" to "Rough heuristic: bump 1 gauge past ~100 ft — verify amps & voltage (NEC 210.19(A) note: 3% branch / 5% total)"
        )
        1 -> listOf(
            "3/16\" Tapcon Masonry Screw" to "Use 5/32\" carbide bit (1\" min embed; drill 1/4\" min deeper than embed)",
            "1/4\" Tapcon Masonry Screw" to "Use 3/16\" carbide bit (1\" min embed)",
            "3/8\" × 3\" Wedge Anchor" to "Use 3/8\" carbide bit (min 1-3/4\" embedment typical; verify anchor ICC-ES)",
            "1/2\" Anchor Bolt (sill)" to "9/16\"–5/8\" sill hole + washer; 7\" min cast-in-place embed (IRC R403.1.6)",
            "#8 Wood Screw Pilot" to "3/32\" hardwood · 7/64\" clearance · #2 Phillips/T20",
            "#10 Wood / Deck Screw" to "1/8\" hardwood pilot · T25 star drive",
            "3/8\" Structural Lag Screw" to "1/4\" pilot hole + washer under head",
            "1/2\" Lag Bolt" to "5/16\"–11/32\" pilot in DF (9/32\"–5/16\" SPF; 1/2\" shank clearance)"
        )
        2 -> listOf(
            "24T Framing Blade (7-1/4\")" to "Fast rip & crosscut in 2× lumber, PT, OSB",
            "40T Combo Blade (10\"/12\")" to "General clean trim, plywood, stair treads",
            "60T–80T Finish Blade" to "Crown molding, oak/maple casing, zero splinter",
            "80T+ Melamine / Vinyl" to "Pre-finished cabinets, LVP, PVC trim",
            "16d Common / Sinkers" to "16d common = 3-1/2\" (0.162\"); 16d sinker = 3-1/4\" (0.148\") — not always code-interchangeable",
            "8d Ring-Shank Nails" to "Subfloor & roof sheathing (2-3/8\" @ 6\"/12\" OC)",
            "Simpson Hanger Nails" to "NEVER use drywall screws — 10d × 1-1/2\" or SD #9/#10",
            "Brad vs Finish Nails" to "18ga = shoe/stops · 16ga = casing · 15ga = doors"
        )
        3 -> listOf(
            "1-1/4\" to 2\" Drain Slope" to "1/4\" drop per foot (2% grade) — sinks, showers",
            "3\" to 4\" Drain Slope" to "1/8\" to 1/4\" per foot (1–2%) — toilets, mains",
            "Rule of Thumb Slope" to "1/4\" bubble just touching the high line on level",
            "Copper Nominal Size" to "OD is 1/8\" larger than nominal size (not ID — e.g. 1/2\" Type L: 0.625\" OD, 0.545\" ID)",
            "PEX-A vs PEX-B" to "A = expansion rings (more freeze tolerant) · B = crimp/cinch",
            "Drain Cleanout Max Spacing" to "Every 100 ft on horizontal drains (IPC 708.1.1) & >45° turns (1 covers turns within 40 ft, IPC 708.1.4)"
        )
        else -> listOf(
            "Standard 80-lb Concrete" to "~3 qt water/bag · adds 0.60 cu ft/bag (45 bags/yd)",
            "Standard 60-lb Concrete" to "~2.25 qt water/bag · 0.45 cu ft/bag (60 bags/yd)",
            "Type S Mortar (Exterior/Block)" to "1 part Portland : 1/2 Lime : 4-1/2 Sand",
            "Type N Mortar (Veneer/Brick)" to "1 part Portland : 1 Lime : 6 Sand",
            "Floor Leveler / Thinset" to "Mix to peanut-butter peak; slake 5 min & re-whip",
            "50:1 Small-Engine 2-Stroke" to "2.6 oz oil per 1 gal gas (chainsaws/cutoff saws)",
            "40:1 Small-Engine 2-Stroke" to "3.2 oz oil per 1 gal gas (older blowers/trimmers)"
        )
    }

    ToolCard(
        tool = ToolId.FIELD_REFERENCE,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Planning guidelines aligned with IRC/MRC, 2023 NEC/MEC, and 2021 IPC/MPC — always verify local AHJ inspector requirements on structural/MEP work.",
        onAddToBasket = null
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { idx, lbl ->
                val sel = idx == tabIdx
                OutlinedButton(
                    onClick = { tabIdx = idx },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    )
                ) {
                    Text(lbl, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.dp, MastermindColors.Line)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                rows.forEachIndexed { idx, (left, right) ->
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Text(left, color = MastermindColors.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(right, color = MastermindColors.Ink, fontSize = 13.5.sp, lineHeight = 18.sp)
                    }
                    if (idx < rows.lastIndex) {
                        HorizontalDivider(color = MastermindColors.Line)
                    }
                }
            }
        }
    }
}
