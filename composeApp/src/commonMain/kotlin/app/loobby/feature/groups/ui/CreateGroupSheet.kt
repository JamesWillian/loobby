package app.loobby.feature.groups.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import app.loobby.core.network.LocalIsOnline
import app.loobby.core.ui.components.AppSheet
import app.loobby.core.ui.components.LoadingButton

/** Criar um grupo: só o nome. A foto entra depois, nos detalhes do grupo. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupSheet(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onCreateGroup: (name: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var hasAttempted by remember { mutableStateOf(false) }

    val nameError = hasAttempted && name.isBlank()
    val isOnline = LocalIsOnline.current

    AppSheet(onDismiss = onDismiss, title = "Criar Grupo") {
        Text(
            text = "Dê um nome ao seu grupo. Você poderá adicionar uma foto depois.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nome do grupo") },
            placeholder = { Text("Ex: Vôleiarteiros") },
            singleLine = true,
            isError = nameError,
            supportingText = if (nameError) {
                { Text("O nome é obrigatório") }
            } else null,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )

        LoadingButton(
            text = "Criar Grupo",
            onClick = {
                hasAttempted = true
                if (name.isNotBlank()) {
                    onCreateGroup(name.trim())
                }
            },
            isLoading = isLoading,
            enabled = isOnline,
        )
    }
}
