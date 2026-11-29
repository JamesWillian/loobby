package app.loobby.feature.games.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.loobby.theme.Spacing

/** O [GameSearchFeedback] em texto; na falha, com o tentar de novo ao lado. */
@Composable
fun GameSearchFeedbackMessage(
    feedback: GameSearchFeedback,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (feedback) {
        GameSearchFeedback.None -> Unit
        GameSearchFeedback.NeedsMoreLetters ->
            FeedbackText("Digite pelo menos $MIN_GAME_QUERY_LENGTH letras para buscar.", modifier)
        is GameSearchFeedback.NoResults ->
            FeedbackText("Nenhum jogo encontrado para \"${feedback.query}\".", modifier)
        is GameSearchFeedback.Failed -> Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            FeedbackText(feedback.message, Modifier.weight(1f))
            TextButton(onClick = onRetry) { Text("Tentar de novo") }
        }
    }
}

@Composable
private fun FeedbackText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
