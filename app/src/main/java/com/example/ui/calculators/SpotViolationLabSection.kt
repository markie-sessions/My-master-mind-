package com.example.ui.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcademyProgress
import com.example.model.FieldUiCopy
import com.example.model.Localization
import com.example.model.TranslatedOshaAndDrillsBank
import com.example.ui.components.LocalLanguageCode
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.max

private data class CodeDrillHotspot(
    val hotspotX: Float,
    val hotspotY: Float,
    val hitRadius: Float
)

private val CODE_DRILL_HOTSPOTS = listOf(
    CodeDrillHotspot(0.56f, 0.44f, 0.16f),
    CodeDrillHotspot(0.25f, 0.44f, 0.16f),
    CodeDrillHotspot(0.72f, 0.52f, 0.16f),
    CodeDrillHotspot(0.50f, 0.42f, 0.17f)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpotViolationLabSection(
    academyProgress: AcademyProgress,
    courseTitle: String,
    onMarkDrillSolved: (Int) -> Unit = {},
    onAddRosterRow: (String) -> Unit = {},
    onRemoveRosterRow: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val langCode = LocalLanguageCode.current

    var drillIdx by rememberSaveable { mutableIntStateOf(0) }
    var lastTapX by rememberSaveable { mutableStateOf<Float?>(null) }
    var lastTapY by rememberSaveable { mutableStateOf<Float?>(null) }
    var tapFeedback by rememberSaveable { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize(400, 220)) }
    var newStudentName by rememberSaveable { mutableStateOf("") }

    val localizedDrills = TranslatedOshaAndDrillsBank.codeDrills(langCode)
    val safeDrillIdx = drillIdx.coerceIn(0, localizedDrills.lastIndex)
    val drill = localizedDrills[safeDrillIdx]
    val hotspot = CODE_DRILL_HOTSPOTS[safeDrillIdx]
    val isCurrentSolved = safeDrillIdx in academyProgress.solvedDrills
    val drillsSolvedCount = academyProgress.drillsSolvedCount
    val rows = academyProgress.rosterRows.filter { it.isNotBlank() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "${Localization.ui("CODE_DRILLS_HEADER", langCode)} ($drillsSolvedCount/${localizedDrills.size})",
            color = MastermindColors.Accent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.5.sp
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            localizedDrills.forEachIndexed { idx, d ->
                val done = idx in academyProgress.solvedDrills
                val sel = idx == safeDrillIdx
                OutlinedButton(
                    onClick = {
                        drillIdx = idx
                        lastTapX = null
                        lastTapY = null
                        tapFeedback = null
                    },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            sel -> MastermindColors.Accent
                            done -> MastermindColors.Accent2
                            else -> MastermindColors.Line
                        }
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "${if (done) "✅" else "${idx + 1}."} ${d.title.substringAfter(": ").substringAfter("：")}",
                        color = if (sel) MastermindColors.Accent else if (done) MastermindColors.Accent2 else MastermindColors.Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.dp, if (isCurrentSolved) MastermindColors.Accent2 else MastermindColors.Line)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(drill.title, color = MastermindColors.Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp)
                Text(drill.codeRef, color = MastermindColors.BlueprintBlue, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(drill.prompt, color = MastermindColors.Muted, fontSize = 12.5.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0E172A))
                        .border(1.dp, MastermindColors.BlueprintBlue.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .onSizeChanged { if (it.width > 0 && it.height > 0) canvasSize = it }
                        .pointerInput(safeDrillIdx, langCode) {
                            detectTapGestures { offset ->
                                val w = max(1, canvasSize.width).toFloat()
                                val h = max(1, canvasSize.height).toFloat()
                                val nx = (offset.x / w).coerceIn(0f, 1f)
                                val ny = (offset.y / h).coerceIn(0f, 1f)
                                lastTapX = nx
                                lastTapY = ny
                                val dist = hypot(nx - hotspot.hotspotX, ny - hotspot.hotspotY)
                                if (dist <= hotspot.hitRadius) {
                                    onMarkDrillSolved(safeDrillIdx)
                                    tapFeedback = "${TranslatedOshaAndDrillsBank.label("SPOTTED_PREFIX", langCode)} ${drill.explanation}"
                                } else {
                                    tapFeedback = TranslatedOshaAndDrillsBank.label("KEEP_LOOKING", langCode)
                                }
                            }
                        }
                        .testTag("violation_drill_canvas")
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val gridStep = 28f
                        var gx = 0f
                        while (gx < size.width) {
                            drawLine(Color(0x2238BDF8), Offset(gx, 0f), Offset(gx, size.height), 1f)
                            gx += gridStep
                        }
                        var gy = 0f
                        while (gy < size.height) {
                            drawLine(Color(0x2238BDF8), Offset(0f, gy), Offset(size.width, gy), 1f)
                            gy += gridStep
                        }

                        when (safeDrillIdx) {
                            0 -> {
                                // Stair stringer: normal steps then tall step 3 (hotspot ~ 0.56, 0.44)
                                val p = Path().apply {
                                    moveTo(size.width * 0.12f, size.height * 0.85f)
                                    lineTo(size.width * 0.12f, size.height * 0.72f)
                                    lineTo(size.width * 0.30f, size.height * 0.72f)
                                    lineTo(size.width * 0.30f, size.height * 0.59f)
                                    lineTo(size.width * 0.48f, size.height * 0.59f)
                                    // Tall 8.5" riser at x=0.48..0.64 from 0.59 up to 0.34
                                    lineTo(size.width * 0.48f, size.height * 0.34f)
                                    lineTo(size.width * 0.66f, size.height * 0.34f)
                                    lineTo(size.width * 0.66f, size.height * 0.21f)
                                    lineTo(size.width * 0.86f, size.height * 0.21f)
                                }
                                drawPath(p, Color(0xFFFBBF24), style = Stroke(width = 6f))
                                drawLine(
                                    Color(0xFF93C5FD),
                                    Offset(size.width * 0.12f, size.height * 0.85f),
                                    Offset(size.width * 0.86f, size.height * 0.21f),
                                    strokeWidth = 3f
                                )
                            }
                            1 -> {
                                // Window Header w/ Right Jack Stud present, Left Jack Stud MISSING (~0.25, 0.44)
                                val wood = Color(0xFFD97706)
                                val line = Color(0xFFE5E7EB)
                                // Top & bottom plates
                                drawLine(line, Offset(size.width * 0.08f, size.height * 0.16f), Offset(size.width * 0.92f, size.height * 0.16f), 6f)
                                drawLine(line, Offset(size.width * 0.08f, size.height * 0.86f), Offset(size.width * 0.92f, size.height * 0.86f), 6f)
                                // Left King Stud (continuous full height)
                                drawRect(wood, Offset(size.width * 0.18f, size.height * 0.16f), Size(size.width * 0.035f, size.height * 0.70f))
                                // Right King Stud + Right Jack Stud
                                drawRect(wood, Offset(size.width * 0.78f, size.height * 0.16f), Size(size.width * 0.035f, size.height * 0.70f))
                                drawRect(Color(0xFF22C55E), Offset(size.width * 0.74f, size.height * 0.36f), Size(size.width * 0.035f, size.height * 0.50f))
                                // Double 2x10 Header floating on left!
                                drawRect(Color(0xFFF59E0B), Offset(size.width * 0.22f, size.height * 0.24f), Size(size.width * 0.56f, size.height * 0.12f))
                                // Window sill
                                drawRect(wood, Offset(size.width * 0.25f, size.height * 0.68f), Size(size.width * 0.49f, size.height * 0.04f))
                            }
                            2 -> {
                                // Stud bay: 3 studs, stud #3 bored right on edge (~0.72, 0.52)
                                val studColor = Color(0xFFCA8A04)
                                listOf(0.22f, 0.47f, 0.72f).forEach { sx ->
                                    drawRect(studColor, Offset(size.width * sx, size.height * 0.12f), Size(size.width * 0.06f, size.height * 0.76f))
                                }
                                // Steel nail plates on studs 1 & 2
                                drawRect(Color(0xFF94A3B8), Offset(size.width * 0.21f, size.height * 0.45f), Size(size.width * 0.08f, size.height * 0.12f))
                                drawRect(Color(0xFF94A3B8), Offset(size.width * 0.46f, size.height * 0.45f), Size(size.width * 0.08f, size.height * 0.12f))
                                // Yellow Romex cable passing through center of 1 & 2, then close to front edge on 3 w/o plate!
                                drawLine(Color(0xFFFACC15), Offset(size.width * 0.08f, size.height * 0.51f), Offset(size.width * 0.90f, size.height * 0.51f), 5f)
                                drawCircle(Color(0xFFEF4444), radius = 10f, center = Offset(size.width * 0.73f, size.height * 0.51f), style = Stroke(width = 3f))
                            }
                            else -> {
                                // Floor Joist span between bearings; huge middle-third notch (~0.50, 0.42)
                                drawRect(Color(0xFFD97706), Offset(size.width * 0.10f, size.height * 0.35f), Size(size.width * 0.80f, size.height * 0.30f))
                                // Bearing supports
                                drawRect(Color(0xFF64748B), Offset(size.width * 0.08f, size.height * 0.65f), Size(size.width * 0.08f, size.height * 0.20f))
                                drawRect(Color(0xFF64748B), Offset(size.width * 0.84f, size.height * 0.65f), Size(size.width * 0.08f, size.height * 0.20f))
                                // Cutout notch in center middle-1/3
                                drawRect(Color(0xFF0E172A), Offset(size.width * 0.45f, size.height * 0.35f), Size(size.width * 0.10f, size.height * 0.18f))
                                drawRect(Color(0xFFEF4444), Offset(size.width * 0.45f, size.height * 0.35f), Size(size.width * 0.10f, size.height * 0.18f), style = Stroke(width = 3f))
                            }
                        }

                        val tx = lastTapX
                        val ty = lastTapY
                        if (tx != null && ty != null) {
                            drawCircle(
                                color = if (isCurrentSolved) Color(0xFF22C55E) else Color(0xFFEF4444),
                                radius = 22f,
                                center = Offset(tx * size.width, ty * size.height),
                                style = Stroke(width = 4f)
                            )
                        }
                    }
                    Text(
                        text = FieldUiCopy.drillCaption(safeDrillIdx, langCode),
                        color = Color(0xFF93C5FD),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    )
                }

                if (!tapFeedback.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tapFeedback!!,
                        color = if (isCurrentSolved) MastermindColors.Accent2 else MastermindColors.Accent,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        HorizontalDivider(color = MastermindColors.Line)

        // Multi-student College Roster & Gradebook CSV Export (starts empty — persisted in DataStore)
        Text(
            text = Localization.ui("ROSTER_CSV_HEADER", langCode),
            color = MastermindColors.Accent2,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.5.sp
        )
        Text(
            text = FieldUiCopy.text("ROSTER_SUB", langCode),
            color = MastermindColors.Muted,
            fontSize = 12.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newStudentName,
                onValueChange = { newStudentName = it },
                label = { Text(FieldUiCopy.text("ROSTER_NAME_LBL", langCode)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MastermindColors.InputBg,
                    unfocusedContainerColor = MastermindColors.InputBg,
                    focusedBorderColor = MastermindColors.Accent2,
                    unfocusedBorderColor = MastermindColors.Line,
                    focusedTextColor = MastermindColors.Ink,
                    unfocusedTextColor = MastermindColors.Ink
                ),
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val cleanName = newStudentName.trim().replace("|", " ").ifBlank { "Student #${rows.size + 1}" }
                    val accPct = academyProgress.firstAttemptAccuracyPct
                    val row = "$cleanName|${academyProgress.uniqueCorrectCount}/8 ($accPct%)|$drillsSolvedCount/${localizedDrills.size}"
                    onAddRosterRow(row)
                    newStudentName = ""
                },
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent2,
                    contentColor = MastermindColors.Accent2DarkInk
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("add_roster_student_btn")
            ) {
                Text(FieldUiCopy.text("LOG_SCORE_BTN", langCode), fontWeight = FontWeight.ExtraBold)
            }
        }

        if (rows.isEmpty()) {
            Text(
                text = FieldUiCopy.text("ROSTER_EMPTY_HINT", langCode),
                color = MastermindColors.Muted,
                fontSize = 12.sp
            )
        } else {
            rows.forEachIndexed { idx, line ->
                val parts = line.split("|")
                val name = parts.getOrElse(0) { "Student" }
                val quiz = parts.getOrElse(1) { "0/8 (0%)" }
                val drills = parts.getOrElse(2) { "0/4" }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Text("Quiz: $quiz · ${FieldUiCopy.text("DRILLS_SHORT", langCode)}: $drills", color = MastermindColors.Muted, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onRemoveRosterRow(idx) },
                            shape = RoundedCornerShape(7.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line),
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Text("✕", color = MastermindColors.CoralError, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val csv = buildString {
                    appendLine("Student,Course,QuizScore,CodeDrills,Date")
                    rows.forEach { line ->
                        val p = line.split("|")
                        val n = p.getOrElse(0) { "" }.replace("\"", "\"\"")
                        val q = p.getOrElse(1) { "" }.replace("\"", "\"\"")
                        val d = p.getOrElse(2) { "" }.replace("\"", "\"\"")
                        val c = courseTitle.replace("\"", "\"\"")
                        appendLine("\"$n\",\"$c\",\"$q\",\"$d\",\"$dateStr\"")
                    }
                }
                PrintAndShare.shareText(context, "Gradebook_$dateStr.csv", csv)
            },
            enabled = rows.isNotEmpty(),
            shape = RoundedCornerShape(9.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent,
                contentColor = MastermindColors.AccentDarkInk
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("export_gradebook_csv_btn")
        ) {
            Text(Localization.ui("EXPORT_CSV_BTN", langCode), fontWeight = FontWeight.ExtraBold)
        }
    }
}
