package app.loobby.feature.games.presentation

import app.loobby.feature.games.domain.model.GameDomain

/** Menos que isso não vai à RAWG: uma ou duas letras gastam cota e quase nunca acham o jogo. */
const val MIN_GAME_QUERY_LENGTH = 3

data class GameSearchUiState(
    val query: String = "",
    val results: List<GameDomain> = emptyList(),
    val isSearching: Boolean = false,
    /** A consulta, sem espaços nas pontas, cujo resultado está em [results]. */
    val searchedQuery: String? = null,
    /** Pronta para a tela; null quando a última busca não falhou. */
    val errorMessage: String? = null,
    val manualName: String = "",
) {
    /** O aviso abaixo do campo. "Nenhum jogo" só aparece com a resposta da consulta que está no campo. */
    val feedback: GameSearchFeedback
        get() {
            val trimmed = query.trim()
            return when {
                trimmed.isEmpty() || isSearching -> GameSearchFeedback.None
                trimmed.length < MIN_GAME_QUERY_LENGTH -> GameSearchFeedback.NeedsMoreLetters
                errorMessage != null -> GameSearchFeedback.Failed(errorMessage)
                searchedQuery == trimmed && results.isEmpty() -> GameSearchFeedback.NoResults(trimmed)
                else -> GameSearchFeedback.None
            }
        }
}
