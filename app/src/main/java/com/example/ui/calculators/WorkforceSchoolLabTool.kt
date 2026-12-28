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
import com.example.model.AcademyConstants
import com.example.model.AcademyProgress
import com.example.model.CrewCutSheet
import com.example.model.CutItem
import com.example.model.FieldUiCopy
import com.example.model.Localization
import com.example.model.LocalizedLabContent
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
import com.example.ui.components.tr

internal const val MAX_QR_TITLE_LEN = 80
internal const val MAX_QR_FOREMAN_LEN = 40
internal const val MAX_QR_MATERIAL_LEN = 90
internal const val MAX_QR_INSTRUCTIONS_LEN = 500
internal const val MAX_QR_SINGLE_QUESTION_LEN = 120

internal fun buildLocalizedStudentLabQrSheet(
    lab: LocalizedLabContent,
    courseName: String,
    instructorName: String,
    langCode: String,
    nowMillis: Long = System.currentTimeMillis()
): CrewCutSheet {
    val problemPrefix = FieldUiCopy.text("QR_PROBLEM_PREFIX", langCode)
    val showWork = FieldUiCopy.text("QR_SHOW_WORK", langCode)
    val solveHint = FieldUiCopy.text("QR_STUDENT_SOLVE_HINT", langCode)
    val instructions = "${lab.scenarioPrompt}\n$solveHint"
    return CrewCutSheet(
        id = nowMillis,
        title = lab.unitTitle.take(MAX_QR_TITLE_LEN),
        sourceTool = lab.tradeFocus.take(50),
        foreman = instructorName.trim().take(MAX_QR_FOREMAN_LEN),
        material = courseName.trim().take(MAX_QR_MATERIAL_LEN),
        instructions = instructions.take(MAX_QR_INSTRUCTIONS_LEN),
        createdAtMillis = nowMillis,
        isReceived = false,
        cuts = lab.problems.mapIndexed { idx, (questionOnly, _) ->
            val qPrefix = "#${idx + 1}: "
            val headLen = (48 - qPrefix.length).coerceAtLeast(10)
            CutItem(
                id = nowMillis + idx + 1L,
                label = "$qPrefix${questionOnly.take(headLen)}",
                length = "$problemPrefix #${idx + 1}",
                qty = 1,
                angle = showWork,
                note = questionOnly.drop(headLen).take(80)
            )
        }
    )
}

internal fun validateCustomQrPayload(
    title: String,
    foreman: String,
    course: String,
    scenario: String,
    questions: List<String>
): List<String> {
    val issues = mutableListOf<String>()
    if (title.length > MAX_QR_TITLE_LEN) {
        issues += "Title (${title.length}/$MAX_QR_TITLE_LEN)"
    }
    if (foreman.length > MAX_QR_FOREMAN_LEN) {
        issues += "Instructor (${foreman.length}/$MAX_QR_FOREMAN_LEN)"
    }
    if (course.length > MAX_QR_MATERIAL_LEN) {
        issues += "Course (${course.length}/$MAX_QR_MATERIAL_LEN)"
    }
    val combinedInstructions = buildString {
        append(scenario)
        append("\n\n")
        questions.forEachIndexed { idx, q ->
            append("${idx + 1}. $q\n")
        }
    }.trim()
    if (combinedInstructions.length > MAX_QR_INSTRUCTIONS_LEN) {
        issues += "Scenario + Questions (${combinedInstructions.length}/$MAX_QR_INSTRUCTIONS_LEN)"
    }
    questions.forEachIndexed { idx, q ->
        if (q.length > MAX_QR_SINGLE_QUESTION_LEN) {
            issues += "#${idx + 1} (${q.length}/$MAX_QR_SINGLE_QUESTION_LEN)"
        }
    }
    return issues
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkforceSchoolLabTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    academyProgress: AcademyProgress = AcademyProgress(),
    onRecordQuizAnswer: (Int, Boolean) -> Unit = { _, _ -> },
    onMarkXyChallengeSolved: (Int) -> Unit = {},
    onMarkCodeDrillSolved: (Int) -> Unit = {},
    onUpdateStudentName: (String) -> Unit = {},
    onUpdateCourseInfo: (String, String) -> Unit = { _, _ -> },
    onAddRosterRow: (String) -> Unit = {},
    onRemoveRosterRow: (Int) -> Unit = {},
    onUpdateCustomLab: (String, String, String) -> Unit = { _, _, _ -> },
    onResetAcademyProgress: () -> Unit = {},
    onOpenInviteQr: () -> Unit = {}
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val sendCutSheetToQr = LocalSendCutSheetToCrewQr.current

    var subTabIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = Quiz Drill, 1 = X-Y Algebra & Geometry, 2 = Instructor Lab & QR, 3 = Code Drills
    var filterCatIdx by rememberSaveable { mutableIntStateOf(0) }
    var qIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedChoice by rememberSaveable { mutableIntStateOf(-1) }
    var examMode by rememberSaveable { mutableStateOf(false) }

    var labUnitIdx by rememberSaveable { mutableIntStateOf(0) }
    var customLabMode by rememberSaveable { mutableStateOf(false) }
    var customQrError by rememberSaveable { mutableStateOf<String?>(null) }

    val studentNameTxt = academyProgress.studentName
    val schoolCourseTxt = academyProgress.courseName
    val instructorNameTxt = academyProgress.instructorName
    val customTitleTxt = academyProgress.customLabTitle
    val customScenarioTxt = academyProgress.customLabScenario
    val customEncodedProblems = academyProgress.customLabProblemsEncoded

    val customProblems = customEncodedProblems
        .split("\u001E")
        .filter { it.isNotEmpty() }
        .map { rec ->
            val parts = rec.split("\u001F")
            (parts.getOrNull(0) ?: "") to (parts.getOrNull(1) ?: "")
        }
        .ifEmpty { listOf("" to "") }

    val saveCustomProblems: (List<Pair<String, String>>) -> Unit = { list ->
        val encoded = list.take(5).joinToString("\u001E") { (q, a) ->
            val cleanQ = q.replace("\u001E", " ").replace("\u001F", " ")
            val cleanA = a.replace("\u001E", " ").replace("\u001F", " ")
            "$cleanQ\u001F$cleanA"
        }
        customQrError = null
        onUpdateCustomLab(customTitleTxt, customScenarioTxt, encoded)
    }

    val langCode = LocalLanguageCode.current
    val categoryPairs = TranslatedQuizBank.categoriesFor(langCode)
    val allQuizQuestions = TranslatedQuizBank.questionsFor(langCode)
    val activeCategoryPair = categoryPairs.getOrElse(filterCatIdx) { categoryPairs.first() }
    val indexedAllQuiz = allQuizQuestions.mapIndexed { idx, q -> idx to q }
    val filteredQuiz = if (activeCategoryPair.first == "all") {
        indexedAllQuiz
    } else {
        indexedAllQuiz.filter { it.second.categoryId == activeCategoryPair.first }.ifEmpty { indexedAllQuiz }
    }
    val safeFilteredPos = qIndex.coerceAtLeast(0) % filteredQuiz.size.coerceAtLeast(1)
    val (canonicalQIdx, activeQ) = filteredQuiz.getOrElse(safeFilteredPos) { 0 to allQuizQuestions.first() }
    val localizedLabs = TranslatedClassroomLabs.labsFor(langCode)
    val activeLabLocalized = localizedLabs[labUnitIdx.coerceIn(0, localizedLabs.lastIndex)]

    ToolCard(
        tool = ToolId.WORKFORCE_LAB,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Built for High School Algebra, Geometry & CTE Shop Classes, Community Colleges, Union Halls & Apprentices. Calculators, X-Y labs & QR sheets work offline; AI, weather, cloud sync, billing & speech depend on network or device support.",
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
            val uniqueCorrect = academyProgress.uniqueCorrectCount
            val firstAttemptAccPct = academyProgress.firstAttemptAccuracyPct
            val xySolvedCount = academyProgress.xySolvedCount
            val drillsSolvedCount = academyProgress.drillsSolvedCount
            val masteryRank = when (academyProgress.rankTier) {
                2 -> FieldUiCopy.text("RANK_MASTER_BUILDER", langCode)
                1 -> FieldUiCopy.text("RANK_LEAD_HAND", langCode)
                else -> FieldUiCopy.text("RANK_APPRENTICE", langCode)
            }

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
                        Text(
                            TranslatedOshaAndDrillsBank.label("SAVED_SCORE", langCode),
                            color = MastermindColors.Accent2,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "$uniqueCorrect / ${AcademyConstants.TOTAL_UNIQUE_QUIZ_QUESTIONS}",
                            color = MastermindColors.Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "$firstAttemptAccPct% ${FieldUiCopy.text("ACCURACY_SHORT", langCode)}",
                            color = MastermindColors.Muted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            val canToggleExamMode = selectedChoice == -1
            OutlinedButton(
                onClick = {
                    if (canToggleExamMode) {
                        examMode = !examMode
                        selectedChoice = -1
                        qIndex = (qIndex + 1) % filteredQuiz.size.coerceAtLeast(1)
                    }
                },
                enabled = canToggleExamMode,
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(
                    1.2.dp,
                    if (!canToggleExamMode) MastermindColors.Line
                    else if (examMode) MastermindColors.Accent
                    else MastermindColors.BlueprintBlue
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
            if (!canToggleExamMode) {
                Text(
                    text = FieldUiCopy.text("EXAM_LOCKED_HINT", langCode),
                    color = MastermindColors.Muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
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
                        text = "${activeQ.categoryLabel.uppercase()} · #${safeFilteredPos + 1} / ${filteredQuiz.size}",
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
                                    onRecordQuizAnswer(canonicalQIdx, idx == activeQ.correctIndex)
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
                                    Text(tr("RECORDED ✓"), color = MastermindColors.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                } else if (answered && !examMode && isCorrect) {
                                    Text(tr("✓ CORRECT"), color = MastermindColors.Accent2, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                } else if (answered && !examMode && isPicked) {
                                    Text(tr("✕ CHECK MATH"), color = MastermindColors.CoralError, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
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
                                qIndex = (qIndex + 1) % filteredQuiz.size.coerceAtLeast(1)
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

            val missingReqs = buildList {
                if (!academyProgress.hasValidStudentName) add(FieldUiCopy.text("CERT_REQ_NAME", langCode))
                if (uniqueCorrect < AcademyConstants.TOTAL_UNIQUE_QUIZ_QUESTIONS) add(FieldUiCopy.text("CERT_REQ_QUIZ", langCode))
                if (academyProgress.firstAttemptCount == 0 || firstAttemptAccPct < AcademyConstants.MIN_ACCURACY_PCT) {
                    add(FieldUiCopy.text("CERT_REQ_ACC", langCode))
                }
                if (xySolvedCount < AcademyConstants.TOTAL_XY_CHALLENGES) add(FieldUiCopy.text("CERT_REQ_XY", langCode))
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
                                "$masteryRank · $uniqueCorrect/${AcademyConstants.TOTAL_UNIQUE_QUIZ_QUESTIONS} ${FieldUiCopy.text("UNIQUE_SHORT", langCode)} ($firstAttemptAccPct% ${FieldUiCopy.text("ACCURACY_SHORT", langCode)}) · X-Y: $xySolvedCount/${AcademyConstants.TOTAL_XY_CHALLENGES} · ${FieldUiCopy.text("DRILLS_SHORT", langCode)}: $drillsSolvedCount/${AcademyConstants.TOTAL_CODE_DRILLS}",
                                color = MastermindColors.Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                    TapeMeasureField(
                        label = FieldUiCopy.text("STUDENT_NAME_LBL", langCode),
                        value = studentNameTxt,
                        onValueChange = { onUpdateStudentName(it) },
                        placeholder = "..."
                    )
                    if (!academyProgress.isCertificateEligible) {
                        Text(
                            text = "${FieldUiCopy.text("CERT_REQ_PREFIX", langCode)} ${missingReqs.joinToString(" · ")}",
                            color = MastermindColors.Muted,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                val escStudent = PrintAndShare.escapeHtml(studentNameTxt.trim())
                                val escCourse = PrintAndShare.escapeHtml(schoolCourseTxt)
                                val escInst = PrintAndShare.escapeHtml(instructorNameTxt)
                                val escTitle = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_TITLE", langCode))
                                val escSub = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_SUBTITLE", langCode))
                                val escRowRank = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_ROW_RANK", langCode))
                                val escRowQuiz = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_ROW_QUIZ", langCode))
                                val escRowDrills = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_ROW_DRILLS", langCode))
                                val escRowXy = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_ROW_XY", langCode))
                                val escRowCourse = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_ROW_COURSE", langCode))
                                val escInstLbl = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_INSTRUCTOR", langCode))
                                val escDateLbl = PrintAndShare.escapeHtml(FieldUiCopy.text("CERT_DATE", langCode))
                                val escAccShort = PrintAndShare.escapeHtml(FieldUiCopy.text("ACCURACY_SHORT", langCode))
                                val lh = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                                val html = """
                                    $lh
                                    <div style="border:4px double #191B1F;padding:24px;border-radius:10px;text-align:center;">
                                      <div style="font-size:13px;font-weight:800;color:#B46B0D;letter-spacing:1.5px;">$escTitle</div>
                                      <h1 style="margin:10px 0 4px;font-size:28px;color:#191B1F;">$escStudent</h1>
                                      <div style="font-size:14px;color:#444;margin-bottom:16px;">$escSub</div>
                                      <table style="margin:12px auto;max-width:520px;text-align:left;">
                                        <tr><td><strong>$escRowRank</strong></td><td class="val">${PrintAndShare.escapeHtml(masteryRank)}</td></tr>
                                        <tr><td><strong>$escRowQuiz</strong></td><td class="val">$uniqueCorrect / ${AcademyConstants.TOTAL_UNIQUE_QUIZ_QUESTIONS} ($firstAttemptAccPct% $escAccShort · ${academyProgress.quizCorrect}/${academyProgress.quizTotal})</td></tr>
                                        <tr><td><strong>$escRowDrills</strong></td><td class="val">$drillsSolvedCount / ${AcademyConstants.TOTAL_CODE_DRILLS}</td></tr>
                                        <tr><td><strong>$escRowXy</strong></td><td class="val">$xySolvedCount / ${AcademyConstants.TOTAL_XY_CHALLENGES}</td></tr>
                                        <tr><td><strong>$escRowCourse</strong></td><td class="val">$escCourse</td></tr>
                                      </table>
                                      <div style="margin-top:24px;display:flex;justify-content:space-between;gap:24px;text-align:left;">
                                        <div style="flex:1;border-top:1px solid #333;padding-top:6px;font-size:12px;">$escInstLbl: $escInst</div>
                                        <div style="flex:1;border-top:1px solid #333;padding-top:6px;font-size:12px;">$escDateLbl: $today</div>
                                      </div>
                                    </div>
                                """.trimIndent()
                                PrintAndShare.printHtml(context, "Mastermind_Completion_Progress_Certificate", html)
                            },
                            enabled = academyProgress.isCertificateEligible,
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
                                    appendLine(FieldUiCopy.text("CERT_SUBTITLE", langCode))
                                    if (studentNameTxt.isNotBlank()) appendLine(studentNameTxt.trim())
                                    appendLine("$masteryRank · $uniqueCorrect/${AcademyConstants.TOTAL_UNIQUE_QUIZ_QUESTIONS} ($firstAttemptAccPct% ${FieldUiCopy.text("ACCURACY_SHORT", langCode)}) · ${FieldUiCopy.text("DRILLS_SHORT", langCode)}: $drillsSolvedCount/${AcademyConstants.TOTAL_CODE_DRILLS} · X-Y: $xySolvedCount/${AcademyConstants.TOTAL_XY_CHALLENGES}")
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
                                    appendLine(FieldUiCopy.text("CERT_SUBTITLE", langCode))
                                    appendLine("${FieldUiCopy.text("ROSTER_NAME_LBL", langCode)}: ${studentNameTxt.trim().ifBlank { "—" }}")
                                    appendLine("${FieldUiCopy.text("CERT_ROW_COURSE", langCode)}: $schoolCourseTxt")
                                    appendLine("${FieldUiCopy.text("CERT_INSTRUCTOR", langCode)}: $instructorNameTxt")
                                    appendLine("${FieldUiCopy.text("CERT_ROW_QUIZ", langCode)}: $uniqueCorrect / ${AcademyConstants.TOTAL_UNIQUE_QUIZ_QUESTIONS} ($firstAttemptAccPct% ${FieldUiCopy.text("ACCURACY_SHORT", langCode)} · ${academyProgress.quizCorrect}/${academyProgress.quizTotal})")
                                    appendLine("${FieldUiCopy.text("CERT_ROW_DRILLS", langCode)}: $drillsSolvedCount / ${AcademyConstants.TOTAL_CODE_DRILLS}")
                                    appendLine("${FieldUiCopy.text("CERT_ROW_XY", langCode)}: $xySolvedCount / ${AcademyConstants.TOTAL_XY_CHALLENGES}")
                                    appendLine("${FieldUiCopy.text("CERT_ROW_RANK", langCode)}: $masteryRank")
                                    appendLine("${FieldUiCopy.text("CERT_DATE", langCode)}: $stamp")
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
                        if (academyProgress.quizTotal > 0 || xySolvedCount > 0 || drillsSolvedCount > 0) {
                            OutlinedButton(
                                onClick = {
                                    selectedChoice = -1
                                    onResetAcademyProgress()
                                },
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
                courseTitle = schoolCourseTxt,
                onMarkDrillSolved = onMarkCodeDrillSolved,
                onAddRosterRow = onAddRosterRow,
                onRemoveRosterRow = onRemoveRosterRow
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
            TapeMeasureField(
                FieldUiCopy.text("CERT_ROW_COURSE", langCode),
                schoolCourseTxt,
                { onUpdateCourseInfo(it, instructorNameTxt) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            TapeMeasureField(
                FieldUiCopy.text("CERT_INSTRUCTOR", langCode),
                instructorNameTxt,
                { onUpdateCourseInfo(schoolCourseTxt, it) }
            )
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
                            val studentQrSheet = buildLocalizedStudentLabQrSheet(
                                lab = activeLabLocalized,
                                courseName = schoolCourseTxt,
                                instructorName = instructorNameTxt,
                                langCode = langCode
                            )
                            sendCutSheetToQr?.invoke(studentQrSheet)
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
                // CUSTOM TEACHER ASSIGNMENT QR BUILDER (persisted in DataStore)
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
                    text = tr("Quick-Load Lesson Starter (or edit anything below):"),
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
                            customQrError = null
                            val nextProblems = listOf(
                                "Find the slope (m) and pitch (/12) between roof points A(0, 2) and B(8, 6)." to "Slope m = (6 − 2) / (8 − 0) = 4/8 = 0.50 → 6/12 roof pitch",
                                "Write y = mx + b through A(0, 2) with m = 0.50, and find y at x = 12." to "y = 0.50x + 2 → at x = 12, y = 0.50(12) + 2 = 8 ft",
                                "Use Pythagorean theorem to find hypotenuse c for run 8 ft and rise 4 ft." to "c = √(8² + 4²) = √80 = 8.94 ft (8' 11-5/16\")"
                            ).joinToString("\u001E") { (q, a) -> "$q\u001F$a" }
                            onUpdateCustomLab(
                                "Algebra X-Y Slope & Pitch Quiz",
                                "Plot points A and B on the X-Y grid, find slope m, y-intercept b, and diagonal c.",
                                nextProblems
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tr("📐 Algebra X-Y Slope"), color = MastermindColors.BlueprintBlue, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            customQrError = null
                            val nextProblems = listOf(
                                "How many 16\" OC studs are needed for a 20 ft straight wall (starter stud included)?" to "(20 × 12) ÷ 16 + 1 = 15 + 1 = 16 studs (+ plates & corners)",
                                "What is the 3-4-5 diagonal check across a 9' × 12' deck frame?" to "√(9² + 12²) = √225 = 15'-0\" diagonal",
                                "Subtract 3' 8-3/4\" from 10' 2-1/2\" on a standard tape measure." to "9' 14-1/2\" − 3' 8-3/4\" = 6' 5-3/4\""
                            ).joinToString("\u001E") { (q, a) -> "$q\u001F$a" }
                            onUpdateCustomLab(
                                "Shop Framing & Tape Math Drill",
                                "Complete each shop-floor calculation. Show work and include units.",
                                nextProblems
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tr("🔨 Framing & Tape"), color = MastermindColors.Accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            customQrError = null
                            val nextProblems = listOf("" to "", "" to "", "" to "")
                                .joinToString("\u001E") { (q, a) -> "$q\u001F$a" }
                            onUpdateCustomLab(
                                "Custom Shop / Math Quiz",
                                "Read carefully and show all calculation steps.",
                                nextProblems
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tr("📝 Blank 3-Set"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = customTitleTxt,
                    onValueChange = {
                        customQrError = null
                        onUpdateCustomLab(it, customScenarioTxt, customEncodedProblems)
                    },
                    label = { Text(tr("Assignment Title"), color = MastermindColors.Muted) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth().testTag("custom_assignment_title_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customScenarioTxt,
                    onValueChange = {
                        customQrError = null
                        onUpdateCustomLab(customTitleTxt, it, customEncodedProblems)
                    },
                    label = { Text(tr("Instructions / Scenario for Students"), color = MastermindColors.Muted) },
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
                                        Text(tr("Remove"), color = MastermindColors.CoralError, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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

                if (!customQrError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        color = MastermindColors.CoralError.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MastermindColors.CoralError)
                    ) {
                        Text(
                            text = customQrError!!,
                            color = MastermindColors.CoralError,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(10.dp)
                        )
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
                            val now = System.currentTimeMillis()
                            val problemList = if (activeProblems.isEmpty()) listOf("Problem 1" to "") else activeProblems
                            val issues = validateCustomQrPayload(
                                title = assignmentTitle,
                                foreman = instructorNameTxt.trim(),
                                course = schoolCourseTxt.trim(),
                                scenario = assignmentScenario,
                                questions = problemList.map { it.first }
                            )
                            if (issues.isNotEmpty()) {
                                customQrError = "${FieldUiCopy.text("QR_TOO_LONG_ERR", langCode)} ${issues.joinToString(" · ")}"
                                return@Button
                            }
                            customQrError = null
                            val problemPrefix = FieldUiCopy.text("QR_PROBLEM_PREFIX", langCode)
                            val showWork = FieldUiCopy.text("QR_SHOW_WORK", langCode)
                            val qrInstructions = buildString {
                                append(assignmentScenario)
                                append("\n\n")
                                problemList.forEachIndexed { idx, (q, _) ->
                                    append("${idx + 1}. $q\n")
                                }
                            }.trim()
                            val sheet = CrewCutSheet(
                                id = now,
                                title = assignmentTitle,
                                sourceTool = FieldUiCopy.text("CUSTOM_LAB_QR", langCode).take(50),
                                foreman = instructorNameTxt.trim(),
                                material = schoolCourseTxt.trim(),
                                instructions = qrInstructions,
                                createdAtMillis = now,
                                isReceived = false,
                                cuts = problemList.mapIndexed { idx, (q, _) ->
                                    val prefix = "#${idx + 1}: "
                                    val headLen = (48 - prefix.length).coerceAtLeast(10)
                                    CutItem(
                                        id = now + idx + 1L,
                                        label = "$prefix${q.take(headLen)}",
                                        length = "$problemPrefix #${idx + 1}",
                                        qty = 1,
                                        angle = showWork,
                                        note = q.drop(headLen)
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
                        Text(tr("📲 Project Custom QR to Class"), fontWeight = FontWeight.ExtraBold)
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
                        Text(tr("🖨️ Print Student Worksheet"), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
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
