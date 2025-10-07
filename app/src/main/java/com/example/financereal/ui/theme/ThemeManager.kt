package com.example.financereal.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class ThemeState(
    val isDarkMode: Boolean = false,
    val dynamicColor: Boolean = true
)

object ThemeManager {
    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_DARK_MODE = "dark_mode"
    
    private var _themeState by mutableStateOf(ThemeState())
    val themeState: ThemeState get() = _themeState
    
    fun initialize(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false)
        _themeState = ThemeState(isDarkMode = isDarkMode)
    }
    
    fun toggleDarkMode() {
        _themeState = _themeState.copy(isDarkMode = !_themeState.isDarkMode)
        saveDarkModePreference(_themeState.isDarkMode)
    }
    
    fun setDarkMode(isDark: Boolean) {
        _themeState = _themeState.copy(isDarkMode = isDark)
        saveDarkModePreference(isDark)
    }
    
    private fun saveDarkModePreference(@Suppress("UNUSED_PARAMETER") isDark: Boolean) {
        // This will be called from the UI context where we have access to Context
        // For now, we'll handle this in the SettingsScreen
    }
    
    fun toggleDynamicColor() {
        _themeState = _themeState.copy(dynamicColor = !_themeState.dynamicColor)
    }
}

val LocalThemeManager = staticCompositionLocalOf { ThemeManager }
