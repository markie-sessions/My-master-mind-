package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudCrewSyncManager
import com.example.data.FieldInspectUiState
import com.example.data.JobsiteAiAssistants
import com.example.data.MastermindRepository
import com.example.data.MaterialPhotoAiMatcher
import com.example.data.PhotoScanMode
import com.example.data.ProBillingManager
import com.example.data.ReceiptScanUiState
import com.example.data.SnapScanUiState
import com.example.model.AcademyProgress
import com.example.model.BasketItem
import com.example.model.BuildHousePlanState
import com.example.model.ChangeOrderRecord
import com.example.model.ChecklistItemState
import com.example.model.CompanyProfile
import com.example.model.CrewCutSheet
import com.example.model.CrewQrCodec
import com.example.model.CrewTimeLog
import com.example.model.CutItem
import com.example.model.InviteQrMode
import com.example.model.JobExpense
import com.example.model.JobPhotoEntry
import com.example.model.JobTimerEntry
import com.example.model.JobsiteChecklists
import com.example.model.Localization
import com.example.model.MaterialEstimator
import com.example.model.PriceBook
import com.example.model.ProOfferPlan
import com.example.model.ProgressInvoice
import com.example.model.PunchSignOffRecord
import com.example.model.SafetySignOff
import com.example.model.SavedProject
import com.example.model.ToolCutBuilder
import com.example.model.ToolId
import com.example.model.TradeCategory
import com.example.model.UserRole
import com.example.model.WorkspaceTab
import com.example.model.nextBasketDeliveryStatus
import com.example.ui.calculators.CloudSyncUiState
import com.example.ui.calculators.JobPhotoStorage
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MastermindUiState(
    val activeTab: WorkspaceTab = WorkspaceTab.BUILD,
    val activeRole: UserRole = UserRole.BUILDER,
    val showAllTradesInBuild: Boolean = false,
    val activePlanTool: ToolId = ToolId.BLUEPRINT_HOUSE,
    val activeJobHubSection: Int = 0,
    val settingsSheetOpen: Boolean = false,
    val activeTrade: TradeCategory = TradeCategory.CONCRETE,
    val tradeMenuOpen: Boolean = false,
    val expandedTools: Set<ToolId> = setOf(ToolId.CONCRETE_SLAB, ToolId.WORKFORCE_LAB),
    val searchQuery: String = "",
    val languageCode: String = "en",
    val savedProjects: List<SavedProject> = listOf(SavedProject(1L, "My project")),
    val activeProjectId: Long = 1L,
    val priceBook: PriceBook = PriceBook(),
    val cutSheets: List<CrewCutSheet> = emptyList(),
    val activeCutSheetId: Long? = null,
    val scannerOpen: Boolean = false,
    val zoomedQrSheet: CrewCutSheet? = null,
    val qrStatusBanner: String? = null,
    val keepScreenAwake: Boolean = false,
    val isProUnlocked: Boolean = false,
    val proPlanLabel: String = "",
    val companyProfile: CompanyProfile = CompanyProfile(),
    val proUpgradeOpen: Boolean = false,
    val proPlans: List<ProOfferPlan> = emptyList(),
    val billingReady: Boolean = false,
    val billingStatusMessage: String? = null,
    val checklistItems: List<ChecklistItemState> = emptyList(),
    val snapScannerOpen: Boolean = false,
    val snapScanState: SnapScanUiState = SnapScanUiState.Idle,
    val snapAutoCheckHighConfidence: Boolean = true,
    val lastSnapAutoCheckedIds: List<Long> = emptyList(),
    val voiceBasketBusy: Boolean = false,
    val voiceBasketStatus: String? = null,
    val crewTranslateBusy: Boolean = false,
    val crewTranslateError: String? = null,
    val cloudSync: CloudSyncUiState = CloudSyncUiState(),
    val pinnedTools: List<ToolId> = emptyList(),
    val academyProgress: AcademyProgress = AcademyProgress(),
    val quickTapeMathOpen: Boolean = false,
    val inviteQrMode: InviteQrMode? = null,
    val buildHouseState: BuildHousePlanState = BuildHousePlanState(),
    val receiptScanState: ReceiptScanUiState = ReceiptScanUiState.Idle,
    val fieldInspectState: FieldInspectUiState = FieldInspectUiState.Idle
) {
    val isSpanish: Boolean
        get() = languageCode == "es"
    val activeProject: SavedProject
        get() = savedProjects.firstOrNull { it.id == activeProjectId } ?: savedProjects.first()

    val jobName: String
        get() = activeProject.name

    val basketItems: List<BasketItem>
        get() = activeProject.items

    val effectiveBuildHouseState: BuildHousePlanState
        get() = activeProject.housePlan ?: buildHouseState
}

class MastermindViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = MastermindRepository(application.applicationContext)
    private val cloudSyncManager = CloudCrewSyncManager(application.applicationContext)

    private val billingManager = ProBillingManager(application.applicationContext) { unlocked, label ->
        viewModelScope.launch {
            repo.saveProEntitlement(unlocked, label)
        }
    }

    private var cloudObserverJob: Job? = null

    private val _showAllTradesInBuild = MutableStateFlow(false)
    private val _activePlanTool = MutableStateFlow(ToolId.BLUEPRINT_HOUSE)
    private val _activeJobHubSection = MutableStateFlow(0)
    private val _settingsSheetOpen = MutableStateFlow(false)
    private val _activeTrade = MutableStateFlow(TradeCategory.CONCRETE)
    private val _tradeMenuOpen = MutableStateFlow(false)
    private val _expandedTools = MutableStateFlow(setOf(ToolId.CONCRETE_SLAB, ToolId.WORKFORCE_LAB))
    private val _searchQuery = MutableStateFlow("")
    private val _scannerOpen = MutableStateFlow(false)
    private val _zoomedQrSheet = MutableStateFlow<CrewCutSheet?>(null)
    private val _qrStatusBanner = MutableStateFlow<String?>(null)
    private val _keepScreenAwake = MutableStateFlow(false)
    private val _proUpgradeOpen = MutableStateFlow(false)
    private val _snapScannerOpen = MutableStateFlow(false)
    private val _snapScanState = MutableStateFlow<SnapScanUiState>(SnapScanUiState.Idle)
    private val _snapAutoCheckHighConfidence = MutableStateFlow(true)
    private val _lastSnapAutoCheckedIds = MutableStateFlow<List<Long>>(emptyList())
    private val _voiceBasketBusy = MutableStateFlow(false)
    private val _voiceBasketStatus = MutableStateFlow<String?>(null)
    private val _crewTranslateBusy = MutableStateFlow(false)
    private val _crewTranslateError = MutableStateFlow<String?>(null)
    private val _cloudSyncState = MutableStateFlow(CloudSyncUiState())
    private val _quickTapeMathOpen = MutableStateFlow(false)
    private val _inviteQrMode = MutableStateFlow<InviteQrMode?>(null)
    private val _receiptScanState = MutableStateFlow<ReceiptScanUiState>(ReceiptScanUiState.Idle)
    private val _fieldInspectState = MutableStateFlow<FieldInspectUiState>(FieldInspectUiState.Idle)
    private val photoAiMatcher by lazy { MaterialPhotoAiMatcher() }
    private val jobsiteAi by lazy { JobsiteAiAssistants() }

    init {
        billingManager.startConnection()
        observeCloudAuth()
    }

    override fun onCleared() {
        super.onCleared()
        cloudObserverJob?.cancel()
        billingManager.destroy()
    }

    private data class RepoSnapshot(
        val languageCode: String,
        val savedProjects: List<SavedProject>,
        val activeProjectId: Long,
        val priceBook: PriceBook,
        val cutSheets: List<CrewCutSheet>,
        val activeCutSheetId: Long?,
        val isProUnlocked: Boolean,
        val proPlanLabel: String,
        val companyProfile: CompanyProfile,
        val checklistItems: List<ChecklistItemState>
    )

    private val repoSnapshotPartA = combine(
        repo.languageCodeFlow,
        repo.savedProjectsFlow,
        repo.activeProjectIdFlow,
        repo.priceBookFlow,
        repo.cutSheetsFlow
    ) { arr -> arr }

    private val repoSnapshotPartB = combine(
        repo.activeCutSheetIdFlow,
        repo.proUnlockedFlow,
        repo.proPlanLabelFlow,
        repo.companyProfileFlow,
        repo.checklistItemsFlow
    ) { arr -> arr }

    private val repoSnapshotFlow = combine(repoSnapshotPartA, repoSnapshotPartB) { a, b ->
        @Suppress("UNCHECKED_CAST")
        RepoSnapshot(
            languageCode = a[0] as String,
            savedProjects = a[1] as List<SavedProject>,
            activeProjectId = a[2] as Long,
            priceBook = a[3] as PriceBook,
            cutSheets = a[4] as List<CrewCutSheet>,
            activeCutSheetId = b[0] as Long?,
            isProUnlocked = b[1] as Boolean,
            proPlanLabel = b[2] as String,
            companyProfile = b[3] as CompanyProfile,
            checklistItems = b[4] as List<ChecklistItemState>
        )
    }

    private data class UiControlsSnapshot(
        val activeTrade: TradeCategory,
        val tradeMenuOpen: Boolean,
        val expandedTools: Set<ToolId>,
        val searchQuery: String,
        val scannerOpen: Boolean,
        val zoomedQrSheet: CrewCutSheet?,
        val qrStatusBanner: String?,
        val keepScreenAwake: Boolean,
        val proUpgradeOpen: Boolean,
        val proPlans: List<ProOfferPlan>,
        val billingReady: Boolean,
        val billingStatusMessage: String?
    )

    private val uiControlsPartA = combine(
        _activeTrade,
        _tradeMenuOpen,
        _expandedTools,
        _searchQuery,
        _scannerOpen,
        _zoomedQrSheet
    ) { arr -> arr }

    private val uiControlsPartB = combine(
        _qrStatusBanner,
        _keepScreenAwake,
        _proUpgradeOpen,
        billingManager.plans,
        billingManager.billingReady,
        billingManager.statusMessage
    ) { arr -> arr }

    private data class SnapControlsSnapshot(
        val snapScannerOpen: Boolean,
        val snapScanState: SnapScanUiState,
        val snapAutoCheckHighConfidence: Boolean,
        val lastSnapAutoCheckedIds: List<Long>,
        val voiceBasketBusy: Boolean,
        val voiceBasketStatus: String?,
        val crewTranslateBusy: Boolean,
        val crewTranslateError: String?
    )

    private val snapControlsPartA = combine(
        _snapScannerOpen,
        _snapScanState,
        _snapAutoCheckHighConfidence,
        _lastSnapAutoCheckedIds
    ) { open, scanState, autoCheck, lastAutoIds ->
        listOf<Any?>(open, scanState, autoCheck, lastAutoIds)
    }

    private val snapControlsPartB = combine(
        _voiceBasketBusy,
        _voiceBasketStatus,
        _crewTranslateBusy,
        _crewTranslateError
    ) { vBusy, vStatus, tBusy, tErr ->
        listOf<Any?>(vBusy, vStatus, tBusy, tErr)
    }

    private val snapControlsFlow = combine(snapControlsPartA, snapControlsPartB) { a, b ->
        @Suppress("UNCHECKED_CAST")
        SnapControlsSnapshot(
            snapScannerOpen = a[0] as Boolean,
            snapScanState = a[1] as SnapScanUiState,
            snapAutoCheckHighConfidence = a[2] as Boolean,
            lastSnapAutoCheckedIds = a[3] as List<Long>,
            voiceBasketBusy = b[0] as Boolean,
            voiceBasketStatus = b[1] as String?,
            crewTranslateBusy = b[2] as Boolean,
            crewTranslateError = b[3] as String?
        )
    }

    private val uiControlsFlow = combine(uiControlsPartA, uiControlsPartB) { a, b ->
        @Suppress("UNCHECKED_CAST")
        UiControlsSnapshot(
            activeTrade = a[0] as TradeCategory,
            tradeMenuOpen = a[1] as Boolean,
            expandedTools = a[2] as Set<ToolId>,
            searchQuery = a[3] as String,
            scannerOpen = a[4] as Boolean,
            zoomedQrSheet = a[5] as CrewCutSheet?,
            qrStatusBanner = b[0] as String?,
            keepScreenAwake = b[1] as Boolean,
            proUpgradeOpen = b[2] as Boolean,
            proPlans = b[3] as List<ProOfferPlan>,
            billingReady = b[4] as Boolean,
            billingStatusMessage = b[5] as String?
        )
    }

    private data class WorkspaceSnapshot(
        val activeTab: WorkspaceTab,
        val activeRole: UserRole,
        val showAllTradesInBuild: Boolean,
        val activePlanTool: ToolId,
        val activeJobHubSection: Int,
        val settingsSheetOpen: Boolean,
        val cloudSync: CloudSyncUiState,
        val pinnedTools: List<ToolId>,
        val academyProgress: AcademyProgress,
        val quickTapeMathOpen: Boolean,
        val inviteQrMode: InviteQrMode?,
        val buildHouseState: BuildHousePlanState
    )

    private val workspacePartA = combine(
        repo.workspaceTabFlow,
        repo.userRoleFlow,
        _showAllTradesInBuild,
        _activePlanTool,
        _quickTapeMathOpen
    ) { tabId, roleId, showAll, planTool, tapeOpen ->
        val tab = WorkspaceTab.entries.firstOrNull { it.id == tabId } ?: WorkspaceTab.BUILD
        val role = UserRole.entries.firstOrNull { it.id == roleId } ?: UserRole.BUILDER
        listOf<Any>(tab, role, showAll, planTool, tapeOpen)
    }

    private val workspacePartB = combine(
        _activeJobHubSection,
        _settingsSheetOpen,
        _cloudSyncState,
        repo.pinnedToolsFlow,
        repo.academyProgressFlow
    ) { jobHubSection, settingsOpen, cloud, pinnedNames, academyProg ->
        val pinned = pinnedNames.mapNotNull { name -> ToolId.entries.firstOrNull { it.name == name } }
        listOf<Any>(jobHubSection, settingsOpen, cloud, pinned, academyProg)
    }

    private val workspaceFlow = combine(
        workspacePartA,
        workspacePartB,
        _inviteQrMode,
        repo.buildHouseStateFlow
    ) { partA, partB, inviteMode, buildHouse ->
        @Suppress("UNCHECKED_CAST")
        WorkspaceSnapshot(
            activeTab = partA[0] as WorkspaceTab,
            activeRole = partA[1] as UserRole,
            showAllTradesInBuild = partA[2] as Boolean,
            activePlanTool = partA[3] as ToolId,
            quickTapeMathOpen = partA[4] as Boolean,
            activeJobHubSection = partB[0] as Int,
            settingsSheetOpen = partB[1] as Boolean,
            cloudSync = partB[2] as CloudSyncUiState,
            pinnedTools = partB[3] as List<ToolId>,
            academyProgress = partB[4] as AcademyProgress,
            inviteQrMode = inviteMode,
            buildHouseState = buildHouse
        )
    }

    private val fieldProAiFlow = combine(_receiptScanState, _fieldInspectState) { receipt, inspect ->
        receipt to inspect
    }

    val uiState: StateFlow<MastermindUiState> = combine(
        uiControlsFlow,
        repoSnapshotFlow,
        snapControlsFlow,
        workspaceFlow,
        fieldProAiFlow
    ) { ui, rp, snap, ws, fieldAi ->
        MastermindUiState(
            activeTab = ws.activeTab,
            activeRole = ws.activeRole,
            showAllTradesInBuild = ws.showAllTradesInBuild,
            activePlanTool = ws.activePlanTool,
            activeJobHubSection = ws.activeJobHubSection,
            settingsSheetOpen = ws.settingsSheetOpen,
            activeTrade = ui.activeTrade,
            tradeMenuOpen = ui.tradeMenuOpen,
            expandedTools = ui.expandedTools,
            searchQuery = ui.searchQuery,
            languageCode = rp.languageCode,
            savedProjects = rp.savedProjects,
            activeProjectId = rp.activeProjectId,
            priceBook = rp.priceBook,
            cutSheets = rp.cutSheets,
            activeCutSheetId = rp.activeCutSheetId,
            scannerOpen = ui.scannerOpen,
            zoomedQrSheet = ui.zoomedQrSheet,
            qrStatusBanner = ui.qrStatusBanner,
            keepScreenAwake = ui.keepScreenAwake,
            isProUnlocked = rp.isProUnlocked,
            proPlanLabel = rp.proPlanLabel,
            companyProfile = rp.companyProfile,
            proUpgradeOpen = ui.proUpgradeOpen,
            proPlans = ui.proPlans,
            billingReady = ui.billingReady,
            billingStatusMessage = ui.billingStatusMessage,
            checklistItems = rp.savedProjects
                .firstOrNull { it.id == rp.activeProjectId }
                ?.checklistItems
                ?.takeIf { it.isNotEmpty() }
                ?: rp.checklistItems.ifEmpty { JobsiteChecklists.defaultItems() },
            snapScannerOpen = snap.snapScannerOpen,
            snapScanState = snap.snapScanState,
            snapAutoCheckHighConfidence = snap.snapAutoCheckHighConfidence,
            lastSnapAutoCheckedIds = snap.lastSnapAutoCheckedIds,
            voiceBasketBusy = snap.voiceBasketBusy,
            voiceBasketStatus = snap.voiceBasketStatus,
            crewTranslateBusy = snap.crewTranslateBusy,
            crewTranslateError = snap.crewTranslateError,
            cloudSync = ws.cloudSync,
            pinnedTools = ws.pinnedTools,
            academyProgress = ws.academyProgress,
            quickTapeMathOpen = ws.quickTapeMathOpen,
            inviteQrMode = ws.inviteQrMode,
            buildHouseState = ws.buildHouseState,
            receiptScanState = fieldAi.first,
            fieldInspectState = fieldAi.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MastermindUiState()
    )

    fun setWorkspaceTab(tab: WorkspaceTab) {
        viewModelScope.launch {
            repo.saveWorkspaceTab(tab.id)
        }
        if (tab == WorkspaceTab.ACADEMY && ToolId.WORKFORCE_LAB !in _expandedTools.value) {
            _expandedTools.value = _expandedTools.value + ToolId.WORKFORCE_LAB
        }
    }

    fun setUserRole(role: UserRole) {
        viewModelScope.launch {
            repo.saveUserRole(role.id)
            when (role) {
                UserRole.SCHOOL -> {
                    repo.saveWorkspaceTab(WorkspaceTab.ACADEMY.id)
                    _expandedTools.value = _expandedTools.value + ToolId.WORKFORCE_LAB
                }
                UserRole.HOMEOWNER -> {
                    if (_activeTrade.value !in role.curatedTrades()) {
                        selectTrade(TradeCategory.QUOTE_CHECK)
                    }
                    if (uiState.value.activeTab == WorkspaceTab.ACADEMY) {
                        repo.saveWorkspaceTab(WorkspaceTab.BUILD.id)
                    }
                }
                UserRole.BUILDER -> {
                    if (_activeTrade.value !in role.curatedTrades()) {
                        selectTrade(TradeCategory.FRAMING)
                    }
                }
            }
        }
        _showAllTradesInBuild.value = false
    }

    fun toggleShowAllTradesInBuild() {
        _showAllTradesInBuild.value = !_showAllTradesInBuild.value
    }

    fun selectPlanTool(planTool: ToolId) {
        _activePlanTool.value = planTool
        _expandedTools.value = _expandedTools.value + planTool
    }

    fun selectJobHubSection(sectionIdx: Int) {
        _activeJobHubSection.value = sectionIdx.coerceIn(0, 4)
        val expandSet = when (sectionIdx) {
            0 -> setOf(ToolId.PROJECT_BASKET, ToolId.PRICE_BOOK, ToolId.MID_JOB_SHORT)
            1 -> setOf(ToolId.CREW_QR)
            2 -> setOf(ToolId.LABOR_BID, ToolId.JOB_EXPENSES, ToolId.SHORT_LOAD_PACK, ToolId.PERMIT_FROST_811)
            3 -> setOf(ToolId.JOBSITE_CHECKLIST, ToolId.JOB_PHOTO_LOG)
            else -> emptySet()
        }
        _expandedTools.value = _expandedTools.value + expandSet
    }

    fun openSettingsSheet() {
        _settingsSheetOpen.value = true
    }

    fun closeSettingsSheet() {
        _settingsSheetOpen.value = false
    }

    fun selectTrade(trade: TradeCategory) {
        _activeTrade.value = trade
        _tradeMenuOpen.value = false
        if (trade != TradeCategory.ALL) {
            val firstInTrade = ToolId.entries.firstOrNull { it.trade == trade }
            if (firstInTrade != null && firstInTrade !in _expandedTools.value) {
                _expandedTools.value = _expandedTools.value + firstInTrade
            }
        }
    }

    fun toggleTradeMenu() {
        _tradeMenuOpen.value = !_tradeMenuOpen.value
    }

    fun closeTradeMenu() {
        _tradeMenuOpen.value = false
    }

    fun toggleToolExpanded(tool: ToolId) {
        val current = _expandedTools.value
        _expandedTools.value = if (tool in current) current - tool else current + tool
    }

    fun toggleAllToolsInTrade(trade: TradeCategory) {
        val toolsInScope = if (trade == TradeCategory.ALL) {
            ToolId.entries
        } else {
            ToolId.entries.filter { it.trade == trade }
        }
        val current = _expandedTools.value
        val anyClosed = toolsInScope.any { it !in current }
        _expandedTools.value = if (anyClosed) {
            current + toolsInScope
        } else {
            current - toolsInScope.toSet()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearchAndReset() {
        _searchQuery.value = ""
        _activeTrade.value = TradeCategory.CONCRETE
        _expandedTools.value = setOf(ToolId.CONCRETE_SLAB, ToolId.WORKFORCE_LAB)
        _tradeMenuOpen.value = false
    }

    fun jumpToTool(tool: ToolId) {
        _expandedTools.value = _expandedTools.value + tool
        _searchQuery.value = ""
        _tradeMenuOpen.value = false
        val targetTab = when (tool) {
            ToolId.BUILD_A_HOUSE,
            ToolId.BLUEPRINT_HOUSE,
            ToolId.BLUEPRINT_POLE_BARN,
            ToolId.BLUEPRINT_LANDSCAPING,
            ToolId.KITCHEN_CUPBOARD_INSTALL -> {
                _activePlanTool.value = tool
                WorkspaceTab.PLANS
            }
            ToolId.PROJECT_BASKET,
            ToolId.PRICE_BOOK,
            ToolId.MID_JOB_SHORT -> {
                _activeJobHubSection.value = 0
                WorkspaceTab.JOB_HUB
            }
            ToolId.CREW_QR -> {
                _activeJobHubSection.value = 1
                WorkspaceTab.JOB_HUB
            }
            ToolId.LABOR_BID,
            ToolId.JOB_EXPENSES,
            ToolId.SHORT_LOAD_PACK,
            ToolId.PERMIT_FROST_811 -> {
                _activeJobHubSection.value = 2
                WorkspaceTab.JOB_HUB
            }
            ToolId.JOBSITE_CHECKLIST,
            ToolId.JOB_PHOTO_LOG -> {
                _activeJobHubSection.value = 3
                WorkspaceTab.JOB_HUB
            }
            ToolId.WORKFORCE_LAB,
            ToolId.DIGITAL_LEVEL_PITCH,
            ToolId.TAPE_MATH_SPACER,
            ToolId.UNIT_CONVERTER,
            ToolId.FIELD_REFERENCE -> WorkspaceTab.ACADEMY
            else -> {
                _activeTrade.value = tool.trade
                WorkspaceTab.BUILD
            }
        }
        viewModelScope.launch {
            repo.saveWorkspaceTab(targetTab.id)
        }
    }

    fun syncDesignTakeoffToProject(
        sourceTitle: String,
        lines: List<Pair<String, String>>,
        cutSheet: CrewCutSheet?
    ) {
        val current = uiState.value
        val activeProj = current.activeProject
        val activeId = activeProj.id
        val prefix = "$sourceTitle — "
        val baseTime = System.currentTimeMillis()
        val newItems = lines.mapIndexed { idx, (label, detail) ->
            val fullTitle = "$prefix$label"
            val estCost = MaterialEstimator.estimateCost(fullTitle, detail, current.priceBook)
            BasketItem(
                id = baseTime + idx * 10L + (0..9).random(),
                title = fullTitle,
                text = detail,
                costText = estCost
            )
        }
        val filteredExisting = activeProj.items.filterNot { it.title.startsWith(prefix) }
        val updatedProjects = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(items = filteredExisting + newItems) else proj
        }

        val updatedSheets = if (cutSheet != null) {
            val remaining = current.cutSheets.filterNot { it.sourceTool == cutSheet.sourceTool }
            listOf(cutSheet) + remaining
        } else {
            current.cutSheets
        }
        val nextSheetId = cutSheet?.id ?: current.activeCutSheetId

        viewModelScope.launch {
            repo.saveProjects(updatedProjects, activeId)
            if (cutSheet != null) {
                repo.saveCutSheets(updatedSheets, nextSheetId)
            }
        }
        _qrStatusBanner.value = buildString {
            append("✅ Synced ${newItems.size} takeoff lines from $sourceTitle into \"${activeProj.name}\"")
            if (cutSheet != null) append(" + Crew QR Cut Sheet!")
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            repo.saveLanguage(code)
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val current = uiState.value.languageCode
            val next = if (current == "es") "en" else "es"
            repo.saveLanguage(next)
        }
    }

    fun toggleKeepScreenAwake() {
        _keepScreenAwake.value = !_keepScreenAwake.value
    }

    /* ==================== MULTIPLE SAVED PROJECTS & BASKET ==================== */

    private fun updateActiveProjectItems(transform: (List<BasketItem>) -> List<BasketItem>) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(items = transform(proj.items)) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun addToBasket(title: String, answerPlain: String) {
        val current = uiState.value
        val estCost = MaterialEstimator.estimateCost(title, answerPlain, current.priceBook)
        val newItem = BasketItem(
            id = System.currentTimeMillis() + (0..999).random(),
            title = title,
            text = answerPlain,
            costText = estCost
        )
        updateActiveProjectItems { it + newItem }
    }

    fun removeBasketItem(id: Long) {
        updateActiveProjectItems { items -> items.filterNot { it.id == id } }
    }

    fun updateBasketItemCost(id: Long, costText: String) {
        updateActiveProjectItems { items ->
            items.map { if (it.id == id) it.copy(costText = costText) else it }
        }
    }

    fun clearBasket() {
        updateActiveProjectItems { emptyList() }
    }

    fun toggleBasketItemChecked(id: Long) {
        updateActiveProjectItems { items ->
            items.map {
                if (it.id == id) {
                    val nextChecked = !it.checked
                    it.copy(
                        checked = nextChecked,
                        deliveryStatus = if (nextChecked) "delivered" else "needed"
                    )
                } else it
            }
        }
    }

    fun cycleBasketItemDelivery(id: Long) {
        updateActiveProjectItems { items ->
            items.map { item ->
                if (item.id == id) {
                    val nextStatus = nextBasketDeliveryStatus(item.effectiveDeliveryStatus())
                    item.copy(
                        deliveryStatus = nextStatus,
                        checked = nextStatus == "delivered"
                    )
                } else item
            }
        }
    }

    fun setBasketItemDelivery(id: Long, status: String) {
        val normalized = when (status.lowercase(Locale.US)) {
            "ordered" -> "ordered"
            "delivered" -> "delivered"
            else -> "needed"
        }
        updateActiveProjectItems { items ->
            items.map { item ->
                if (item.id == id) {
                    item.copy(
                        deliveryStatus = normalized,
                        checked = normalized == "delivered"
                    )
                } else item
            }
        }
    }

    fun updateBasketItemDeliveryDetails(id: Long, vendor: String, etaLabel: String, note: String) {
        updateActiveProjectItems { items ->
            items.map { item ->
                if (item.id == id) {
                    item.copy(
                        vendor = vendor.trim(),
                        etaLabel = etaLabel.trim(),
                        deliveryNote = note.trim()
                    )
                } else item
            }
        }
    }

    fun resetBasketCartChecks() {
        updateActiveProjectItems { items ->
            items.map { it.copy(checked = false, deliveryStatus = "needed") }
        }
    }

    fun togglePinTool(tool: ToolId) {
        val current = uiState.value.pinnedTools
        val updated = if (tool in current) {
            current.filterNot { it == tool }
        } else {
            (listOf(tool) + current).take(12)
        }
        viewModelScope.launch {
            repo.savePinnedTools(updated.map { it.name })
        }
    }

    fun openQuickTapeMath() {
        _quickTapeMathOpen.value = true
    }

    fun closeQuickTapeMath() {
        _quickTapeMathOpen.value = false
    }

    fun openInviteQr(mode: InviteQrMode = InviteQrMode.GENERAL) {
        _inviteQrMode.value = mode
    }

    fun openCrewInviteQr() {
        _inviteQrMode.value = InviteQrMode.CREW
    }

    fun openClassInviteQr() {
        _inviteQrMode.value = InviteQrMode.CLASS
    }

    fun closeInviteQr() {
        _inviteQrMode.value = null
    }

    fun recordQuizAnswer(questionIndex: Int, isCorrect: Boolean) {
        val cur = uiState.value.academyProgress
        val next = cur.recordQuizAttempt(questionIndex, isCorrect)
        viewModelScope.launch {
            repo.saveAcademyProgress(next)
        }
    }

    fun markXyChallengeSolved(challengeIdx: Int) {
        val cur = uiState.value.academyProgress
        if (challengeIdx in cur.solvedChallenges) return
        val next = cur.copy(solvedChallenges = (cur.solvedChallenges + challengeIdx).distinct().sorted())
        viewModelScope.launch {
            repo.saveAcademyProgress(next)
        }
    }

    fun markCodeDrillSolved(drillIdx: Int) {
        val cur = uiState.value.academyProgress
        if (drillIdx in cur.solvedDrills) return
        val next = cur.copy(solvedDrills = (cur.solvedDrills + drillIdx).distinct().sorted())
        viewModelScope.launch {
            repo.saveAcademyProgress(next)
        }
    }

    fun updateAcademyStudentName(name: String) {
        val cur = uiState.value.academyProgress
        if (cur.studentName == name) return
        viewModelScope.launch {
            repo.saveAcademyProgress(cur.copy(studentName = name))
        }
    }

    fun updateAcademyCourseInfo(courseName: String, instructorName: String) {
        val cur = uiState.value.academyProgress
        if (cur.courseName == courseName && cur.instructorName == instructorName) return
        viewModelScope.launch {
            repo.saveAcademyProgress(cur.copy(courseName = courseName, instructorName = instructorName))
        }
    }

    fun addAcademyRosterRow(row: String) {
        val cur = uiState.value.academyProgress
        viewModelScope.launch {
            repo.saveAcademyProgress(cur.copy(rosterRows = cur.rosterRows + row))
        }
    }

    fun removeAcademyRosterRow(index: Int) {
        val cur = uiState.value.academyProgress
        if (index !in cur.rosterRows.indices) return
        viewModelScope.launch {
            repo.saveAcademyProgress(cur.copy(rosterRows = cur.rosterRows.filterIndexed { i, _ -> i != index }))
        }
    }

    fun updateAcademyCustomLab(title: String, scenario: String, problemsEncoded: String) {
        val cur = uiState.value.academyProgress
        if (cur.customLabTitle == title &&
            cur.customLabScenario == scenario &&
            cur.customLabProblemsEncoded == problemsEncoded
        ) return
        viewModelScope.launch {
            repo.saveAcademyProgress(
                cur.copy(
                    customLabTitle = title,
                    customLabScenario = scenario,
                    customLabProblemsEncoded = problemsEncoded
                )
            )
        }
    }

    fun resetAcademyProgress() {
        val cur = uiState.value.academyProgress
        val cleared = cur.copy(
            quizCorrect = 0,
            quizTotal = 0,
            uniqueQuizCorrect = emptyList(),
            firstAttemptResults = emptyMap(),
            solvedChallenges = emptyList(),
            solvedDrills = emptyList()
        )
        viewModelScope.launch {
            repo.saveAcademyProgress(cleared)
        }
    }

    fun updateBuildHouseState(transform: (BuildHousePlanState) -> BuildHousePlanState) {
        val current = uiState.value
        val activeProj = current.activeProject
        val baseHouse = activeProj.housePlan ?: current.buildHouseState
        val next = transform(baseHouse)
        val updatedProjects = current.savedProjects.map { proj ->
            if (proj.id == activeProj.id) proj.copy(housePlan = next) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updatedProjects, activeProj.id)
            if (activeProj.id == current.savedProjects.firstOrNull()?.id) {
                repo.saveBuildHouseState(next)
            }
        }
    }

    fun selectHousePhase(phaseIdx: Int) {
        updateBuildHouseState { it.copy(currentPhaseIdx = phaseIdx.coerceIn(0, 6)) }
    }

    fun toggleHousePhaseDone(phaseIdx: Int) {
        updateBuildHouseState { st ->
            val current = st.phaseCompleted[phaseIdx] == true
            val updatedMap = st.phaseCompleted.toMutableMap().apply { put(phaseIdx, !current) }
            st.copy(phaseCompleted = updatedMap)
        }
    }

    fun setHousePhaseBudgetOverride(phaseIdx: Int, amountText: String) {
        val cleaned = amountText.filter { it.isDigit() || it == '.' }
        updateBuildHouseState { st ->
            val updatedMap = st.phaseBudgetOverrides.toMutableMap().apply {
                if (cleaned.isBlank()) remove(phaseIdx) else put(phaseIdx, cleaned)
            }
            st.copy(phaseBudgetOverrides = updatedMap)
        }
    }

    fun setHousePhaseNote(phaseIdx: Int, note: String) {
        updateBuildHouseState { st ->
            val updatedMap = st.phaseNotes.toMutableMap().apply {
                if (note.isBlank()) remove(phaseIdx) else put(phaseIdx, note)
            }
            st.copy(phaseNotes = updatedMap)
        }
    }

    fun toggleHousePermitCheck(checkId: String) {
        updateBuildHouseState { st ->
            val list = st.permitChecksDone
            val updated = if (checkId in list) list.filterNot { it == checkId } else list + checkId
            st.copy(permitChecksDone = updated)
        }
    }

    fun addJobExpense(vendor: String, category: String, amount: Double) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val dateStr = SimpleDateFormat("MMM d", Locale.US).format(Date())
        val expense = JobExpense(
            id = System.currentTimeMillis() + (0..999).random(),
            vendor = vendor.trim().ifBlank { category },
            category = category,
            amount = amount,
            dateLabel = dateStr
        )
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(expenses = listOf(expense) + proj.expenses) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun deleteJobExpense(expenseId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(expenses = proj.expenses.filterNot { it.id == expenseId }) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun clearReceiptScanState() {
        _receiptScanState.value = ReceiptScanUiState.Idle
    }

    fun scanReceiptPhoto(bitmap: Bitmap) {
        if (_receiptScanState.value is ReceiptScanUiState.Scanning) return
        viewModelScope.launch {
            _receiptScanState.value = ReceiptScanUiState.Scanning
            try {
                val call = jobsiteAi.analyzeReceiptPhoto(bitmap)
                val parsed = call.data
                var createdId: Long? = null
                if (parsed.amount > 0.0) {
                    val current = uiState.value
                    val activeId = current.activeProject.id
                    val dateStr = parsed.dateLabel.takeIf {
                        it.isNotBlank() && !it.equals("Unknown", ignoreCase = true)
                    } ?: SimpleDateFormat("MMM d", Locale.US).format(Date())
                    val newId = System.currentTimeMillis() + (0..999).random()
                    val modelSuffix = if (call.usedFallback) " · via ${call.modelUsed} fallback" else " · via ${call.modelUsed}"
                    val labelVendor = buildString {
                        append(parsed.vendor)
                        if (parsed.note.isNotBlank()) {
                            append(" (${parsed.note.take(40)})")
                        }
                    }
                    val expense = JobExpense(
                        id = newId,
                        vendor = labelVendor,
                        category = parsed.category,
                        amount = parsed.amount,
                        dateLabel = dateStr + modelSuffix
                    )
                    val updated = current.savedProjects.map { proj ->
                        if (proj.id == activeId) proj.copy(expenses = listOf(expense) + proj.expenses) else proj
                    }
                    repo.saveProjects(updated, activeId)
                    createdId = newId
                }
                _receiptScanState.value = ReceiptScanUiState.Success(parsed, createdId)
            } catch (e: TimeoutCancellationException) {
                Log.e("MastermindVM", "Receipt scan timed out", e)
                _receiptScanState.value = ReceiptScanUiState.Error("Receipt scan timed out. Try a clearer close-up.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MastermindVM", "Receipt scan failed", e)
                _receiptScanState.value = ReceiptScanUiState.Error(
                    e.localizedMessage ?: "Could not read receipt. Try brighter lighting."
                )
            }
        }
    }

    fun clearFieldInspectState() {
        _fieldInspectState.value = FieldInspectUiState.Idle
    }

    fun runAiPreInspection(bitmap: Bitmap, phaseTag: String) {
        if (_fieldInspectState.value is FieldInspectUiState.Inspecting) return
        val lang = uiState.value.languageCode
        viewModelScope.launch {
            _fieldInspectState.value = FieldInspectUiState.Inspecting
            try {
                val call = jobsiteAi.inspectFieldPhoto(bitmap, phaseTag, lang)
                val modelNote = if (call.usedFallback) {
                    " [Answered by fallback model ${call.modelUsed}]"
                } else {
                    " [Model: ${call.modelUsed}]"
                }
                val result = call.data.copy(summary = call.data.summary + modelNote)
                _fieldInspectState.value = FieldInspectUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e("MastermindVM", "AI pre-inspection timed out", e)
                _fieldInspectState.value = FieldInspectUiState.Error("Pre-inspection check timed out. Try again with steady signal.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MastermindVM", "AI pre-inspection failed", e)
                _fieldInspectState.value = FieldInspectUiState.Error(
                    e.localizedMessage ?: "Could not inspect photo."
                )
            }
        }
    }

    fun saveClientSignature(base64: String) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(clientSignatureBase64 = base64) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun addSafetySignOff(topicTitle: String, tradeTag: String, crewNames: String, notes: String) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val dateStr = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date())
        val entry = SafetySignOff(
            id = System.currentTimeMillis() + (0..999).random(),
            topicTitle = topicTitle,
            tradeTag = tradeTag,
            crewNames = crewNames.trim().ifBlank { "Site Crew" },
            dateLabel = dateStr,
            notes = notes.trim()
        )
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(safetySignOffs = listOf(entry) + proj.safetySignOffs) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun deleteSafetySignOff(signOffId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) {
                proj.copy(safetySignOffs = proj.safetySignOffs.filterNot { it.id == signOffId })
            } else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun addJobTimer(title: String, category: String, targetHours: Double, note: String) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val now = System.currentTimeMillis()
        val entry = JobTimerEntry(
            id = now + (0..999).random(),
            title = title.trim().ifBlank { category },
            category = category,
            startedAtMillis = now,
            targetHours = targetHours.coerceAtLeast(0.5),
            note = note.trim()
        )
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(timers = listOf(entry) + proj.timers) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun deleteJobTimer(timerId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) {
                proj.copy(timers = proj.timers.filterNot { it.id == timerId })
            } else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun addCrewTimeLog(crewName: String, workers: Int, hours: Double, loadedRate: Double, note: String) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val dateStr = SimpleDateFormat("MMM d", Locale.US).format(Date())
        val entry = CrewTimeLog(
            id = System.currentTimeMillis() + (0..999).random(),
            dateLabel = dateStr,
            crewName = crewName.trim().ifBlank { "Crew Shift" },
            workers = workers.coerceAtLeast(1),
            hours = hours.coerceAtLeast(0.5),
            loadedRate = loadedRate.coerceAtLeast(0.0),
            note = note.trim()
        )
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(crewLogs = listOf(entry) + proj.crewLogs) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun deleteCrewTimeLog(logId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(crewLogs = proj.crewLogs.filterNot { it.id == logId }) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun addProgressInvoice(
        title: String,
        milestoneType: String,
        amount: Double,
        dueDateLabel: String,
        notes: String
    ) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date())
        val inv = ProgressInvoice(
            id = System.currentTimeMillis() + (0..999).random(),
            title = title.trim().ifBlank { milestoneType },
            milestoneType = milestoneType,
            amount = amount.coerceAtLeast(0.0),
            paidAmount = 0.0,
            status = "unpaid",
            dueDateLabel = dueDateLabel.trim().ifBlank { "Due on receipt" },
            notes = notes.trim(),
            createdLabel = dateStr
        )
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(invoices = listOf(inv) + proj.invoices) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun cycleProgressInvoiceStatus(invoiceId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) {
                proj.copy(invoices = proj.invoices.map { inv ->
                    if (inv.id == invoiceId) {
                        when (inv.status) {
                            "unpaid" -> inv.copy(status = "partial", paidAmount = (inv.amount * 0.5))
                            "partial" -> inv.copy(status = "paid", paidAmount = inv.amount)
                            else -> inv.copy(status = "unpaid", paidAmount = 0.0)
                        }
                    } else inv
                })
            } else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun deleteProgressInvoice(invoiceId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(invoices = proj.invoices.filterNot { it.id == invoiceId }) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    /* ==================== CHANGE ORDERS (PER-JOB) ==================== */

    fun addChangeOrder(
        title: String,
        description: String,
        amount: Double,
        clientInitials: String,
        status: String = "pending",
        initialsTimestampLabel: String = ""
    ) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date())
        val cleanInitials = clientInitials.trim().uppercase(Locale.US)
        val stampStr = when {
            cleanInitials.isBlank() -> ""
            initialsTimestampLabel.isNotBlank() -> initialsTimestampLabel.trim()
            else -> SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date())
        }
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) {
                val nextNum = (proj.changeOrders.maxOfOrNull { it.number } ?: 0) + 1
                val record = ChangeOrderRecord(
                    id = System.currentTimeMillis() + (0..999).random(),
                    number = nextNum,
                    dateLabel = dateStr,
                    title = title.trim().ifBlank { "Change Order" },
                    description = description.trim(),
                    amount = amount,
                    clientInitials = cleanInitials,
                    initialsTimestampLabel = stampStr,
                    status = status
                )
                proj.copy(changeOrders = listOf(record) + proj.changeOrders)
            } else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun stampChangeOrderInitials(orderId: Long, initials: String) {
        val clean = initials.trim().uppercase(Locale.US)
        if (clean.isBlank()) return
        val current = uiState.value
        val activeId = current.activeProject.id
        val stamp = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date())
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) {
                proj.copy(changeOrders = proj.changeOrders.map { co ->
                    if (co.id == orderId) {
                        co.copy(
                            clientInitials = clean,
                            initialsTimestampLabel = stamp,
                            status = "approved"
                        )
                    } else co
                })
            } else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun cycleChangeOrderStatus(orderId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) {
                proj.copy(changeOrders = proj.changeOrders.map { co ->
                    if (co.id == orderId) {
                        val next = when (co.status.lowercase(Locale.US)) {
                            "pending" -> "approved"
                            "approved" -> "declined"
                            else -> "pending"
                        }
                        co.copy(status = next)
                    } else co
                })
            } else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun deleteChangeOrder(orderId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(changeOrders = proj.changeOrders.filterNot { it.id == orderId }) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun updateActiveProjectClientInfo(
        clientName: String,
        clientPhone: String,
        jobAddress: String,
        gateNote: String
    ) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) {
                proj.copy(
                    clientName = clientName,
                    clientPhone = clientPhone,
                    jobAddress = jobAddress,
                    gateNote = gateNote
                )
            } else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun updateActiveProjectBid(bidText: String) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(quotedBidAmount = bidText) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun updateJobName(name: String) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(name = name) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun selectProject(projectId: Long) {
        viewModelScope.launch {
            repo.setActiveProjectId(projectId)
        }
    }

    fun createNewProject(initialName: String = "") {
        val current = uiState.value
        val nextNum = current.savedProjects.size + 1
        val name = initialName.trim().ifBlank { "Job #$nextNum" }
        val newProj = SavedProject(
            id = System.currentTimeMillis(),
            name = name,
            items = emptyList(),
            housePlan = BuildHousePlanState()
        )
        viewModelScope.launch {
            repo.saveProjects(current.savedProjects + newProj, newProj.id)
        }
    }

    fun deleteProject(projectId: Long) {
        val current = uiState.value
        if (current.savedProjects.size <= 1) return
        val toDelete = current.savedProjects.firstOrNull { it.id == projectId }
        toDelete?.photoLog?.forEach { JobPhotoStorage.deleteFile(it.filePath) }
        val remaining = current.savedProjects.filterNot { it.id == projectId }
        val nextActive = if (current.activeProject.id == projectId) remaining.first().id else current.activeProject.id
        viewModelScope.launch {
            repo.saveProjects(remaining, nextActive)
        }
    }

    fun updatePriceBook(pb: PriceBook) {
        viewModelScope.launch { repo.savePriceBook(pb) }
    }

    /* ==================== CREW QR CUT SHEETS ==================== */

    fun openQrScanner() {
        _scannerOpen.value = true
    }

    fun closeQrScanner() {
        _scannerOpen.value = false
    }

    fun openZoomedQr(sheet: CrewCutSheet) {
        _zoomedQrSheet.value = sheet
    }

    fun closeZoomedQr() {
        _zoomedQrSheet.value = null
    }

    fun clearQrStatusBanner() {
        _qrStatusBanner.value = null
    }

    fun sendToolToCrewQr(title: String, answerPlain: String, noteText: String? = null) {
        val sheet = ToolCutBuilder.fromToolResult(
            toolTitle = title,
            answerPlain = answerPlain,
            noteText = noteText
        )
        saveAndFocusCutSheet(sheet, banner = "Loaded \"$title\" into Crew QR — ready for your saw crew.")
    }

    fun saveAndFocusCutSheet(sheet: CrewCutSheet, banner: String? = null) {
        val current = uiState.value.cutSheets
        val existingIdx = current.indexOfFirst { it.id == sheet.id }
        val updated = if (existingIdx >= 0) {
            current.toMutableList().apply { set(existingIdx, sheet) }
        } else {
            listOf(sheet) + current
        }
        viewModelScope.launch {
            repo.saveCutSheets(updated, sheet.id)
            repo.saveWorkspaceTab(WorkspaceTab.JOB_HUB.id)
        }
        _activeJobHubSection.value = 1
        _expandedTools.value = _expandedTools.value + ToolId.CREW_QR
        _tradeMenuOpen.value = false
        if (banner != null) {
            _qrStatusBanner.value = banner
        }
    }

    fun updateCutSheet(sheet: CrewCutSheet) {
        val current = uiState.value.cutSheets
        val existingIdx = current.indexOfFirst { it.id == sheet.id }
        val updated = if (existingIdx >= 0) {
            current.toMutableList().apply { set(existingIdx, sheet) }
        } else {
            listOf(sheet) + current
        }
        viewModelScope.launch {
            repo.saveCutSheets(updated, sheet.id)
        }
    }

    fun createBlankCutSheet() {
        val now = System.currentTimeMillis()
        val sheet = CrewCutSheet(
            id = now,
            title = uiState.value.jobName.ifBlank { "Jobsite Cut Sheet" },
            sourceTool = "Custom Cut List",
            instructions = "Check crown & square before cutting. Mark piece label on back.",
            createdAtMillis = now,
            isReceived = false,
            cuts = listOf(
                CutItem(now + 1, "Piece #1", "48\"", 1, "90° Square", "")
            )
        )
        saveAndFocusCutSheet(sheet)
    }

    fun selectCutSheet(sheetId: Long) {
        viewModelScope.launch {
            repo.setActiveCutSheetId(sheetId)
        }
    }

    fun deleteCutSheet(sheetId: Long) {
        val remaining = uiState.value.cutSheets.filterNot { it.id == sheetId }
        val nextActive = if (uiState.value.activeCutSheetId == sheetId) remaining.firstOrNull()?.id else uiState.value.activeCutSheetId
        viewModelScope.launch {
            repo.saveCutSheets(remaining, nextActive)
        }
    }

    fun toggleCutDone(sheetId: Long, cutId: Long) {
        val current = uiState.value.cutSheets
        val updated = current.map { sheet ->
            if (sheet.id == sheetId) {
                sheet.copy(cuts = sheet.cuts.map { cut ->
                    if (cut.id == cutId) cut.copy(done = !cut.done) else cut
                })
            } else sheet
        }
        viewModelScope.launch {
            repo.saveCutSheets(updated, sheetId)
        }
    }

    fun importQrPayload(rawPayload: String): Boolean {
        val parsed = CrewQrCodec.decode(rawPayload) ?: return false
        _scannerOpen.value = false
        saveAndFocusCutSheet(
            sheet = parsed,
            banner = "Received \"${parsed.title}\" (${parsed.cuts.size} cut${if (parsed.cuts.size == 1) "" else "s"}) from QR!"
        )
        return true
    }

    /* ==================== PRO UPGRADE & COMPANY LETTERHEAD ==================== */

    fun openProUpgrade() {
        billingManager.clearStatusMessage()
        _proUpgradeOpen.value = true
    }

    fun closeProUpgrade() {
        _proUpgradeOpen.value = false
        billingManager.clearStatusMessage()
    }

    fun launchProPurchase(activity: Activity?, productId: String) {
        billingManager.launchPurchase(activity, productId)
    }

    fun restoreProPurchases() {
        billingManager.restorePurchases()
    }

    fun updateCompanyProfile(profile: CompanyProfile) {
        viewModelScope.launch {
            repo.saveCompanyProfile(profile)
        }
    }

    /* ==================== INSPECTION & PUNCH-LIST SIGN-OFF (PER-JOB) ==================== */

    private fun updateActiveProjectChecklist(transform: (List<ChecklistItemState>) -> List<ChecklistItemState>) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val baseItems = current.activeProject.checklistItems.ifEmpty {
            current.checklistItems.ifEmpty { JobsiteChecklists.defaultItems() }
        }
        val nextItems = transform(baseItems)
        val updatedProjects = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(checklistItems = nextItems) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updatedProjects, activeId)
        }
    }

    fun toggleChecklistItem(itemId: String) {
        updateActiveProjectChecklist { items ->
            items.map { item -> if (item.id == itemId) item.copy(done = !item.done) else item }
        }
    }

    fun addCustomPunchItem(phase: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val newItem = ChecklistItemState(
            id = "custom_${System.currentTimeMillis()}_${(0..999).random()}",
            phase = phase,
            text = trimmed,
            done = false,
            isCustom = true
        )
        updateActiveProjectChecklist { items -> items + newItem }
    }

    fun deleteChecklistItem(itemId: String) {
        updateActiveProjectChecklist { items -> items.filterNot { it.id == itemId } }
    }

    fun resetChecklistPhase(phase: String) {
        updateActiveProjectChecklist { items ->
            items.map { item -> if (item.phase == phase) item.copy(done = false) else item }
        }
    }

    fun savePunchSignOff(phase: String, signerName: String, signatureBase64: String) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val dateStr = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date())
        val record = PunchSignOffRecord(
            phase = phase,
            signerName = signerName.trim(),
            signatureBase64 = signatureBase64,
            signedDateLabel = dateStr
        )
        val updatedProjects = current.savedProjects.map { proj ->
            if (proj.id == activeId) {
                val filtered = proj.punchSignOffs.filterNot { it.phase == phase }
                proj.copy(punchSignOffs = filtered + record)
            } else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updatedProjects, activeId)
        }
    }

    /* ==================== SNAP-TO-CHECKOFF MATERIAL SCANNER ==================== */

    fun openSnapScanner() {
        _snapScanState.value = SnapScanUiState.Idle
        _lastSnapAutoCheckedIds.value = emptyList()
        _snapScannerOpen.value = true
    }

    fun closeSnapScanner() {
        _snapScannerOpen.value = false
    }

    fun resetSnapScanState() {
        _snapScanState.value = SnapScanUiState.Idle
        _lastSnapAutoCheckedIds.value = emptyList()
    }

    fun toggleSnapAutoCheck() {
        _snapAutoCheckHighConfidence.value = !_snapAutoCheckHighConfidence.value
    }

    private fun markBasketItemsChecked(ids: Set<Long>, checked: Boolean) {
        if (ids.isEmpty()) return
        updateActiveProjectItems { items ->
            items.map { item ->
                if (item.id in ids) item.copy(checked = checked) else item
            }
        }
    }

    fun analyzeCartPhoto(bitmap: Bitmap, mode: PhotoScanMode) {
        val unchecked = uiState.value.basketItems.filter { !it.checked }
        if (unchecked.isEmpty()) {
            _snapScanState.value = SnapScanUiState.Error(
                "All items in your Lumber-Yard Cart are already checked off!"
            )
            return
        }
        viewModelScope.launch {
            _snapScanState.value = SnapScanUiState.Analyzing(mode)
            _lastSnapAutoCheckedIds.value = emptyList()
            try {
                val analysis = photoAiMatcher.analyzePhotoAgainstCart(bitmap, mode, unchecked)
                val autoCheckIds = if (_snapAutoCheckHighConfidence.value) {
                    analysis.matches.filter { it.confidence == "High" }.map { it.basketItemId }
                } else {
                    emptyList()
                }
                if (autoCheckIds.isNotEmpty()) {
                    markBasketItemsChecked(autoCheckIds.toSet(), checked = true)
                    _lastSnapAutoCheckedIds.value = autoCheckIds
                }
                val updatedMatches = analysis.matches.map { hit ->
                    if (hit.basketItemId in autoCheckIds) hit.copy(selectedForCheckoff = false) else hit
                }
                _snapScanState.value = SnapScanUiState.Success(analysis.copy(matches = updatedMatches))
            } catch (e: TimeoutCancellationException) {
                Log.e("MastermindVM", "Material photo scan timed out after fallback", e)
                _snapScanState.value = SnapScanUiState.Error(
                    "Photo analysis timed out on slow signal. Try moving closer or taking a sharper shot."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MastermindVM", "Material photo scan failed", e)
                _snapScanState.value = SnapScanUiState.Error(
                    e.localizedMessage ?: "Could not analyze photo. Check signal and try again."
                )
            }
        }
    }

    fun toggleSnapHitSelection(itemId: Long) {
        val current = _snapScanState.value as? SnapScanUiState.Success ?: return
        val updated = current.analysis.matches.map { hit ->
            if (hit.basketItemId == itemId) hit.copy(selectedForCheckoff = !hit.selectedForCheckoff) else hit
        }
        _snapScanState.value = SnapScanUiState.Success(current.analysis.copy(matches = updated))
    }

    fun applySelectedSnapMatches() {
        val current = _snapScanState.value as? SnapScanUiState.Success ?: return
        val selectedIds = current.analysis.matches
            .filter { it.selectedForCheckoff }
            .map { it.basketItemId }
            .toSet()
        if (selectedIds.isNotEmpty()) {
            markBasketItemsChecked(selectedIds, checked = true)
            val alreadyChecked = (_lastSnapAutoCheckedIds.value + selectedIds).distinct()
            _lastSnapAutoCheckedIds.value = alreadyChecked
            val remainingHits = current.analysis.matches.map { hit ->
                if (hit.basketItemId in selectedIds) hit.copy(selectedForCheckoff = false) else hit
            }
            _snapScanState.value = SnapScanUiState.Success(current.analysis.copy(matches = remainingHits))
        }
    }

    fun undoLastAutoCheckoff() {
        val ids = _lastSnapAutoCheckedIds.value.toSet()
        if (ids.isNotEmpty()) {
            markBasketItemsChecked(ids, checked = false)
            _lastSnapAutoCheckedIds.value = emptyList()
        }
    }

    /* ==================== VOICE / QUICK-ADD TO BASKET ==================== */

    fun clearVoiceBasketStatus() {
        _voiceBasketStatus.value = null
    }

    fun quickAddMaterialsFromNote(rawNote: String) {
        val note = rawNote.trim()
        if (note.isEmpty() || _voiceBasketBusy.value) return
        viewModelScope.launch {
            _voiceBasketBusy.value = true
            _voiceBasketStatus.value = null
            try {
                val call = jobsiteAi.parseSpokenOrTypedMaterials(note)
                val parsed = call.data
                if (parsed.isEmpty()) {
                    _voiceBasketStatus.value = "Could not spot any materials in that note — try naming quantities & items."
                } else {
                    val current = uiState.value
                    val baseTime = System.currentTimeMillis()
                    val newItems = parsed.mapIndexed { idx, line ->
                        val estCost = MaterialEstimator.estimateCost(line.title, line.detailLine, current.priceBook)
                        BasketItem(
                            id = baseTime + idx * 10L + (0..9).random(),
                            title = line.title,
                            text = line.detailLine,
                            costText = estCost
                        )
                    }
                    updateActiveProjectItems { it + newItems }
                    val viaLabel = if (call.usedFallback) " via fallback (${call.modelUsed})" else " via ${call.modelUsed}"
                    _voiceBasketStatus.value = "✓ Added ${newItems.size} item${if (newItems.size == 1) "" else "s"} to your cart$viaLabel!"
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("MastermindVM", "Quick-add basket parse timed out", e)
                _voiceBasketStatus.value = "Timed out parsing materials. Check signal and try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MastermindVM", "Quick-add basket parse failed", e)
                _voiceBasketStatus.value = e.localizedMessage ?: "Could not parse materials."
            } finally {
                _voiceBasketBusy.value = false
            }
        }
    }

    /* ==================== BILINGUAL CREW QR TRANSLATION ==================== */

    fun clearCrewTranslateError() {
        _crewTranslateError.value = null
    }

    fun translateActiveCutSheet(sheetId: Long, toSpanish: Boolean) {
        translateActiveCutSheet(sheetId, if (toSpanish) "es" else "en")
    }

    fun translateActiveCutSheet(sheetId: Long, targetLangCode: String) {
        val target = uiState.value.cutSheets.firstOrNull { it.id == sheetId } ?: return
        if (_crewTranslateBusy.value) return
        val langOpt = Localization.SUPPORTED_LANGUAGES.firstOrNull { it.code == targetLangCode }
        val langName = langOpt?.let { "${it.flag} ${it.nativeName}" } ?: targetLangCode.uppercase()
        viewModelScope.launch {
            _crewTranslateBusy.value = true
            _crewTranslateError.value = null
            try {
                val call = jobsiteAi.translateCrewCutSheet(target, targetLangCode)
                val translated = call.data
                updateCutSheet(translated)
                val viaLabel = if (call.usedFallback) " via fallback (${call.modelUsed})" else " via ${call.modelUsed}"
                _qrStatusBanner.value = "🌎 Translated \"${translated.title}\" to $langName$viaLabel — QR updated!"
            } catch (e: TimeoutCancellationException) {
                Log.e("MastermindVM", "Crew cut-sheet translation timed out", e)
                _crewTranslateError.value = "Translation timed out. Check signal and try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MastermindVM", "Crew cut-sheet translation failed", e)
                _crewTranslateError.value = e.localizedMessage ?: "Translation failed."
            } finally {
                _crewTranslateBusy.value = false
            }
        }
    }

    /* ==================== PRE-COVER PHOTO PROOF LOG ==================== */

    fun addJobPhotoProof(
        bitmap: Bitmap,
        phaseTag: String,
        caption: String,
        captureTimestampLabel: String? = null
    ) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val photoId = System.currentTimeMillis()
        val path = JobPhotoStorage.saveBitmap(getApplication(), bitmap, photoId) ?: return
        val hasExif = !captureTimestampLabel.isNullOrBlank()
        val savedTime = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date(photoId))
        val entry = JobPhotoEntry(
            id = photoId,
            phaseTag = phaseTag,
            caption = caption,
            timestampLabel = if (hasExif) "Captured (EXIF): $captureTimestampLabel" else "Saved/imported: $savedTime",
            filePath = path,
            timestampSource = if (hasExif) "exif_capture" else "saved"
        )
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(photoLog = listOf(entry) + proj.photoLog) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    fun deleteJobPhotoProof(photoId: Long) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val victim = current.activeProject.photoLog.firstOrNull { it.id == photoId }
        if (victim != null) JobPhotoStorage.deleteFile(victim.filePath)
        val updated = current.savedProjects.map { proj ->
            if (proj.id == activeId) proj.copy(photoLog = proj.photoLog.filterNot { it.id == photoId }) else proj
        }
        viewModelScope.launch {
            repo.saveProjects(updated, activeId)
        }
    }

    /* ==================== OPT-IN CLOUD CREW SYNC ==================== */

    private fun observeCloudAuth() {
        viewModelScope.launch {
            cloudSyncManager.authStateFlow().collect { user ->
                cloudObserverJob?.cancel()
                cloudObserverJob = null
                if (user == null) {
                    _cloudSyncState.value = CloudSyncUiState()
                } else {
                    _cloudSyncState.value = _cloudSyncState.value.copy(
                        signedInUid = user.uid,
                        signedInEmail = user.email ?: user.displayName ?: "Google Account",
                        isSigningIn = false,
                        errorMessage = null
                    )
                    cloudObserverJob = launch {
                        launch {
                            cloudSyncManager.observeCloudProjects(user.uid)
                                .catch { err ->
                                    val fsErr = generateSequence(err) { it.cause }
                                        .filterIsInstance<FirebaseFirestoreException>()
                                        .firstOrNull()
                                    if (fsErr == null && err is CancellationException) throw err
                                    val root = fsErr ?: err
                                    _cloudSyncState.value = _cloudSyncState.value.copy(
                                        errorMessage = root.localizedMessage ?: "Failed to sync cloud jobs."
                                    )
                                }
                                .collect { cloudProjs ->
                                    _cloudSyncState.value = _cloudSyncState.value.copy(cloudProjects = cloudProjs)
                                }
                        }
                        launch {
                            cloudSyncManager.observeCloudCutSheets(user.uid)
                                .catch { err ->
                                    val fsErr = generateSequence(err) { it.cause }
                                        .filterIsInstance<FirebaseFirestoreException>()
                                        .firstOrNull()
                                    if (fsErr == null && err is CancellationException) throw err
                                    val root = fsErr ?: err
                                    _cloudSyncState.value = _cloudSyncState.value.copy(
                                        errorMessage = root.localizedMessage ?: "Failed to sync cloud cut sheets."
                                    )
                                }
                                .collect { cloudSheets ->
                                    _cloudSyncState.value = _cloudSyncState.value.copy(cloudCutSheets = cloudSheets)
                                }
                        }
                    }
                }
            }
        }
    }

    fun attemptSilentCloudSignIn(context: Context) {
        if (_cloudSyncState.value.signedInUid != null) return
        cloudSyncManager.attemptAutoSignIn(
            context = context,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = viewModelScope
        )
    }

    fun signInToCloud(context: Context) {
        _cloudSyncState.value = _cloudSyncState.value.copy(
            isSigningIn = true,
            errorMessage = null,
            statusMessage = null
        )
        cloudSyncManager.onGoogleSignInClicked(
            context = context,
            onAuthSuccess = {
                _cloudSyncState.value = _cloudSyncState.value.copy(
                    isSigningIn = false,
                    statusMessage = "✓ Connected to Google Cloud Sync."
                )
            },
            onAuthError = { msg ->
                _cloudSyncState.value = _cloudSyncState.value.copy(
                    isSigningIn = false,
                    errorMessage = msg
                )
            },
            scope = viewModelScope,
            onAuthCancelled = {
                _cloudSyncState.value = _cloudSyncState.value.copy(isSigningIn = false)
            }
        )
    }

    fun signOutFromCloud(context: Context) {
        viewModelScope.launch {
            cloudObserverJob?.cancel()
            cloudObserverJob = null
            cloudSyncManager.signOut(context)
            _cloudSyncState.value = CloudSyncUiState(
                statusMessage = "Signed out. Saved jobs remain on this device offline; cloud sync, AI, weather, billing & speech depend on network or device support."
            )
        }
    }

    fun deleteCloudAccountAndData(context: Context) {
        if (_cloudSyncState.value.signedInUid == null || _cloudSyncState.value.isSyncing) return
        viewModelScope.launch {
            _cloudSyncState.value = _cloudSyncState.value.copy(
                isSyncing = true,
                errorMessage = null,
                statusMessage = null
            )
            val result = cloudSyncManager.deleteAccountAndCloudData(context)
            if (result.isSuccess) {
                cloudObserverJob?.cancel()
                cloudObserverJob = null
                _cloudSyncState.value = CloudSyncUiState(
                    statusMessage = "Your cloud account and all synced cloud jobs/cut sheets have been deleted. Offline copies saved only on this device remain untouched."
                )
            } else {
                val err = result.exceptionOrNull()
                _cloudSyncState.value = _cloudSyncState.value.copy(
                    isSyncing = false,
                    errorMessage = err?.localizedMessage ?: "Could not delete cloud account and data."
                )
            }
        }
    }

    fun pushLocalToCloud() {
        val current = uiState.value
        if (_cloudSyncState.value.signedInUid == null || _cloudSyncState.value.isSyncing) return
        viewModelScope.launch {
            _cloudSyncState.value = _cloudSyncState.value.copy(
                isSyncing = true,
                errorMessage = null,
                statusMessage = null
            )
            val projRes = cloudSyncManager.pushProjectsToCloud(current.savedProjects)
            val sheetRes = cloudSyncManager.pushCutSheetsToCloud(current.cutSheets)
            val pCount = projRes.getOrNull()
            val sCount = sheetRes.getOrNull()
            if (projRes.isFailure || sheetRes.isFailure) {
                val err = projRes.exceptionOrNull() ?: sheetRes.exceptionOrNull()
                _cloudSyncState.value = _cloudSyncState.value.copy(
                    isSyncing = false,
                    errorMessage = err?.localizedMessage ?: "Cloud backup failed."
                )
            } else {
                _cloudSyncState.value = _cloudSyncState.value.copy(
                    isSyncing = false,
                    statusMessage = "☁️ Backed up ${pCount ?: 0} job${if (pCount == 1) "" else "s"} & ${sCount ?: 0} cut sheet${if (sCount == 1) "" else "s"} to Cloud."
                )
            }
        }
    }

    fun mergeCloudToLocal() {
        val current = uiState.value
        val cloudProjs = _cloudSyncState.value.cloudProjects
        val cloudSheets = _cloudSyncState.value.cloudCutSheets
        if (cloudProjs.isEmpty() && cloudSheets.isEmpty()) return

        viewModelScope.launch {
            val localProjsById = current.savedProjects.associateBy { it.id }.toMutableMap()
            for (cp in cloudProjs) {
                val existing = localProjsById[cp.id]
                localProjsById[cp.id] = if (existing != null) {
                    cp.copy(
                        photoLog = existing.photoLog,
                        housePlan = cp.housePlan ?: existing.housePlan,
                        clientSignatureBase64 = cp.clientSignatureBase64.ifBlank { existing.clientSignatureBase64 },
                        clientName = cp.clientName.ifBlank { existing.clientName },
                        clientPhone = cp.clientPhone.ifBlank { existing.clientPhone },
                        jobAddress = cp.jobAddress.ifBlank { existing.jobAddress },
                        gateNote = cp.gateNote.ifBlank { existing.gateNote },
                        invoices = cp.invoices.ifEmpty { existing.invoices },
                        crewLogs = cp.crewLogs.ifEmpty { existing.crewLogs },
                        safetySignOffs = cp.safetySignOffs.ifEmpty { existing.safetySignOffs },
                        timers = cp.timers.ifEmpty { existing.timers },
                        checklistItems = existing.checklistItems,
                        punchSignOffs = existing.punchSignOffs,
                        changeOrders = existing.changeOrders
                    )
                } else {
                    cp
                }
            }
            val mergedProjs = localProjsById.values.toList()
            val activeProjId = if (mergedProjs.any { it.id == current.activeProjectId }) {
                current.activeProjectId
            } else {
                mergedProjs.first().id
            }

            val localSheetsById = current.cutSheets.associateBy { it.id }.toMutableMap()
            for (cs in cloudSheets) {
                localSheetsById[cs.id] = cs
            }
            val mergedSheets = localSheetsById.values.sortedByDescending { it.createdAtMillis }
            val activeSheetId = current.activeCutSheetId ?: mergedSheets.firstOrNull()?.id

            repo.saveProjects(mergedProjs, activeProjId)
            repo.saveCutSheets(mergedSheets, activeSheetId)

            _cloudSyncState.value = _cloudSyncState.value.copy(
                statusMessage = "⬇️ Merged ${cloudProjs.size} cloud job${if (cloudProjs.size == 1) "" else "s"} & ${cloudSheets.size} cut sheet${if (cloudSheets.size == 1) "" else "s"} onto this device."
            )
        }
    }

    fun clearCloudMessages() {
        _cloudSyncState.value = _cloudSyncState.value.copy(
            statusMessage = null,
            errorMessage = null
        )
    }
}
