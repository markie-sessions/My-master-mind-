package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AcademyProgress
import com.example.model.BasketItem
import com.example.model.BuildHousePlanState
import com.example.model.ChecklistItemState
import com.example.model.CompanyProfile
import com.example.model.CrewCutSheet
import com.example.model.JobsiteChecklists
import com.example.model.PriceBook
import com.example.model.SavedProject
import com.example.model.UnlockCodes
import com.example.model.UnlockPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.mastermindStore: DataStore<Preferences> by preferencesDataStore(name = "my_mastermind_prefs")

class MastermindRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private val keyPriceBook = stringPreferencesKey("mm_prices")
    private val keyBasket = stringPreferencesKey("mm_basket")
    private val keyJobName = stringPreferencesKey("mm_job_name")
    private val keySavedProjects = stringPreferencesKey("mm_saved_projects")
    private val keyActiveProjectId = longPreferencesKey("mm_active_project_id")
    private val keyLangCode = stringPreferencesKey("mm_language_code")
    private val keyCutSheets = stringPreferencesKey("mm_cut_sheets")
    private val keyActiveCutSheetId = longPreferencesKey("mm_active_cut_sheet_id")
    private val keyCompanyProfile = stringPreferencesKey("mm_company_profile")
    private val keyProUnlocked = booleanPreferencesKey("mm_pro_unlocked")
    private val keyProPlanLabel = stringPreferencesKey("mm_pro_plan_label")
    private val keyUnlockPlan = stringPreferencesKey("mm_unlock_plan")
    private val keyUnlockActivatedAt = longPreferencesKey("mm_unlock_activated_at")
    private val keyChecklistItems = stringPreferencesKey("mm_checklist_items")
    private val keyUserRole = stringPreferencesKey("mm_user_role")
    private val keyWorkspaceTab = stringPreferencesKey("mm_active_tab")
    private val keyPinnedTools = stringPreferencesKey("mm_pinned_tools")
    private val keyAcademyProgress = stringPreferencesKey("mm_academy_progress")
    private val keyBuildHouseState = stringPreferencesKey("mm_build_house_state")

    val userRoleFlow: Flow<String> = context.mastermindStore.data.map { prefs ->
        prefs[keyUserRole] ?: "builder"
    }

    val workspaceTabFlow: Flow<String> = context.mastermindStore.data.map { prefs ->
        prefs[keyWorkspaceTab] ?: "build"
    }

    val pinnedToolsFlow: Flow<List<String>> = context.mastermindStore.data.map { prefs ->
        prefs[keyPinnedTools]?.let {
            runCatching { json.decodeFromString<List<String>>(it) }.getOrNull()
        } ?: emptyList()
    }

    val academyProgressFlow: Flow<AcademyProgress> = context.mastermindStore.data.map { prefs ->
        prefs[keyAcademyProgress]?.let {
            runCatching { json.decodeFromString<AcademyProgress>(it) }.getOrNull()
        } ?: AcademyProgress()
    }

    val buildHouseStateFlow: Flow<BuildHousePlanState> = context.mastermindStore.data.map { prefs ->
        prefs[keyBuildHouseState]?.let {
            runCatching { json.decodeFromString<BuildHousePlanState>(it) }.getOrNull()
        } ?: BuildHousePlanState()
    }

    val priceBookFlow: Flow<PriceBook> = context.mastermindStore.data.map { prefs ->
        prefs[keyPriceBook]?.let {
            runCatching { json.decodeFromString<PriceBook>(it) }.getOrNull()
        } ?: PriceBook()
    }

    val savedProjectsFlow: Flow<List<SavedProject>> = context.mastermindStore.data.map { prefs ->
        val stored = prefs[keySavedProjects]?.let {
            runCatching { json.decodeFromString<List<SavedProject>>(it) }.getOrNull()
        }
        if (!stored.isNullOrEmpty()) {
            stored
        } else {
            // Migrate legacy single project seamlessly
            val legacyName = prefs[keyJobName] ?: "My project"
            val legacyItems = prefs[keyBasket]?.let {
                runCatching { json.decodeFromString<List<BasketItem>>(it) }.getOrNull()
            } ?: emptyList()
            listOf(SavedProject(id = 1L, name = legacyName, items = legacyItems))
        }
    }

    val activeProjectIdFlow: Flow<Long> = context.mastermindStore.data.map { prefs ->
        prefs[keyActiveProjectId] ?: 1L
    }

    val languageCodeFlow: Flow<String> = context.mastermindStore.data.map { prefs ->
        prefs[keyLangCode] ?: run {
            val legacyEs = prefs[booleanPreferencesKey("mm_lang_es")] ?: false
            if (legacyEs) "es" else "en"
        }
    }

    val cutSheetsFlow: Flow<List<CrewCutSheet>> = context.mastermindStore.data.map { prefs ->
        prefs[keyCutSheets]?.let {
            runCatching { json.decodeFromString<List<CrewCutSheet>>(it) }.getOrNull()
        } ?: emptyList()
    }

    val activeCutSheetIdFlow: Flow<Long?> = context.mastermindStore.data.map { prefs ->
        prefs[keyActiveCutSheetId]
    }

    val companyProfileFlow: Flow<CompanyProfile> = context.mastermindStore.data.map { prefs ->
        prefs[keyCompanyProfile]?.let {
            runCatching { json.decodeFromString<CompanyProfile>(it) }.getOrNull()
        } ?: CompanyProfile()
    }

    // Pro can come from two sources: a Google Play purchase (keyProUnlocked)
    // or a website-sold unlock code (keyUnlockPlan + activation time).
    // Monthly/Yearly codes stop counting once their window has passed —
    // expiry is checked right here, every time the entitlement is read.
    private fun codeEntitlementActive(prefs: Preferences): UnlockPlan? {
        val plan = UnlockPlan.fromStorageKey(prefs[keyUnlockPlan]) ?: return null
        val activatedAt = prefs[keyUnlockActivatedAt] ?: 0L
        return if (UnlockCodes.isEntitlementActive(plan, activatedAt, System.currentTimeMillis())) plan else null
    }

    val proUnlockedFlow: Flow<Boolean> = context.mastermindStore.data.map { prefs ->
        (prefs[keyProUnlocked] ?: false) || codeEntitlementActive(prefs) != null
    }

    val proPlanLabelFlow: Flow<String> = context.mastermindStore.data.map { prefs ->
        val playLabel = prefs[keyProPlanLabel] ?: ""
        val codePlan = codeEntitlementActive(prefs)
        when {
            (prefs[keyProUnlocked] ?: false) && playLabel.isNotBlank() -> playLabel
            codePlan != null -> codePlan.displayLabel
            else -> playLabel
        }
    }

    val checklistItemsFlow: Flow<List<ChecklistItemState>> = context.mastermindStore.data.map { prefs ->
        val stored = prefs[keyChecklistItems]?.let {
            runCatching { json.decodeFromString<List<ChecklistItemState>>(it) }.getOrNull()
        }
        if (!stored.isNullOrEmpty()) stored else JobsiteChecklists.defaultItems()
    }

    suspend fun savePriceBook(pb: PriceBook) {
        context.mastermindStore.edit { prefs ->
            prefs[keyPriceBook] = json.encodeToString(pb)
        }
    }

    suspend fun saveProjects(projects: List<SavedProject>, activeId: Long) {
        context.mastermindStore.edit { prefs ->
            prefs[keySavedProjects] = json.encodeToString(projects)
            prefs[keyActiveProjectId] = activeId
        }
    }

    suspend fun setActiveProjectId(activeId: Long) {
        context.mastermindStore.edit { prefs ->
            prefs[keyActiveProjectId] = activeId
        }
    }

    suspend fun saveLanguage(code: String) {
        context.mastermindStore.edit { prefs ->
            prefs[keyLangCode] = code
        }
    }

    suspend fun saveCutSheets(sheets: List<CrewCutSheet>, activeId: Long?) {
        context.mastermindStore.edit { prefs ->
            prefs[keyCutSheets] = json.encodeToString(sheets)
            if (activeId != null) {
                prefs[keyActiveCutSheetId] = activeId
            } else {
                prefs.remove(keyActiveCutSheetId)
            }
        }
    }

    suspend fun setActiveCutSheetId(activeId: Long?) {
        context.mastermindStore.edit { prefs ->
            if (activeId != null) {
                prefs[keyActiveCutSheetId] = activeId
            } else {
                prefs.remove(keyActiveCutSheetId)
            }
        }
    }

    suspend fun saveCompanyProfile(profile: CompanyProfile) {
        context.mastermindStore.edit { prefs ->
            prefs[keyCompanyProfile] = json.encodeToString(profile)
        }
    }

    suspend fun saveProEntitlement(isUnlocked: Boolean, planLabel: String) {
        context.mastermindStore.edit { prefs ->
            prefs[keyProUnlocked] = isUnlocked
            prefs[keyProPlanLabel] = planLabel
        }
    }

    suspend fun saveUnlockCodeEntitlement(plan: UnlockPlan, activatedAtMillis: Long) {
        context.mastermindStore.edit { prefs ->
            prefs[keyUnlockPlan] = plan.storageKey
            prefs[keyUnlockActivatedAt] = activatedAtMillis
        }
    }

    suspend fun saveChecklistItems(items: List<ChecklistItemState>) {
        context.mastermindStore.edit { prefs ->
            prefs[keyChecklistItems] = json.encodeToString(items)
        }
    }

    suspend fun saveUserRole(roleId: String) {
        context.mastermindStore.edit { prefs ->
            prefs[keyUserRole] = roleId
        }
    }

    suspend fun saveWorkspaceTab(tabId: String) {
        context.mastermindStore.edit { prefs ->
            prefs[keyWorkspaceTab] = tabId
        }
    }

    suspend fun savePinnedTools(toolNames: List<String>) {
        context.mastermindStore.edit { prefs ->
            prefs[keyPinnedTools] = json.encodeToString(toolNames)
        }
    }

    suspend fun saveAcademyProgress(progress: AcademyProgress) {
        context.mastermindStore.edit { prefs ->
            prefs[keyAcademyProgress] = json.encodeToString(progress)
        }
    }

    suspend fun saveBuildHouseState(state: BuildHousePlanState) {
        context.mastermindStore.edit { prefs ->
            prefs[keyBuildHouseState] = json.encodeToString(state)
        }
    }
}
