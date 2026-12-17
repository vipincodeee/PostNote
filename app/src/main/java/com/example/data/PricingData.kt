package com.example.data

enum class CurrencyCode(val code: String, val symbol: String, val label: String, val suffixSpace: Boolean = false) {
    USD("USD", "$", "USD ($)"),
    INR("INR", "₹", "INR (₹)"),
    AED("AED", " AED", "AED", suffixSpace = true);

    fun format(amount: Int): String {
        val formatted = java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format(amount)
        return if (suffixSpace) "$formatted$symbol" else "$symbol$formatted"
    }

    companion object {
        fun fromRaw(raw: String?): CurrencyCode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: USD
    }
}

enum class BillingInterval(val id: String, val label: String) {
    MONTHLY("monthly", "Monthly"),
    ANNUAL("annual", "Annual (2 mo free)");

    companion object {
        fun fromRaw(raw: String?): BillingInterval =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: MONTHLY
    }
}

data class PlanCurrencyPricing(
    val launchMonthly: Int,
    val regularMonthly: Int,
    val annualMonthly: Int
)

data class PlanTier(
    val id: String,
    val name: String,
    val subtitle: String,
    val badge: String?,
    val clientsLimit: String,
    val seatsLimit: String,
    val highlights: List<String>,
    val pricing: Map<CurrencyCode, PlanCurrencyPricing>,
    val extraClientPrice: Map<CurrencyCode, Int>
)

object PricingCatalog {
    val plans: List<PlanTier> = listOf(
        PlanTier(
            id = "free",
            name = "Starter",
            subtitle = "Try the editorial studio with 1 brand",
            badge = null,
            clientsLimit = "1 client",
            seatsLimit = "1 user",
            highlights = listOf(
                "1 client brand & content calendar",
                "10 scheduled posts / month",
                "Basic 4-stage post workflow"
            ),
            pricing = mapOf(
                CurrencyCode.USD to PlanCurrencyPricing(0, 0, 0),
                CurrencyCode.INR to PlanCurrencyPricing(0, 0, 0),
                CurrencyCode.AED to PlanCurrencyPricing(0, 0, 0)
            ),
            extraClientPrice = mapOf(CurrencyCode.USD to 0, CurrencyCode.INR to 0, CurrencyCode.AED to 0)
        ),
        PlanTier(
            id = "solo",
            name = "Solo",
            subtitle = "Independent strategists & freelance creators",
            badge = null,
            clientsLimit = "3 clients",
            seatsLimit = "2 seats",
            highlights = listOf(
                "Up to 3 client portals",
                "Unlimited posts & Ideas Bank",
                "Client approval & feedback log",
                "PostNote AI Copilot included"
            ),
            pricing = mapOf(
                CurrencyCode.USD to PlanCurrencyPricing(15, 22, 12),
                CurrencyCode.INR to PlanCurrencyPricing(999, 1499, 799),
                CurrencyCode.AED to PlanCurrencyPricing(55, 79, 45)
            ),
            extraClientPrice = mapOf(CurrencyCode.USD to 5, CurrencyCode.INR to 299, CurrencyCode.AED to 18)
        ),
        PlanTier(
            id = "studio",
            name = "Studio",
            subtitle = "Boutique social teams & creative agencies",
            badge = "Most Popular",
            clientsLimit = "10 clients",
            seatsLimit = "5 seats",
            highlights = listOf(
                "Up to 10 isolated client portals",
                "Campaigns & Meta Ad analytics",
                "Role-based access (Owner to Viewer)",
                "Shared Media Library & AI Copilot"
            ),
            pricing = mapOf(
                CurrencyCode.USD to PlanCurrencyPricing(39, 59, 32),
                CurrencyCode.INR to PlanCurrencyPricing(2499, 3999, 1999),
                CurrencyCode.AED to PlanCurrencyPricing(145, 215, 119)
            ),
            extraClientPrice = mapOf(CurrencyCode.USD to 4, CurrencyCode.INR to 249, CurrencyCode.AED to 15)
        ),
        PlanTier(
            id = "agency",
            name = "Agency",
            subtitle = "Multi-team agencies scaling client ops",
            badge = "Best Value",
            clientsLimit = "25 clients",
            seatsLimit = "15 seats",
            highlights = listOf(
                "Up to 25 client portals & bulk queue",
                "15 team members with custom roles",
                "Real-time approval notifications",
                "Priority AI Copilot workflows"
            ),
            pricing = mapOf(
                CurrencyCode.USD to PlanCurrencyPricing(79, 119, 65),
                CurrencyCode.INR to PlanCurrencyPricing(4999, 7999, 4199),
                CurrencyCode.AED to PlanCurrencyPricing(289, 439, 239)
            ),
            extraClientPrice = mapOf(CurrencyCode.USD to 3, CurrencyCode.INR to 199, CurrencyCode.AED to 11)
        ),
        PlanTier(
            id = "scale",
            name = "Scale",
            subtitle = "Enterprise creative studios & networks",
            badge = null,
            clientsLimit = "60 clients",
            seatsLimit = "50 seats",
            highlights = listOf(
                "Up to 60 client portals",
                "Multi-workspace isolation",
                "Dedicated onboarding & SLA"
            ),
            pricing = mapOf(
                CurrencyCode.USD to PlanCurrencyPricing(149, 219, 124),
                CurrencyCode.INR to PlanCurrencyPricing(9999, 14999, 8299),
                CurrencyCode.AED to PlanCurrencyPricing(549, 799, 449)
            ),
            extraClientPrice = mapOf(CurrencyCode.USD to 2, CurrencyCode.INR to 149, CurrencyCode.AED to 8)
        )
    )

    val faqs: List<Pair<String, String>> = listOf(
        "What is the Founding Member Lock?" to "Early studios lock in launch rates for as long as their subscription remains active, even when regular pricing rises.",
        "Can I invite clients without using team seats?" to "Yes. Client portals and shared approval workflows are included on all paid plans without consuming internal team seats.",
        "Can I switch plans or currencies anytime?" to "Yes, upgrade, downgrade, or switch between Monthly and Annual billing anytime inside workspace settings."
    )

    fun planById(id: String): PlanTier = plans.firstOrNull { it.id == id } ?: plans[1]
}
