package com.example.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.JobsiteAiAssistants
import com.example.data.MastermindRepository
import com.example.data.MaterialPhotoAiMatcher
import com.example.data.PhotoScanMode
import com.example.data.ProBillingManager
import com.example.data.SnapScanUiState
import com.example.model.BasketItem
import com.example.model.ChecklistItemState
import com.example.model.CompanyProfile
import com.example.model.CrewCutSheet
import com.example.model.CrewQrCodec
import com.example.model.CutItem
import com.example.model.JobExpense
import com.example.model.JobPhotoEntry
import com.example.ui.calculators.JobPhotoStorage
import com.example.model.MaterialEstimator
import com.example.model.PriceBook
import com.example.model.ProOfferPlan
import com.example.model.SavedProject
import com.example.model.ToolCutBuilder
import com.example.model.ToolId
import com.example.model.UnlockCodes
import com.example.model.TradeCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MastermindUiState(
    val activeTrade: TradeCategory = TradeCategory.CONCRETE,
    val tradeMenuOpen: Boolean = false,
    val expandedTools: Set<ToolId> = setOf(ToolId.CONCRETE_SLAB),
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
    val crewTranslateError: String? = null
) {
    val isSpanish: Boolean
        get() = languageCode == "es"
    val activeProject: SavedProject
        get() = savedProjects.firstOrNull { it.id == activeProjectId } ?: savedProjects.first()

    val jobName: String
        get() = activeProject.name

    val basketItems: List<BasketItem>
        get() = activeProject.items
}

class MastermindViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = MastermindRepository(application.applicationContext)

    private val billingManager = ProBillingManager(application.applicationContext) { unlocked, label ->
        viewModelScope.launch {
            repo.saveProEntitlement(unlocked, label)
        }
    }

    init {
        billingManager.startConnection()
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.destroy()
    }

    private val _activeTrade = MutableStateFlow(TradeCategory.CONCRETE)
    private val _tradeMenuOpen = MutableStateFlow(false)
    private val _expandedTools = MutableStateFlow(setOf(ToolId.CONCRETE_SLAB))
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
    private val photoAiMatcher by lazy { MaterialPhotoAiMatcher() }
    private val jobsiteAi by lazy { JobsiteAiAssistants() }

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

    val uiState: StateFlow<MastermindUiState> = combine(
        uiControlsFlow,
        repoSnapshotFlow,
        snapControlsFlow
    ) { ui, rp, snap ->
        MastermindUiState(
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
            checklistItems = rp.checklistItems,
            snapScannerOpen = snap.snapScannerOpen,
            snapScanState = snap.snapScanState,
            snapAutoCheckHighConfidence = snap.snapAutoCheckHighConfidence,
            lastSnapAutoCheckedIds = snap.lastSnapAutoCheckedIds,
            voiceBasketBusy = snap.voiceBasketBusy,
            voiceBasketStatus = snap.voiceBasketStatus,
            crewTranslateBusy = snap.crewTranslateBusy,
            crewTranslateError = snap.crewTranslateError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MastermindUiState()
    )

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
        _expandedTools.value = setOf(ToolId.CONCRETE_SLAB)
        _tradeMenuOpen.value = false
    }

    fun jumpToTool(tool: ToolId) {
        _activeTrade.value = tool.trade
        _expandedTools.value = _expandedTools.value + tool
        _searchQuery.value = ""
        _tradeMenuOpen.value = false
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
            items.map { if (it.id == id) it.copy(checked = !it.checked) else it }
        }
    }

    fun resetBasketCartChecks() {
        updateActiveProjectItems { items ->
            items.map { it.copy(checked = false) }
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
        val newProj = SavedProject(id = System.currentTimeMillis(), name = name, items = emptyList())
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
        }
        _activeTrade.value = TradeCategory.CREW_QR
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

    /**
     * Redeems a website-sold unlock code. Returns null on success, or an
     * error message to show the user. Validation is fully offline
     * (see UnlockCodes); the entitlement is stored with its plan and
     * activation time so Monthly/Yearly windows can expire.
     */
    fun redeemUnlockCode(rawCode: String): String? {
        val plan = UnlockCodes.validate(rawCode)
            ?: return "That code doesn't check out — double-check the letters and try again."
        viewModelScope.launch {
            repo.saveUnlockCodeEntitlement(plan, System.currentTimeMillis())
        }
        return null
    }

    fun updateCompanyProfile(profile: CompanyProfile) {
        viewModelScope.launch {
            repo.saveCompanyProfile(profile)
        }
    }

    /* ==================== INSPECTION & PUNCH-LIST SIGN-OFF ==================== */

    fun toggleChecklistItem(itemId: String) {
        val updated = uiState.value.checklistItems.map { item ->
            if (item.id == itemId) item.copy(done = !item.done) else item
        }
        viewModelScope.launch {
            repo.saveChecklistItems(updated)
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
        val updated = uiState.value.checklistItems + newItem
        viewModelScope.launch {
            repo.saveChecklistItems(updated)
        }
    }

    fun deleteChecklistItem(itemId: String) {
        val updated = uiState.value.checklistItems.filterNot { it.id == itemId }
        viewModelScope.launch {
            repo.saveChecklistItems(updated)
        }
    }

    fun resetChecklistPhase(phase: String) {
        val updated = uiState.value.checklistItems.map { item ->
            if (item.phase == phase) item.copy(done = false) else item
        }
        viewModelScope.launch {
            repo.saveChecklistItems(updated)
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
                val parsed = jobsiteAi.parseSpokenOrTypedMaterials(note)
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
                    _voiceBasketStatus.value = "✓ Added ${newItems.size} item${if (newItems.size == 1) "" else "s"} to your cart!"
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
        val target = uiState.value.cutSheets.firstOrNull { it.id == sheetId } ?: return
        if (_crewTranslateBusy.value) return
        viewModelScope.launch {
            _crewTranslateBusy.value = true
            _crewTranslateError.value = null
            try {
                val translated = jobsiteAi.translateCrewCutSheet(target, toSpanish)
                updateCutSheet(translated)
                _qrStatusBanner.value = if (toSpanish) {
                    "🌎 Translated \"${translated.title}\" to Jobsite Spanish — QR updated!"
                } else {
                    "🌎 Translated \"${translated.title}\" to English — QR updated!"
                }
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

    fun addJobPhotoProof(bitmap: Bitmap, phaseTag: String, caption: String) {
        val current = uiState.value
        val activeId = current.activeProject.id
        val photoId = System.currentTimeMillis()
        val path = JobPhotoStorage.saveBitmap(getApplication(), bitmap, photoId) ?: return
        val timestamp = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date(photoId))
        val entry = JobPhotoEntry(
            id = photoId,
            phaseTag = phaseTag,
            caption = caption,
            timestampLabel = timestamp,
            filePath = path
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
}
