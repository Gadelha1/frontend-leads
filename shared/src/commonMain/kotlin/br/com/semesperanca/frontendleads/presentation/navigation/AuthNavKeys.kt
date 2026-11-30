package br.com.semesperanca.frontendleads.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AuthNavKey : NavKey {

    @Serializable
    data object Login : AuthNavKey

    @Serializable
    data object Register : AuthNavKey
}
