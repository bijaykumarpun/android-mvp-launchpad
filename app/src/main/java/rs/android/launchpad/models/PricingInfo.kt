package rs.android.launchpad.models

import androidx.annotation.StringRes

data class PricingInfo(
    @StringRes val resId: Int,
    val args: Array<Any> = emptyArray() // default empty for messages without placeholders
)