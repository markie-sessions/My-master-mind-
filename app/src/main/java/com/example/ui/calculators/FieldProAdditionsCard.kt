package com.example.ui.calculators

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompanyProfile
import com.example.model.FieldUiCopy
import com.example.model.JobTimerEntry
import com.example.model.Localization
import com.example.model.SafetySignOff
import com.example.model.SavedProject
import com.example.model.TranslatedOshaAndDrillsBank
import com.example.model.formatNumber
import com.example.ui.components.LocalLanguageCode
import com.example.ui.components.LocalProAccess
import com.example.ui.components.SelectField
import com.example.ui.theme.MastermindColors
import com.example.util.JobsiteNotificationScheduler
import com.example.util.PrintAndShare
import kotlinx.coroutines.delay
import kotlin.math.max

private data class TimerPreset(
    val label: String,
    val category: String,
    val hours: Double
)

private val CURE_TIMER_PRESETS = listOf(
    TimerPreset("🧱 24h Form Strip", "Concrete", 24.0),
    TimerPreset("🚗 48h Foot/Slab Traffic", "Concrete", 48.0),
    TimerPreset("🏗️ 7-Day Structural Cure", "Concrete", 168.0),
    TimerPreset("🧱 24h Tile Thinset", "Tile", 24.0),
    TimerPreset("🎨 4h Paint Recoat", "Paint", 4.0),
    TimerPreset("💧 12h Self-Leveler / Sealer", "Flooring", 12.0)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobsiteTimersAndSafetySection(
    activeProject: SavedProject,
    companyProfile: CompanyProfile,
    onAddTimer: (title: String, category: String, targetHours: Double, note: String) -> Unit,
    onDeleteTimer: (Long) -> Unit,
    onAddSafetySignOff: (topicTitle: String, tradeTag: String, crewNames: String, notes: String) -> Unit,
    onDeleteSafetySignOff: (Long) -> Unit
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val langCode = LocalLanguageCode.current
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Cure Timers, 1 = OSHA Talks
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var alertRefreshTick by remember { mutableIntStateOf(0) }
    var pendingAlertTimer by remember { mutableStateOf<JobTimerEntry?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingAlertTimer
        pendingAlertTimer = null
        if (granted && target != null) {
            val triggerAt = target.startedAtMillis + (target.targetHours * 3_600_000.0).toLong()
            if (JobsiteNotificationScheduler.scheduleCureTimerAlert(
                    context = context,
                    timerId = target.id,
                    timerTitle = target.title,
                    jobName = activeProject.name,
                    triggerAtMillis = triggerAt,
                    langCode = langCode
                )
            ) {
                alertRefreshTick++
                Toast.makeText(context, "${FieldUiCopy.text("REMIND_SET_TOAST", langCode)} · ${target.title}", Toast.LENGTH_SHORT).show()
            }
        } else if (!granted && target != null) {
            Toast.makeText(context, FieldUiCopy.text("NOTIF_DISABLED_TOAST", langCode), Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(activeProject.timers) {
        if (JobsiteNotificationScheduler.hasNotificationPermission(context)) {
            val now = System.currentTimeMillis()
            activeProject.timers.forEach { t ->
                val triggerAt = t.startedAtMillis + (t.targetHours * 3_600_000.0).toLong()
                val reqCode = JobsiteNotificationScheduler.timerRequestCode(t.id)
                if (triggerAt > now && !JobsiteNotificationScheduler.isScheduled(context, reqCode)) {
                    JobsiteNotificationScheduler.scheduleCureTimerAlert(
                        context = context,
                        timerId = t.id,
                        timerTitle = t.title,
                        jobName = activeProject.name,
                        triggerAtMillis = triggerAt,
                        langCode = langCode
                    )
                    alertRefreshTick++
                }
            }
        }
    }

    LaunchedEffect(activeProject.timers.size) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    var timerTitleTxt by rememberSaveable { mutableStateOf("") }
    var timerHoursTxt by rememberSaveable { mutableStateOf("24") }
    var timerCategoryTxt by rememberSaveable { mutableStateOf("Concrete") }
    var timerNoteTxt by rememberSaveable { mutableStateOf("") }

    var topicIdx by rememberSaveable { mutableIntStateOf(0) }
    var crewNamesTxt by rememberSaveable { mutableStateOf("") }
    var safetyNoteTxt by rememberSaveable { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MastermindColors.InputBg,
        unfocusedContainerColor = MastermindColors.InputBg,
        focusedBorderColor = MastermindColors.Accent,
        unfocusedBorderColor = MastermindColors.Line,
        focusedTextColor = MastermindColors.Ink,
        unfocusedTextColor = MastermindColors.Ink,
        focusedLabelColor = MastermindColors.Muted,
        unfocusedLabelColor = MastermindColors.Muted
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("field_timers_and_safety_card"),
        shape = RoundedCornerShape(14.dp),
        color = MastermindColors.Card,
        border = BorderStroke(1.2.dp, MastermindColors.Accent.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = Localization.ui("TIMERS_SAFETY_HEADER", langCode),
                color = MastermindColors.Accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = TranslatedOshaAndDrillsBank.label("TIMERS_SUB", langCode),
                color = MastermindColors.Muted,
                fontSize = 12.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { subTab = 0 },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (subTab == 0) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (subTab == 0) MastermindColors.Accent.copy(alpha = 0.16f) else MastermindColors.InputBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("field_subtab_timers_btn")
                ) {
                    Text(
                        "${FieldUiCopy.text("TAB_TIMERS", langCode)} (${activeProject.timers.size})",
                        color = if (subTab == 0) MastermindColors.Accent else MastermindColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
                OutlinedButton(
                    onClick = { subTab = 1 },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (subTab == 1) MastermindColors.Accent2 else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (subTab == 1) MastermindColors.Accent2.copy(alpha = 0.16f) else MastermindColors.InputBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("field_subtab_safety_btn")
                ) {
                    Text(
                        "${FieldUiCopy.text("TAB_OSHA", langCode)} (${activeProject.safetySignOffs.size})",
                        color = if (subTab == 1) MastermindColors.Accent2 else MastermindColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (subTab == 0) {
                Text(
                    FieldUiCopy.text("PRESETS_HDR", langCode),
                    color = MastermindColors.Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CURE_TIMER_PRESETS.forEachIndexed { idx, preset ->
                        val presetTitle = FieldUiCopy.curePresetLabel(idx, langCode)
                        OutlinedButton(
                            onClick = {
                                onAddTimer(presetTitle, preset.category, preset.hours, activeProject.name)
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(presetTitle, color = MastermindColors.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = timerTitleTxt,
                        onValueChange = { timerTitleTxt = it },
                        label = { Text(FieldUiCopy.text("CUSTOM_TIMER_LBL", langCode)) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = timerHoursTxt,
                        onValueChange = { timerHoursTxt = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(FieldUiCopy.text("HOURS_LBL", langCode)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(0.65f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = timerNoteTxt,
                        onValueChange = { timerNoteTxt = it },
                        label = { Text(FieldUiCopy.text("AREA_NOTE_LBL", langCode)) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val hrs = timerHoursTxt.toDoubleOrNull()?.coerceAtLeast(0.5) ?: 24.0
                            onAddTimer(
                                timerTitleTxt.ifBlank { "${formatNumber(hrs, 0)}h ${FieldUiCopy.text("TAB_TIMERS", langCode)}" },
                                timerCategoryTxt,
                                hrs,
                                timerNoteTxt
                            )
                            timerTitleTxt = ""
                            timerNoteTxt = ""
                        },
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent,
                            contentColor = MastermindColors.AccentDarkInk
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("add_custom_timer_btn")
                    ) {
                        Text(FieldUiCopy.text("START_BTN", langCode), fontWeight = FontWeight.ExtraBold)
                    }
                }

                if (activeProject.timers.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MastermindColors.Line)
                    Spacer(modifier = Modifier.height(8.dp))
                    activeProject.timers.forEach { t: JobTimerEntry ->
                        val elapsedHrs = max(0.0, (nowMillis - t.startedAtMillis) / 3_600_000.0)
                        val remainingHrs = (t.targetHours - elapsedHrs).coerceAtLeast(0.0)
                        val ready = remainingHrs <= 0.01
                        val reqCode = JobsiteNotificationScheduler.timerRequestCode(t.id)
                        val alertOn = remember(t.id, alertRefreshTick) {
                            JobsiteNotificationScheduler.isScheduled(context, reqCode)
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MastermindColors.InputBg,
                            border = BorderStroke(1.dp, if (ready) MastermindColors.Accent2 else MastermindColors.Line)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(t.title, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            text = if (ready) {
                                                "${FieldUiCopy.text("READY_WORD", langCode)} — ${formatNumber(elapsedHrs, 1)}h / ${formatNumber(t.targetHours, 0)}h"
                                            } else {
                                                "${formatCountdownHours(remainingHrs)} ${FieldUiCopy.text("LEFT_WORD", langCode)} · ${formatNumber(elapsedHrs, 1)}/${formatNumber(t.targetHours, 0)}h"
                                            },
                                            color = if (ready) MastermindColors.Accent2 else MastermindColors.Accent,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        )
                                        if (t.note.isNotBlank()) {
                                            Text(t.note, color = MastermindColors.Muted, fontSize = 11.5.sp)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            JobsiteNotificationScheduler.cancelAlert(context, reqCode)
                                            onDeleteTimer(t.id)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, MastermindColors.Line),
                                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (!ready) {
                                    OutlinedButton(
                                        onClick = {
                                            if (alertOn) {
                                                JobsiteNotificationScheduler.cancelAlert(context, reqCode)
                                                alertRefreshTick++
                                                Toast.makeText(context, FieldUiCopy.text("REMIND_CANCEL_TOAST", langCode), Toast.LENGTH_SHORT).show()
                                            } else if (JobsiteNotificationScheduler.hasNotificationPermission(context)) {
                                                val triggerAt = t.startedAtMillis + (t.targetHours * 3_600_000.0).toLong()
                                                JobsiteNotificationScheduler.scheduleCureTimerAlert(
                                                    context = context,
                                                    timerId = t.id,
                                                    timerTitle = t.title,
                                                    jobName = activeProject.name,
                                                    triggerAtMillis = triggerAt,
                                                    langCode = langCode
                                                )
                                                alertRefreshTick++
                                                Toast.makeText(context, "${FieldUiCopy.text("REMIND_SET_TOAST", langCode)} · ${t.title}", Toast.LENGTH_SHORT).show()
                                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                pendingAlertTimer = t
                                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (alertOn) MastermindColors.Accent2 else MastermindColors.BlueprintBlue),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("timer_alert_btn_${t.id}")
                                    ) {
                                        Text(
                                            if (alertOn) FieldUiCopy.text("ALERT_ARMED", langCode) else FieldUiCopy.text("ALERT_SET", langCode),
                                            color = if (alertOn) MastermindColors.Accent2 else MastermindColors.BlueprintBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val localizedTopics = TranslatedOshaAndDrillsBank.oshaTopics(langCode)
                val selectedTopic = localizedTopics[topicIdx.coerceIn(0, localizedTopics.lastIndex)]
                SelectField(
                    label = TranslatedOshaAndDrillsBank.label("TAILGATE_TOPIC_LABEL", langCode),
                    options = localizedTopics.map { it.title },
                    selectedIndex = topicIdx.coerceIn(0, localizedTopics.lastIndex),
                    onSelect = { topicIdx = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Accent2.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "${TranslatedOshaAndDrillsBank.label("BRIEFING_POINTS", langCode)} (${selectedTopic.tradeTag})",
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        selectedTopic.bullets.forEach { b ->
                            Text("• $b", color = MastermindColors.Ink, fontSize = 12.5.sp, lineHeight = 18.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = crewNamesTxt,
                    onValueChange = { crewNamesTxt = it },
                    label = { Text(FieldUiCopy.text("CREW_PRESENT_LBL", langCode)) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth().testTag("osha_crew_names_input")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = safetyNoteTxt,
                        onValueChange = { safetyNoteTxt = it },
                        label = { Text(FieldUiCopy.text("HAZARD_NOTE_LBL", langCode)) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onAddSafetySignOff(selectedTopic.title, selectedTopic.tradeTag, crewNamesTxt, safetyNoteTxt)
                            crewNamesTxt = ""
                            safetyNoteTxt = ""
                        },
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent2,
                            contentColor = MastermindColors.Accent2DarkInk
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("log_osha_signoff_btn")
                    ) {
                        Text(Localization.ui("LOG_SAFETY_BTN", langCode), fontWeight = FontWeight.ExtraBold)
                    }
                }

                if (activeProject.safetySignOffs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    activeProject.safetySignOffs.forEach { item: SafetySignOff ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            shape = RoundedCornerShape(9.dp),
                            color = MastermindColors.InputBg,
                            border = BorderStroke(1.dp, MastermindColors.Line)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.topicTitle, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    Text("${item.dateLabel} · Crew: ${item.crewNames}", color = MastermindColors.Accent2, fontSize = 12.sp)
                                    if (item.notes.isNotBlank()) {
                                        Text(item.notes, color = MastermindColors.Muted, fontSize = 11.5.sp)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onDeleteSafetySignOff(item.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MastermindColors.Line),
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val lh = PrintAndShare.letterheadHtml(companyProfile, pro.isProUnlocked)
                            val escJob = PrintAndShare.escapeHtml(activeProject.name.ifBlank { "My project" })
                            val rows = activeProject.safetySignOffs.joinToString("") { s ->
                                "<tr><td><b>${PrintAndShare.escapeHtml(s.topicTitle)}</b><br/><span style='font-size:11px;color:#555;'>${PrintAndShare.escapeHtml(s.tradeTag)}${if (s.notes.isNotBlank()) " · " + PrintAndShare.escapeHtml(s.notes) else ""}</span></td><td>${PrintAndShare.escapeHtml(s.crewNames)}</td><td class='val'>${PrintAndShare.escapeHtml(s.dateLabel)}</td></tr>"
                            }
                            val html = "$lh<h2>OSHA / JOBSITE TAILGATE SAFETY LOG — $escJob</h2><div class='meta'>Site Address: ${PrintAndShare.escapeHtml(activeProject.jobAddress.ifBlank { "—" })}</div><table>$rows</table><div class='foot'>My Mastermind · Daily Safety Compliance Record</div>"
                            PrintAndShare.printHtml(context, "OSHA_Safety_$escJob", html)
                        },
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("print_osha_log_pdf_btn")
                    ) {
                        Text(Localization.ui("PRINT_OSHA_PDF", langCode), color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun formatCountdownHours(hours: Double): String {
    val totalMins = max(0, (hours * 60.0).toInt())
    val days = totalMins / (60 * 24)
    val hrs = (totalMins % (60 * 24)) / 60
    val mins = totalMins % 60
    return when {
        days > 0 -> "${days}d ${hrs}h"
        hrs > 0 -> "${hrs}h ${mins}m"
        else -> "${mins}m"
    }
}
