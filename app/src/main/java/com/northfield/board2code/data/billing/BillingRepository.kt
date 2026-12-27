package com.northfield.board2code.data.billing

import android.app.Activity
import android.content.Context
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
import com.northfield.board2code.data.local.PreferencesStore
import com.northfield.board2code.domain.AppTier
import com.northfield.board2code.domain.EntitlementState
import com.northfield.board2code.domain.ProOffering
import com.northfield.board2code.domain.ProProduct
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BillingRepository(
    context: Context,
    private val preferencesStore: PreferencesStore,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _entitlementState = MutableStateFlow(EntitlementState())
    val entitlementState: StateFlow<EntitlementState> = _entitlementState.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var ownedProductIds: Set<String> = emptySet()
    private var hasPendingPurchase: Boolean = false

    private val billingClient: BillingClient =
        BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build(),
            )
            .enableAutoServiceReconnection()
            .build()

    init {
        scope.launch {
            preferencesStore.preferencesFlow.collect { prefs ->
                recomputeState(debugPreview = prefs.debugProPreview)
            }
        }
        connectBilling()
    }

    fun connectBilling() {
        if (billingClient.isReady) {
            queryOfferings()
            refreshPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        val ready = result.responseCode == BillingClient.BillingResponseCode.OK
                        _entitlementState.update { it.copy(isBillingAvailable = ready) }
                        if (ready) {
                            queryOfferings()
                            refreshPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _entitlementState.update { it.copy(isBillingAvailable = false) }
                    }
                },
            )
        }
    }

    fun refreshPurchases() {
        if (!billingClient.isReady) return
        val collectedIds = mutableSetOf<String>()
        var pendingFound = false

        val subsParams =
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                subsPurchases.forEach { purchase ->
                    handlePurchaseRecord(purchase, collectedIds) { pendingFound = true }
                }
            }
            val inAppParams =
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppPurchases.forEach { purchase ->
                        handlePurchaseRecord(purchase, collectedIds) { pendingFound = true }
                    }
                }
                ownedProductIds = collectedIds
                hasPendingPurchase = pendingFound
                scope.launch {
                    val snap = preferencesStore.readSnapshot()
                    recomputeState(debugPreview = snap.debugProPreview)
                }
            }
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            connectBilling()
            _entitlementState.update {
                it.copy(statusMessage = "Play Billing unavailable offline; local preview unaffected.")
            }
            return
        }
        refreshPurchases()
        _entitlementState.update { it.copy(statusMessage = "Synced Google Play purchases.") }
    }

    fun launchPurchase(
        activity: Activity,
        product: ProProduct,
    ): Boolean {
        val details = productDetailsMap[product.productId]
        if (!billingClient.isReady || details == null) {
            _entitlementState.update {
                it.copy(statusMessage = "Play Store offer loading or unavailable offline.")
            }
            return false
        }
        val productParamsBuilder =
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
        if (product.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams =
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
                .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    suspend fun setDebugPreviewPro(enabled: Boolean) {
        preferencesStore.setDebugProPreview(enabled)
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val collected = ownedProductIds.toMutableSet()
                var pending = false
                purchases.orEmpty().forEach { purchase ->
                    handlePurchaseRecord(purchase, collected) { pending = true }
                }
                ownedProductIds = collected
                hasPendingPurchase = pending
                scope.launch {
                    val snap = preferencesStore.readSnapshot()
                    recomputeState(debugPreview = snap.debugProPreview)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _entitlementState.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                val fallbackMsg = "Billing error ${billingResult.responseCode}"
                _entitlementState.update {
                    it.copy(statusMessage = billingResult.debugMessage.ifBlank { fallbackMsg })
                }
            }
        }
    }

    private fun handlePurchaseRecord(
        purchase: Purchase,
        collectedIds: MutableSet<String>,
        onPending: () -> Unit,
    ) {
        when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                collectedIds.addAll(purchase.products)
                if (!purchase.isAcknowledged) {
                    val ackParams =
                        AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                    billingClient.acknowledgePurchase(ackParams) { }
                }
            }
            Purchase.PurchaseState.PENDING -> onPending()
            else -> Unit
        }
    }

    private fun queryOfferings() {
        queryByType(
            products = ProProduct.entries.filter { it.isSubscription },
            productType = BillingClient.ProductType.SUBS,
        )
        queryByType(
            products = ProProduct.entries.filter { !it.isSubscription },
            productType = BillingClient.ProductType.INAPP,
        )
    }

    private fun queryByType(
        products: List<ProProduct>,
        productType: String,
    ) {
        if (products.isEmpty() || !billingClient.isReady) return
        val queryList =
            products.map { product ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(product.productId)
                    .setProductType(productType)
                    .build()
            }
        val params =
            QueryProductDetailsParams.newBuilder()
                .setProductList(queryList)
                .build()
        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                scope.launch {
                    val snap = preferencesStore.readSnapshot()
                    recomputeState(debugPreview = snap.debugProPreview)
                }
            }
        }
    }

    private fun recomputeState(debugPreview: Boolean) {
        val activeOwned = ownedProductIds.firstOrNull()
        val isPro = activeOwned != null || debugPreview
        val offerings =
            ProProduct.entries.map { product ->
                val details = productDetailsMap[product.productId]
                val price =
                    if (product.isSubscription) {
                        details?.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    } else {
                        details?.oneTimePurchaseOfferDetails?.formattedPrice
                    } ?: product.fallbackPrice
                ProOffering(
                    product = product,
                    formattedPrice = price,
                    isOwned = product.productId in ownedProductIds,
                )
            }
        _entitlementState.update { current ->
            current.copy(
                tier = if (isPro) AppTier.PRO else AppTier.FREE,
                isPendingPurchase = hasPendingPurchase,
                isDebugPreviewEnabled = debugPreview,
                activeProductId = activeOwned,
                offerings = offerings,
            )
        }
    }
}
