package rs.android.launchpad.repository


import kotlinx.coroutines.flow.StateFlow
import rs.android.launchpad.models.AppTheme

interface AppPreferenceRepository {
    fun getAppTheme(): StateFlow<AppTheme>
    fun setAppTheme(appTheme: AppTheme)

    fun setEnablePerformanceMode(enabled: Boolean)
    fun isPerformanceModeEnabled(): StateFlow<Boolean>

}