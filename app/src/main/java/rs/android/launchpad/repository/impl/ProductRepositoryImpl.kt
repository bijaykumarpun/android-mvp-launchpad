package rs.android.launchpad.repository.impl

import android.app.Activity
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import rs.android.launchpad.repository.ProductRepository
import rs.android.launchpad.util.billing.BillingManager
import rs.android.launchpad.util.billing.ProductDetailModel
import rs.android.launchpad.util.billing.ProductConstants

@Singleton
class ProductRepositoryImpl @Inject constructor(
    val billingManager: BillingManager,
) : ProductRepository {

    override val isUserPro: Flow<Boolean> = billingManager.isUserPro

//    override val products: Flow<List<ProductDetailModel>> = billingManager.products



    override val products: Flow<List<ProductDetailModel>> =
        MutableStateFlow(
            listOf(
                // Lifetime
                ProductDetailModel(
                    productId = ProductConstants.IAP_PRODUCT_ID_PREMIUM_LIFETIME,
                    basePlanId = null,
                    offerToken = null,
                    priceAmountMicros = 9990000L,
                    currency = "GBP",
                    formattedPrice = "£9.99",
                    productTitle = "Lifetime",
                    productDescription = "One-time payment"
                ),

                // Yearly
                ProductDetailModel(
                    productId = ProductConstants.SUB_PRODUCT_ID_PREMIUM_ACCESS,
                    basePlanId = ProductConstants.SUB_BASE_PLAN_ID_YEARLY_STANDARD,
                    offerToken = "dummy_yearly_standard_token",
                    priceAmountMicros = 5990000L,
                    currency = "GBP",
                    formattedPrice = "£5.99",
                    productTitle = "Yearly",
                    productDescription = "Billed annually"
                ),
                ProductDetailModel(
                    productId = ProductConstants.SUB_PRODUCT_ID_PREMIUM_ACCESS,
                    basePlanId = ProductConstants.SUB_BASE_PLAN_ID_YEARLY_EARLY_BIRD,
                    offerToken = "dummy_yearly_early_bird_token",
                    priceAmountMicros = 3990000L,
                    currency = "GBP",
                    formattedPrice = "£3.99",
                    productTitle = "Yearly Early Bird",
                    productDescription = "Billed annually"
                ),

                // Monthly
                ProductDetailModel(
                    productId = ProductConstants.SUB_PRODUCT_ID_PREMIUM_ACCESS,
                    basePlanId = ProductConstants.SUB_BASE_PLAN_ID_MONTHLY_STANDARD,
                    offerToken = "dummy_monthly_standard_token",
                    priceAmountMicros = 1990000L,
                    currency = "GBP",
                    formattedPrice = "£1.99",
                    productTitle = "Monthly",
                    productDescription = "Billed monthly"
                ),
                ProductDetailModel(
                    productId = ProductConstants.SUB_PRODUCT_ID_PREMIUM_ACCESS,
                    basePlanId = ProductConstants.SUB_BASE_PLAN_ID_MONTHLY_EARLY_BIRD,
                    offerToken = "dummy_monthly_early_bird_token",
                    priceAmountMicros = 990000L,
                    currency = "GBP",
                    formattedPrice = "£0.99",
                    productTitle = "Monthly Early Bird",
                    productDescription = "Billed monthly"
                ),

                // 3-day prepaid
                ProductDetailModel(
                    productId = ProductConstants.SUB_PRODUCT_ID_PREMIUM_ACCESS,
                    basePlanId = ProductConstants.SUB_BASE_PLAN_ID_3_DAY_PREPAID_STANDARD,
                    offerToken = "dummy_3_day_standard_token",
                    priceAmountMicros = 2500000L,
                    currency = "GBP",
                    formattedPrice = "£2.50",
                    productTitle = "3-Day Pass",
                    productDescription = "Access for 3 days"
                ),
                ProductDetailModel(
                    productId = ProductConstants.SUB_PRODUCT_ID_PREMIUM_ACCESS,
                    basePlanId = ProductConstants.SUB_BASE_PLAN_ID_3_DAY_PREPAID_EARLY_BIRD,
                    offerToken = "dummy_3_day_early_bird_token",
                    priceAmountMicros = 1500000L,
                    currency = "GBP",
                    formattedPrice = "£1.50",
                    productTitle = "3-Day Pass Early Bird",
                    productDescription = "Access for 3 days"
                )
            )
        ).asStateFlow()

    override fun refreshProducts() {
        billingManager.initializeProducts()
    }

    override fun initiatePurchaseFlow(
        activity: Activity,
        productId: String,
        offerToken: String?
    ) {
        billingManager.launchPurchase(
            activity,
            productId = productId,
            offerToken = offerToken
        )
    }

    override fun refreshPurchaseStatus() {
        billingManager.queryPurchases()
    }
}