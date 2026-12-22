package rs.android.launchpad.models

import androidx.annotation.StringRes

data class ProductDetailDisplayModel(
    val id: String,
    @StringRes val title: Int,
    val messages: List<PricingInfo>,
    val price: String,
    val isDiscounted: Boolean = false
)