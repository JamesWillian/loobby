package app.loobby.feature.games.presentation

import app.loobby.core.analytics.CrashReporter
import app.loobby.core.analytics.reportIfUnexpected
import app.loobby.core.network.toUserMessage
import app.loobby.feature.games.domain.model.GameDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * A busca no catálogo enquanto a pessoa digita. Para poupar a cota da RAWG e não
 * cancelar à toa uma busca que já saiu:
 *  - espera a pessoa parar de digitar;
 *  - só busca a partir de [MIN_GAME_QUERY_LENGTH] letras;
 *  - não refaz a busca quando o texto só ganhou ou perdeu espaço nas pontas.
 */
class GameSearchController(
    private val scope: CoroutineScope,
    private val crashReporter: CrashReporter,
    private val search: suspend (query: String) -> List<GameDomain>,
) {
    private val _state = MutableStateFlow(GameSearchUiState())
    val state: StateFlow<GameSearchUiState> = _state.asStateFlow()

    private var job: Job? = null

    /**
     * A consulta, sem espaços nas pontas, que está sendo buscada ou cujo resultado
     * está na tela. Volta a null quando a busca falha, para o mesmo texto poder
     * tentar de novo.
     */
    private var current: String? = null

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        val trimmed = query.trim()
        if (trimmed == current) return
        job?.cancel()
        current = null
        if (trimmed.length < MIN_GAME_QUERY_LENGTH) {
            _state.update {
                it.copy(results = emptyList(), isSearching = false, searchedQuery = null, errorMessage = null)
            }
            return
        }
        start(trimmed, debounce = true)
    }

    /** Tenta de novo, na hora, a busca que falhou. */
    fun retry() {
        val trimmed = _state.value.query.trim()
        if (trimmed.length < MIN_GAME_QUERY_LENGTH) return
        job?.cancel()
        start(trimmed, debounce = false)
    }

    fun onManualNameChange(name: String) = _state.update { it.copy(manualName = name) }

    /** Limpa a busca para a próxima escolha. */
    fun clear() {
        job?.cancel()
        current = null
        _state.value = GameSearchUiState()
    }

    private fun start(query: String, debounce: Boolean) {
        current = query
        job = scope.launch {
            if (debounce) delay(DEBOUNCE_MS)
            _state.update { it.copy(isSearching = true, errorMessage = null) }
            try {
                val results = search(query)
                _state.update { it.copy(results = results, isSearching = false, searchedQuery = query) }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                current = null
                crashReporter.reportIfUnexpected(t)
                _state.update {
                    it.copy(
                        results = emptyList(),
                        isSearching = false,
                        searchedQuery = null,
                        errorMessage = t.toUserMessage(SEARCH_FAILED),
                    )
                }
            }
        }
    }

    private companion object {
        const val DEBOUNCE_MS = 350L
        const val SEARCH_FAILED = "Não deu para buscar no catálogo agora."
    }
}
