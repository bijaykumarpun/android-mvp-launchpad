package rs.android.launchpad.repository

import android.app.Activity
import kotlinx.coroutines.flow.Flow
import rs.android.launchpad.util.billing.ProductDetailModel

interface ProductRepository {
    val isUserPro: Flow<Boolean>
    val products: Flow<List<ProductDetailModel>>
    fun refreshProducts()
    fun refreshPurchaseStatus()
    fun initiatePurchaseFlow(activity: Activity, productId: String, offerToken: String?)
}