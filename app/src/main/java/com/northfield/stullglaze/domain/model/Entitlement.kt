package com.northfield.stullglaze.domain.model

enum class AppTier {
    FREE,
    PRO,
}

data class BillingProduct(
    val productId: String,
    val fallbackTitle: String,
    val formattedPrice: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val activeProductId: String? = null,
    val isDebugPreview: Boolean = false,
    val billingAvailable: Boolean = false,
    val products: List<BillingProduct> = defaultBillingCatalog(),
    val statusMessage: String? = null,
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO

    companion object {
        const val PRODUCT_MONTHLY = "stullglaze_pro_monthly"
        const val PRODUCT_YEARLY = "stullglaze_pro_yearly"
        const val PRODUCT_LIFETIME = "stullglaze_pro_lifetime"

        fun defaultBillingCatalog(): List<BillingProduct> =
            listOf(
                BillingProduct(
                    productId = PRODUCT_YEARLY,
                    fallbackTitle = "Studio Pro Annual",
                    formattedPrice = "$29.99/yr",
                    isSubscription = true,
                    isBestValue = true,
                ),
                BillingProduct(
                    productId = PRODUCT_MONTHLY,
                    fallbackTitle = "Studio Pro Monthly",
                    formattedPrice = "$4.99/mo",
                    isSubscription = true,
                ),
                BillingProduct(
                    productId = PRODUCT_LIFETIME,
                    fallbackTitle = "Studio Pro Lifetime",
                    formattedPrice = "$54.99",
                    isSubscription = false,
                ),
            )
    }
}
