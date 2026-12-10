package com.dertefter.etcetera.presentation

data class ThemeState(
    val animatedEmoji: Boolean = true,
    val darkTheme: Boolean?,
    val postContained: Boolean,
    val postShowUsername: Boolean,
    val postSwapDateAndUsername: Boolean,
    val navFloating: Boolean,
    val navLabeled: Boolean,
    val navBlurred: Boolean,
    val appBarBlurred: Boolean,
    val appBarFaded: Boolean?,
    val skipOnBoarding: Boolean
)
