package app.loobby.feature.gameplays.presentation.model

import app.loobby.feature.gameplays.domain.model.GameplayInvitePreview

/**
 * A linha do jogo na prévia do convite, igual à do card. Null quando a API não
 * mandou o jogo: sem ele, "Jogo livre" ou "Ainda sem votos" poderiam mentir.
 */
fun GameplayInvitePreview.highlight(): ModeHighlight? =
    leading?.let { highlightOf(mode, game, it, tie) }

/** A capa da prévia, como a do card. */
fun GameplayInvitePreview.coverUrl(): String? = coverOf(game, leading.orEmpty())

/** A prévia mostra algum jogo do catálogo: o sheet põe o crédito da RAWG. */
fun GameplayInvitePreview.showsCatalogGame(): Boolean = hasCatalogGame(game, leading.orEmpty())
