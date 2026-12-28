package com.northfield.board2code.domain

import kotlinx.serialization.Serializable

@Serializable
enum class AppTier {
    FREE,
    PRO,
}

@Serializable
enum class MermaidTheme(
    val directive: String,
    val label: String,
) {
    BLUEPRINT("default", "Blueprint"),
    DARK_SLATE("dark", "Dark Slate"),
    NEUTRAL("neutral", "Neutral Mono"),
    FOREST("forest", "Emerald Grid"),
}

enum class ProProduct(
    val productId: String,
    val fallbackPrice: String,
    val periodLabel: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
) {
    MONTHLY(
        productId = "board2code_pro_monthly",
        fallbackPrice = "$5.99",
        periodLabel = "/mo",
        isSubscription = true,
    ),
    YEARLY(
        productId = "board2code_pro_yearly",
        fallbackPrice = "$39.99",
        periodLabel = "/yr",
        isSubscription = true,
        isBestValue = true,
    ),
    LIFETIME(
        productId = "board2code_pro_lifetime",
        fallbackPrice = "$69.99",
        periodLabel = " once",
        isSubscription = false,
    ),
}

data class ProOffering(
    val product: ProProduct,
    val formattedPrice: String,
    val isOwned: Boolean = false,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val isBillingAvailable: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isDebugPreviewEnabled: Boolean = false,
    val activeProductId: String? = null,
    val offerings: List<ProOffering> =
        ProProduct.entries.map { ProOffering(it, it.fallbackPrice) },
    val statusMessage: String? = null,
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO
}
