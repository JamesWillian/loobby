package app.loobby.feature.games.presentation

import app.loobby.core.analytics.CrashReporter
import app.loobby.core.network.ApiErrorMessage
import app.loobby.feature.games.domain.model.GameDomain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Quando a busca no catálogo sai e o que aparece abaixo do campo: a espera entre
 * as teclas, o mínimo de letras, o espaço nas pontas e a falha com o tentar de novo.
 */
class GameSearchControllerTest {

    private fun game(id: String) = GameDomain(
        id = id, slug = id, name = "Jogo $id", backgroundImage = null, released = null, rating = null,
        metacritic = null,
    )

    /** O catálogo: guarda cada consulta e responde com [next]. */
    private class FakeCatalog(var next: suspend (String) -> List<GameDomain>) {
        val calls = mutableListOf<String>()
        suspend fun search(query: String): List<GameDomain> {
            calls += query
            return next(query)
        }
    }

    private fun TestScope.controller(catalog: FakeCatalog) = GameSearchController(
        scope = this,
        crashReporter = CrashReporter { },
        search = catalog::search,
    )

    @Test
    fun umaOuDuasLetras_naoBuscam_ePedemMais() = runTest {
        val catalog = FakeCatalog { listOf(game("1")) }
        val search = controller(catalog)

        search.onQueryChange("D")
        search.onQueryChange("Dr ")
        advanceUntilIdle()

        assertTrue(catalog.calls.isEmpty())
        assertEquals(GameSearchFeedback.NeedsMoreLetters, search.state.value.feedback)
    }

    @Test
    fun tresLetras_buscamDepoisDaEspera() = runTest {
        val catalog = FakeCatalog { listOf(game("1")) }
        val search = controller(catalog)

        search.onQueryChange("Dra")
        advanceTimeBy(300)
        assertTrue(catalog.calls.isEmpty())

        advanceUntilIdle()
        assertEquals(listOf("Dra"), catalog.calls)
        assertEquals(listOf("1"), search.state.value.results.map { it.id })
    }

    @Test
    fun espacoNasPontas_naoRefazNemCancelaABusca() = runTest {
        val answer = CompletableDeferred<List<GameDomain>>()
        val catalog = FakeCatalog { answer.await() }
        val search = controller(catalog)

        search.onQueryChange("Dragon")
        advanceTimeBy(400) // já saiu
        search.onQueryChange("Dragon ")
        search.onQueryChange(" Dragon")
        answer.complete(listOf(game("1")))
        advanceUntilIdle()

        assertEquals(listOf("Dragon"), catalog.calls)
        assertEquals(listOf("1"), search.state.value.results.map { it.id })
        assertEquals(" Dragon", search.state.value.query)
    }

    @Test
    fun nenhumJogo_soAparecePelaRespostaDoTextoNoCampo() = runTest {
        val catalog = FakeCatalog { emptyList() }
        val search = controller(catalog)

        search.onQueryChange("Zzz")
        advanceUntilIdle()
        assertEquals(GameSearchFeedback.NoResults("Zzz"), search.state.value.feedback)

        search.onQueryChange("Zzzx") // ainda na espera: a resposta vazia era de "Zzz"
        assertEquals(GameSearchFeedback.None, search.state.value.feedback)
    }

    @Test
    fun falha_avisa_eOTentarDeNovoBuscaNaHora() = runTest {
        var fail = true
        val catalog = FakeCatalog { if (fail) throw IOException("sem rede") else listOf(game("1")) }
        val search = controller(catalog)

        search.onQueryChange("Dragon")
        advanceUntilIdle()
        assertEquals(GameSearchFeedback.Failed(ApiErrorMessage.NO_CONNECTION), search.state.value.feedback)

        fail = false
        search.retry()
        runCurrent() // sem a espera entre as teclas
        assertEquals(listOf("Dragon", "Dragon"), catalog.calls)
        assertEquals(listOf("1"), search.state.value.results.map { it.id })
        assertEquals(GameSearchFeedback.None, search.state.value.feedback)
    }

    @Test
    fun depoisDeFalhar_oMesmoTextoBuscaDeNovo() = runTest {
        var fail = true
        val catalog = FakeCatalog { if (fail) throw IOException("sem rede") else listOf(game("1")) }
        val search = controller(catalog)

        search.onQueryChange("Dragon")
        advanceUntilIdle()
        fail = false
        search.onQueryChange("Dragon ")
        advanceUntilIdle()

        assertEquals(listOf("Dragon", "Dragon"), catalog.calls)
        assertEquals(listOf("1"), search.state.value.results.map { it.id })
    }

    @Test
    fun textoCurtoDepoisDosResultados_limpaALista() = runTest {
        val catalog = FakeCatalog { listOf(game("1")) }
        val search = controller(catalog)

        search.onQueryChange("Dragon")
        advanceUntilIdle()
        search.onQueryChange("Dr")

        assertTrue(search.state.value.results.isEmpty())
        assertEquals(GameSearchFeedback.NeedsMoreLetters, search.state.value.feedback)
    }
}
