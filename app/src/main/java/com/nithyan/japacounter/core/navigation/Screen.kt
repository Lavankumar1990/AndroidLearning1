package com.nithyan.japacounter.core.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Onboarding : Screen

    @Serializable
    data object Home : Screen
    
    @Serializable
    data class Japa(val mantraId: Long? = null) : Screen
    
    @Serializable
    data class AutoJapa(val mantraId: Long? = null) : Screen
    
    @Serializable
    data object Mantras : Screen

    @Serializable
    data object Sadhana : Screen
    
    @Serializable
    data object History : Screen

    @Serializable
    data class SessionDetail(val sessionId: Long) : Screen
    
    @Serializable
    data object Statistics : Screen
    
    @Serializable
    data object Settings : Screen
    
    @Serializable
    data object Menu : Screen
}
