package app.loobby.feature.auth.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import app.loobby.core.ui.collectAsImmediateState
import app.loobby.core.ui.components.AppSheet
import org.koin.compose.koinInject

/**
 * Tela ativa dentro do AuthBottomSheet.
 */
private enum class AuthScreen { LOGIN, REGISTER, FORGOT_PASSWORD }

/**
 * BottomSheet de autenticação.
 * Alterna entre Login, Register e ForgotPassword internamente.
 *
 * Os campos leem o texto da ViewModel com o [collectAsImmediateState]: com o
 * `collectAsState()` comum, quem digitava depressa perdia letras.
 *
 * @param onDismiss chamado quando o usuário quer fechar
 * @param welcomeName nome de boas-vindas (se anônimo com nickname personalizado)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthBottomSheet(
    onDismiss: () -> Unit,
    vm: AuthViewModel = koinInject(),
    welcomeName: String? = null
) {
    val state by vm.uiState.collectAsImmediateState()

    // Determinar qual tela mostrar
    val currentScreen = when {
        state.showForgotPassword -> AuthScreen.FORGOT_PASSWORD
        state.showRegisterScreen -> AuthScreen.REGISTER
        else -> AuthScreen.LOGIN
    }

    LaunchedEffect(state.shouldDismiss) {
        if (state.shouldDismiss) {
            vm.resetDismiss()
            onDismiss()
        }
    }

    // Sempre que o sheet sai de composição (fechado por sucesso, swipe,
    // toque fora, back, etc.) limpamos os campos do formulário para que ao
    // reabrir os inputs estejam vazios — o ViewModel é singleton e o estado
    // persistiria entre aberturas se não fizéssemos esse reset explícito.
    DisposableEffect(Unit) {
        onDispose {
            vm.clearAuthFields()
        }
    }

    AppSheet(onDismiss = onDismiss) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                if (targetState.ordinal > initialState.ordinal) {
                    slideInHorizontally { it } + fadeIn() togetherWith
                            slideOutHorizontally { -it } + fadeOut()
                } else {
                    slideInHorizontally { -it } + fadeIn() togetherWith
                            slideOutHorizontally { it } + fadeOut()
                }
            },
            label = "auth_sheet_transition"
        ) { screen ->
            when (screen) {
                AuthScreen.REGISTER -> {
                    RegisterSheetContent(
                        state = state,
                        onEmailChanged = vm::onRegisterEmailChanged,
                        onPasswordChanged = vm::onRegisterPasswordChanged,
                        onConfirmPasswordChanged = vm::onRegisterConfirmPasswordChanged,
                        onRegisterClick = vm::register,
                        onBackToLoginClick = vm::navigateBackToLogin,
                        onContinueWithoutRegister = vm::dismiss
                    )
                }
                AuthScreen.LOGIN -> {
                    LoginSheetContent(
                        state = state,
                        onEmailChanged = vm::onLoginEmailChanged,
                        onPasswordChanged = vm::onLoginPasswordChanged,
                        onLoginClick = vm::login,
                        onRegisterClick = vm::navigateToRegister,
                        onContinueWithoutRegister = vm::dismiss,
                        onGoogleSignIn = vm::onGoogleSignIn,
                        onGoogleSignInError = vm::onGoogleSignInError,
                        welcomeName = welcomeName,
                        onForgotPasswordClick = vm::showForgotPassword
                    )
                }
                AuthScreen.FORGOT_PASSWORD -> {
                    ForgotPasswordSheetContent(
                        state = state,
                        onEmailChanged = vm::onForgotPasswordEmailChanged,
                        onSendClick = vm::sendPasswordResetEmail,
                        onBackToLogin = vm::hideForgotPassword
                    )
                }
            }
        }
    }
}
