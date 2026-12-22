package rs.android.launchpad.ui.vm


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import rs.android.launchpad.repository.AppPreferenceRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val appPreferenceRepository: AppPreferenceRepository


) : ViewModel() {
    // User pro status
    val isDarkTheme: StateFlow<Boolean?> =
        appPreferenceRepository.getAppTheme()
            .map { it.isDark }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = null
            )

}