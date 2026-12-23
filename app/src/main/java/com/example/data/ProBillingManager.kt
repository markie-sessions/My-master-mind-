package com.example.data

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.model.ProOfferPlan
import com.example.model.ProProductIds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.min

class ProBillingManager(
    context: Context,
    private val onVerifiedEntitlementChanged: (isUnlocked: Boolean, planLabel: String) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var reconnectDelayMs = 1500L

    private val _billingReady = MutableStateFlow(false)
    val billingReady: StateFlow<Boolean> = _billingReady.asStateFlow()

    private val _plans = MutableStateFlow<List<ProOfferPlan>>(defaultCatalogPlaceholders())
    val plans: StateFlow<List<ProOfferPlan>> = _plans.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var activeSubFound = false
    private var activeInAppFound = false
    private var activePlanLabel = ""

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    handlePurchasesList(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _statusMessage.value = "Purchase canceled."
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                _statusMessage.value = "Pro is already owned — restoring entitlement..."
                queryActivePurchases()
            }
            else -> {
                _statusMessage.value = "Google Play Billing returned: ${billingResult.debugMessage.ifBlank { "code ${billingResult.responseCode}" }}"
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            _billingReady.value = true
            queryAllProductsAndPurchases()
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    reconnectDelayMs = 1500L
                    _billingReady.value = true
                    queryAllProductsAndPurchases()
                } else {
                    _billingReady.value = false
                }
            }

            override fun onBillingServiceDisconnected() {
                _billingReady.value = false
                scheduleReconnect()
            }
        })
    }

    private fun scheduleReconnect() {
        val delay = reconnectDelayMs
        reconnectDelayMs = min(reconnectDelayMs * 2L, 30_000L)
        mainHandler.postDelayed({ startConnection() }, delay)
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _statusMessage.value = "Google Play Store is not connected right now. Open the app via Google Play and try again."
            startConnection()
            return
        }
        _statusMessage.value = "Checking Google Play purchases..."
        queryActivePurchases(userInitiated = true)
    }

    fun launchPurchase(activity: Activity?, productId: String): Boolean {
        if (activity == null) {
            _statusMessage.value = "Unable to open Google Play Billing without an active screen."
            return false
        }
        if (!billingClient.isReady) {
            _statusMessage.value = "Google Play Billing is not connected yet. Trying to reconnect..."
            startConnection()
            return false
        }
        val details = productDetailsMap[productId]
        if (details == null) {
            _statusMessage.value = "Play Store product ($productId) is not published on this build yet. Publish in Google Play Console to enable live checkout."
            queryProductCatalog()
            return false
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val selectedOffer = pickBestSubscriptionOffer(details)
            val token = selectedOffer?.offerToken
            if (token.isNullOrBlank()) {
                _statusMessage.value = "No active Play Console subscription offer found for $productId."
                return false
            }
            productParamsBuilder.setOfferToken(token)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _statusMessage.value = "Could not start Google Play checkout (code ${result.responseCode})."
            return false
        }
        return true
    }

    private fun queryAllProductsAndPurchases() {
        queryProductCatalog()
        queryActivePurchases()
    }

    private fun queryProductCatalog() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProProductIds.SUB_YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProProductIds.SUB_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProProductIds.INAPP_LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()

        billingClient.queryProductDetailsAsync(subsParams) { subResult, subQueryResult ->
            if (subResult.responseCode == BillingClient.BillingResponseCode.OK) {
                subQueryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
            }
            billingClient.queryProductDetailsAsync(inAppParams) { inAppResult, inAppQueryResult ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppQueryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                }
                rebuildPlanList()
            }
        }
    }

    private fun queryActivePurchases(userInitiated: Boolean = false) {
        val subsQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsQuery) { subRes, subPurchases ->
            if (subRes.responseCode == BillingClient.BillingResponseCode.OK) {
                val purchasedSubs = subPurchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                activeSubFound = purchasedSubs.isNotEmpty()
                if (purchasedSubs.isNotEmpty()) {
                    activePlanLabel = "Pro Subscription"
                    acknowledgePending(purchasedSubs)
                }
            }
            billingClient.queryPurchasesAsync(inAppQuery) { inAppRes, inAppPurchases ->
                if (inAppRes.responseCode == BillingClient.BillingResponseCode.OK) {
                    val purchasedInApp = inAppPurchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                    activeInAppFound = purchasedInApp.isNotEmpty()
                    if (purchasedInApp.isNotEmpty()) {
                        activePlanLabel = "Pro Lifetime"
                        acknowledgePending(purchasedInApp)
                    }
                }
                val unlocked = activeSubFound || activeInAppFound
                if (subRes.responseCode == BillingClient.BillingResponseCode.OK &&
                    inAppRes.responseCode == BillingClient.BillingResponseCode.OK
                ) {
                    onVerifiedEntitlementChanged(unlocked, if (unlocked) activePlanLabel else "")
                    if (userInitiated) {
                        _statusMessage.value = if (unlocked) {
                            "Pro unlocked ($activePlanLabel) — restored!"
                        } else {
                            "No active Pro purchase found on this Google account."
                        }
                    }
                }
            }
        }
    }

    private fun handlePurchasesList(purchases: List<Purchase>) {
        var anyPurchased = false
        var anyPending = false
        for (purchase in purchases) {
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    anyPurchased = true
                    acknowledgeSingle(purchase)
                    val label = if (ProProductIds.INAPP_LIFETIME in purchase.products) {
                        "Pro Lifetime"
                    } else {
                        "Pro Subscription"
                    }
                    activePlanLabel = label
                    if (ProProductIds.INAPP_LIFETIME in purchase.products) activeInAppFound = true
                    else activeSubFound = true
                }
                Purchase.PurchaseState.PENDING -> {
                    anyPending = true
                }
            }
        }
        if (anyPurchased) {
            onVerifiedEntitlementChanged(true, activePlanLabel.ifBlank { "Mastermind Pro" })
            _statusMessage.value = "Thank you — Mastermind Pro is now unlocked!"
        } else if (anyPending) {
            _statusMessage.value = "Payment pending in Google Play. Pro will unlock automatically once confirmed."
        }
    }

    private fun acknowledgePending(purchases: List<Purchase>) {
        purchases.filter { !it.isAcknowledged }.forEach { acknowledgeSingle(it) }
    }

    private fun acknowledgeSingle(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { }
    }

    private fun pickBestSubscriptionOffer(details: ProductDetails): ProductDetails.SubscriptionOfferDetails? {
        val offers = details.subscriptionOfferDetails.orEmpty()
        return offers.firstOrNull { offer ->
            offer.offerTags.any { it.contains("free-trial", ignoreCase = true) || it.contains("trial", ignoreCase = true) }
        } ?: offers.firstOrNull()
    }

    private fun formatBillingPeriod(isoPeriod: String): String = when (isoPeriod.uppercase()) {
        "P1W", "P7D" -> "7-day"
        "P2W", "P14D" -> "2-week"
        "P1M", "P30D" -> "1-month"
        "P3M" -> "3-month"
        "P6M" -> "6-month"
        "P1Y" -> "1-year"
        else -> isoPeriod
    }

    private fun rebuildPlanList() {
        val yearly = productDetailsMap[ProProductIds.SUB_YEARLY]
        val monthly = productDetailsMap[ProProductIds.SUB_MONTHLY]
        val lifetime = productDetailsMap[ProProductIds.INAPP_LIFETIME]

        if (yearly == null && monthly == null && lifetime == null) {
            _plans.value = defaultCatalogPlaceholders()
            return
        }

        val built = mutableListOf<ProOfferPlan>()
        if (yearly != null) {
            val offer = pickBestSubscriptionOffer(yearly)
            val phases = offer?.pricingPhases?.pricingPhaseList.orEmpty()
            val paidPhase = phases.lastOrNull()
            val freePhase = phases.firstOrNull { it.priceAmountMicros == 0L }
            val priceFmt = paidPhase?.formattedPrice
            val trialLabel = when {
                freePhase != null && priceFmt != null ->
                    "${formatBillingPeriod(freePhase.billingPeriod)} free trial, then $priceFmt/yr · auto-renews, cancel anytime"
                freePhase != null ->
                    "Includes ${formatBillingPeriod(freePhase.billingPeriod)} free trial · auto-renews, cancel anytime"
                priceFmt != null ->
                    "Auto-renews yearly at $priceFmt · best value, cancel anytime"
                else -> "Auto-renews yearly · cancel anytime"
            }
            built += ProOfferPlan(
                productId = ProProductIds.SUB_YEARLY,
                title = "Pro Yearly",
                badge = if (freePhase != null) "BEST VALUE · SAVE 50% · FREE TRIAL" else "BEST VALUE · SAVE 50%",
                priceText = priceFmt?.let { "$it / yr" } ?: "View price in Play",
                trialText = trialLabel,
                isSubscription = true,
                offerToken = offer?.offerToken,
                isReadyForPlayBilling = offer?.offerToken != null
            )
        }
        if (monthly != null) {
            val offer = pickBestSubscriptionOffer(monthly)
            val phases = offer?.pricingPhases?.pricingPhaseList.orEmpty()
            val paidPhase = phases.lastOrNull()
            val freePhase = phases.firstOrNull { it.priceAmountMicros == 0L }
            val priceFmt = paidPhase?.formattedPrice
            val monthlyLabel = when {
                freePhase != null && priceFmt != null ->
                    "${formatBillingPeriod(freePhase.billingPeriod)} free trial, then $priceFmt/mo · auto-renews, cancel anytime"
                priceFmt != null ->
                    "Auto-renews monthly at $priceFmt · flexible, cancel anytime"
                else -> "Auto-renews monthly · cancel anytime"
            }
            built += ProOfferPlan(
                productId = ProProductIds.SUB_MONTHLY,
                title = "Pro Monthly",
                badge = "FLEXIBLE MONTHLY",
                priceText = priceFmt?.let { "$it / mo" } ?: "View price in Play",
                trialText = monthlyLabel,
                isSubscription = true,
                offerToken = offer?.offerToken,
                isReadyForPlayBilling = offer?.offerToken != null
            )
        }
        if (lifetime != null) {
            val price = lifetime.oneTimePurchaseOfferDetails?.formattedPrice ?: "View price in Play"
            built += ProOfferPlan(
                productId = ProProductIds.INAPP_LIFETIME,
                title = "Lifetime Unlock (One-Time)",
                badge = "PAY ONCE · OWN FOREVER",
                priceText = price,
                trialText = "Single one-time payment — own Pro forever with zero renewals.",
                isSubscription = false,
                offerToken = null,
                isReadyForPlayBilling = true
            )
        }
        _plans.value = built
    }

    private fun defaultCatalogPlaceholders(): List<ProOfferPlan> = listOf(
        ProOfferPlan(
            productId = ProProductIds.SUB_YEARLY,
            title = "Pro Yearly",
            badge = "BEST VALUE · SAVE 50% · 1-MO TRIAL",
            priceText = "$59.99 / yr",
            trialText = "1-month free trial, then $59.99/yr (~$5.00/mo) · auto-renews, cancel anytime",
            isSubscription = true,
            isReadyForPlayBilling = false
        ),
        ProOfferPlan(
            productId = ProProductIds.SUB_MONTHLY,
            title = "Pro Monthly",
            badge = "FLEXIBLE MONTHLY",
            priceText = "$9.99 / mo",
            trialText = "Full Pro kit month-to-month (~$0.33/day) · auto-renews, cancel anytime",
            isSubscription = true,
            isReadyForPlayBilling = false
        ),
        ProOfferPlan(
            productId = ProProductIds.INAPP_LIFETIME,
            title = "Lifetime Unlock (One-Time)",
            badge = "PAY ONCE · OWN FOREVER",
            priceText = "$149.99",
            trialText = "Pays for itself in 2.5 yrs vs. Yearly — zero renewals, own forever",
            isSubscription = false,
            isReadyForPlayBilling = false
        )
    )

    fun destroy() {
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { billingClient.endConnection() }
    }
}
