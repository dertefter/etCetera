package com.dertefter.settings_theme.presentation

data class UiState(
    val animatedEmoji: Boolean = true,
    val darkTheme: Boolean?,
    val postContained: Boolean,
    val postShowUsername: Boolean,
    val postSwapDateAndUsername: Boolean,
    val navFloating: Boolean,
    val navLabeled: Boolean,
    val navBlurred: Boolean,
    val appBarBlurred: Boolean = true,
    val appBarFaded: Boolean? = null,
)
