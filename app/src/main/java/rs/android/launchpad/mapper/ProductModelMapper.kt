package rs.android.launchpad.mapper

import rs.android.launchpad.R
import rs.android.launchpad.models.PricingInfo
import rs.android.launchpad.models.ProductDetailDisplayModel
import rs.android.launchpad.util.billing.ProductConstants
import rs.android.launchpad.util.billing.ProductDetailModel
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

class ProductModelMapper {

    companion object {

        fun toDisplayModel(detailModel: ProductDetailModel): ProductDetailDisplayModel? {
            return when (detailModel.basePlanId) {

                // Yearly subscriptions
                ProductConstants.SUB_BASE_PLAN_ID_YEARLY_STANDARD,
                ProductConstants.SUB_BASE_PLAN_ID_YEARLY_EARLY_BIRD -> {
                    val perMonth = getPerMonthPrice(
                        detailModel.priceAmountMicros,
                        detailModel.currency
                    )

                    val perMonthText = if (perMonth != null) {
                        PricingInfo(
                            R.string.info_price_per_month,
                            arrayOf(perMonth)
                        )
                    } else {
                        PricingInfo(R.string.info_price_billed_yearly)
                    }

                    ProductDetailDisplayModel(
                        id = detailModel.offerToken ?: detailModel.productId,
                        title = R.string.purchase_title_yearly_sub,
                        messages = listOf(
                            perMonthText,
                            PricingInfo(R.string.info_cancel_anytime)
                        ),
                        price = detailModel.formattedPrice ?: ""
                    )
                }

                // Monthly subscriptions
                ProductConstants.SUB_BASE_PLAN_ID_MONTHLY_STANDARD,
                ProductConstants.SUB_BASE_PLAN_ID_MONTHLY_EARLY_BIRD -> {
                    ProductDetailDisplayModel(
                        id = detailModel.offerToken ?: detailModel.productId,
                        title = R.string.purchase_title_monthly_sub,
                        messages = listOf(
                            PricingInfo(R.string.info_billed_monthly),
                            PricingInfo(R.string.info_cancel_anytime)
                        ),
                        price = detailModel.formattedPrice ?: ""
                    )
                }

                // 3-day prepaid subscriptions
                ProductConstants.SUB_BASE_PLAN_ID_3_DAY_PREPAID_STANDARD,
                ProductConstants.SUB_BASE_PLAN_ID_3_DAY_PREPAID_EARLY_BIRD -> {
                    ProductDetailDisplayModel(
                        id = detailModel.offerToken ?: detailModel.productId,
                        title = R.string.purchase_title_3_day_pass,
                        messages = listOf(
                            PricingInfo(R.string.info_access_for_3_days),
                            PricingInfo(R.string.info_no_automatic_renewal)
                        ),
                        price = detailModel.formattedPrice ?: ""
                    )
                }

                else -> {
                    // Lifetime purchase
                    if (detailModel.productId == ProductConstants.IAP_PRODUCT_ID_PREMIUM_LIFETIME) {
                        ProductDetailDisplayModel(
                            id = detailModel.offerToken ?: detailModel.productId,
                            title = R.string.purchase_title_one_time_purchase,
                            messages = listOf(
                                PricingInfo(R.string.info_pay_once_use_forever),
                                PricingInfo(R.string.info_best_value)
                            ),
                            price = detailModel.formattedPrice ?: ""
                        )
                    } else {
                        null
                    }
                }
            }
        }

        private fun getPerMonthPrice(
            priceMicros: Long?,
            currencyCode: String?
        ): String? {
            if (priceMicros == null || currencyCode == null) return null

            return try {
                val monthly = priceMicros / 12.0 / 1_000_000.0
                val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
                format.currency = Currency.getInstance(currencyCode)
                format.format(monthly)
            } catch (e: Exception) {
                null
            }
        }
    }
}