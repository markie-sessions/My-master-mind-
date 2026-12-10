package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Localization
import com.example.model.ToolId
import com.example.model.TradeCategory
import com.example.ui.calculators.BacksplashTool
import com.example.ui.calculators.BathFloorVanityTool
import com.example.ui.calculators.BlockWallTool
import com.example.ui.calculators.BlueprintHouseTool
import com.example.ui.calculators.BlueprintLandscapingTool
import com.example.ui.calculators.BlueprintPoleBuildingTool
import com.example.ui.calculators.BoardFeetTool
import com.example.ui.calculators.BudgetEstimatorTool
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.calculators.ConcreteSlabTool
import com.example.ui.calculators.ConcreteWallTool
import com.example.ui.calculators.ConduitBendOffsetTool
import com.example.ui.calculators.CrewQrTool
import com.example.ui.calculators.DeckBuilderTool
import com.example.ui.calculators.DigitalLevelPitchTool
import com.example.ui.calculators.DrivewayTool
import com.example.ui.calculators.DrywallTool
import com.example.ui.calculators.ElectricalLoadTool
import com.example.ui.calculators.ExcavationTool
import com.example.ui.calculators.FenceRunTool
import com.example.ui.calculators.FieldReferenceTool
import com.example.ui.calculators.FloorFramingTool
import com.example.ui.calculators.FlooringLayoutTool
import com.example.ui.calculators.GuttersTool
import com.example.ui.calculators.HvacSizeTool
import com.example.ui.calculators.InsulationTool
import com.example.ui.calculators.JobExpenseTrackerTool
import com.example.ui.calculators.JobsiteChecklistTool
import com.example.ui.calculators.KitchenCabinetsTool
import com.example.ui.calculators.LaborBidTool
import com.example.ui.calculators.LaserGradeCutFillTool
import com.example.ui.calculators.MetalRoofingTool
import com.example.ui.calculators.MidJobShortTool
import com.example.ui.calculators.MulchGravelTool
import com.example.ui.calculators.OnThe45Tool
import com.example.ui.calculators.PaintTool
import com.example.ui.calculators.PaverPatioTool
import com.example.ui.calculators.PermitFrost811Tool
import com.example.ui.calculators.PhotoProofLogTool
import com.example.ui.calculators.PlumbingDfuTool
import com.example.ui.calculators.PoleBarnTool
import com.example.ui.calculators.PriceBookTool
import com.example.ui.calculators.ProjectBasketTool
import com.example.ui.calculators.QuoteCheckHomeownerTool
import com.example.ui.calculators.RafterFramingTool
import com.example.ui.calculators.RebarGridTool
import com.example.ui.calculators.RoofingShinglesTool
import com.example.ui.calculators.RoundConcreteArchTool
import com.example.ui.calculators.SepticTool
import com.example.ui.calculators.ShortLoadPackTool
import com.example.ui.calculators.ShowerSurroundTool
import com.example.ui.calculators.SidingSoffitTool
import com.example.ui.calculators.SodTool
import com.example.ui.calculators.SquareUpRakeTool
import com.example.ui.calculators.StairStringerTool
import com.example.ui.calculators.HipValleyRafterTool
import com.example.ui.calculators.StudWallTool
import com.example.ui.calculators.TapeMathSpacerTool
import com.example.ui.calculators.TileTool
import com.example.ui.calculators.TrimTool
import com.example.ui.calculators.UnitConverterTool
import com.example.ui.calculators.WallSheathingTool
import com.example.ui.components.LocalProAccess
import com.example.ui.components.LocalSendCutSheetToCrewQr
import com.example.ui.components.LocalSendToCrewQr
import com.example.ui.components.ProAppAccess
import com.example.ui.components.ProUpgradeDialog
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.QrZoomDialog
import com.example.ui.components.SelectField
import com.example.ui.components.SnapMaterialCheckoffDialog
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import kotlinx.coroutines.launch

private sealed interface ListEntry {
    data class TradeSectionHeader(val trade: TradeCategory) : ListEntry
    data class ToolEntry(val tool: ToolId) : ListEntry
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MastermindApp(vm: MastermindViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    DisposableEffect(view, state.keepScreenAwake) {
        view.keepScreenOn = state.keepScreenAwake
        onDispose { view.keepScreenOn = false }
    }

    BackHandler(enabled = state.searchQuery.isNotEmpty() || state.tradeMenuOpen || state.activeTrade != TradeCategory.CONCRETE) {
        when {
            state.searchQuery.isNotEmpty() -> vm.updateSearchQuery("")
            state.tradeMenuOpen -> vm.closeTradeMenu()
            state.activeTrade != TradeCategory.CONCRETE -> {
                vm.selectTrade(TradeCategory.CONCRETE)
                scope.launch { listState.animateScrollToItem(0) }
            }
        }
    }

    val searchHits = remember(state.searchQuery, state.isSpanish) {
        val q = state.searchQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else {
            ToolId.entries.filter { tool ->
                val hay = buildString {
                    append(tool.titleEn).append(' ')
                    append(tool.subEn).append(' ')
                    append(tool.trade.titleEn).append(' ')
                    append(Localization.toolTitle(tool, true)).append(' ')
                    append(Localization.toolSub(tool, true)).append(' ')
                    append(tool.trade.titleEs)
                }.lowercase()
                q in hay
            }.take(8)
        }
    }

    val displayedEntries: List<ListEntry> = remember(state.activeTrade) {
        if (state.activeTrade == TradeCategory.ALL) {
            buildList<ListEntry> {
                TradeCategory.entries.filter { it != TradeCategory.ALL }.forEach { tr ->
                    add(ListEntry.TradeSectionHeader(tr))
                    ToolId.entries.filter { it.trade == tr }.forEach { add(ListEntry.ToolEntry(it)) }
                }
            }
        } else {
            ToolId.entries.filter { it.trade == state.activeTrade }.map { ListEntry.ToolEntry(it) }
        }
    }

    val toolsInScope = remember(state.activeTrade) {
        if (state.activeTrade == TradeCategory.ALL) ToolId.entries
        else ToolId.entries.filter { it.trade == state.activeTrade }
    }
    val anyClosedInScope = toolsInScope.any { it !in state.expandedTools }

    val basketTotalDollars = remember(state.basketItems) {
        state.basketItems.sumOf { it.costText.toDoubleOrNull() ?: 0.0 }
    }

    CompositionLocalProvider(
        LocalSendToCrewQr provides vm::sendToolToCrewQr,
        LocalSendCutSheetToCrewQr provides { sheet ->
            vm.saveAndFocusCutSheet(sheet, "Loaded \"${sheet.title}\" into Crew QR — ready for your saw crew.")
        },
        LocalProAccess provides ProAppAccess(
            isProUnlocked = state.isProUnlocked,
            planLabel = state.proPlanLabel,
            companyProfile = state.companyProfile,
            onRequirePro = vm::openProUpgrade
        )
    ) {
        Scaffold(
            containerColor = MastermindColors.Bg,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // HEADER
                item(key = "header") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = MastermindColors.Ink)) { append("MY ") }
                                withStyle(SpanStyle(color = MastermindColors.Accent)) { append("MASTERMIND") }
                            },
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = Localization.tagline(state.languageCode),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MastermindColors.Muted
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.widthIn(min = 180.dp)) {
                                SelectField(
                                    label = "🌐 Worldwide Language",
                                    options = Localization.SUPPORTED_LANGUAGES.map { "${it.flag} ${it.nativeName} (${it.name})" },
                                    selectedIndex = Localization.SUPPORTED_LANGUAGES.indexOfFirst { it.code == state.languageCode }.coerceAtLeast(0),
                                    onSelect = { idx ->
                                        vm.setLanguage(Localization.SUPPORTED_LANGUAGES[idx].code)
                                    },
                                    testTagName = "lang_select_dropdown"
                                )
                            }

                            Button(
                                onClick = { vm.openQrScanner() },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("header_scan_qr_button"),
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent,
                                    contentColor = MastermindColors.AccentDarkInk
                                )
                            ) {
                                Text(
                                    text = Localization.btn("📲 Scan Foreman QR", state.isSpanish),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { vm.toggleKeepScreenAwake() },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("keep_screen_awake_btn"),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (state.keepScreenAwake) MastermindColors.Accent2 else MastermindColors.Line
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (state.keepScreenAwake) MastermindColors.Accent2.copy(alpha = 0.16f) else MastermindColors.Card,
                                    contentColor = if (state.keepScreenAwake) MastermindColors.Accent2 else MastermindColors.Ink
                                )
                            ) {
                                Text(
                                    text = if (state.keepScreenAwake) "☀️ Screen On" else "🌙 Screen Auto",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { vm.openProUpgrade() },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("header_pro_btn"),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (state.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Accent
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (state.isProUnlocked) MastermindColors.Accent2.copy(alpha = 0.16f) else MastermindColors.Accent.copy(alpha = 0.16f),
                                    contentColor = if (state.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Accent
                                )
                            ) {
                                Text(
                                    text = if (state.isProUnlocked) "⭐ Pro Active" else "⭐ Pro Tools",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        if (!state.qrStatusBanner.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MastermindColors.Accent2.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, MastermindColors.Accent2),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = state.qrStatusBanner!!,
                                        color = MastermindColors.Accent2,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { vm.clearQrStatusBanner() },
                                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Text(
                                            text = "✕",
                                            color = MastermindColors.Ink,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TOOL SEARCH
                item(key = "search") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { vm.updateSearchQuery(it) },
                            singleLine = true,
                            placeholder = {
                                Text(
                                    "🔍 Search tools — fence, stairs, roof, septic…",
                                    color = MastermindColors.Muted,
                                    fontSize = 15.sp
                                )
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { vm.clearSearchAndReset() },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MastermindColors.Card)
                                            .border(1.dp, MastermindColors.Accent, CircleShape)
                                            .testTag("search_clear_button")
                                    ) {
                                        Text("✕", color = MastermindColors.Accent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MastermindColors.InputBg,
                                unfocusedContainerColor = MastermindColors.InputBg,
                                focusedBorderColor = MastermindColors.Accent,
                                unfocusedBorderColor = MastermindColors.Line,
                                focusedTextColor = MastermindColors.Ink,
                                unfocusedTextColor = MastermindColors.Ink,
                                cursorColor = MastermindColors.Accent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("search_input")
                        )

                        if (state.searchQuery.trim().length >= 2) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = MastermindColors.Card,
                                border = BorderStroke(1.dp, MastermindColors.Accent)
                            ) {
                                Column {
                                    if (searchHits.isEmpty()) {
                                        Text(
                                            text = "No tool matches that — try a trade word like roof, deck, or tile.",
                                            color = MastermindColors.Muted,
                                            fontSize = 14.5.sp,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    } else {
                                        searchHits.forEachIndexed { idx, hit ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .clickable { vm.jumpToTool(hit) }
                                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                                    .testTag("search_hit_${hit.name.lowercase()}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = Localization.toolTitle(hit, state.isSpanish),
                                                    color = MastermindColors.Ink,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.5.sp,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = hit.trade.label(state.isSpanish),
                                                    color = MastermindColors.Muted,
                                                    fontSize = 12.5.sp
                                                )
                                            }
                                            if (idx < searchHits.lastIndex) {
                                                HorizontalDivider(color = MastermindColors.Line)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TRADE PICKER BAR (sticky-like top control)
                item(key = "trade_picker") {
                    Spacer(modifier = Modifier.height(14.dp))
                    val activeLabel = buildString {
                        append(Localization.btn("Pick your trade: ", state.isSpanish))
                        append(state.activeTrade.label(state.isSpanish))
                        if (state.activeTrade == TradeCategory.BASKET && state.basketItems.isNotEmpty()) {
                            append(" (${state.basketItems.size})")
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clickable { vm.toggleTradeMenu() }
                            .testTag("trade_picker_button"),
                        shape = RoundedCornerShape(10.dp),
                        color = MastermindColors.Card,
                        border = BorderStroke(1.dp, MastermindColors.Accent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeLabel,
                                color = MastermindColors.Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (state.tradeMenuOpen) "▴" else "▾",
                                color = MastermindColors.Accent,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AnimatedVisibility(visible = state.tradeMenuOpen) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TradeCategory.entries.forEach { tr ->
                                val isActive = tr == state.activeTrade
                                val isAllBtn = tr == TradeCategory.ALL
                                val label = buildString {
                                    append(tr.label(state.isSpanish))
                                    if (tr == TradeCategory.BASKET && state.basketItems.isNotEmpty()) {
                                        append(" (${state.basketItems.size})")
                                    } else if (tr == TradeCategory.CREW_QR && state.cutSheets.isNotEmpty()) {
                                        append(" (${state.cutSheets.size})")
                                    }
                                }
                                Surface(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable {
                                            vm.selectTrade(tr)
                                            scope.launch { listState.animateScrollToItem(2) }
                                        }
                                        .testTag("trade_tab_${tr.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isActive) MastermindColors.Accent else MastermindColors.Card,
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isActive -> MastermindColors.Accent
                                            isAllBtn -> MastermindColors.Accent
                                            else -> MastermindColors.Line
                                        }
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = when {
                                                isActive -> MastermindColors.AccentDarkInk
                                                isAllBtn -> MastermindColors.Accent
                                                else -> MastermindColors.Ink
                                            },
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (toolsInScope.size >= 2) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { vm.toggleAllToolsInTrade(state.activeTrade) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MastermindColors.Accent),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("show_hide_all_tools_btn")
                        ) {
                            Text(
                                text = Localization.btn(if (anyClosedInScope) "▸ Show all tools" else "▾ Hide all tools", state.isSpanish),
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // TOOL CARDS
                items(
                    items = displayedEntries,
                    key = { entry ->
                        when (entry) {
                            is ListEntry.TradeSectionHeader -> "hdr_${entry.trade.id}"
                            is ListEntry.ToolEntry -> "tool_${entry.tool.name}"
                        }
                    }
                ) { entry ->
                    when (entry) {
                        is ListEntry.TradeSectionHeader -> {
                            Text(
                                text = entry.trade.label(state.isSpanish),
                                color = MastermindColors.Accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                            )
                        }
                        is ListEntry.ToolEntry -> {
                            val tool = entry.tool
                            val expanded = tool in state.expandedTools
                            val onToggle = { vm.toggleToolExpanded(tool) }
                            val onAdd = { title: String, plain: String -> vm.addToBasket(title, plain) }
                            RenderTool(
                                tool = tool,
                                expanded = expanded,
                                onToggle = onToggle,
                                isSpanish = state.isSpanish,
                                onAddToBasket = onAdd,
                                state = state,
                                vm = vm,
                                basketTotalDollars = basketTotalDollars
                            )
                        }
                    }
                }

                // FOOTER
                item(key = "footer") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append("Built for the guy on the job at 7 AM with gloves on. ")
                                withStyle(SpanStyle(color = MastermindColors.Ink, fontWeight = FontWeight.Bold)) {
                                    append("My Mastermind")
                                }
                                append(" — a Mark Richard Sessions project.")
                            },
                            color = MastermindColors.Muted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (state.isProUnlocked) {
                                "Mastermind Pro active (${state.proPlanLabel.ifBlank { "Pro" }}) — built by one guy in Michigan for real trades."
                            } else {
                                "All 60+ calculators, Digital Level & Crew QR Scan stay free forever. Ready for Voice Cuts, Cut Optimizer, PDF Proposals & Letterhead?"
                            },
                            color = MastermindColors.Muted,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        if (!state.isProUnlocked) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { vm.openProUpgrade() },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent,
                                    contentColor = MastermindColors.AccentDarkInk
                                ),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("⭐ View Mastermind Pro Plans", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.scannerOpen) {
        QrScannerDialog(
            onDismiss = { vm.closeQrScanner() },
            onQrDecoded = { raw -> vm.importQrPayload(raw) }
        )
    }

    val zoomed = state.zoomedQrSheet
    if (zoomed != null) {
        QrZoomDialog(
            sheet = zoomed,
            onDismiss = { vm.closeZoomedQr() }
        )
    }

    if (state.proUpgradeOpen) {
        ProUpgradeDialog(
            isProUnlocked = state.isProUnlocked,
            planLabel = state.proPlanLabel,
            plans = state.proPlans,
            billingReady = state.billingReady,
            statusMessage = state.billingStatusMessage,
            onSelectPlan = { act, pid -> vm.launchProPurchase(act, pid) },
            onRestorePurchases = { vm.restoreProPurchases() },
            onRedeemUnlockCode = { code -> vm.redeemUnlockCode(code) },
            onDismiss = { vm.closeProUpgrade() }
        )
    }

    if (state.snapScannerOpen) {
        SnapMaterialCheckoffDialog(
            basketItems = state.basketItems,
            scanState = state.snapScanState,
            autoCheckHighConfidence = state.snapAutoCheckHighConfidence,
            lastAutoCheckedIds = state.lastSnapAutoCheckedIds,
            onToggleAutoCheck = { vm.toggleSnapAutoCheck() },
            onAnalyzePhoto = { bmp, mode -> vm.analyzeCartPhoto(bmp, mode) },
            onToggleHitSelection = { id -> vm.toggleSnapHitSelection(id) },
            onApplySelectedMatches = { vm.applySelectedSnapMatches() },
            onUndoLastAutoCheck = { vm.undoLastAutoCheckoff() },
            onResetScan = { vm.resetSnapScanState() },
            onDismiss = { vm.closeSnapScanner() }
        )
    }
    }
}

@Composable
private fun RenderTool(
    tool: ToolId,
    expanded: Boolean,
    onToggle: () -> Unit,
    isSpanish: Boolean,
    onAddToBasket: (String, String) -> Unit,
    state: MastermindUiState,
    vm: MastermindViewModel,
    basketTotalDollars: Double
) {
    when (tool) {
        ToolId.CONCRETE_SLAB -> ConcreteSlabTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.CONCRETE_WALL -> ConcreteWallTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.BLOCK_WALL -> BlockWallTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.REBAR_GRID -> RebarGridTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.ROUND_CONCRETE_ARCH -> RoundConcreteArchTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.FENCE_RUN -> FenceRunTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.MULCH_GRAVEL -> MulchGravelTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.SOD -> SodTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.PAVER_PATIO -> PaverPatioTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.STUD_WALL -> StudWallTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.STAIR_STRINGER -> StairStringerTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.BOARD_FEET -> BoardFeetTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.FLOOR_FRAMING -> FloorFramingTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.SQUARE_UP_RAKE -> SquareUpRakeTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.FLOORING_LAYOUT -> FlooringLayoutTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.ON_THE_45 -> OnThe45Tool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.TILE -> TileTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.KITCHEN_CABINETS -> KitchenCabinetsTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.TRIM -> TrimTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.PAINT -> PaintTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.DRYWALL -> DrywallTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.BACKSPLASH -> BacksplashTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.SHOWER_SURROUND -> ShowerSurroundTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.BATH_FLOOR_VANITY -> BathFloorVanityTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.POLE_BARN -> PoleBarnTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.BLUEPRINT_POLE_BARN -> BlueprintPoleBuildingTool(expanded, onToggle, isSpanish)
        ToolId.BLUEPRINT_HOUSE -> BlueprintHouseTool(expanded, onToggle, isSpanish)
        ToolId.BLUEPRINT_LANDSCAPING -> BlueprintLandscapingTool(expanded, onToggle, isSpanish)
        ToolId.ROOFING_SHINGLES -> RoofingShinglesTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.RAFTER_FRAMING -> RafterFramingTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.HIP_VALLEY_RAFTERS -> HipValleyRafterTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.WALL_SHEATHING -> WallSheathingTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.SIDING_SOFFIT -> SidingSoffitTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.INSULATION -> InsulationTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.METAL_ROOFING -> MetalRoofingTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.GUTTERS -> GuttersTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.EXCAVATION -> ExcavationTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.DECK_BUILDER -> DeckBuilderTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.DRIVEWAY -> DrivewayTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.LASER_GRADE_CUT_FILL -> LaserGradeCutFillTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.ELECTRICAL_LOAD -> ElectricalLoadTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.CONDUIT_BEND_OFFSET -> ConduitBendOffsetTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.PLUMBING_DFU -> PlumbingDfuTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.HVAC_SIZE -> HvacSizeTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.SEPTIC -> SepticTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.BUDGET_ESTIMATOR -> BudgetEstimatorTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.QUOTE_CHECK -> QuoteCheckHomeownerTool(expanded, onToggle, isSpanish)
        ToolId.PROJECT_BASKET -> ProjectBasketTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            savedProjects = state.savedProjects,
            activeProjectId = state.activeProject.id,
            onSelectProject = vm::selectProject,
            onCreateNewProject = { vm.createNewProject() },
            onDeleteProject = vm::deleteProject,
            jobName = state.jobName,
            onJobNameChange = vm::updateJobName,
            basketItems = state.basketItems,
            onRemoveItem = vm::removeBasketItem,
            onUpdateCost = vm::updateBasketItemCost,
            onClearBasket = vm::clearBasket,
            onBuildCustomerQuote = { vm.jumpToTool(ToolId.LABOR_BID) },
            onToggleItemChecked = vm::toggleBasketItemChecked,
            onResetCartChecks = vm::resetBasketCartChecks,
            onOpenSnapCheckoff = vm::openSnapScanner,
            voiceBasketBusy = state.voiceBasketBusy,
            voiceBasketStatus = state.voiceBasketStatus,
            onQuickAddFromNote = vm::quickAddMaterialsFromNote,
            onClearVoiceStatus = vm::clearVoiceBasketStatus
        )
        ToolId.PRICE_BOOK -> PriceBookTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            priceBook = state.priceBook,
            onPriceBookChange = vm::updatePriceBook
        )
        ToolId.MID_JOB_SHORT -> MidJobShortTool(expanded, onToggle, isSpanish)
        ToolId.CREW_QR -> CrewQrTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            cutSheets = state.cutSheets,
            activeCutSheetId = state.activeCutSheetId,
            onSelectSheet = vm::selectCutSheet,
            onUpdateSheet = vm::updateCutSheet,
            onDeleteSheet = vm::deleteCutSheet,
            onCreateBlankSheet = vm::createBlankCutSheet,
            onToggleCutDone = vm::toggleCutDone,
            onOpenScanner = vm::openQrScanner,
            onOpenZoomedQr = vm::openZoomedQr,
            crewTranslateBusy = state.crewTranslateBusy,
            crewTranslateError = state.crewTranslateError,
            onTranslateSheet = vm::translateActiveCutSheet
        )
        ToolId.DIGITAL_LEVEL_PITCH -> DigitalLevelPitchTool(expanded, onToggle, isSpanish)
        ToolId.TAPE_MATH_SPACER -> TapeMathSpacerTool(expanded, onToggle, isSpanish)
        ToolId.UNIT_CONVERTER -> UnitConverterTool(expanded, onToggle, isSpanish)
        ToolId.FIELD_REFERENCE -> FieldReferenceTool(expanded, onToggle, isSpanish)
        ToolId.JOBSITE_CHECKLIST -> JobsiteChecklistTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            jobName = state.jobName,
            items = state.checklistItems,
            onToggleItem = vm::toggleChecklistItem,
            onAddCustomItem = vm::addCustomPunchItem,
            onDeleteItem = vm::deleteChecklistItem,
            onResetPhase = vm::resetChecklistPhase
        )
        ToolId.JOB_PHOTO_LOG -> PhotoProofLogTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            activeProject = state.activeProject,
            onSavePhoto = vm::addJobPhotoProof,
            onDeletePhoto = vm::deleteJobPhotoProof
        )
        ToolId.LABOR_BID -> LaborBidTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            jobName = state.jobName,
            basketItems = state.basketItems,
            basketTotalDollars = basketTotalDollars,
            companyProfile = state.companyProfile,
            onCompanyProfileChange = vm::updateCompanyProfile
        )
        ToolId.JOB_EXPENSES -> JobExpenseTrackerTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            activeProject = state.activeProject,
            basketTotalDollars = basketTotalDollars,
            onBidAmountChange = vm::updateActiveProjectBid,
            onAddExpense = vm::addJobExpense,
            onDeleteExpense = vm::deleteJobExpense
        )
        ToolId.SHORT_LOAD_PACK -> ShortLoadPackTool(expanded, onToggle, isSpanish)
        ToolId.PERMIT_FROST_811 -> PermitFrost811Tool(expanded, onToggle, isSpanish)
    }
}
