package rs.android.launchpad.ui.vm

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import rs.android.launchpad.mapper.ProductModelMapper
import rs.android.launchpad.models.ProductDetailDisplayModel
import rs.android.launchpad.repository.ProductRepository
import rs.android.launchpad.util.billing.ProductDetailModel
import javax.inject.Inject

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val productRepository: ProductRepository,
) : ViewModel() {
    // User pro status
    private val _isUserPro: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isUserPro: StateFlow<Boolean> = _isUserPro

    /**
     * null indicates unknown - in which case the option to toggle it is hidden in the ui
     */
    private val _isEarlyBirdPricing: MutableStateFlow<Boolean?> = MutableStateFlow(null)
    val isEarlyBirdPricing: StateFlow<Boolean?> = _isEarlyBirdPricing

    private val _systemAppsSize: MutableStateFlow<Int?> = MutableStateFlow(null)
    val systemAppsSize: StateFlow<Int?> = _systemAppsSize


    private val _originalProducts: MutableStateFlow<List<ProductDetailModel>> =
        MutableStateFlow(emptyList())

    private val _products: StateFlow<List<ProductDetailDisplayModel>> =
        productRepository.products.map { products ->
            products.mapNotNull {
                ProductModelMapper.toDisplayModel(it)
            }.toSet().toList().filter { true }
            // Skip discounted products (early bird pricing model)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val products: StateFlow<List<ProductDetailDisplayModel>> =
        combine(_isEarlyBirdPricing, _products) { isEarlyBird, products ->
            when (isEarlyBird) {
                true -> products.filter { it.isDiscounted }
                false -> products.filter { !it.isDiscounted }
                null -> products
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )


    init {
        initializeUserProStatus()
        observeProducts()
    }

    fun onToggleEarlyBirdPricing() {
        _isEarlyBirdPricing.value?.let { it ->
            _isEarlyBirdPricing.value = !it
        }
    }

    private fun observeProducts() {
        viewModelScope.launch {
            productRepository.products.collect { products ->
                _originalProducts.value = products
                // Disable early bird pricing for now
//                _isEarlyBirdPricing.value =
//                    _originalProducts.value.firstOrNull { it.isDiscounted } != null

            }
        }
    }

    private fun initializeUserProStatus() {
        viewModelScope.launch {
            productRepository.isUserPro.collect {
                _isUserPro.value = it
            }
        }

    }

    // The id could be basePlanId, or productId
    fun onPurchaseButtonTapped(activity: Activity, id: String) {
        val item = _originalProducts.value.firstOrNull { id == (it.offerToken ?: it.productId) }
        item?.let {
            productRepository.initiatePurchaseFlow(activity, item.productId, item.offerToken)
        }
    }

    fun onRestorePurchaseTapped() {
        viewModelScope.launch {
            productRepository.refreshPurchaseStatus()
        }
    }

    fun onRefreshPurchaseOptionsTapped() {
        viewModelScope.launch {
            productRepository.refreshProducts()
        }

    }
}