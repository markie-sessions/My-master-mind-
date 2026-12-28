package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.FieldUiCopy
import com.example.model.InviteQrMode
import com.example.model.Localization
import com.example.model.UiLang
import com.example.model.Phase1UiCopy
import com.example.model.ToolId
import com.example.model.TradeCategory
import com.example.model.UserRole
import com.example.model.WorkspaceTab
import com.example.ui.calculators.BacksplashTool
import com.example.ui.calculators.BathFloorVanityTool
import com.example.ui.calculators.BlockWallTool
import com.example.ui.calculators.BlueprintHouseTool
import com.example.ui.calculators.BlueprintLandscapingTool
import com.example.ui.calculators.BlueprintPoleBuildingTool
import com.example.ui.calculators.BoardFeetTool
import com.example.ui.calculators.BudgetEstimatorTool
import com.example.ui.calculators.BuildAHouseTool
import com.example.ui.calculators.CloudCrewSyncCard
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
import com.example.ui.calculators.HipValleyRafterTool
import com.example.ui.calculators.HvacSizeTool
import com.example.ui.calculators.InsulationTool
import com.example.ui.calculators.JobExpenseTrackerTool
import com.example.ui.calculators.JobsiteChecklistTool
import com.example.ui.calculators.JobsiteTimersAndSafetySection
import com.example.ui.calculators.KitchenCabinetsTool
import com.example.ui.calculators.KitchenCupboardInstallTool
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
import com.example.ui.calculators.StudWallTool
import com.example.ui.calculators.TapeMathSpacerTool
import com.example.ui.calculators.TileTool
import com.example.ui.calculators.TrimTool
import com.example.ui.calculators.UnitConverterTool
import com.example.ui.calculators.WallSheathingTool
import com.example.ui.calculators.WorkforceSchoolLabTool
import com.example.ui.components.InviteAppQrDialog
import com.example.ui.components.LegalLinksRow
import com.example.ui.components.LocalLanguageCode
import com.example.ui.components.LocalPinnedTools
import com.example.ui.components.LocalPriceBook
import com.example.ui.components.LocalProAccess
import com.example.ui.components.LocalSendCutSheetToCrewQr
import com.example.ui.components.LocalSendToCrewQr
import com.example.ui.components.LocalSyncTakeoffToProject
import com.example.ui.components.LocalTogglePinTool
import com.example.ui.components.ProAppAccess
import com.example.ui.components.ProUpgradeDialog
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.QrZoomDialog
import com.example.ui.components.QuickTapeMathDialog
import com.example.ui.components.SelectField
import com.example.ui.components.SnapMaterialCheckoffDialog
import com.example.ui.theme.MastermindColors
import com.example.widget.JobsitePulseWidgetProvider
import kotlinx.coroutines.launch
import com.example.ui.components.tr

private sealed interface ListEntry {
    data class TradeSectionHeader(val trade: TradeCategory) : ListEntry
    data class ToolEntry(val tool: ToolId) : ListEntry
}

private fun WorkspaceTab.navIcon(): ImageVector = when (this) {
    WorkspaceTab.BUILD -> Icons.Filled.Construction
    WorkspaceTab.PLANS -> Icons.Filled.Architecture
    WorkspaceTab.JOB_HUB -> Icons.Filled.Inventory2
    WorkspaceTab.ACADEMY -> Icons.Filled.School
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MastermindApp(vm: MastermindViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    UiLang.code = state.languageCode
    val context = LocalContext.current
    val view = LocalView.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    DisposableEffect(view, state.keepScreenAwake) {
        view.keepScreenOn = state.keepScreenAwake
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(state.activeProject, state.cutSheets, state.activeCutSheetId, state.languageCode) {
        val proj = state.activeProject
        val delivered = proj.items.count { it.checked || it.deliveryStatus == "delivered" }
        val activeSheet = state.cutSheets.firstOrNull { it.id == state.activeCutSheetId } ?: state.cutSheets.firstOrNull()
        val cutsDone = activeSheet?.cuts?.count { it.done } ?: 0
        val cutsTotal = activeSheet?.cuts?.size ?: 0
        JobsitePulseWidgetProvider.updateSnapshot(
            context = context,
            jobName = proj.name,
            address = proj.jobAddress,
            deliveredCount = delivered,
            totalItems = proj.items.size,
            cutsDone = cutsDone,
            cutsTotal = cutsTotal,
            langCode = state.languageCode
        )
    }

    BackHandler(
        enabled = state.settingsSheetOpen ||
            state.searchQuery.isNotEmpty() ||
            state.tradeMenuOpen ||
            state.activeTab != WorkspaceTab.BUILD
    ) {
        when {
            state.settingsSheetOpen -> vm.closeSettingsSheet()
            state.searchQuery.isNotEmpty() -> vm.updateSearchQuery("")
            state.tradeMenuOpen -> vm.closeTradeMenu()
            state.activeTab != WorkspaceTab.BUILD -> {
                vm.setWorkspaceTab(WorkspaceTab.BUILD)
                scope.launch { listState.animateScrollToItem(0) }
            }
        }
    }

    val searchHits = remember(state.searchQuery, state.languageCode) {
        val q = state.searchQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else {
            ToolId.entries.filter { tool ->
                val hay = buildString {
                    append(tool.titleEn).append(' ')
                    append(tool.subEn).append(' ')
                    append(tool.trade.titleEn).append(' ')
                    append(Localization.toolTitle(tool, true)).append(' ')
                    append(Localization.toolTitle(tool, state.languageCode)).append(' ')
                    append(Localization.toolSub(tool, true)).append(' ')
                    append(tool.trade.titleEs).append(' ')
                    append(Localization.tradeLabel(tool.trade, state.languageCode))
                }.lowercase()
                q in hay
            }.take(8)
        }
    }

    val curatedTrades = remember(state.activeRole, state.showAllTradesInBuild) {
        if (state.showAllTradesInBuild) {
            TradeCategory.entries.filter { it != TradeCategory.ALL }
        } else {
            state.activeRole.curatedTrades()
        }
    }

    val displayedEntries: List<ListEntry> = remember(state.activeTab, state.activeTrade, state.activePlanTool, state.activeJobHubSection) {
        when (state.activeTab) {
            WorkspaceTab.BUILD -> {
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
            WorkspaceTab.PLANS -> listOf(ListEntry.ToolEntry(state.activePlanTool))
            WorkspaceTab.JOB_HUB -> when (state.activeJobHubSection) {
                0 -> listOf(
                    ListEntry.ToolEntry(ToolId.PROJECT_BASKET),
                    ListEntry.ToolEntry(ToolId.PRICE_BOOK),
                    ListEntry.ToolEntry(ToolId.MID_JOB_SHORT)
                )
                1 -> listOf(ListEntry.ToolEntry(ToolId.CREW_QR))
                2 -> listOf(
                    ListEntry.ToolEntry(ToolId.LABOR_BID),
                    ListEntry.ToolEntry(ToolId.JOB_EXPENSES),
                    ListEntry.ToolEntry(ToolId.SHORT_LOAD_PACK),
                    ListEntry.ToolEntry(ToolId.PERMIT_FROST_811)
                )
                3 -> listOf(
                    ListEntry.ToolEntry(ToolId.JOBSITE_CHECKLIST),
                    ListEntry.ToolEntry(ToolId.JOB_PHOTO_LOG)
                )
                else -> emptyList()
            }
            WorkspaceTab.ACADEMY -> listOf(
                ListEntry.ToolEntry(ToolId.WORKFORCE_LAB),
                ListEntry.ToolEntry(ToolId.DIGITAL_LEVEL_PITCH),
                ListEntry.ToolEntry(ToolId.TAPE_MATH_SPACER),
                ListEntry.ToolEntry(ToolId.UNIT_CONVERTER),
                ListEntry.ToolEntry(ToolId.FIELD_REFERENCE)
            )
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
        LocalSyncTakeoffToProject provides vm::syncDesignTakeoffToProject,
        LocalPriceBook provides state.priceBook,
        LocalLanguageCode provides state.languageCode,
        LocalPinnedTools provides state.pinnedTools.toSet(),
        LocalTogglePinTool provides vm::togglePinTool,
        LocalProAccess provides ProAppAccess(
            isProUnlocked = state.isProUnlocked,
            planLabel = state.proPlanLabel,
            companyProfile = state.companyProfile,
            onRequirePro = vm::openProUpgrade
        )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MastermindColors.Bg)) {
            val isWide = maxWidth >= 840.dp

            Scaffold(
                containerColor = MastermindColors.Bg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(
                            containerColor = MastermindColors.Card,
                            tonalElevation = 0.dp,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            WorkspaceTab.entries.forEach { tab ->
                                val selected = state.activeTab == tab
                                val tabTitle = Localization.navTab(tab, state.languageCode)
                                val labelText = if (tab == WorkspaceTab.JOB_HUB && state.basketItems.isNotEmpty()) {
                                    "$tabTitle (${state.basketItems.size})"
                                } else {
                                    tabTitle
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        vm.setWorkspaceTab(tab)
                                        scope.launch { listState.animateScrollToItem(0) }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = tab.navIcon(),
                                            contentDescription = tabTitle
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = labelText,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MastermindColors.Accent,
                                        selectedTextColor = MastermindColors.Accent,
                                        indicatorColor = MastermindColors.Accent.copy(alpha = 0.18f),
                                        unselectedIconColor = MastermindColors.Muted,
                                        unselectedTextColor = MastermindColors.Muted
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.id}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWide) {
                        NavigationRail(
                            containerColor = MastermindColors.Card,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            WorkspaceTab.entries.forEach { tab ->
                                val selected = state.activeTab == tab
                                val tabTitle = Localization.navTab(tab, state.languageCode)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        vm.setWorkspaceTab(tab)
                                        scope.launch { listState.animateScrollToItem(0) }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = tab.navIcon(),
                                            contentDescription = tabTitle
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabTitle,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MastermindColors.Accent,
                                        selectedTextColor = MastermindColors.Accent,
                                        indicatorColor = MastermindColors.Accent.copy(alpha = 0.18f),
                                        unselectedIconColor = MastermindColors.Muted,
                                        unselectedTextColor = MastermindColors.Muted
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.id}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .widthIn(max = 900.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            // SLIM BLUEPRINT COMMAND HEADER
                            item(key = "command_header") {
                                SlimCommandHeader(
                                    state = state,
                                    onSelectRole = { role ->
                                        vm.setUserRole(role)
                                        scope.launch { listState.animateScrollToItem(0) }
                                    },
                                    onOpenBasket = { vm.jumpToTool(ToolId.PROJECT_BASKET) },
                                    onOpenQrScanner = vm::openQrScanner,
                                    onOpenSettings = vm::openSettingsSheet,
                                    onDismissBanner = vm::clearQrStatusBanner
                                )
                            }

                            // TAB-SPECIFIC CONTROLS
                            when (state.activeTab) {
                                WorkspaceTab.BUILD -> {
                                    if (state.activeRole == UserRole.HOMEOWNER) {
                                        item(key = "homeowner_quick_start") {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            HomeownerQuickStartCard(
                                                onCheckQuote = {
                                                    vm.jumpToTool(ToolId.QUOTE_CHECK)
                                                    scope.launch { listState.animateScrollToItem(2) }
                                                },
                                                onPlanCupboards = {
                                                    vm.jumpToTool(ToolId.KITCHEN_CUPBOARD_INSTALL)
                                                    scope.launch { listState.animateScrollToItem(0) }
                                                },
                                                onDesignHouse = {
                                                    vm.jumpToTool(ToolId.BLUEPRINT_HOUSE)
                                                    scope.launch { listState.animateScrollToItem(0) }
                                                },
                                                onBuildHouse = {
                                                    vm.jumpToTool(ToolId.BUILD_A_HOUSE)
                                                    scope.launch { listState.animateScrollToItem(0) }
                                                }
                                            )
                                        }
                                    }

                                    item(key = "build_pulse") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        ActiveJobPulseBar(
                                            state = state,
                                            onOpenBasket = {
                                                vm.selectJobHubSection(0)
                                                vm.setWorkspaceTab(WorkspaceTab.JOB_HUB)
                                            },
                                            onOpenCrewQr = {
                                                vm.selectJobHubSection(1)
                                                vm.setWorkspaceTab(WorkspaceTab.JOB_HUB)
                                            }
                                        )
                                    }

                                    item(key = "build_search") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                SearchBarWithDropdown(
                                                    query = state.searchQuery,
                                                    langCode = state.languageCode,
                                                    searchHits = searchHits,
                                                    onQueryChange = vm::updateSearchQuery,
                                                    onClear = vm::clearSearchAndReset,
                                                    onHitClick = { hit -> vm.jumpToTool(hit) }
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = vm::openQuickTapeMath,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.2.dp, MastermindColors.Accent),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = MastermindColors.Accent.copy(alpha = 0.14f),
                                                    contentColor = MastermindColors.Accent
                                                ),
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 52.dp)
                                                    .testTag("open_quick_tape_btn")
                                            ) {
                                                Text(
                                                    Phase1UiCopy.text("TAPE_BTN", state.languageCode),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        DailyDeckBar(
                                            pinnedTools = state.pinnedTools,
                                            langCode = state.languageCode,
                                            onJumpToTool = { tool -> vm.jumpToTool(tool) }
                                        )
                                    }

                                    item(key = "build_role_trades") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (state.showAllTradesInBuild) {
                                                    Localization.ui("ALL_TRADES_TITLE", state.languageCode)
                                                } else {
                                                    Localization.roleShort(state.activeRole, state.languageCode)
                                                },
                                                color = MastermindColors.Ink,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                            OutlinedButton(
                                                onClick = vm::toggleShowAllTradesInBuild,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, MastermindColors.Line),
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .testTag("toggle_all_trades_btn")
                                            ) {
                                                Text(
                                                    text = Localization.ui(
                                                        if (state.showAllTradesInBuild) "SHOW_ROLE_FOCUS" else "SHOW_ALL_TRADES",
                                                        state.languageCode
                                                    ),
                                                    color = MastermindColors.Accent,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.5.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            items(curatedTrades, key = { it.id }) { tr ->
                                                val isActive = tr == state.activeTrade
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (isActive) MastermindColors.Accent else MastermindColors.Card,
                                                    border = BorderStroke(1.dp, if (isActive) MastermindColors.Accent else MastermindColors.Line),
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 48.dp)
                                                        .clickable { vm.selectTrade(tr) }
                                                        .testTag("trade_tab_${tr.id}")
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = Localization.tradeLabel(tr, state.languageCode),
                                                            color = if (isActive) MastermindColors.AccentDarkInk else MastermindColors.Ink,
                                                            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                            fontSize = 13.5.sp
                                                        )
                                                    }
                                                }
                                            }
                                            item(key = "trade_all") {
                                                val isAll = state.activeTrade == TradeCategory.ALL
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (isAll) MastermindColors.Accent else MastermindColors.Card,
                                                    border = BorderStroke(1.dp, MastermindColors.Accent),
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 48.dp)
                                                        .clickable { vm.selectTrade(TradeCategory.ALL) }
                                                        .testTag("trade_tab_all")
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = Localization.tradeLabel(TradeCategory.ALL, state.languageCode),
                                                            color = if (isAll) MastermindColors.AccentDarkInk else MastermindColors.Accent,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 13.5.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (toolsInScope.size >= 2) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            OutlinedButton(
                                                onClick = { vm.toggleAllToolsInTrade(state.activeTrade) },
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, MastermindColors.Accent),
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .testTag("show_hide_all_tools_btn")
                                            ) {
                                                Text(
                                                    text = Localization.btn(
                                                        if (anyClosedInScope) "▸ Show all tools" else "▾ Hide all tools",
                                                        state.languageCode
                                                    ),
                                                    color = MastermindColors.Accent,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                WorkspaceTab.PLANS -> {
                                    item(key = "plans_studio_header") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MastermindColors.Card,
                                            border = BorderStroke(1.dp, MastermindColors.Line),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = Localization.ui("PLANS_BANNER", state.languageCode),
                                                    color = MastermindColors.Accent,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 15.5.sp
                                                )
                                                Text(
                                                    text = Localization.ui("PLANS_SUB", state.languageCode),
                                                    color = MastermindColors.Muted,
                                                    fontSize = 12.5.sp
                                                )
                                                Spacer(modifier = Modifier.height(10.dp))
                                                val planOptions = listOf(
                                                    ToolId.BUILD_A_HOUSE to FieldUiCopy.text("PLAN_BUILD_HOUSE", state.languageCode),
                                                    ToolId.BLUEPRINT_HOUSE to FieldUiCopy.text("PLAN_HOUSE", state.languageCode),
                                                    ToolId.KITCHEN_CUPBOARD_INSTALL to FieldUiCopy.text("PLAN_CUPBOARDS", state.languageCode),
                                                    ToolId.BLUEPRINT_POLE_BARN to FieldUiCopy.text("PLAN_POLE_BARN", state.languageCode),
                                                    ToolId.BLUEPRINT_LANDSCAPING to FieldUiCopy.text("PLAN_LANDSCAPE", state.languageCode)
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    planOptions.forEach { (planTool, label) ->
                                                        val selected = state.activePlanTool == planTool
                                                        Surface(
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = if (selected) MastermindColors.Accent else MastermindColors.InputBg,
                                                            border = BorderStroke(
                                                                1.dp,
                                                                if (selected) MastermindColors.Accent else MastermindColors.Line
                                                            ),
                                                            modifier = Modifier
                                                                .defaultMinSize(minHeight = 48.dp)
                                                                .clickable { vm.selectPlanTool(planTool) }
                                                                .testTag("plan_studio_${planTool.name.lowercase()}")
                                                        ) {
                                                            Box(
                                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = label,
                                                                    color = if (selected) MastermindColors.AccentDarkInk else MastermindColors.Ink,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    fontSize = 13.5.sp
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                WorkspaceTab.JOB_HUB -> {
                                    item(key = "job_hub_switcher") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        val hubSections = listOf(
                                            0 to "${Localization.ui("HUB_BASKET", state.languageCode)} (${state.basketItems.size})",
                                            1 to "${Localization.ui("HUB_QR", state.languageCode)} (${state.cutSheets.size})",
                                            2 to Localization.ui("HUB_BID", state.languageCode),
                                            3 to Localization.ui("HUB_CHECKS", state.languageCode),
                                            4 to Localization.ui("HUB_CLOUD", state.languageCode)
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            items(hubSections, key = { it.first }) { (idx, label) ->
                                                val selected = state.activeJobHubSection == idx
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (selected) MastermindColors.Accent else MastermindColors.Card,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (selected) MastermindColors.Accent else MastermindColors.Line
                                                    ),
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 48.dp)
                                                        .clickable { vm.selectJobHubSection(idx) }
                                                        .testTag("job_hub_pill_$idx")
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = label,
                                                            color = if (selected) MastermindColors.AccentDarkInk else MastermindColors.Ink,
                                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                            fontSize = 13.5.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "job_hub_daily_pulse") {
                                        com.example.ui.calculators.JobHubDailyPulseSection(
                                            activeProject = state.activeProject,
                                            cutSheets = state.cutSheets,
                                            companyProfile = state.companyProfile,
                                            langCode = state.languageCode,
                                            onJumpToSection = vm::selectJobHubSection
                                        )
                                    }

                                    if (state.activeJobHubSection == 3) {
                                        item(key = "job_timers_and_safety") {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            JobsiteTimersAndSafetySection(
                                                activeProject = state.activeProject,
                                                companyProfile = state.companyProfile,
                                                onAddTimer = vm::addJobTimer,
                                                onDeleteTimer = vm::deleteJobTimer,
                                                onAddSafetySignOff = vm::addSafetySignOff,
                                                onDeleteSafetySignOff = vm::deleteSafetySignOff
                                            )
                                        }
                                    }

                                    if (state.activeJobHubSection == 4) {
                                        item(key = "cloud_sync_card") {
                                            LaunchedEffect(Unit) {
                                                vm.attemptSilentCloudSignIn(context)
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            CloudCrewSyncCard(
                                                cloudState = state.cloudSync,
                                                localProjectCount = state.savedProjects.size,
                                                localCutSheetCount = state.cutSheets.size,
                                                onSignInClicked = { ctx -> vm.signInToCloud(ctx) },
                                                onSignOutClicked = { ctx -> vm.signOutFromCloud(ctx) },
                                                onDeleteAccountClicked = { ctx -> vm.deleteCloudAccountAndData(ctx) },
                                                onPushToCloud = vm::pushLocalToCloud,
                                                onMergeCloudToLocal = vm::mergeCloudToLocal,
                                                onDismissMessages = vm::clearCloudMessages
                                            )
                                        }
                                    }
                                }

                                WorkspaceTab.ACADEMY -> {
                                    item(key = "academy_banner") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MastermindColors.Card,
                                            border = BorderStroke(1.dp, MastermindColors.Accent2.copy(alpha = 0.7f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = Localization.ui("ACADEMY_BANNER", state.languageCode),
                                                    color = MastermindColors.Accent2,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 15.5.sp
                                                )
                                                Text(
                                                    text = Phase1UiCopy.text("ACADEMY_BANNER_SUB", state.languageCode),
                                                    color = MastermindColors.Muted,
                                                    fontSize = 12.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // RENDER TOOLS FOR CURRENT VIEW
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
                                            text = Localization.tradeLabel(entry.trade, state.languageCode),
                                            color = MastermindColors.Accent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                                        )
                                    }
                                    is ListEntry.ToolEntry -> {
                                        val tool = entry.tool
                                        val forceExpandedInPlans = state.activeTab == WorkspaceTab.PLANS
                                        val expanded = forceExpandedInPlans || (tool in state.expandedTools)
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
                                MastermindFooter(
                                    isProUnlocked = state.isProUnlocked,
                                    proPlanLabel = state.proPlanLabel,
                                    onOpenPro = vm::openProUpgrade
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.settingsSheetOpen) {
        SettingsAndProDialog(
            state = state,
            onSelectLanguage = vm::setLanguage,
            onToggleKeepAwake = vm::toggleKeepScreenAwake,
            onOpenPro = {
                vm.closeSettingsSheet()
                vm.openProUpgrade()
            },
            onOpenCloudSync = {
                vm.closeSettingsSheet()
                vm.selectJobHubSection(4)
                vm.setWorkspaceTab(WorkspaceTab.JOB_HUB)
            },
            onOpenInviteQr = {
                vm.closeSettingsSheet()
                vm.openInviteQr(InviteQrMode.GENERAL)
            },
            onDismiss = vm::closeSettingsSheet
        )
    }

    if (state.quickTapeMathOpen) {
        QuickTapeMathDialog(
            onDismiss = vm::closeQuickTapeMath,
            onSendToCrewQr = vm::sendToolToCrewQr
        )
    }

    val activeInviteMode = state.inviteQrMode
    if (activeInviteMode != null) {
        InviteAppQrDialog(
            mode = activeInviteMode,
            onDismiss = vm::closeInviteQr
        )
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

@Composable
private fun SlimCommandHeader(
    state: MastermindUiState,
    onSelectRole: (UserRole) -> Unit,
    onOpenBasket: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissBanner: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MastermindColors.Card,
        border = BorderStroke(1.dp, MastermindColors.Line)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val step = 28.dp.toPx()
                    val gridColor = MastermindColors.Line.copy(alpha = 0.38f)
                    var x = 0f
                    while (x <= size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = 0f
                    while (y <= size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                    drawRect(
                        color = MastermindColors.Accent,
                        topLeft = Offset.Zero,
                        size = Size(5.dp.toPx(), size.height)
                    )
                }
                .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Localization.ui("HEADER_BADGE", state.languageCode),
                        color = MastermindColors.Accent2,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        letterSpacing = 0.7.sp
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = MastermindColors.Ink)) { append("MY ") }
                            withStyle(SpanStyle(color = MastermindColors.Accent)) { append("MASTERMIND") }
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = MastermindColors.InputBg,
                        border = BorderStroke(1.dp, MastermindColors.Line),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable(onClick = onOpenBasket)
                            .testTag("header_job_pill")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.jobName.take(14),
                                color = MastermindColors.Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenQrScanner,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("header_scan_qr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = tr("Scan Foreman QR"),
                            tint = MastermindColors.Accent
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("header_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = tr("Language, Screen & Pro Settings"),
                            tint = if (state.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Ink
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3-ROLE SEGMENTED BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UserRole.entries.forEach { role ->
                    val selected = state.activeRole == role
                    val accent = when (role) {
                        UserRole.BUILDER -> MastermindColors.Accent
                        UserRole.HOMEOWNER -> MastermindColors.BlueprintBlue
                        UserRole.SCHOOL -> MastermindColors.Accent2
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) accent.copy(alpha = 0.2f) else MastermindColors.InputBg,
                        border = BorderStroke(1.dp, if (selected) accent else MastermindColors.Line),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onSelectRole(role) }
                            .testTag("role_pill_${role.id}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = Localization.roleShort(role, state.languageCode),
                                color = if (selected) accent else MastermindColors.Muted,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    if (!state.qrStatusBanner.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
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
                    text = state.qrStatusBanner,
                    color = MastermindColors.Accent2,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismissBanner,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("✕", color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SearchBarWithDropdown(
    query: String,
    langCode: String,
    searchHits: List<ToolId>,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onHitClick: (ToolId) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            placeholder = {
                Text(
                    Localization.ui("SEARCH_HINT", langCode),
                    color = MastermindColors.Muted,
                    fontSize = 14.sp
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = onClear,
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

        if (query.trim().length >= 2) {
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
                            text = tr("No tool matches that — try cupboard, house, roof, deck, or math."),
                            color = MastermindColors.Muted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    } else {
                        searchHits.forEachIndexed { idx, hit ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable { onHitClick(hit) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("search_hit_${hit.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = Localization.toolTitle(hit, langCode),
                                    color = MastermindColors.Ink,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = Localization.tradeLabel(hit.trade, langCode),
                                    color = MastermindColors.Muted,
                                    fontSize = 12.sp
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

@Composable
private fun HomeownerQuickStartCard(
    onCheckQuote: () -> Unit,
    onPlanCupboards: () -> Unit,
    onDesignHouse: () -> Unit,
    onBuildHouse: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("homeowner_quick_start_card"),
        shape = RoundedCornerShape(14.dp),
        color = MastermindColors.Card,
        border = BorderStroke(1.2.dp, MastermindColors.BlueprintBlue.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MastermindColors.BlueprintBlue.copy(alpha = 0.14f),
                            MastermindColors.Card
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Text(
                text = tr("HOMEOWNER QUICK START · PLAIN ENGLISH"),
                color = MastermindColors.BlueprintBlue,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.5.sp,
                letterSpacing = 0.7.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = tr("What are you checking or planning today?"),
                color = MastermindColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            val quickDoors = listOf(
                Triple(
                    Icons.Filled.CheckCircle,
                    "Check a Contractor's Quote",
                    "Verify concrete, drywall, flooring or roof quantities"
                ) to (MastermindColors.Accent2 to ("homeowner_start_quote" to onCheckQuote)),
                Triple(
                    Icons.Filled.Architecture,
                    "Build-a-House Mode (7 Phases)",
                    "Footprint & permits to foundation, framing, MEP, finishes & grading"
                ) to (MastermindColors.Accent to ("homeowner_start_build_house" to onBuildHouse)),
                Triple(
                    Icons.Filled.Kitchen,
                    "Plan My Kitchen Cupboards",
                    "Lay out walls, island & get an instant cost range"
                ) to (MastermindColors.Accent to ("homeowner_start_cupboards" to onPlanCupboards)),
                Triple(
                    Icons.Filled.Home,
                    "Design a House & Budget",
                    "Interactive floor plan, rooms & live build cost range"
                ) to (MastermindColors.BlueprintBlue to ("homeowner_start_house" to onDesignHouse))
            )

            quickDoors.forEachIndexed { idx, (info, actionSpec) ->
                val (icon, title, subtitle) = info
                val (accentColor, tagAction) = actionSpec
                val (tag, onClick) = tagAction
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clickable(onClick = onClick)
                        .testTag(tag)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.18f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = MastermindColors.Ink,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp
                            )
                            Text(
                                text = subtitle,
                                color = MastermindColors.Muted,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open $title",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (idx < quickDoors.lastIndex) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun MastermindFooter(
    isProUnlocked: Boolean,
    proPlanLabel: String,
    onOpenPro: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp, bottom = 26.dp),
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
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isProUnlocked) {
                "Mastermind Pro active (${proPlanLabel.ifBlank { "Pro" }}) — built for real trades, homeowners & schools."
            } else {
                "All 64 trade & school tools, House Studio, X-Y Lab & Crew QR Scan stay free forever. Pro ($9.99/mo · $59.99/yr w/ 1-mo free trial · $149.99 once) unlocks Voice Cuts, Cut Optimizer, Answer Keys, PDF Proposals & Letterhead."
            },
            color = MastermindColors.Muted,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
        if (!isProUnlocked) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onOpenPro,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.Accent,
                    contentColor = MastermindColors.AccentDarkInk
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(tr("⭐ View Mastermind Pro Plans"), fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp)
            }
        }
    }
}

@Composable
private fun SettingsAndProDialog(
    state: MastermindUiState,
    onSelectLanguage: (String) -> Unit,
    onToggleKeepAwake: () -> Unit,
    onOpenPro: () -> Unit,
    onOpenCloudSync: () -> Unit,
    onOpenInviteQr: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MastermindColors.Card,
        title = {
            Text(
                text = tr("⚙️ Preferences, Language & Pro"),
                color = MastermindColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectField(
                    label = Phase1UiCopy.text("SETTINGS_LANG_LBL", state.languageCode),
                    options = Localization.SUPPORTED_LANGUAGES.map { "${it.flag} ${it.nativeName} (${it.name})" },
                    selectedIndex = Localization.SUPPORTED_LANGUAGES.indexOfFirst { it.code == state.languageCode }.coerceAtLeast(0),
                    onSelect = { idx -> onSelectLanguage(Localization.SUPPORTED_LANGUAGES[idx].code) },
                    testTagName = "lang_select_dropdown"
                )
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Line),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_capabilities_note")
                ) {
                    Text(
                        text = Phase1UiCopy.text("SETTINGS_OFFLINE_LANG_NOTE", state.languageCode),
                        color = MastermindColors.Muted,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedButton(
                    onClick = onToggleKeepAwake,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(
                        1.dp,
                        if (state.keepScreenAwake) MastermindColors.Accent2 else MastermindColors.Line
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (state.keepScreenAwake) MastermindColors.Accent2.copy(alpha = 0.16f) else MastermindColors.InputBg,
                        contentColor = if (state.keepScreenAwake) MastermindColors.Accent2 else MastermindColors.Ink
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("keep_screen_awake_btn")
                ) {
                    Text(
                        text = if (state.keepScreenAwake) "☀️ Keep Screen Awake: ON" else "🌙 Keep Screen Awake: OFF",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenCloudSync,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = if (state.cloudSync.signedInUid != null) "☁️ Cloud Sync: Connected" else "☁️ Opt-In Cloud Crew Backup",
                        color = MastermindColors.BlueprintBlue,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenInviteQr,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, MastermindColors.Accent2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_share_app_qr_btn")
                ) {
                    Text(
                        text = tr("📲 Share My Mastermind (QR + Link)"),
                        color = MastermindColors.Accent2,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onOpenPro,
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isProUnlocked) MastermindColors.Accent2 else MastermindColors.Accent,
                        contentColor = MastermindColors.AccentDarkInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("header_pro_btn")
                ) {
                    Text(
                        text = if (state.isProUnlocked) "⭐ Mastermind Pro Active" else "⭐ Upgrade to Mastermind Pro",
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                LegalLinksRow(testTagPrefix = "settings_legal")
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MastermindColors.InputBg,
                    contentColor = MastermindColors.Ink
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(tr("Done"), fontWeight = FontWeight.Bold)
            }
        }
    )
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
        ToolId.KITCHEN_CUPBOARD_INSTALL -> KitchenCupboardInstallTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.POLE_BARN -> PoleBarnTool(expanded, onToggle, isSpanish, onAddToBasket)
        ToolId.BUILD_A_HOUSE -> BuildAHouseTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            houseState = state.effectiveBuildHouseState,
            activeProject = state.activeProject,
            onUpdateHouseState = vm::updateBuildHouseState,
            onSelectPhase = vm::selectHousePhase,
            onTogglePhaseDone = vm::toggleHousePhaseDone,
            onSetPhaseBudgetOverride = vm::setHousePhaseBudgetOverride,
            onSetPhaseNote = vm::setHousePhaseNote,
            onTogglePermitCheck = vm::toggleHousePermitCheck,
            onSavePhoto = { bmp, tag, cap, exif -> vm.addJobPhotoProof(bmp, tag, cap, exif) },
            onDeletePhoto = vm::deleteJobPhotoProof
        )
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
            activeProject = state.activeProject,
            activeCutSheet = state.cutSheets.firstOrNull { it.id == state.activeCutSheetId } ?: state.cutSheets.firstOrNull(),
            onSelectProject = vm::selectProject,
            onCreateNewProject = { vm.createNewProject() },
            onDeleteProject = vm::deleteProject,
            jobName = state.jobName,
            onJobNameChange = vm::updateJobName,
            onUpdateClientInfo = vm::updateActiveProjectClientInfo,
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
            onClearVoiceStatus = vm::clearVoiceBasketStatus,
            onCycleDeliveryStatus = vm::cycleBasketItemDelivery,
            onSetDeliveryStatus = vm::setBasketItemDelivery,
            onUpdateDeliveryDetails = vm::updateBasketItemDeliveryDetails,
            onJumpToShortages = { vm.jumpToTool(ToolId.MID_JOB_SHORT) }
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
            onTranslateSheet = vm::translateActiveCutSheet,
            onOpenInviteQr = vm::openCrewInviteQr,
            onTranslateSheetToLang = { id, code -> vm.translateActiveCutSheet(id, code) }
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
            onResetPhase = vm::resetChecklistPhase,
            punchSignOffs = state.activeProject.punchSignOffs,
            onSavePunchSignOff = vm::savePunchSignOff
        )
        ToolId.JOB_PHOTO_LOG -> PhotoProofLogTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            activeProject = state.activeProject,
            onSavePhoto = { bmp, tag, cap, exif -> vm.addJobPhotoProof(bmp, tag, cap, exif) },
            onDeletePhoto = vm::deleteJobPhotoProof,
            fieldInspectState = state.fieldInspectState,
            onRunAiPreInspect = vm::runAiPreInspection,
            onClearAiPreInspect = vm::clearFieldInspectState
        )
        ToolId.WORKFORCE_LAB -> WorkforceSchoolLabTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            academyProgress = state.academyProgress,
            onRecordQuizAnswer = vm::recordQuizAnswer,
            onMarkXyChallengeSolved = vm::markXyChallengeSolved,
            onMarkCodeDrillSolved = vm::markCodeDrillSolved,
            onUpdateStudentName = vm::updateAcademyStudentName,
            onUpdateCourseInfo = vm::updateAcademyCourseInfo,
            onAddRosterRow = vm::addAcademyRosterRow,
            onRemoveRosterRow = vm::removeAcademyRosterRow,
            onUpdateCustomLab = vm::updateAcademyCustomLab,
            onResetAcademyProgress = vm::resetAcademyProgress,
            onOpenInviteQr = vm::openClassInviteQr
        )
        ToolId.LABOR_BID -> LaborBidTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            jobName = state.jobName,
            basketItems = state.basketItems,
            basketTotalDollars = basketTotalDollars,
            companyProfile = state.companyProfile,
            onCompanyProfileChange = vm::updateCompanyProfile,
            activeProject = state.activeProject,
            onAddInvoice = vm::addProgressInvoice,
            onCycleInvoiceStatus = vm::cycleProgressInvoiceStatus,
            onDeleteInvoice = vm::deleteProgressInvoice,
            onSaveClientSignature = vm::saveClientSignature,
            onAddChangeOrder = { title, desc, amt, initials, status, stamp ->
                vm.addChangeOrder(title, desc, amt, initials, status, stamp)
            },
            onCycleChangeOrderStatus = vm::cycleChangeOrderStatus,
            onStampChangeOrderInitials = vm::stampChangeOrderInitials,
            onDeleteChangeOrder = vm::deleteChangeOrder,
            onUpdateBaseBid = vm::updateActiveProjectBid
        )
        ToolId.JOB_EXPENSES -> JobExpenseTrackerTool(
            expanded = expanded,
            onToggle = onToggle,
            isSpanish = isSpanish,
            activeProject = state.activeProject,
            basketTotalDollars = basketTotalDollars,
            onBidAmountChange = vm::updateActiveProjectBid,
            onAddExpense = vm::addJobExpense,
            onDeleteExpense = vm::deleteJobExpense,
            onAddCrewLog = vm::addCrewTimeLog,
            onDeleteCrewLog = vm::deleteCrewTimeLog,
            receiptScanState = state.receiptScanState,
            onScanReceiptPhoto = vm::scanReceiptPhoto,
            onClearReceiptScanState = vm::clearReceiptScanState
        )
        ToolId.SHORT_LOAD_PACK -> ShortLoadPackTool(expanded, onToggle, isSpanish)
        ToolId.PERMIT_FROST_811 -> PermitFrost811Tool(expanded, onToggle, isSpanish)
    }
}

@Composable
private fun ActiveJobPulseBar(
    state: MastermindUiState,
    onOpenBasket: () -> Unit,
    onOpenCrewQr: () -> Unit
) {
    val items = state.basketItems
    val delivered = items.count { it.effectiveDeliveryStatus() == "delivered" }
    val activeSheet = state.cutSheets.firstOrNull { it.id == state.activeCutSheetId } ?: state.cutSheets.firstOrNull()
    val cutsDone = activeSheet?.cuts?.count { it.done } ?: 0
    val cutsTotal = activeSheet?.cuts?.size ?: 0
    val deliveredWord = Phase1UiCopy.text("PULSE_DELIVERED", state.languageCode)
    val cutsWord = Phase1UiCopy.text("PULSE_CUTS", state.languageCode)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_job_pulse_bar"),
        shape = RoundedCornerShape(10.dp),
        color = MastermindColors.InputBg,
        border = BorderStroke(1.dp, MastermindColors.Line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(onClick = onOpenBasket),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📌 ${state.jobName.ifBlank { "My project" }}: $delivered/${items.size} $deliveredWord",
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (cutsTotal > 0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MastermindColors.Accent2.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MastermindColors.Accent2.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(onClick = onOpenCrewQr)
                        .testTag("pulse_crew_cuts_pill")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🪚 $cutsDone/$cutsTotal $cutsWord",
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyDeckBar(
    pinnedTools: List<ToolId>,
    langCode: String,
    onJumpToTool: (ToolId) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_deck_bar"),
        shape = RoundedCornerShape(11.dp),
        color = MastermindColors.Card,
        border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = if (pinnedTools.isEmpty()) {
                    Phase1UiCopy.text("DAILY_DECK_EMPTY", langCode)
                } else {
                    "${Phase1UiCopy.text("DAILY_DECK_TITLE", langCode)} (${pinnedTools.size})"
                },
                color = MastermindColors.Accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.5.sp,
                letterSpacing = 0.6.sp
            )
            if (pinnedTools.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(pinnedTools, key = { it.name }) { tool ->
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = MastermindColors.InputBg,
                            border = BorderStroke(1.dp, MastermindColors.Accent.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable { onJumpToTool(tool) }
                                .testTag("daily_deck_chip_${tool.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "★ ${Localization.toolTitle(tool, langCode)}",
                                    color = MastermindColors.Ink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
