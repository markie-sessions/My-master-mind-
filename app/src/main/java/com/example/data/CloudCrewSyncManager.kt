package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.BasketItem
import com.example.model.BuildHousePlanState
import com.example.model.CrewCutSheet
import com.example.model.CrewTimeLog
import com.example.model.CutItem
import com.example.model.JobExpense
import com.example.model.JobTimerEntry
import com.example.model.ProgressInvoice
import com.example.model.SafetySignOff
import com.example.model.SavedProject
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = Firebase.auth
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class CloudCrewSyncManager(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth: FirebaseAuth = Firebase.auth
    private val houseJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Sign in with Google to sync projects and cut sheets.")
    }

    fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun attemptAutoSignIn(
        context: Context,
        onAuthSuccess: () -> Unit,
        onUnauthenticated: () -> Unit,
        scope: CoroutineScope
    ) {
        if (auth.currentUser != null) {
            onAuthSuccess()
            return
        }
        val activity = context.findActivity() ?: run {
            onUnauthenticated()
            return
        }
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            onUnauthenticated()
            return
        }
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val credentialManager = CredentialManager.create(context)
        scope.launch {
            try {
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    onAuthSuccess()
                } else {
                    onUnauthenticated()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: NoCredentialException) {
                onUnauthenticated()
            } catch (_: Exception) {
                onUnauthenticated()
            }
        }
    }

    fun onGoogleSignInClicked(
        context: Context,
        onAuthSuccess: () -> Unit,
        onAuthError: (String) -> Unit,
        scope: CoroutineScope,
        onAuthCancelled: () -> Unit = {}
    ) {
        val activity = context.findActivity() ?: run {
            onAuthError("Unable to open Google Sign-In without an Activity context.")
            return
        }
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            onAuthError("Google Sign-In configuration missing (default_web_client_id).")
            return
        }
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        val credentialManager = CredentialManager.create(context)
        scope.launch {
            try {
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    onAuthSuccess()
                } else {
                    onAuthError("Unexpected Google credential response.")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
                onAuthCancelled()
            } catch (e: NoCredentialException) {
                Log.w("Auth", "No Google credentials available on device: ${e.message}", e)
                onAuthError("No Google account found on this device. Add a Google account in device Settings and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Google Sign-In failed", e)
                onAuthError(e.localizedMessage ?: "Google Sign-In failed.")
            }
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            val credentialManager = CredentialManager.create(context.applicationContext)
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                auth.signOut()
            }
        }
    }

    suspend fun deleteAccountAndCloudData(context: Context): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in with Google first to delete your cloud account and synced data."))
        val uid = user.uid
        var activePath = "users/$uid/projects"
        return try {
            val userDoc = db.collection("users").document(uid)
            // Delete synced collections in safe batches while still authenticated.
            for (subcollection in listOf("projects", "cutSheets")) {
                activePath = "users/$uid/$subcollection"
                val snap = userDoc.collection(subcollection).get().await()
                if (snap.documents.isNotEmpty()) {
                    for (chunk in snap.documents.chunked(400)) {
                        val batch = db.batch()
                        chunk.forEach { batch.delete(it.reference) }
                        batch.commit().await()
                    }
                }
            }
            activePath = "auth/users/$uid"
            user.delete().await()
            withContext(NonCancellable) {
                val credentialManager = CredentialManager.create(context.applicationContext)
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Failed to clear credential state after deletion: ${e.message}")
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(
                IllegalStateException("For security, please sign out, sign back in with Google, and then tap Delete Account & Cloud Data again.")
            )
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, activePath)
            Result.failure(e)
        }
    }

    fun observeCloudProjects(uid: String): Flow<List<SavedProject>> = flow {
        require(uid.isNotBlank()) { "Authenticated UID required." }
        val path = "users/$uid/projects"
        emitAll(
            db.collection("users").document(uid).collection("projects")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        parseSavedProject(doc)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloudCutSheets(uid: String): Flow<List<CrewCutSheet>> = flow {
        require(uid.isNotBlank()) { "Authenticated UID required." }
        val path = "users/$uid/cutSheets"
        emitAll(
            db.collection("users").document(uid).collection("cutSheets")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        parseCutSheet(doc)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun pushProjectsToCloud(projects: List<SavedProject>): Result<Int> {
        var activePath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("projects")
            var pushed = 0
            for (proj in projects) {
                val safeLocalId = proj.id.coerceAtLeast(1L)
                val docId = "proj_$safeLocalId"
                val docRef = col.document(docId)
                activePath = docRef.path

                val safeName = proj.name.trim().ifBlank { "My project" }.take(120)
                val safeBid = proj.quotedBidAmount.take(40)
                val safeClientName = proj.clientName.take(120)
                val safeClientPhone = proj.clientPhone.take(40)
                val safeJobAddress = proj.jobAddress.take(220)
                val safeGateNote = proj.gateNote.take(300)
                val safeSignature = if (proj.clientSignatureBase64.length <= 120000) proj.clientSignatureBase64 else ""
                val safeHousePlanJson = proj.housePlan?.let { plan ->
                    runCatching { houseJson.encodeToString(plan) }.getOrNull()?.takeIf { it.length <= 30000 } ?: ""
                } ?: ""

                val itemMaps = proj.items.take(150).map { item ->
                    mapOf(
                        "id" to item.id,
                        "title" to item.title.take(120),
                        "text" to item.text.take(600),
                        "costText" to item.costText.take(24),
                        "checked" to item.checked,
                        "deliveryStatus" to item.deliveryStatus.take(20),
                        "vendor" to item.vendor.take(80),
                        "etaLabel" to item.etaLabel.take(60),
                        "deliveryNote" to item.deliveryNote.take(200)
                    )
                }
                val expenseMaps = proj.expenses.take(150).map { exp ->
                    mapOf(
                        "id" to exp.id,
                        "vendor" to exp.vendor.take(100),
                        "category" to exp.category.take(60),
                        "amount" to exp.amount,
                        "dateLabel" to exp.dateLabel.take(30)
                    )
                }
                val invoiceMaps = proj.invoices.take(100).map { inv ->
                    mapOf(
                        "id" to inv.id,
                        "title" to inv.title.take(120),
                        "milestoneType" to inv.milestoneType.take(60),
                        "amount" to inv.amount,
                        "paidAmount" to inv.paidAmount,
                        "status" to inv.status.take(20),
                        "dueDateLabel" to inv.dueDateLabel.take(40),
                        "notes" to inv.notes.take(300),
                        "createdLabel" to inv.createdLabel.take(40)
                    )
                }
                val crewLogMaps = proj.crewLogs.take(200).map { log ->
                    mapOf(
                        "id" to log.id,
                        "dateLabel" to log.dateLabel.take(40),
                        "crewName" to log.crewName.take(80),
                        "workers" to log.workers,
                        "hours" to log.hours,
                        "loadedRate" to log.loadedRate,
                        "note" to log.note.take(200)
                    )
                }
                val safetyMaps = proj.safetySignOffs.take(150).map { s ->
                    mapOf(
                        "id" to s.id,
                        "topicTitle" to s.topicTitle.take(140),
                        "tradeTag" to s.tradeTag.take(60),
                        "crewNames" to s.crewNames.take(300),
                        "dateLabel" to s.dateLabel.take(40),
                        "notes" to s.notes.take(300)
                    )
                }
                val timerMaps = proj.timers.take(50).map { tm ->
                    mapOf(
                        "id" to tm.id,
                        "title" to tm.title.take(100),
                        "category" to tm.category.take(60),
                        "startedAtMillis" to tm.startedAtMillis,
                        "targetHours" to tm.targetHours,
                        "note" to tm.note.take(200)
                    )
                }

                val exists = docRef.get().await().exists()
                if (exists) {
                    val updatePayload = mapOf(
                        "name" to safeName,
                        "quotedBidAmount" to safeBid,
                        "items" to itemMaps,
                        "expenses" to expenseMaps,
                        "clientName" to safeClientName,
                        "clientPhone" to safeClientPhone,
                        "jobAddress" to safeJobAddress,
                        "gateNote" to safeGateNote,
                        "invoices" to invoiceMaps,
                        "crewLogs" to crewLogMaps,
                        "safetySignOffs" to safetyMaps,
                        "timers" to timerMaps,
                        "clientSignatureBase64" to safeSignature,
                        "housePlanJson" to safeHousePlanJson,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.update(updatePayload).await()
                } else {
                    val createPayload = mapOf(
                        "userId" to uid,
                        "localId" to safeLocalId,
                        "name" to safeName,
                        "quotedBidAmount" to safeBid,
                        "items" to itemMaps,
                        "expenses" to expenseMaps,
                        "clientName" to safeClientName,
                        "clientPhone" to safeClientPhone,
                        "jobAddress" to safeJobAddress,
                        "gateNote" to safeGateNote,
                        "invoices" to invoiceMaps,
                        "crewLogs" to crewLogMaps,
                        "safetySignOffs" to safetyMaps,
                        "timers" to timerMaps,
                        "clientSignatureBase64" to safeSignature,
                        "housePlanJson" to safeHousePlanJson,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(createPayload).await()
                }
                pushed++
            }
            Result.success(pushed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, activePath)
            Result.failure(e)
        }
    }

    suspend fun pushCutSheetsToCloud(sheets: List<CrewCutSheet>): Result<Int> {
        var activePath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cutSheets"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("cutSheets")
            var pushed = 0
            for (sheet in sheets) {
                val safeLocalId = sheet.id.coerceAtLeast(1L)
                val docId = "sheet_$safeLocalId"
                val docRef = col.document(docId)
                activePath = docRef.path

                val safeTitle = sheet.title.trim().ifBlank { "Cut Sheet" }.take(140)
                val safeSource = sheet.sourceTool.take(100)
                val safeMaterial = sheet.material.take(140)
                val safeInstructions = sheet.instructions.take(1500)
                val cutMaps = sheet.cuts.take(80).map { cut ->
                    mapOf(
                        "id" to cut.id,
                        "label" to cut.label.take(80),
                        "length" to cut.length.take(40),
                        "qty" to cut.qty.coerceAtLeast(1),
                        "angle" to cut.angle.take(40),
                        "note" to cut.note.take(120),
                        "done" to cut.done
                    )
                }

                val exists = docRef.get().await().exists()
                if (exists) {
                    val updatePayload = mapOf(
                        "title" to safeTitle,
                        "sourceTool" to safeSource,
                        "material" to safeMaterial,
                        "instructions" to safeInstructions,
                        "cuts" to cutMaps,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.update(updatePayload).await()
                } else {
                    val createPayload = mapOf(
                        "userId" to uid,
                        "localId" to safeLocalId,
                        "title" to safeTitle,
                        "sourceTool" to safeSource,
                        "material" to safeMaterial,
                        "instructions" to safeInstructions,
                        "cuts" to cutMaps,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(createPayload).await()
                }
                pushed++
            }
            Result.success(pushed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, activePath)
            Result.failure(e)
        }
    }

    private fun parseSavedProject(doc: DocumentSnapshot): SavedProject? {
        val data = doc.data ?: return null
        val localId = (data["localId"] as? Number)?.toLong() ?: return null
        val name = (data["name"] as? String)?.ifBlank { "Job #$localId" } ?: return null
        val quotedBid = data["quotedBidAmount"] as? String ?: ""

        val rawItems = data["items"] as? List<*> ?: emptyList<Any?>()
        val items = rawItems.mapIndexedNotNull { idx, raw ->
            val m = raw as? Map<*, *> ?: return@mapIndexedNotNull null
            BasketItem(
                id = (m["id"] as? Number)?.toLong() ?: (localId + idx + 1L),
                title = m["title"] as? String ?: "Item",
                text = m["text"] as? String ?: "",
                costText = m["costText"] as? String ?: "",
                checked = m["checked"] as? Boolean ?: false,
                deliveryStatus = (m["deliveryStatus"] as? String)?.ifBlank { "needed" } ?: "needed",
                vendor = m["vendor"] as? String ?: "",
                etaLabel = m["etaLabel"] as? String ?: "",
                deliveryNote = m["deliveryNote"] as? String ?: ""
            )
        }

        val rawExpenses = data["expenses"] as? List<*> ?: emptyList<Any?>()
        val expenses = rawExpenses.mapIndexedNotNull { idx, raw ->
            val m = raw as? Map<*, *> ?: return@mapIndexedNotNull null
            JobExpense(
                id = (m["id"] as? Number)?.toLong() ?: (localId + idx + 1L),
                vendor = m["vendor"] as? String ?: "Expense",
                category = m["category"] as? String ?: "Materials",
                amount = (m["amount"] as? Number)?.toDouble() ?: 0.0,
                dateLabel = m["dateLabel"] as? String ?: ""
            )
        }

        val rawInvoices = data["invoices"] as? List<*> ?: emptyList<Any?>()
        val invoices = rawInvoices.mapIndexedNotNull { idx, raw ->
            val m = raw as? Map<*, *> ?: return@mapIndexedNotNull null
            ProgressInvoice(
                id = (m["id"] as? Number)?.toLong() ?: (localId + idx + 1L),
                title = m["title"] as? String ?: "Invoice",
                milestoneType = m["milestoneType"] as? String ?: "Progress Draw",
                amount = (m["amount"] as? Number)?.toDouble() ?: 0.0,
                paidAmount = (m["paidAmount"] as? Number)?.toDouble() ?: 0.0,
                status = m["status"] as? String ?: "unpaid",
                dueDateLabel = m["dueDateLabel"] as? String ?: "Due on receipt",
                notes = m["notes"] as? String ?: "",
                createdLabel = m["createdLabel"] as? String ?: ""
            )
        }

        val rawCrewLogs = data["crewLogs"] as? List<*> ?: emptyList<Any?>()
        val crewLogs = rawCrewLogs.mapIndexedNotNull { idx, raw ->
            val m = raw as? Map<*, *> ?: return@mapIndexedNotNull null
            CrewTimeLog(
                id = (m["id"] as? Number)?.toLong() ?: (localId + idx + 1L),
                dateLabel = m["dateLabel"] as? String ?: "",
                crewName = m["crewName"] as? String ?: "Crew",
                workers = (m["workers"] as? Number)?.toInt() ?: 2,
                hours = (m["hours"] as? Number)?.toDouble() ?: 8.0,
                loadedRate = (m["loadedRate"] as? Number)?.toDouble() ?: 35.0,
                note = m["note"] as? String ?: ""
            )
        }

        val rawSafety = data["safetySignOffs"] as? List<*> ?: emptyList<Any?>()
        val safetySignOffs = rawSafety.mapIndexedNotNull { idx, raw ->
            val m = raw as? Map<*, *> ?: return@mapIndexedNotNull null
            SafetySignOff(
                id = (m["id"] as? Number)?.toLong() ?: (localId + idx + 1L),
                topicTitle = m["topicTitle"] as? String ?: "Safety Talk",
                tradeTag = m["tradeTag"] as? String ?: "General Jobsite",
                crewNames = m["crewNames"] as? String ?: "",
                dateLabel = m["dateLabel"] as? String ?: "",
                notes = m["notes"] as? String ?: ""
            )
        }

        val rawTimers = data["timers"] as? List<*> ?: emptyList<Any?>()
        val timers = rawTimers.mapIndexedNotNull { idx, raw ->
            val m = raw as? Map<*, *> ?: return@mapIndexedNotNull null
            JobTimerEntry(
                id = (m["id"] as? Number)?.toLong() ?: (localId + idx + 1L),
                title = m["title"] as? String ?: "Timer",
                category = m["category"] as? String ?: "Concrete Cure",
                startedAtMillis = (m["startedAtMillis"] as? Number)?.toLong() ?: 0L,
                targetHours = (m["targetHours"] as? Number)?.toDouble() ?: 24.0,
                note = m["note"] as? String ?: ""
            )
        }

        val housePlanRaw = (data["housePlanJson"] as? String).orEmpty()
        val housePlan = if (housePlanRaw.isNotBlank()) {
            runCatching { houseJson.decodeFromString<BuildHousePlanState>(housePlanRaw) }.getOrNull()
        } else null

        return SavedProject(
            id = localId,
            name = name,
            items = items,
            expenses = expenses,
            quotedBidAmount = quotedBid,
            clientName = data["clientName"] as? String ?: "",
            clientPhone = data["clientPhone"] as? String ?: "",
            jobAddress = data["jobAddress"] as? String ?: "",
            gateNote = data["gateNote"] as? String ?: "",
            invoices = invoices,
            crewLogs = crewLogs,
            housePlan = housePlan,
            safetySignOffs = safetySignOffs,
            timers = timers,
            clientSignatureBase64 = data["clientSignatureBase64"] as? String ?: ""
        )
    }

    private fun parseCutSheet(doc: DocumentSnapshot): CrewCutSheet? {
        val data = doc.data ?: return null
        val localId = (data["localId"] as? Number)?.toLong() ?: return null
        val title = (data["title"] as? String)?.ifBlank { "Cut Sheet" } ?: return null
        val sourceTool = data["sourceTool"] as? String ?: ""
        val material = data["material"] as? String ?: ""
        val instructions = data["instructions"] as? String ?: ""
        val createdAtTs = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val createdMillis = createdAtTs?.toDate()?.time ?: localId

        val rawCuts = data["cuts"] as? List<*> ?: emptyList<Any?>()
        val cuts = rawCuts.mapIndexedNotNull { idx, raw ->
            val m = raw as? Map<*, *> ?: return@mapIndexedNotNull null
            CutItem(
                id = (m["id"] as? Number)?.toLong() ?: (localId + idx + 1L),
                label = m["label"] as? String ?: "Piece #${idx + 1}",
                length = m["length"] as? String ?: "",
                qty = (m["qty"] as? Number)?.toInt() ?: 1,
                angle = m["angle"] as? String ?: "90° Square",
                note = m["note"] as? String ?: "",
                done = m["done"] as? Boolean ?: false
            )
        }

        return CrewCutSheet(
            id = localId,
            title = title,
            sourceTool = sourceTool,
            material = material,
            instructions = instructions,
            createdAtMillis = createdMillis,
            isReceived = true,
            cuts = cuts
        )
    }
}
