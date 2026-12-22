package rs.android.launchpad.util.billing


object ProductConstants {

    // One-time purchase
    const val IAP_PRODUCT_ID_PREMIUM_LIFETIME = "premium_lifetime"

    const val IAP_PURCHASE_OPTION_ID_STANDARD = "lifetime-standard"
    const val IAP_PURCHASE_OPTION_ID_EARLY_BIRD = "lifetime-early-bird"


    // Subscription
    const val SUB_PRODUCT_ID_PREMIUM_ACCESS = "premium_subscription"

    // Yearly
    const val SUB_BASE_PLAN_ID_YEARLY_STANDARD = "subscription-yearly-standard"
    const val SUB_BASE_PLAN_ID_YEARLY_EARLY_BIRD = "subscription-yearly-early-bird"

    // Monthly
    const val SUB_BASE_PLAN_ID_MONTHLY_STANDARD = "subscription-monthly-standard"
    const val SUB_BASE_PLAN_ID_MONTHLY_EARLY_BIRD = "subscription-monthly-early-bird"


    // 3-day prepaid
    const val SUB_BASE_PLAN_ID_3_DAY_PREPAID_STANDARD = "premium-3-day-prepaid-standard"
    const val SUB_BASE_PLAN_ID_3_DAY_PREPAID_EARLY_BIRD = "premium-3-day-prepaid-early-bird"

}