package app.loobby.feature.auth.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.loobby.core.network.LocalIsOnline
import app.loobby.core.ui.collectAsImmediateState
import app.loobby.core.ui.components.AppSheet
import app.loobby.core.ui.components.InlineError
import app.loobby.core.ui.components.LoadingButton
import app.loobby.theme.Radius
import app.loobby.theme.Spacing
import org.koin.compose.koinInject

/**
 * Sheet simplificado para usuários anônimos que ainda não definiram um apelido.
 * Exibe apenas o campo de apelido (displayname) + botão salvar + opção de criar/entrar.
 *
 * Aberto pelo "Escolher apelido" do Perfil enquanto o anônimo não tem apelido (ver
 * `AppShell.chooseNickname`). Fecha sozinho quando a ViewModel avisa que salvou
 * ([ProfileViewModel.profileSaved]).
 *
 * O campo lê o texto da ViewModel com o [collectAsImmediateState], para não perder
 * letras digitadas depressa.
 *
 * @param onDismiss chamado após salvar o apelido ou ao fechar manualmente
 * @param onOpenAuth chamado quando o usuário quer criar conta ou fazer login
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnonNicknameSheet(
    onDismiss: () -> Unit,
    onOpenAuth: () -> Unit,
    vm: ProfileViewModel = koinInject()
) {
    val state by vm.uiState.collectAsImmediateState()
    // Salvar o apelido anônimo é escrita; desabilita offline.
    val isOnline = LocalIsOnline.current

    // Inicializa o campo com o displayname atual (ou vazio para o usuário digitar)
    LaunchedEffect(state.profile) {
        val current = state.profile?.displayname ?: ""
        // Pré-preenche apenas se já houver algo diferente de user_ (não deve ocorrer aqui, mas por segurança)
        if (!current.startsWith("user_")) {
            vm.onDisplaynameChanged(current)
        } else {
            // Limpa para o usuário digitar um apelido novo
            vm.onDisplaynameChanged("")
        }
    }

    // Fecha o sheet depois de salvar o apelido.
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(vm) { vm.profileSaved.collect { currentOnDismiss() } }

    AppSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Como quer ser chamado?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(Spacing.sm))

            Text(
                text = "Defina um apelido para aparecer nos grupos e gameplays",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(Spacing.xxl))

            OutlinedTextField(
                value = state.editDisplayname,
                onValueChange = vm::onDisplaynameChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Apelido") },
                placeholder = { Text("Ex: Zé, Maria, Galinha...") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                isError = state.errorMessage != null
            )

            if (state.errorMessage != null) {
                Spacer(Modifier.height(Spacing.xs))
                InlineError(message = state.errorMessage, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(Spacing.xl))

            LoadingButton(
                text = "Salvar apelido",
                onClick = { saveNickname(vm) },
                isLoading = state.isSaving,
                enabled = state.editDisplayname.isNotBlank() && isOnline,
            )

            Spacer(Modifier.height(Spacing.xxl))

            HorizontalDivider()

            Spacer(Modifier.height(Spacing.lg))

            Text(
                text = "Quer fazer mais?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(Spacing.md))

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenAuth()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(Radius.md)
            ) {
                Text(
                    text = "Criar conta ou Entrar",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

/**
 * Salva apenas o displayname — não toca no username.
 * Reutiliza o saveProfile() do ProfileViewModel mas garantindo que só displayname é enviado.
 */
private fun saveNickname(vm: ProfileViewModel) {
    val state = vm.uiState.value
    val displayname = state.editDisplayname.trim()

    if (displayname.isBlank()) return

    // Força username como null para não ser alterado: passamos o mesmo username atual
    // O saveProfile() só envia o que mudou — se editUsername == profile.username, usernameToSend = null
    // Portanto basta garantir que editUsername está correto (igual ao atual)
    val currentUsername = state.profile?.username ?: ""
    if (state.editUsername != currentUsername) {
        vm.onUsernameChanged(currentUsername)
    }

    vm.saveProfile()
}
