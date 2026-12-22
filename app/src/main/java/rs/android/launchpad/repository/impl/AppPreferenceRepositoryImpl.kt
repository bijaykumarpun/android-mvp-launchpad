package rs.android.launchpad.repository.impl

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import rs.android.launchpad.models.AppTheme
import rs.android.launchpad.repository.AppPreferenceRepository
import rs.android.launchpad.util.helper.AppSharedPreference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPreferenceRepositoryImpl @Inject constructor(
    private val appSharedPreference: AppSharedPreference
) : AppPreferenceRepository {

    private val _appTheme =
        MutableStateFlow(appSharedPreference.getAppTheme())

    private val _bgScanEnabled = MutableStateFlow(appSharedPreference.isBackgroundScanEnabled())

    override fun getAppTheme(): StateFlow<AppTheme> = _appTheme.asStateFlow()

    override fun setAppTheme(appTheme: AppTheme) {
        appSharedPreference.setAppTheme(appTheme)
        _appTheme.value = appTheme
    }

    override fun setEnablePerformanceMode(enabled: Boolean) {
        appSharedPreference.setEnableBackgroundScan(enabled)
        _bgScanEnabled.value = enabled
    }

    override fun isPerformanceModeEnabled(): StateFlow<Boolean> = _bgScanEnabled.asStateFlow()

}