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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChecklistItemState
import com.example.model.JobExpense
import com.example.model.JobsiteChecklists
import com.example.model.ProLimits
import com.example.model.SavedProject
import com.example.model.ToolId
import com.example.model.formatInt
import com.example.model.formatNumber
import com.example.ui.components.LocalProAccess
import com.example.ui.components.SelectField
import com.example.ui.components.ToolCard
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/* ==================== 1. JOBSITE INSPECTION & PUNCH-LIST SIGN-OFF ==================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobsiteChecklistTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    jobName: String,
    items: List<ChecklistItemState>,
    onToggleItem: (String) -> Unit,
    onAddCustomItem: (phase: String, text: String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onResetPhase: (String) -> Unit
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val phases = JobsiteChecklists.PHASES
    var phaseIdx by rememberSaveable { mutableIntStateOf(0) }
    var customTxt by rememberSaveable { mutableStateOf("") }

    val activePhase = phases[phaseIdx.coerceIn(0, phases.lastIndex)]
    val phaseItems = items.filter { it.phase == activePhase }
    val doneCount = phaseItems.count { it.done }
    val totalCount = phaseItems.size

    ToolCard(
        tool = ToolId.JOBSITE_CHECKLIST,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Catches the small misses (hanger nails, rebar chairs, nail plates, ledger flashing) BEFORE the inspector shows up — or before you pull off the driveway.",
        onAddToBasket = null
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            phases.forEachIndexed { idx, label ->
                val sel = idx == phaseIdx
                val pItems = items.filter { it.phase == label }
                val pDone = pItems.count { it.done }
                OutlinedButton(
                    onClick = { phaseIdx = idx },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("checklist_phase_$idx"),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, if (sel) MastermindColors.Accent else MastermindColors.Line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (sel) MastermindColors.Accent.copy(alpha = 0.18f) else MastermindColors.InputBg,
                        contentColor = if (sel) MastermindColors.Accent else MastermindColors.Ink
                    )
                ) {
                    Text("$label ($pDone/${pItems.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (doneCount == totalCount && totalCount > 0) {
                    "✅ Ready for Inspection ($doneCount/$totalCount)"
                } else {
                    "Checked: $doneCount of $totalCount"
                },
                color = if (doneCount == totalCount && totalCount > 0) MastermindColors.Accent2 else MastermindColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.5.sp
            )
            if (doneCount > 0) {
                OutlinedButton(
                    onClick = { onResetPhase(activePhase) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Text("↺ Reset", color = MastermindColors.Muted, fontSize = 12.5.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        phaseItems.forEach { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .defaultMinSize(minHeight = 52.dp)
                    .clickable { onToggleItem(item.id) },
                shape = RoundedCornerShape(10.dp),
                color = if (item.done) MastermindColors.InputBg.copy(alpha = 0.65f) else MastermindColors.InputBg,
                border = BorderStroke(
                    1.dp,
                    if (item.done) MastermindColors.Accent2.copy(alpha = 0.6f) else MastermindColors.Line
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.done,
                        onCheckedChange = { onToggleItem(item.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MastermindColors.Accent2,
                            uncheckedColor = MastermindColors.Muted,
                            checkmarkColor = MastermindColors.Accent2DarkInk
                        )
                    )
                    Text(
                        text = item.text,
                        color = if (item.done) MastermindColors.Muted else MastermindColors.Ink,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp,
                        textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.isCustom) {
                        OutlinedButton(
                            onClick = { onDeleteItem(item.id) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line)
                        ) {
                            Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = customTxt,
                onValueChange = { customTxt = it },
                label = { Text("+ Add punch / inspection item") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (customTxt.isNotBlank()) {
                        onAddCustomItem(activePhase, customTxt)
                        customTxt = ""
                    }
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("checklist_add_custom_btn"),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent2,
                    contentColor = MastermindColors.Accent2DarkInk
                )
            ) {
                Text("Add", fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                if (!pro.isProUnlocked) {
                    pro.onRequirePro()
                } else {
                    val today = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
                    val escJob = PrintAndShare.escapeHtml(jobName.ifBlank { "Jobsite" })
                    val escPhase = PrintAndShare.escapeHtml(activePhase)
                    val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                    val rowsHtml = phaseItems.joinToString("") { item ->
                        val mark = if (item.done) "☑" else "☐"
                        "<tr><td style='width:36px;font-size:18px;text-align:center;'>$mark</td><td>${PrintAndShare.escapeHtml(item.text)}</td><td class='val'>${if (item.done) "PASS" else "OPEN"}</td></tr>"
                    }
                    val html = """
                        $letterhead
                        <h2>INSPECTION &amp; PUNCH-LIST SIGN-OFF</h2>
                        <div class="meta">$escJob · $escPhase · $today ($doneCount/$totalCount complete)</div>
                        <table>$rowsHtml</table>
                        <div style='margin-top:28px;display:flex;justify-content:space-between;gap:24px;'>
                          <div style='flex:1;border-top:1px solid #333;padding-top:6px;font-size:12px;'>Lead / Foreman Sign-Off &amp; Date</div>
                          <div style='flex:1;border-top:1px solid #333;padding-top:6px;font-size:12px;'>Customer / Inspector Sign-Off</div>
                        </div>
                        <div class="foot">My Mastermind · a Mark Richard Sessions project.</div>
                    """.trimIndent()
                    PrintAndShare.printHtml(context, "Inspection_SignOff", html)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("checklist_print_pdf_btn"),
            shape = RoundedCornerShape(9.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MastermindColors.Accent,
                contentColor = MastermindColors.AccentDarkInk
            )
        ) {
            Text(
                if (pro.isProUnlocked) "🖨️ Print Inspection Sign-Off PDF" else "🖨️ Print Sign-Off PDF · PRO",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }
    }
}

/* ==================== 2. RECEIPT & JOB PROFIT TRACKER ==================== */

@Composable
fun JobExpenseTrackerTool(
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    activeProject: SavedProject,
    basketTotalDollars: Double,
    onBidAmountChange: (String) -> Unit,
    onAddExpense: (vendor: String, category: String, amount: Double) -> Unit,
    onDeleteExpense: (Long) -> Unit
) {
    val context = LocalContext.current
    val pro = LocalProAccess.current
    val categories = listOf("Materials / Yard", "Subcontractor / Crew", "Dump / Fuel", "Tool / Rental", "Permit / Misc")

    var vendorTxt by rememberSaveable { mutableStateOf("") }
    var amountTxt by rememberSaveable { mutableStateOf("") }
    var catIdx by rememberSaveable { mutableIntStateOf(0) }

    val expenses = activeProject.expenses
    val spentReceipts = expenses.sumOf { it.amount }
    val bidVal = activeProject.quotedBidAmount.toDoubleOrNull() ?: 0.0
    val effectiveCost = spentReceipts
    val netProfit = bidVal - effectiveCost
    val marginPct = if (bidVal > 0.0) (netProfit / bidVal) * 100.0 else 0.0
    val atFreeExpenseCap = !pro.isProUnlocked && expenses.size >= ProLimits.FREE_MAX_EXPENSES_PER_JOB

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

    ToolCard(
        tool = ToolId.JOB_EXPENSES,
        isExpanded = expanded,
        onToggleExpand = onToggle,
        isSpanish = isSpanish,
        answerPlain = null,
        noteText = "Log yard receipts the second you leave the counter so nothing vanishes in the truck console. Free tracks up to 2 receipts per job; Pro removes all limits + prints Job Cost PDFs.",
        onAddToBasket = null
    ) {
        Text(
            "Active Job: ${activeProject.name.ifBlank { "My project" }}",
            color = MastermindColors.Accent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = activeProject.quotedBidAmount,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() || it == '.' }
                onBidAmountChange(cleaned)
            },
            label = { Text("Quoted Customer Bid Price ($)") },
            placeholder = { Text("e.g. 6500", color = MastermindColors.Muted) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = fieldColors,
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        val profitColor = when {
            bidVal <= 0.0 -> MastermindColors.Muted
            marginPct >= 20.0 -> MastermindColors.Accent2
            marginPct >= 5.0 -> MastermindColors.Accent
            else -> MastermindColors.CoralError
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MastermindColors.InputBg,
            border = BorderStroke(1.2.dp, profitColor)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("📊 PROFIT PULSE", color = profitColor, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (bidVal > 0.0) {
                        val sign = if (netProfit < 0) "-" else ""
                        "${sign}$${formatInt(kotlin.math.abs(netProfit).roundToInt())} left (${formatNumber(marginPct, 1)}% margin)"
                    } else {
                        "Spent so far: $${formatNumber(spentReceipts, 2)} (enter Quoted Bid above to see margin)"
                    },
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Receipts logged: $${formatNumber(spentReceipts, 2)}" +
                        (if (basketTotalDollars > 0.0) " · Basket price-book est: $${formatInt(basketTotalDollars.roundToInt())}" else ""),
                    color = MastermindColors.Muted,
                    fontSize = 12.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "+ Log Receipt / Job Cost" + (if (!pro.isProUnlocked) " (${expenses.size}/${ProLimits.FREE_MAX_EXPENSES_PER_JOB} free)" else ""),
            color = MastermindColors.Ink,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = vendorTxt,
                onValueChange = { vendorTxt = it },
                label = { Text("Vendor / Item (e.g. Menards)") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(1.3f)
            )
            OutlinedTextField(
                value = amountTxt,
                onValueChange = { amountTxt = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Amount ($)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = fieldColors,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.weight(0.75f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(modifier = Modifier.weight(1.2f)) {
                SelectField("Category", categories, catIdx, { catIdx = it })
            }
            Button(
                onClick = {
                    if (atFreeExpenseCap) {
                        pro.onRequirePro()
                    } else {
                        val amt = amountTxt.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onAddExpense(vendorTxt, categories[catIdx], amt)
                            vendorTxt = ""
                            amountTxt = ""
                        }
                    }
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("add_job_expense_btn"),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (atFreeExpenseCap) MastermindColors.Accent else MastermindColors.Accent2,
                    contentColor = if (atFreeExpenseCap) MastermindColors.AccentDarkInk else MastermindColors.Accent2DarkInk
                )
            ) {
                Text(if (atFreeExpenseCap) "+ Log · PRO" else "+ Log Receipt", fontWeight = FontWeight.ExtraBold)
            }
        }

        if (expenses.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            expenses.forEach { exp: JobExpense ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.vendor, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${exp.category}${if (exp.dateLabel.isNotBlank()) " · ${exp.dateLabel}" else ""}",
                                color = MastermindColors.Muted,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            "$${formatNumber(exp.amount, 2)}",
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onDeleteExpense(exp.id) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Line)
                        ) {
                            Text("✕", color = MastermindColors.CoralError, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MastermindColors.Line)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (!pro.isProUnlocked) {
                        pro.onRequirePro()
                    } else {
                        val escJob = PrintAndShare.escapeHtml(activeProject.name.ifBlank { "My project" })
                        val letterhead = PrintAndShare.letterheadHtml(pro.companyProfile, pro.isProUnlocked)
                        val rowsHtml = expenses.joinToString("") { exp ->
                            "<tr><td>${PrintAndShare.escapeHtml(exp.vendor)}</td><td>${PrintAndShare.escapeHtml(exp.category)} (${PrintAndShare.escapeHtml(exp.dateLabel)})</td><td class='val'>$${formatNumber(exp.amount, 2)}</td></tr>"
                        }
                        val bidSummary = if (bidVal > 0.0) {
                            "<p><b>Quoted Bid:</b> $${formatNumber(bidVal, 2)} &nbsp;·&nbsp; <b>Receipts Total:</b> $${formatNumber(spentReceipts, 2)} &nbsp;·&nbsp; <b>Net Remaining:</b> $${formatNumber(netProfit, 2)} (${formatNumber(marginPct, 1)}%)</p>"
                        } else {
                            "<p><b>Total Receipts Logged:</b> $${formatNumber(spentReceipts, 2)}</p>"
                        }
                        val html = """
                            $letterhead
                            <h2>JOB COST &amp; EXPENSE LEDGER — $escJob</h2>
                            $bidSummary
                            <table>$rowsHtml</table>
                            <div class="foot">My Mastermind · a Mark Richard Sessions project.</div>
                        """.trimIndent()
                        PrintAndShare.printHtml(context, "Job_Costs_$escJob", html)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("print_job_expenses_pdf_btn"),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                )
            ) {
                Text(
                    if (pro.isProUnlocked) "🖨️ Print Job Cost Ledger PDF" else "🖨️ Print Job Cost PDF · PRO",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
