package rs.android.launchpad.util.billing

data class ProductDetailModel(
    val productId: String,
    val productTitle: String,
    val productDescription: String,
    val formattedPrice: String?,
    val offerToken: String? = null,
    val basePlanId: String? = null,
    val currency: String?,
    val priceAmountMicros: Long?,
//    val isDiscounted: Boolean
)