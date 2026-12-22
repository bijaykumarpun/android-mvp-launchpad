package rs.android.launchpad.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import rs.android.launchpad.models.AppTheme
import rs.android.launchpad.repository.AppPreferenceRepository
import rs.android.launchpad.repository.ProductRepository
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val appPreferenceRepository: AppPreferenceRepository
) : ViewModel() {
    private val _isUserPro: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isUserPro: StateFlow<Boolean> = _isUserPro
    val isPerformanceModeEnabled: StateFlow<Boolean> = combine(
        appPreferenceRepository.isPerformanceModeEnabled(),
        _isUserPro,
    ) { isEnabledInPreference, isPro ->
        isEnabledInPreference && isPro
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly, false
    )


    val appTheme: StateFlow<AppTheme> = appPreferenceRepository.getAppTheme()


    private val _navigateToPaywallScreen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val navigateToPaywallScreen: StateFlow<Boolean> = _navigateToPaywallScreen


    init {
        initializeUserProStatus()
    }

    private fun initializeUserProStatus() {
        viewModelScope.launch {
            productRepository.isUserPro.collect {
                _isUserPro.value = it
            }
        }
    }

    fun onThemeOptionTapped() {
        appPreferenceRepository.setAppTheme(appTheme.value.next())
    }

    fun onPerformanceModeOptionTapped() {
        if (_isUserPro.value) {
            val newValue = !isPerformanceModeEnabled.value
            appPreferenceRepository.setEnablePerformanceMode(newValue)
            // Also update preference


        } else {
            _navigateToPaywallScreen.value = true
        }

    }

    fun onNavigateToPaywallScreenHandled() {
        _navigateToPaywallScreen.value = false
    }

}

