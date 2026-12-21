package com.example.ui.calculators

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HourlyWeatherSlot
import com.example.data.JobsiteWeatherService
import com.example.data.JobsiteWeatherSnapshot
import com.example.model.CompanyProfile
import com.example.model.CrewCutSheet
import com.example.model.FieldUiCopy
import com.example.model.SavedProject
import com.example.model.formatNumber
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobHubDailyPulseSection(
    activeProject: SavedProject,
    cutSheets: List<CrewCutSheet>,
    companyProfile: CompanyProfile,
    langCode: String,
    onJumpToSection: (Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 0 = collapsed, 1 = EOD Wrap-Up open, 2 = Weather & Hourly open
    var openPanel by rememberSaveable { mutableIntStateOf(0) }
    var tomorrowPlanNote by rememberSaveable(activeProject.id) { mutableStateOf("") }
    var crewPhone by rememberSaveable(activeProject.id) {
        mutableStateOf(JobsiteWeatherService.loadCrewPhone(context, activeProject.id))
    }
    var useMetric by remember(langCode) {
        mutableStateOf(JobsiteWeatherService.loadUseMetric(context, langCode))
    }
    var locationQuery by rememberSaveable(activeProject.id) {
        val seed = activeProject.jobAddress.ifBlank { JobsiteWeatherService.loadLastQuery(context) }
        mutableStateOf(seed)
    }
    var weatherSnapshot by remember { mutableStateOf<JobsiteWeatherSnapshot?>(null) }
    var weatherLoading by remember { mutableStateOf(false) }
    var weatherError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeProject.id) {
        weatherSnapshot = JobsiteWeatherService.loadCachedSnapshot(context)
        crewPhone = JobsiteWeatherService.loadCrewPhone(context, activeProject.id)
    }

    val crewHrsTotal = activeProject.crewLogs.sumOf { it.workers.coerceAtLeast(1) * it.hours.coerceAtLeast(0.0) }
    val crewLaborCost = activeProject.crewLogs.sumOf { it.totalLaborCost }
    val expenseTotal = activeProject.expenses.sumOf { it.amount }
    val photoCount = activeProject.photoLog.size
    val totalMats = activeProject.items.size
    val deliveredCount = activeProject.items.count { it.checked || it.deliveryStatus == "delivered" }
    val matProgress = if (totalMats > 0) deliveredCount.toFloat() / totalMats.toFloat() else 0f
    val missingItems = activeProject.items.filter { !it.checked && it.deliveryStatus != "delivered" }
    val openInvoiceBal = activeProject.invoices.sumOf { max(0.0, it.amount - it.paidAmount) }
    val openCuts = cutSheets.sumOf { s -> s.cuts.count { !it.done } }
    val readyTimers = activeProject.timers.count {
        val elapsedHrs = max(0.0, (System.currentTimeMillis() - it.startedAtMillis) / 3_600_000.0)
        it.targetHours - elapsedHrs <= 0.01
    }

    val verdicts = weatherSnapshot?.let { JobsiteWeatherService.evaluateTradeGoNoGo(it, langCode, useMetric) }
    val worstStatus = when {
        verdicts == null -> null
        verdicts.any { it.statusCode == "HOLD" } -> "HOLD"
        verdicts.any { it.statusCode == "CAUTION" } -> "CAUTION"
        else -> "GO"
    }
    val statusAccent = when (worstStatus) {
        "HOLD" -> MastermindColors.CoralError
        "CAUTION" -> MastermindColors.Accent
        "GO" -> MastermindColors.Accent2
        else -> MastermindColors.BlueprintBlue
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // COMPACT 2-PILL COMMAND BAR (Zero visual bloat on Job Hub)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val eodOpen = openPanel == 1
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (eodOpen) MastermindColors.Accent.copy(alpha = 0.16f) else MastermindColors.Card,
                border = BorderStroke(
                    1.2.dp,
                    if (eodOpen) MastermindColors.Accent else MastermindColors.Line
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .clickable { openPanel = if (eodOpen) 0 else 1 }
                    .testTag("eod_wrapup_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MastermindColors.Accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NightsStay,
                            contentDescription = null,
                            tint = MastermindColors.Accent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pulseLabel("EOD_SHORT", langCode),
                            color = MastermindColors.Ink,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (readyTimers > 0) {
                                "$readyTimers ${pulseLabel("TIMERS_READY_SHORT", langCode)}"
                            } else {
                                "${formatNumber(crewHrsTotal, 1)}h · $deliveredCount/$totalMats"
                            },
                            color = if (readyTimers > 0) MastermindColors.Accent2 else MastermindColors.Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            val wxOpen = openPanel == 2
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (wxOpen) statusAccent.copy(alpha = 0.16f) else MastermindColors.Card,
                border = BorderStroke(
                    1.2.dp,
                    if (wxOpen) statusAccent else if (worstStatus != null) statusAccent.copy(alpha = 0.55f) else MastermindColors.Line
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .clickable {
                        openPanel = if (wxOpen) 0 else 2
                        if (openPanel == 2 && weatherSnapshot == null && locationQuery.isNotBlank() && !weatherLoading) {
                            scope.launch {
                                weatherLoading = true
                                JobsiteWeatherService.fetchWeatherForLocation(context, locationQuery, langCode)
                                    .onSuccess { weatherSnapshot = it; weatherError = null }
                                    .onFailure { weatherError = it.message }
                                weatherLoading = false
                            }
                        }
                    }
                    .testTag("jobsite_weather_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(statusAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val iconVec = weatherIcon(weatherSnapshot?.weatherCode ?: 0)
                        Icon(
                            imageVector = iconVec,
                            contentDescription = null,
                            tint = statusAccent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = weatherSnapshot?.let {
                                "${JobsiteWeatherService.formatTemp(it.tempF, useMetric)} · ${JobsiteWeatherService.formatWind(it.windMph, useMetric)}"
                            } ?: pulseLabel("WX_SHORT", langCode),
                            color = MastermindColors.Ink,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = weatherSnapshot?.let {
                                "${it.precipProbPct}% · ${JobsiteWeatherService.weatherConditionLabel(it.weatherCode, langCode)}"
                            } ?: pulseLabel("WX_TAP_HINT", langCode),
                            color = if (worstStatus != null) statusAccent else MastermindColors.Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // PANEL 1: END-OF-DAY WRAP-UP DRAWER
        AnimatedVisibility(
            visible = openPanel == 1,
            enter = expandVertically(spring()) + fadeIn(),
            exit = shrinkVertically(spring()) + fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MastermindColors.Card,
                border = BorderStroke(1.2.dp, MastermindColors.Accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("eod_wrapup_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.NightsStay, null, tint = MastermindColors.Accent, modifier = Modifier.size(20.dp))
                            Text(
                                text = pulseLabel("EOD_TITLE", langCode),
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    // Materials Staged Progress Bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = pulseLabel("MAT_STAGED", langCode),
                                color = MastermindColors.Muted,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$deliveredCount / $totalMats (${(matProgress * 100).toInt()}%)",
                                color = if (matProgress >= 1f && totalMats > 0) MastermindColors.Accent2 else MastermindColors.Ink,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { matProgress },
                            color = if (matProgress >= 1f && totalMats > 0) MastermindColors.Accent2 else MastermindColors.Accent,
                            trackColor = MastermindColors.InputBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }

                    // Metric Grid
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EodMetricTile(pulseLabel("CREW_LBL", langCode), "${formatNumber(crewHrsTotal, 1)}h · $${formatNumber(crewLaborCost, 0)}", MastermindColors.Accent2)
                        EodMetricTile(pulseLabel("RECEIPTS_LBL", langCode), "$${formatNumber(expenseTotal, 0)}", MastermindColors.Ink)
                        EodMetricTile(pulseLabel("PROOF_LBL", langCode), "$photoCount", MastermindColors.BlueprintBlue)
                        EodMetricTile(pulseLabel("SHORT_LBL", langCode), "${missingItems.size}", if (missingItems.isNotEmpty()) MastermindColors.Accent else MastermindColors.Accent2)
                        EodMetricTile(pulseLabel("BALANCE_LBL", langCode), "$${formatNumber(openInvoiceBal, 0)}", if (openInvoiceBal > 0.01) MastermindColors.CoralError else MastermindColors.Accent2)
                    }

                    if (readyTimers > 0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MastermindColors.Accent2.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MastermindColors.Accent2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable { onJumpToSection(3) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Timer, null, tint = MastermindColors.Accent2, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "$readyTimers ${pulseLabel("TIMERS_DONE_BANNER", langCode)}",
                                    color = MastermindColors.Accent2,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MastermindColors.Line)

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MastermindColors.InputBg,
                        unfocusedContainerColor = MastermindColors.InputBg,
                        focusedBorderColor = MastermindColors.Accent,
                        unfocusedBorderColor = MastermindColors.Line,
                        focusedTextColor = MastermindColors.Ink,
                        unfocusedTextColor = MastermindColors.Ink
                    )

                    OutlinedTextField(
                        value = tomorrowPlanNote,
                        onValueChange = { tomorrowPlanNote = it },
                        label = { Text(pulseLabel("TOMORROW_NOTE", langCode)) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("eod_tomorrow_note_input")
                    )

                    OutlinedTextField(
                        value = crewPhone,
                        onValueChange = {
                            crewPhone = it
                            JobsiteWeatherService.saveCrewPhone(context, activeProject.id, it)
                        },
                        label = { Text(pulseLabel("CREW_PHONE", langCode)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = fieldColors,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("eod_crew_phone_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val today = SimpleDateFormat("MMM d", Locale.forLanguageTag(langCode)).format(Date())
                                val msg = buildHomeownerEodSms(
                                    langCode = langCode,
                                    dateStr = today,
                                    projectName = activeProject.name.ifBlank { "Project" },
                                    clientName = activeProject.clientName,
                                    companyName = companyProfile.businessName,
                                    photoCount = photoCount,
                                    deliveredCount = deliveredCount,
                                    totalMats = totalMats,
                                    tomorrowNote = tomorrowPlanNote.trim(),
                                    openInvoiceBal = openInvoiceBal
                                )
                                PrintAndShare.sendSms(context, activeProject.clientPhone, msg, pulseLabel("CLIENT_SMS_BTN", langCode))
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.Accent2,
                                contentColor = MastermindColors.Accent2DarkInk
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("eod_homeowner_sms_btn")
                        ) {
                            Icon(Icons.Filled.Sms, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                pulseLabel("CLIENT_SMS_BTN", langCode),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val msg = buildCrewPlanSms(
                                    langCode = langCode,
                                    project = activeProject,
                                    tomorrowNote = tomorrowPlanNote.trim(),
                                    openCuts = openCuts,
                                    missingTitles = missingItems.take(5).map { it.title }
                                )
                                PrintAndShare.sendSms(context, crewPhone, msg, pulseLabel("CREW_SMS_BTN", langCode))
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MastermindColors.Accent),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("eod_crew_plan_sms_btn")
                        ) {
                            Icon(Icons.Filled.Construction, null, tint = MastermindColors.Accent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                pulseLabel("CREW_SMS_BTN", langCode),
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // PANEL 2: WEATHER, 12-HOUR CHART & TRADE GO/NO-GO DRAWER
        AnimatedVisibility(
            visible = openPanel == 2,
            enter = expandVertically(spring()) + fadeIn(),
            exit = shrinkVertically(spring()) + fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MastermindColors.Card,
                border = BorderStroke(1.2.dp, statusAccent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("jobsite_weather_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(weatherIcon(weatherSnapshot?.weatherCode ?: 0), null, tint = statusAccent, modifier = Modifier.size(20.dp))
                            Text(
                                text = pulseLabel("WX_TITLE", langCode),
                                color = statusAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        // °F / °C Segmented Unit Pill
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MastermindColors.InputBg,
                            border = BorderStroke(1.dp, MastermindColors.Line),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clickable {
                                    val next = !useMetric
                                    useMetric = next
                                    JobsiteWeatherService.saveUseMetric(context, next)
                                }
                                .testTag("weather_unit_toggle")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (useMetric) "°C / km/h" else "°F / mph",
                                    color = MastermindColors.Ink,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = locationQuery,
                            onValueChange = { locationQuery = it },
                            label = { Text(pulseLabel("WX_LOCATION", langCode)) },
                            leadingIcon = { Icon(Icons.Filled.LocationOn, null, tint = MastermindColors.Muted, modifier = Modifier.size(18.dp)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MastermindColors.InputBg,
                                unfocusedContainerColor = MastermindColors.InputBg,
                                focusedBorderColor = MastermindColors.BlueprintBlue,
                                unfocusedBorderColor = MastermindColors.Line,
                                focusedTextColor = MastermindColors.Ink,
                                unfocusedTextColor = MastermindColors.Ink
                            ),
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weather_location_input")
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    weatherLoading = true
                                    JobsiteWeatherService.fetchWeatherForLocation(context, locationQuery, langCode)
                                        .onSuccess { weatherSnapshot = it; weatherError = null }
                                        .onFailure { weatherError = it.message }
                                    weatherLoading = false
                                }
                            },
                            enabled = !weatherLoading,
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.BlueprintBlue,
                                contentColor = Color(0xFF061320)
                            ),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
                                .testTag("weather_refresh_btn")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = pulseLabel("WX_CHECK", langCode), modifier = Modifier.size(18.dp))
                        }
                    }

                    if (!weatherError.isNullOrBlank()) {
                        Text(weatherError!!, color = MastermindColors.CoralError, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    val snap = weatherSnapshot
                    if (snap == null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MastermindColors.InputBg,
                            border = BorderStroke(1.dp, MastermindColors.Line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.LocationOn, null, tint = MastermindColors.BlueprintBlue, modifier = Modifier.size(20.dp))
                                Text(
                                    text = pulseLabel("WX_EMPTY_STATE", langCode),
                                    color = MastermindColors.Muted,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    } else {
                        // Current Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = JobsiteWeatherService.formatTemp(snap.tempF, useMetric),
                                    color = MastermindColors.Ink,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp
                                )
                                Text(
                                    text = "${snap.locationLabel} · ${JobsiteWeatherService.weatherConditionLabel(snap.weatherCode, langCode)}",
                                    color = MastermindColors.Muted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Air, null, tint = MastermindColors.Muted, modifier = Modifier.size(14.dp))
                                    Text(
                                        "${JobsiteWeatherService.formatWind(snap.windMph, useMetric)} (${JobsiteWeatherService.formatWind(snap.windGustMph, useMetric)})",
                                        color = MastermindColors.Ink,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.WaterDrop, null, tint = MastermindColors.BlueprintBlue, modifier = Modifier.size(14.dp))
                                    Text(
                                        "${snap.precipProbPct}% · ${snap.humidityPct}% RH",
                                        color = MastermindColors.BlueprintBlue,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                val timeLbl = SimpleDateFormat("HH:mm", Locale.ROOT).format(Date(snap.updatedAtMillis))
                                Text(
                                    text = if (snap.isCachedOffline) "$timeLbl · ${FieldUiCopy.text("OFFLINE_TAG", langCode)}" else timeLbl,
                                    color = MastermindColors.Muted,
                                    fontSize = 10.5.sp
                                )
                            }
                        }

                        // 12-Hour Rain & Temp Timeline Canvas
                        if (snap.hourly.size >= 4) {
                            HourlyForecastChart(
                                slots = snap.hourly,
                                useMetric = useMetric,
                                headerLabel = pulseLabel("WX_HOURLY_HDR", langCode),
                                maxRainLabel = FieldUiCopy.text("MAX_RAIN", langCode)
                            )
                        }

                        // Trade Go / Caution / Hold Verdicts
                        val tradeVerdicts = JobsiteWeatherService.evaluateTradeGoNoGo(snap, langCode, useMetric)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            tradeVerdicts.forEach { v ->
                                val vc = when (v.statusCode) {
                                    "HOLD" -> MastermindColors.CoralError
                                    "CAUTION" -> MastermindColors.Accent
                                    else -> MastermindColors.Accent2
                                }
                                val icon = when (v.tradeKey) {
                                    "pour" -> Icons.Filled.CheckCircle
                                    "paint" -> Icons.Filled.FormatPaint
                                    else -> Icons.Filled.HomeWork
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = vc.copy(alpha = 0.11f),
                                    border = BorderStroke(1.dp, vc.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(icon, null, tint = vc, modifier = Modifier.size(18.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(v.tradeTitle, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(v.reason, color = MastermindColors.Muted, fontSize = 11.5.sp)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = vc.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = v.statusLabel,
                                                color = vc,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastChart(
    slots: List<HourlyWeatherSlot>,
    useMetric: Boolean,
    headerLabel: String,
    maxRainLabel: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MastermindColors.InputBg,
        border = BorderStroke(1.dp, MastermindColors.Line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(headerLabel, color = MastermindColors.Muted, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                val peakRain = slots.maxOfOrNull { it.precipProbPct } ?: 0
                Text(
                    "$maxRainLabel $peakRain%",
                    color = if (peakRain >= 50) MastermindColors.CoralError else MastermindColors.BlueprintBlue,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            val minT = (slots.minOf { it.tempF } - 3).toFloat()
            val maxT = (slots.maxOf { it.tempF } + 3).coerceAtLeast(minT.toInt() + 6).toFloat()
            val tempColor = MastermindColors.Accent
            val rainColor = MastermindColors.BlueprintBlue

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            ) {
                val n = slots.size
                val stepW = size.width / n.toFloat()
                val chartH = size.height - 8f

                // Rain probability bars behind the temp curve
                slots.forEachIndexed { idx, slot ->
                    val barH = (slot.precipProbPct / 100f) * chartH
                    if (barH > 2f) {
                        drawRoundRect(
                            color = rainColor.copy(alpha = 0.28f),
                            topLeft = Offset(idx * stepW + stepW * 0.18f, chartH - barH),
                            size = Size(stepW * 0.64f, barH),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }

                // Temperature line
                val path = Path()
                slots.forEachIndexed { idx, slot ->
                    val cx = idx * stepW + stepW * 0.5f
                    val norm = ((slot.tempF - minT) / (maxT - minT)).coerceIn(0f, 1f)
                    val cy = chartH - (norm * (chartH - 12f) + 6f)
                    if (idx == 0) path.moveTo(cx, cy) else path.lineTo(cx, cy)
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(tempColor, tempColor.copy(alpha = 0.85f))),
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                )
                slots.forEachIndexed { idx, slot ->
                    val cx = idx * stepW + stepW * 0.5f
                    val norm = ((slot.tempF - minT) / (maxT - minT)).coerceIn(0f, 1f)
                    val cy = chartH - (norm * (chartH - 12f) + 6f)
                    drawCircle(color = tempColor, radius = 4.5f, center = Offset(cx, cy))
                }
            }

            // Hour labels (show every 2nd slot for crisp spacing)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                slots.forEachIndexed { idx, slot ->
                    if (idx % 2 == 0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = JobsiteWeatherService.formatTemp(slot.tempF, useMetric).replace("°F", "°").replace("°C", "°"),
                                color = MastermindColors.Ink,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = slot.hourLabel,
                                color = MastermindColors.Muted,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EodMetricTile(label: String, value: String, valueColor: Color) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = MastermindColors.InputBg,
        border = BorderStroke(1.dp, MastermindColors.Line)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(label, color = MastermindColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = valueColor, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

private fun weatherIcon(code: Int): ImageVector = when (code) {
    0, 1 -> Icons.Filled.WbSunny
    51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99 -> Icons.Filled.WaterDrop
    else -> Icons.Filled.Cloud
}

private fun buildHomeownerEodSms(
    langCode: String,
    dateStr: String,
    projectName: String,
    clientName: String,
    companyName: String,
    photoCount: Int,
    deliveredCount: Int,
    totalMats: Int,
    tomorrowNote: String,
    openInvoiceBal: Double
): String {
    val sig = companyName.ifBlank { "My Mastermind" }
    val balStr = "$${formatNumber(openInvoiceBal, 2)}"
    return when (langCode) {
        "es" -> buildString {
            appendLine("${if (clientName.isNotBlank()) "Hola $clientName," else "Hola,"} resumen de avance ($dateStr) — $projectName:")
            appendLine("• Fotos registradas: $photoCount · Materiales listos: $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Siguiente paso: $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Saldo abierto: $balStr")
            appendLine("Gracias — $sig")
        }.trim()
        "fr" -> buildString {
            appendLine("${if (clientName.isNotBlank()) "Bonjour $clientName," else "Bonjour,"} point de fin de journée ($dateStr) — $projectName :")
            appendLine("• Photos : $photoCount · Matériaux prêts : $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Demain : $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Solde ouvert : $balStr")
            appendLine("Merci — $sig")
        }.trim()
        "de" -> buildString {
            appendLine("${if (clientName.isNotBlank()) "Hallo $clientName," else "Hallo,"} Tagesbericht ($dateStr) — $projectName:")
            appendLine("• Fotos: $photoCount · Material bereit: $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Nächster Schritt: $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Offener Betrag: $balStr")
            appendLine("Danke — $sig")
        }.trim()
        "pt" -> buildString {
            appendLine("${if (clientName.isNotBlank()) "Olá $clientName," else "Olá,"} resumo do dia ($dateStr) — $projectName:")
            appendLine("• Fotos: $photoCount · Materiais prontos: $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Próximo passo: $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Saldo em aberto: $balStr")
            appendLine("Obrigado — $sig")
        }.trim()
        "vi" -> buildString {
            appendLine("Báo cáo cuối ngày ($dateStr) — $projectName:")
            appendLine("• Ảnh hiện trường: $photoCount · Vật tư: $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Ngày mai: $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Số dư hóa đơn: $balStr")
            appendLine("Cảm ơn — $sig")
        }.trim()
        "zh" -> buildString {
            appendLine("今日收工汇报 ($dateStr) — $projectName：")
            appendLine("• 现场留影：$photoCount 张 · 材料到场：$deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• 明日计划：$tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• 待结金额：$balStr")
            appendLine("感谢信任 — $sig")
        }.trim()
        "tl" -> buildString {
            appendLine("End-of-day update ($dateStr) — $projectName:")
            appendLine("• Photos: $photoCount · Materials staged: $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Bukas: $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Open balance: $balStr")
            appendLine("Salamat — $sig")
        }.trim()
        "pl" -> buildString {
            appendLine("Raport dnia ($dateStr) — $projectName:")
            appendLine("• Zdjęcia: $photoCount · Materiały: $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Jutro: $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Do zapłaty: $balStr")
            appendLine("Pozdrawiamy — $sig")
        }.trim()
        "it" -> buildString {
            appendLine("${if (clientName.isNotBlank()) "Ciao $clientName," else "Ciao,"} aggiornamento ($dateStr) — $projectName:")
            appendLine("• Foto: $photoCount · Materiali pronti: $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Domani: $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Saldo aperto: $balStr")
            appendLine("Grazie — $sig")
        }.trim()
        "ja" -> buildString {
            appendLine("本日の作業報告 ($dateStr) — $projectName")
            appendLine("・写真記録：$photoCount 枚 ／ 資材準備：$deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("・明日の予定：$tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("・未精算残高：$balStr")
            appendLine("よろしくお願いいたします — $sig")
        }.trim()
        else -> buildString {
            appendLine("${if (clientName.isNotBlank()) "Hi $clientName," else "Hello,"} end-of-day update ($dateStr) for $projectName:")
            appendLine("• Progress photos logged: $photoCount · Materials staged: $deliveredCount/$totalMats")
            if (tomorrowNote.isNotBlank()) appendLine("• Next up: $tomorrowNote")
            if (openInvoiceBal > 0.01) appendLine("• Open milestone balance: $balStr")
            appendLine("Thank you! — $sig")
        }.trim()
    }
}

private fun buildCrewPlanSms(
    langCode: String,
    project: SavedProject,
    tomorrowNote: String,
    openCuts: Int,
    missingTitles: List<String>
): String = buildString {
    val hdr = when (langCode) {
        "es" -> "PLAN 7:00 AM"
        "fr" -> "PLAN 7H00"
        "de" -> "PLAN 07:00"
        "pt" -> "PLANO 07:00"
        "vi" -> "KẾ HOẠCH 7:00"
        "zh" -> "明早7:00计划"
        "tl" -> "7:00 AM PLAN"
        "pl" -> "PLAN 7:00"
        "it" -> "PIANO ORE 7:00"
        "ja" -> "朝7:00 作業予定"
        else -> "7:00 AM PLAN"
    }
    appendLine("$hdr — ${project.name.ifBlank { "Jobsite" }}")
    if (project.jobAddress.isNotBlank()) appendLine(project.jobAddress)
    if (project.gateNote.isNotBlank()) appendLine(project.gateNote)
    if (tomorrowNote.isNotBlank()) appendLine("• $tomorrowNote")
    if (openCuts > 0) appendLine("• Crew QR open cuts: $openCuts")
    if (missingTitles.isNotEmpty()) {
        appendLine("• Needed:")
        missingTitles.forEach { appendLine("  - $it") }
    }
}.trim()

private fun pulseLabel(key: String, lang: String): String = when (key) {
    "EOD_SHORT" -> when (lang) {
        "es" -> "Cierre del Día"; "fr" -> "Bilan Jour"; "de" -> "Tagesabschluss"; "pt" -> "Fim do Dia"
        "vi" -> "Cuối Ngày"; "zh" -> "收工总结"; "tl" -> "Buod ng Araw"; "pl" -> "Koniec Dnia"
        "it" -> "Fine Giornata"; "ja" -> "終業まとめ"; else -> "EOD Wrap-Up"
    }
    "EOD_TITLE" -> when (lang) {
        "es" -> "Cierre del Día"; "fr" -> "Bilan Fin de Journée"; "de" -> "Tagesabschluss & Plan"; "pt" -> "Resumo do Fim do Dia"
        "vi" -> "Tổng Kết Cuối Ngày"; "zh" -> "每日收工总结"; "tl" -> "Buod ng Araw"; "pl" -> "Podsumowanie Dnia"
        "it" -> "Riepilogo Fine Giornata"; "ja" -> "現場の終業まとめ"; else -> "End-of-Day Wrap-Up"
    }
    "WX_SHORT" -> when (lang) {
        "es" -> "Clima Obra"; "fr" -> "Météo"; "de" -> "Wetter"; "pt" -> "Clima Obra"
        "vi" -> "Thời Tiết"; "zh" -> "工地天气"; "tl" -> "Panahon"; "pl" -> "Pogoda"
        "it" -> "Meteo"; "ja" -> "現場天気"; else -> "Jobsite Weather"
    }
    "WX_TITLE" -> when (lang) {
        "es" -> "Clima y Veredicto"; "fr" -> "Météo & Go/No-Go"; "de" -> "Baustellen-Wetter"; "pt" -> "Clima e Liberação"
        "vi" -> "Thời Tiết & Đánh Giá"; "zh" -> "天气与施工适宜度"; "tl" -> "Panahon at Check"; "pl" -> "Pogoda na Budowie"
        "it" -> "Meteo Cantiere"; "ja" -> "天気・作業判定"; else -> "Weather & Go/No-Go"
    }
    "WX_TAP_HINT" -> when (lang) {
        "es" -> "Toca para ver"; "fr" -> "Appuyez"; "de" -> "Tippen"; "pt" -> "Toque"
        "vi" -> "Chạm xem"; "zh" -> "点击查看"; "tl" -> "I-tap"; "pl" -> "Dotknij"
        "it" -> "Tocca"; "ja" -> "タップ"; else -> "Tap to check"
    }
    "WX_LOCATION" -> when (lang) {
        "es" -> "Ciudad o Código Postal"; "fr" -> "Ville ou code postal"; "de" -> "Stadt oder PLZ"; "pt" -> "Cidade ou CEP"
        "vi" -> "Thành phố / Mã bưu chính"; "zh" -> "城市或邮编"; "tl" -> "Lungsod o ZIP"; "pl" -> "Miasto lub kod"
        "it" -> "Città o CAP"; "ja" -> "都市名または郵便番号"; else -> "City or ZIP code"
    }
    "WX_CHECK" -> when (lang) {
        "es" -> "Actualizar"; "fr" -> "Vérifier"; "de" -> "Prüfen"; "pt" -> "Verificar"
        "vi" -> "Kiểm tra"; "zh" -> "查询"; "tl" -> "Suriin"; "pl" -> "Sprawdź"
        "it" -> "Verifica"; "ja" -> "更新"; else -> "Check"
    }
    "WX_EMPTY_STATE" -> when (lang) {
        "es" -> "Ingresa la ciudad o CP de la obra y pulsa actualizar para ver pronóstico por hora."
        "fr" -> "Saisissez la ville du chantier pour afficher les prévisions horaires et alertes métier."
        "de" -> "Baustellenort oder PLZ eingeben, um 12-Std.-Vorhersage und Gewerk-Check zu laden."
        "pt" -> "Digite a cidade ou CEP da obra para ver previsão de 12h e liberação de serviço."
        "vi" -> "Nhập thành phố hoặc mã bưu chính để xem dự báo 12 giờ và đánh giá thi công."
        "zh" -> "输入工地城市或邮编，查看未来12小时天气与浇筑/涂装/屋面适宜度。"
        "tl" -> "Ilagay ang lungsod o ZIP para makita ang 12-hour forecast at Go/No-Go."
        "pl" -> "Wpisz miasto budowy, aby zobaczyć prognozę 12h i ocenę warunków pracy."
        "it" -> "Inserisci città o CAP per vedere previsioni 12 ore e semaforo lavorazioni."
        "ja" -> "現場の都市名または郵便番号を入力すると12時間予報と作業判定を表示します。"
        else -> "Enter your jobsite city or ZIP above to load the 12-hour forecast and Go/No-Go check."
    }
    "WX_HOURLY_HDR" -> when (lang) {
        "es" -> "PRÓXIMAS 12 HORAS"; "fr" -> "12 PROCHAINES HEURES"; "de" -> "NÄCHSTE 12 STD."; "pt" -> "PRÓXIMAS 12 HORAS"
        "vi" -> "12 GIỜ TỚI"; "zh" -> "未来 12 小时"; "tl" -> "SUSUNOD NA 12 ORAS"; "pl" -> "NAJBLIŻSZE 12 GODZ."
        "it" -> "PROSSIME 12 ORE"; "ja" -> "今後12時間の推移"; else -> "NEXT 12 HOURS"
    }
    "MAT_STAGED" -> when (lang) {
        "es" -> "Materiales en obra"; "fr" -> "Matériaux prêts"; "de" -> "Material vor Ort"; "pt" -> "Materiais na obra"
        "vi" -> "Vật tư sẵn sàng"; "zh" -> "材料到位率"; "tl" -> "Materyales na handa"; "pl" -> "Materiały na budowie"
        "it" -> "Materiali pronti"; "ja" -> "資材搬入進捗"; else -> "Materials staged"
    }
    "CREW_LBL" -> when (lang) {
        "es" -> "Cuadrilla"; "fr" -> "Équipe"; "de" -> "Team"; "pt" -> "Equipe"
        "vi" -> "Nhân công"; "zh" -> "人工"; "tl" -> "Crew"; "pl" -> "Ekipa"
        "it" -> "Squadra"; "ja" -> "作業員"; else -> "Crew"
    }
    "RECEIPTS_LBL" -> when (lang) {
        "es" -> "Recibos"; "fr" -> "Tickets"; "de" -> "Belege"; "pt" -> "Recibos"
        "vi" -> "Hóa đơn"; "zh" -> "支出"; "tl" -> "Resibo"; "pl" -> "Koszty"
        "it" -> "Ricevute"; "ja" -> "経費"; else -> "Receipts"
    }
    "PROOF_LBL" -> when (lang) {
        "es" -> "Fotos"; "fr" -> "Photos"; "de" -> "Fotos"; "pt" -> "Fotos"
        "vi" -> "Ảnh"; "zh" -> "照片"; "tl" -> "Larawan"; "pl" -> "Zdjęcia"
        "it" -> "Foto"; "ja" -> "写真"; else -> "Photos"
    }
    "SHORT_LBL" -> when (lang) {
        "es" -> "Falta"; "fr" -> "Manque"; "de" -> "Fehlt"; "pt" -> "Falta"
        "vi" -> "Thiếu"; "zh" -> "缺料"; "tl" -> "Kulang"; "pl" -> "Braki"
        "it" -> "Manca"; "ja" -> "不足"; else -> "Missing"
    }
    "BALANCE_LBL" -> when (lang) {
        "es" -> "Saldo"; "fr" -> "Solde"; "de" -> "Offen"; "pt" -> "Saldo"
        "vi" -> "Còn lại"; "zh" -> "待收"; "tl" -> "Balanse"; "pl" -> "Saldo"
        "it" -> "Saldo"; "ja" -> "残高"; else -> "Balance"
    }
    "TIMERS_READY_SHORT" -> when (lang) {
        "es" -> "listo"; "fr" -> "prêt"; "de" -> "fertig"; "pt" -> "pronto"
        "vi" -> "xong"; "zh" -> "就绪"; "tl" -> "handa"; "pl" -> "gotowe"
        "it" -> "pronto"; "ja" -> "完了"; else -> "ready"
    }
    "TIMERS_DONE_BANNER" -> when (lang) {
        "es" -> "temporizador(es) listos — tocar"; "fr" -> "minuteur(s) prêt(s) — voir"; "de" -> "Timer fertig — prüfen"
        "pt" -> "timer(s) pronto(s) — ver"; "vi" -> "đồng hồ đã xong — xem"; "zh" -> "个养护计时已完成 — 查看"
        "tl" -> "timer tapos na — tingnan"; "pl" -> "timer(y) gotowe — sprawdź"; "it" -> "timer pronto/i — vedi"
        "ja" -> "件のタイマー完了 — 確認"; else -> "cure timer(s) ready — tap to review"
    }
    "TOMORROW_NOTE" -> when (lang) {
        "es" -> "Prioridad mañana 7:00 AM"; "fr" -> "Priorité demain 7h00"; "de" -> "Fokus morgen 07:00"
        "pt" -> "Foco amanhã 07:00"; "vi" -> "Việc chính 7:00 sáng mai"; "zh" -> "明早7:00重点事项"
        "tl" -> "Plano bukas 7:00 AM"; "pl" -> "Priorytet jutro 7:00"; "it" -> "Priorità domani ore 7"
        "ja" -> "明朝7:00の優先作業"; else -> "Tomorrow 7:00 AM focus"
    }
    "CREW_PHONE" -> when (lang) {
        "es" -> "Teléfono de cuadrilla / capataz"; "fr" -> "Tél. chef d'équipe"; "de" -> "Vorarbeiter-Telefon"
        "pt" -> "Telefone da equipe"; "vi" -> "Số điện thoại tổ trưởng"; "zh" -> "班组长电话（自动记住）"
        "tl" -> "Crew / foreman phone"; "pl" -> "Telefon brygadzisty"; "it" -> "Telefono squadra / capo"
        "ja" -> "職長・チームの電話番号"; else -> "Crew / foreman SMS phone (saved)"
    }
    "CLIENT_SMS_BTN" -> when (lang) {
        "es" -> "Cliente EOD"; "fr" -> "Client Jour"; "de" -> "Kunden-SMS"; "pt" -> "Cliente Hoje"
        "vi" -> "SMS Chủ Nhà"; "zh" -> "发业主汇报"; "tl" -> "Client SMS"; "pl" -> "SMS Klient"
        "it" -> "SMS Cliente"; "ja" -> "施主へSMS"; else -> "Client SMS"
    }
    "CREW_SMS_BTN" -> when (lang) {
        "es" -> "Plan 7 AM"; "fr" -> "Plan 7h"; "de" -> "7-Uhr-Plan"; "pt" -> "Plano 7h"
        "vi" -> "SMS 7h Sáng"; "zh" -> "发班组7点"; "tl" -> "Crew 7 AM"; "pl" -> "Plan 7:00"
        "it" -> "Piano 7:00"; "ja" -> "チーム7時"; else -> "Crew 7 AM"
    }
    else -> key
}
