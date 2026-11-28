package app.loobby.feature.games.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import app.loobby.theme.Spacing

private const val RAWG_URL = "https://rawg.io"

/**
 * O crédito que os termos da RAWG pedem em toda tela que mostra dados dela (nome,
 * capa, plataformas): a RAWG como fonte, com link ativo para o site. Vai no fim do
 * conteúdo, e só quando a tela mostra algum jogo do catálogo.
 */
@Composable
fun RawgAttribution(modifier: Modifier = Modifier) {
    val linkColor = MaterialTheme.colorScheme.primary
    val text = remember(linkColor) {
        buildAnnotatedString {
            append("Dados e capas de jogos fornecidos pela ")
            withLink(
                LinkAnnotation.Url(
                    url = RAWG_URL,
                    styles = TextLinkStyles(
                        style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
                    ),
                ),
            ) {
                append("RAWG")
            }
        }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

/** O [RawgAttribution] como último item de uma lista. */
fun LazyListScope.rawgAttributionItem() {
    item(key = "rawg-attribution") {
        RawgAttribution(modifier = Modifier.padding(vertical = Spacing.sm))
    }
}
