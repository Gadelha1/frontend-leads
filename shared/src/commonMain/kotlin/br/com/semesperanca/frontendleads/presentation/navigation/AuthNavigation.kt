package br.com.semesperanca.frontendleads.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.ui.NavDisplay
import br.com.semesperanca.frontendleads.presentation.auth.LoginScreen
import br.com.semesperanca.frontendleads.presentation.auth.LoginViewModel
import br.com.semesperanca.frontendleads.presentation.auth.RegisterScreen
import kotlinx.serialization.serializer
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AuthNavigation(
    loginViewModel: LoginViewModel = koinViewModel(),
) {
    val backStack =
        rememberSerializable(
            Unit,
            serializer = NavBackStackSerializer(serializer<AuthNavKey>()),
        ) { NavBackStack(AuthNavKey.Login) }

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        },
        entryProvider =
            entryProvider<AuthNavKey> {
                entry<AuthNavKey.Login> {
                    LoginScreen(
                        viewModel = loginViewModel,
                        onNavigateToRegister = { backStack.add(AuthNavKey.Register) },
                    )
                }

                entry<AuthNavKey.Register> {
                    RegisterScreen(
                        onNavigateToLogin = {
                            if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                        },
                        onRegistered = { loginViewModel.refreshAuthentication() },
                    )
                }
            },
    )
}
