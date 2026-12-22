package rs.android.launchpad.util.helper

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import rs.android.launchpad.models.AppTheme
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSharedPreference @Inject constructor(
    @ApplicationContext context: Context
) {
    companion object {
        private const val PREF_NAME = "app_preferences"
        private const val KEY_APP_THEME = "key_app_theme"

        private const val KEY_BG_SCAN = "key_bg_scan"
    }

    private val sharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /**
     * null  -> Follow system
     * true  -> Dark mode
     * false -> Light mode
     */
    fun getAppTheme(): AppTheme {
        return when {
            !sharedPreferences.contains(KEY_APP_THEME) -> AppTheme.SYSTEM
            else -> AppTheme.fromBoolean(
                sharedPreferences.getBoolean(KEY_APP_THEME, false)
            )
        }
    }

    fun setAppTheme(appTheme: AppTheme) {
        sharedPreferences.edit {
            if (appTheme == AppTheme.SYSTEM) {
                remove(KEY_APP_THEME)
            } else {
                putBoolean(KEY_APP_THEME, AppTheme.toBoolean(appTheme) ?: false)
            }
        }
    }

    fun setEnableBackgroundScan(enabled: Boolean) {
        sharedPreferences.edit {
            putBoolean(KEY_BG_SCAN, enabled)
        }
    }

    fun isBackgroundScanEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_BG_SCAN, false)
    }
}