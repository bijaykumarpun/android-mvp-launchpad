package rs.android.launchpad.util.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Singleton
class BillingManager @Inject constructor(private val context: Context) {

    private var billingClient: BillingClient? = null

    // State to observe ad removal / pro status in UI
    val isUserPro = MutableStateFlow(false)

    // Product IDs
    private val inAppProductIds = listOf(
        ProductConstants.IAP_PRODUCT_ID_PREMIUM_LIFETIME,
        )
    private val subscriptionProductIds = listOf(
        ProductConstants.SUB_PRODUCT_ID_PREMIUM_ACCESS,
//        ProductConstants.SUB_BASE_PLAN_ID_MONTHLY_STANDARD,
//        ProductConstants.SUB_BASE_PLAN_ID_YEARLY

    )

    // Combined product list exposed to UI
    private val _products: MutableStateFlow<List<ProductDetailModel>> =
        MutableStateFlow(emptyList())
    val products: StateFlow<List<ProductDetailModel>> = _products

    init {
        initializeProducts()
    }

    fun initializeProducts() {
        startConnection { fetchAllProducts() }
    }

    fun fetchAllProducts() {
        fetchInAppProducts()
        fetchSubscriptionProducts()
    }

    private fun fetchInAppProducts() {
        val productList = inAppProductIds.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        billingClient?.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build()
        ) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val products = mutableListOf<ProductDetailModel>()
                result.productDetailsList.forEach { product ->
                    product.oneTimePurchaseOfferDetailsList?.forEach { offer ->
                        products.add(
                            ProductDetailModel(
                                productId = product.productId,
                                productTitle = product.title,
                                productDescription = product.description,
                                formattedPrice = offer.formattedPrice,
                                currency = offer.priceCurrencyCode,
                                priceAmountMicros = offer.priceAmountMicros,
                                offerToken = offer.offerToken,
//                                isDiscounted = offer.purchaseOptionId == ProductConstants.IAP_PREMIUM_LIFETIME_PURCHASE_OPTION_EARLY_BIRD
                            )
                        )
                    }
                }

                _products.value =
                    (_products.value + products)
                        .sortedBy { it.priceAmountMicros ?: Long.MAX_VALUE }
            }
        }
    }

    private fun fetchSubscriptionProducts() {
        val productList = subscriptionProductIds.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it) // subscription productId (NOT basePlanId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }

        billingClient?.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build()
        ) { billingResult, result ->

            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {

                Log.e("Billing", billingResult.debugMessage)
                return@queryProductDetailsAsync
            }

            val products = mutableListOf<ProductDetailModel>()
            result.productDetailsList.forEach { product ->

                product.subscriptionOfferDetails?.forEach { offer ->
                    val pricingPhase =
                        offer.pricingPhases.pricingPhaseList.firstOrNull()
                            ?: return@forEach
                    products.add(

                        ProductDetailModel(
                            productId = product.productId,
                            productTitle = product.title,
                            productDescription = product.description,
                            formattedPrice = pricingPhase.formattedPrice,
                            offerToken = offer.offerToken,
                            basePlanId = offer.basePlanId,
                            currency = pricingPhase.priceCurrencyCode,
                            priceAmountMicros = pricingPhase.priceAmountMicros,
//                            isDiscounted = offer.basePlanId == ProductConstants.SUB_BASE_PLAN_ID_YEARLY_DISCOUNTED

                        )
                    )
                }
            }
            _products.value = (_products.value + products)
                .sortedBy { it.priceAmountMicros ?: Long.MAX_VALUE }
        }
    }

    /** Initialize BillingClient and connect to Google Play */
    private fun startConnection(onReady: () -> Unit) {
        billingClient?.endConnection()
        billingClient = BillingClient.newBuilder(context)
            .setListener { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
                    Log.w("Billing", "Billing response OK")

                    purchases.forEach { handlePurchase(it) }
                }
            }
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
            )
            .build()

        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryPurchases() // Query all previous purchases (INAPP + SUBS)
                    onReady()
                } else {
                    Log.e("Billing", "Setup failed: ${billingResult.debugMessage}")
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.w("Billing", "Service disconnected, retrying...")
            }
        })
    }

    /** Unified handler for INAPP and SUBS purchases */
    private fun handlePurchase(purchase: Purchase) {
        val productId = purchase.products.firstOrNull() ?: return
        if (!inAppProductIds.contains(productId) && !subscriptionProductIds.contains(productId)) return

        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient?.acknowledgePurchase(ackParams) { ackResult ->
                    if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        isUserPro.value = true
                    }
                }
            } else {
                isUserPro.value = true
            }
        }
    }

    /** Launch purchase flow for INAPP or SUBS */
    fun launchPurchase(
        activity: Activity,
        productId: String,
        offerToken: String? = null
    ) {
        if (subscriptionProductIds.contains(productId).not() && inAppProductIds.contains(productId)
                .not()
        ) return

        val productType =
            if (subscriptionProductIds.contains(productId))
                BillingClient.ProductType.SUBS
            else
                BillingClient.ProductType.INAPP


        val queryParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(productType)
                        .build()
                )
            )
            .build()


        billingClient?.queryProductDetailsAsync(queryParams) { billingResult, result ->

            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {

                Log.e("Billing", billingResult.debugMessage)
                return@queryProductDetailsAsync
            }


            val productDetails = result.productDetailsList.firstOrNull()
                ?: return@queryProductDetailsAsync


            val productDetailsParamsBuilder =
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)


//             ✅ REQUIRED for subscriptions
//            if (productType == BillingClient.ProductType.SUBS) {

//                if (offerToken == null) {
//
//                    Log.e("Billing", "Offer token required for subscription")
//                    return@queryProductDetailsAsync
//                }
            if (offerToken != null) {


                productDetailsParamsBuilder.setOfferToken(offerToken)
            }


            val billingFlowParams =
                BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(
                        listOf(productDetailsParamsBuilder.build())
                    )
                    .build()


            billingClient?.launchBillingFlow(activity, billingFlowParams)
        }
    }

    /** Query all purchases (INAPP + SUBS) and handle them */
    fun queryPurchases() {
        listOf(BillingClient.ProductType.INAPP, BillingClient.ProductType.SUBS).forEach { type ->
            val params = QueryPurchasesParams.newBuilder()
                .setProductType(type)
                .build()

            billingClient?.queryPurchasesAsync(params) { billingResult, purchasesList ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    purchasesList.forEach { handlePurchase(it) }
                } else {
                    Log.e(
                        "Billing",
                        "Failed to query $type purchases: ${billingResult.debugMessage}"
                    )
                }
            }
        }
    }
}