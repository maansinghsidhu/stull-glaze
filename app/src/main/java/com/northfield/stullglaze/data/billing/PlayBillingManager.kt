package com.northfield.stullglaze.data.billing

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
import com.northfield.stullglaze.BuildConfig
import com.northfield.stullglaze.domain.model.AppTier
import com.northfield.stullglaze.domain.model.EntitlementState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PlayBillingManager(
    context: Context,
) : PurchasesUpdatedListener {
    private val _state = MutableStateFlow(EntitlementState())
    val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var hasVerifiedPlayPurchase = false
    private var debugPreviewEnabled = false

    private val billingClient: BillingClient =
        BillingClient.newBuilder(context.applicationContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build(),
            )
            .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(billingAvailable = true) }
                            queryCatalogAndPurchases()
                        } else {
                            _state.update { it.copy(billingAvailable = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(billingAvailable = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(billingAvailable = false) }
        }
    }

    fun onResumeRefresh() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            connectAndRefresh()
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        debugPreviewEnabled = enabled
        recomputeTier(activeProductId = _state.value.activeProductId)
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(statusMessage = "Play Billing unavailable offline. Try again when connected.")
            }
            connectAndRefresh()
            return
        }
        queryActivePurchases(announceEmpty = true)
    }

    fun launchPurchase(
        activity: Activity,
        productId: String,
    ): Boolean {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Play Store billing catalog unavailable offline. Reconnect to subscribe.",
                )
            }
            return false
        }

        val productParamsBuilder =
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val chosenOffer =
                details.subscriptionOfferDetails?.firstOrNull { it.offerTags.isEmpty() }
                    ?: details.subscriptionOfferDetails?.firstOrNull()
            val offerToken = chosenOffer?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusMessage = "Subscription offer unavailable.") }
                return false
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams =
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
                .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty(), announceEmpty = false)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Play Billing response: ${billingResult.debugMessage}")
                }
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        queryProductDetails(
            productIds =
                listOf(
                    EntitlementState.PRODUCT_YEARLY,
                    EntitlementState.PRODUCT_MONTHLY,
                ),
            productType = BillingClient.ProductType.SUBS,
        )
        queryProductDetails(
            productIds = listOf(EntitlementState.PRODUCT_LIFETIME),
            productType = BillingClient.ProductType.INAPP,
        )
        queryActivePurchases()
    }

    private fun queryProductDetails(
        productIds: List<String>,
        productType: String,
    ) {
        val productList =
            productIds.map { id ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(productType)
                    .build()
            }
        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()
        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) return@queryProductDetailsAsync
            val fetched = queryProductDetailsResult.productDetailsList
            fetched.forEach { details ->
                productDetailsMap[details.productId] = details
            }
            updateCatalogPrices()
        }
    }

    private fun updateCatalogPrices() {
        val defaults = EntitlementState.defaultBillingCatalog()
        val updated =
            defaults.map { item ->
                val details = productDetailsMap[item.productId] ?: return@map item
                val livePrice =
                    if (item.isSubscription) {
                        val chosenOffer =
                            details.subscriptionOfferDetails?.firstOrNull { it.offerTags.isEmpty() }
                                ?: details.subscriptionOfferDetails?.firstOrNull()
                        chosenOffer
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.lastOrNull()
                            ?.formattedPrice
                    } else {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                if (livePrice.isNullOrBlank()) {
                    item
                } else {
                    item.copy(formattedPrice = livePrice)
                }
            }
        _state.update { it.copy(products = updated) }
    }

    private fun queryActivePurchases(announceEmpty: Boolean = false) {
        val subsParams =
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        val inappParams =
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()

        val collected = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                collected.addAll(subsPurchases)
            }
            billingClient.queryPurchasesAsync(inappParams) { inappResult, inappPurchases ->
                if (inappResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected.addAll(inappPurchases)
                }
                handlePurchases(collected, announceEmpty = announceEmpty)
            }
        }
    }

    private fun handlePurchases(
        purchases: List<Purchase>,
        announceEmpty: Boolean,
    ) {
        val validProIds =
            setOf(
                EntitlementState.PRODUCT_YEARLY,
                EntitlementState.PRODUCT_MONTHLY,
                EntitlementState.PRODUCT_LIFETIME,
            )

        var foundActiveProduct: String? = null
        var hasPending = false

        purchases.forEach { purchase ->
            val matchingProduct = purchase.products.firstOrNull { it in validProIds } ?: return@forEach
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    foundActiveProduct = matchingProduct
                    if (!purchase.isAcknowledged) {
                        val ackParams =
                            AcknowledgePurchaseParams.newBuilder()
                                .setPurchaseToken(purchase.purchaseToken)
                                .build()
                        billingClient.acknowledgePurchase(ackParams) { ackResult ->
                            if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                                _state.update {
                                    it.copy(
                                        statusMessage = "Play acknowledgement pending; will retry on resume.",
                                    )
                                }
                            }
                        }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
            }
        }

        hasVerifiedPlayPurchase = foundActiveProduct != null
        recomputeTier(
            activeProductId = foundActiveProduct,
            statusMessage =
                when {
                    foundActiveProduct != null -> "Studio Pro active via Google Play."
                    hasPending -> "Purchase is pending Google Play confirmation."
                    announceEmpty -> "No previous Studio Pro purchases found."
                    else -> null
                },
        )
    }

    private fun recomputeTier(
        activeProductId: String?,
        statusMessage: String? = null,
    ) {
        val isPro = hasVerifiedPlayPurchase || debugPreviewEnabled
        _state.update {
            it.copy(
                tier = if (isPro) AppTier.PRO else AppTier.FREE,
                activeProductId = activeProductId,
                isDebugPreview = debugPreviewEnabled && !hasVerifiedPlayPurchase,
                statusMessage = statusMessage ?: it.statusMessage,
            )
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }
}
