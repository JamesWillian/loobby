package app.loobby.feature.games.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.loobby.core.analytics.CrashReporter
import app.loobby.feature.games.domain.usecase.SearchGamesUseCase
import kotlinx.coroutines.flow.StateFlow

/** A busca no catálogo enquanto a pessoa digita; as regras ficam no [GameSearchController]. */
class GameSearchViewModel(
    searchGames: SearchGamesUseCase,
    crashReporter: CrashReporter,
) : ViewModel() {

    private val search = GameSearchController(
        scope = viewModelScope,
        crashReporter = crashReporter,
        search = { query -> searchGames(query) },
    )

    val state: StateFlow<GameSearchUiState> = search.state

    fun onQueryChange(query: String) = search.onQueryChange(query)

    /** Tenta de novo, na hora, a busca que falhou. */
    fun retry() = search.retry()

    fun onManualNameChange(name: String) = search.onManualNameChange(name)

    /** Limpa a busca para a próxima escolha. */
    fun clear() = search.clear()
}
