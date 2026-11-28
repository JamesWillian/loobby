package app.loobby.feature.auth.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.*
import app.loobby.core.network.LocalIsOnline
import app.loobby.core.ui.components.LoadingButton
import app.loobby.theme.Spacing

/**
 * Tela de "Esqueci a senha" — exibida dentro do AuthBottomSheet
 * quando state.showForgotPassword == true. As margens e a rolagem vêm do sheet.
 */
@Composable
fun ForgotPasswordSheetContent(
    state: AuthUiState,
    onEmailChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    onBackToLogin: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    // Reset de senha é escrita (dispara email via API); desabilita offline.
    val isOnline = LocalIsOnline.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Esqueceu a senha?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(Spacing.sm))

        Text(
            text = "Digite seu email e enviaremos um link para redefinir sua senha.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(Spacing.xxxl))

        OutlinedTextField(
            value = state.forgotPasswordEmail,
            onValueChange = onEmailChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("E-mail") },
            placeholder = { Text("seu@email.com") },
            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSendClick()
                }
            ),
            shape = MaterialTheme.shapes.medium
        )

        // Mensagem de sucesso/erro
        if (state.forgotPasswordMessage != null) {
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = state.forgotPasswordMessage,
                color = if ("receberá" in state.forgotPasswordMessage)
                    MaterialTheme.colorScheme.secondary
                else
                    MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(Spacing.xxl))

        LoadingButton(
            text = "Enviar link de redefinição",
            onClick = {
                focusManager.clearFocus()
                onSendClick()
            },
            isLoading = state.isSendingResetEmail,
            enabled = isOnline,
        )

        Spacer(Modifier.height(Spacing.xxl))

        Text(
            text = "← Voltar ao login",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.clickable(onClick = onBackToLogin)
        )
    }
}