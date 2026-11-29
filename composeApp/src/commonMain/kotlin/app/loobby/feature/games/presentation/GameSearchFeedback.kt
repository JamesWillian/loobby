package app.loobby.feature.games.presentation

/** O aviso abaixo do campo de busca quando não há resultado para mostrar. */
sealed interface GameSearchFeedback {

    /** Nada a avisar: campo vazio, busca a caminho ou resultados na tela. */
    data object None : GameSearchFeedback

    /** Texto curto demais para buscar no catálogo. */
    data object NeedsMoreLetters : GameSearchFeedback

    /** A busca por [query] voltou vazia. */
    data class NoResults(val query: String) : GameSearchFeedback

    /** A busca falhou; [message] já está pronta para a tela. */
    data class Failed(val message: String) : GameSearchFeedback
}
