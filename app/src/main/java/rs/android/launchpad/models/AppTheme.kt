package rs.android.launchpad.models

import rs.android.launchpad.R


enum class AppTheme(val isDark: Boolean?) {
    DARK(true),
    LIGHT(false),
    SYSTEM(null);

    fun next(): AppTheme {
        return when (this) {
            DARK -> LIGHT
            LIGHT -> SYSTEM
            SYSTEM -> DARK
        }
    }

    fun getTitle(): String {
        return when (this) {
            DARK -> "Dark"
            LIGHT -> "Light"
            SYSTEM -> "System"
        }
    }

    fun getIcon(): Int? {
        return when (this) {
            DARK -> R.drawable.ic_theme_dark
            LIGHT -> R.drawable.ic_theme_light
            SYSTEM -> null
        }
    }

    companion object {
        fun fromBoolean(isDark: Boolean?): AppTheme {
            return when (isDark) {
                true -> DARK
                false -> LIGHT
                null -> SYSTEM
            }
        }

        fun toBoolean(appTheme: AppTheme): Boolean? {
            return when (appTheme) {
                DARK -> true
                LIGHT -> false
                SYSTEM -> null
            }
        }
    }
}