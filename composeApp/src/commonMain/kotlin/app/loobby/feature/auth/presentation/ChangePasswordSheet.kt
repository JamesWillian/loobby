package app.loobby.feature.auth.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import app.loobby.core.network.LocalIsOnline
import app.loobby.core.ui.collectAsImmediateState
import app.loobby.core.ui.components.AppSheet
import app.loobby.core.ui.components.LoadingButton
import app.loobby.theme.Spacing
import org.koin.compose.koinInject

/**
 * BottomSheet para alterar a senha.
 * Acessível pelo menu ⋮ da aba Perfil.
 *
 * Os campos leem o texto da ViewModel com o [collectAsImmediateState], para não
 * perder letras digitadas depressa.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordSheet(
    onDismiss: () -> Unit,
    vm: ProfileViewModel = koinInject()
) {
    val state by vm.uiState.collectAsImmediateState()
    val isOnline = LocalIsOnline.current

    // Fecha automaticamente após sucesso
    LaunchedEffect(state.changePasswordSuccess) {
        if (state.changePasswordSuccess) {
            kotlinx.coroutines.delay(1500)
            vm.hideChangePassword()
            onDismiss()
        }
    }

    // Garante que ao sair de composição (swipe, back, click fora, sucesso
    // ou qualquer outro caminho) os campos de senha sejam limpos. O
    // ProfileViewModel é singleton — sem esse reset, os valores
    // persistiriam até o próximo logout/recompose.
    DisposableEffect(Unit) {
        onDispose {
            vm.hideChangePassword()
        }
    }

    AppSheet(
        onDismiss = {
            vm.hideChangePassword()
            onDismiss()
        },
    ) {
        ChangePasswordContent(
            currentPassword = state.currentPassword,
            newPassword = state.newPassword,
            confirmPassword = state.confirmNewPassword,
            isLoading = state.isChangingPassword,
            isOnline = isOnline,
            message = state.changePasswordMessage,
            isSuccess = state.changePasswordSuccess,
            onCurrentPasswordChanged = vm::onCurrentPasswordChanged,
            onNewPasswordChanged = vm::onNewPasswordChanged,
            onConfirmPasswordChanged = vm::onConfirmNewPasswordChanged,
            onSubmit = vm::changePassword
        )
    }
}

@Composable
private fun ChangePasswordContent(
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    isLoading: Boolean,
    isOnline: Boolean,
    message: String?,
    isSuccess: Boolean,
    onCurrentPasswordChanged: (String) -> Unit,
    onNewPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var currentVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Alterar senha",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(Spacing.sm))

        Text(
            text = "Digite sua senha atual e escolha uma nova senha.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(Spacing.xxl))

        // Senha atual
        OutlinedTextField(
            value = currentPassword,
            onValueChange = onCurrentPasswordChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Senha atual") },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { currentVisible = !currentVisible }) {
                    Icon(
                        if (currentVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = null
                    )
                }
            },
            singleLine = true,
            visualTransformation = if (currentVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            shape = MaterialTheme.shapes.medium
        )

        Spacer(Modifier.height(Spacing.lg))

        // Nova senha
        OutlinedTextField(
            value = newPassword,
            onValueChange = onNewPasswordChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nova senha") },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { newVisible = !newVisible }) {
                    Icon(
                        if (newVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = null
                    )
                }
            },
            singleLine = true,
            visualTransformation = if (newVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            supportingText = { Text("Mínimo 6 caracteres") },
            shape = MaterialTheme.shapes.medium
        )

        Spacer(Modifier.height(Spacing.md))

        // Confirmar nova senha
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Confirmar nova senha") },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { confirmVisible = !confirmVisible }) {
                    Icon(
                        if (confirmVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = null
                    )
                }
            },
            singleLine = true,
            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSubmit()
                }
            ),
            shape = MaterialTheme.shapes.medium
        )

        // Mensagem de sucesso/erro
        if (message != null) {
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = message,
                color = if (isSuccess) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(Spacing.xxl))

        LoadingButton(
            text = "Alterar senha",
            onClick = {
                focusManager.clearFocus()
                onSubmit()
            },
            isLoading = isLoading,
            enabled = !isSuccess && isOnline,
        )
    }
}