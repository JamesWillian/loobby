package app.loobby.feature.gameplays.presentation.model

import app.loobby.feature.gameplays.data.mapper.toDomain
import app.loobby.feature.gameplays.data.model.GameplayResponse
import app.loobby.feature.gameplays.data.model.GameplaySummaryResponse
import app.loobby.feature.gameplays.domain.model.GameChoice
import app.loobby.feature.gameplays.domain.model.GameInfo
import app.loobby.feature.gameplays.domain.model.GameplayInvitePreview
import app.loobby.feature.gameplays.domain.model.GameplayMode
import app.loobby.feature.gameplays.domain.model.GameplayStatus
import app.loobby.feature.gameplays.domain.model.GameplayUser
import app.loobby.feature.gameplays.presentation.form.GameplayFormUiState
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Quando uma tela mostra jogo do catálogo da RAWG e, por isso, põe o crédito com o
 * link. O jogo digitado à mão não veio da RAWG.
 */
class RawgAttributionRulesTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun user(id: String) = """{"id":"$id","username":"$id","displayname":"","avatarUrl":null}"""

    private fun summary(mode: String, extra: String) = json.decodeFromString<GameplaySummaryResponse>(
        """{"id":"g1","name":"Sexta","mode":"$mode","scheduledAt":"2026-11-28T00:00:00Z",
            "autoEndAt":"2026-11-29T00:00:00Z","status":"ACTIVE","creator":${user("ana")},"myStatus":"GOING"$extra}"""
    ).toDomain()

    private fun detail(voting: String) = json.decodeFromString<GameplayResponse>(
        """{"id":"g1","groupId":"grp","groupName":"Turma","name":"Sexta","mode":"VOTING","platforms":["PC"],
            "scheduledAt":"2026-11-28T00:00:00Z","autoEndAt":"2026-11-29T00:00:00Z","status":"ACTIVE",
            "creator":${user("ana")},"createdAt":"2026-11-25T10:00:00Z","myStatus":"GOING",
            "counts":{"going":1,"notGoing":0,"pending":0},"game":null,"voting":$voting}"""
    ).toDomain()

    @Test
    fun card_comJogoDoCatalogoNaFrente_poeOCredito() {
        val card = summary("VOTING", ""","leading":[{"gameId":"4291","name":"CS2"}]""").toCardModel()
        assertTrue(card.showsCatalogGame)
    }

    @Test
    fun card_comJogoDigitado_ouLivre_naoPoe() {
        val typed = summary("FIXED", ""","game":{"gameId":null,"name":"Truco","coverUrl":null}""").toCardModel()
        val free = summary("FREE", "").toCardModel()
        assertFalse(typed.showsCatalogGame)
        assertFalse(free.showsCatalogGame)
    }

    @Test
    fun detalhe_olhaACedulaInteira_naoSoQuemEstaNaFrente() {
        val voting = """{"finalists":1,"round":1,"games":[
            {"id":"vg1","gameId":null,"name":"Truco","candidate":true},
            {"id":"vg2","gameId":"4291","name":"CS2","candidate":true}],
            "result":{"round":1,"finalistIds":["vg1"],"tie":false}}"""
        val gameplay = detail(voting)
        assertTrue(gameplay.hasCatalogGame)
        assertTrue(gameplay.toCardModel().showsCatalogGame)
    }

    @Test
    fun detalhe_soComJogosDigitados_naoPoe() {
        val voting = """{"finalists":1,"round":1,"games":[{"id":"vg1","gameId":null,"name":"Truco","candidate":true}],
            "result":{"round":1,"finalistIds":[],"tie":false}}"""
        assertFalse(detail(voting).hasCatalogGame)
    }

    @Test
    fun formulario_soQuandoMostraJogoDoCatalogo() {
        val catalog = GameChoice(catalogId = "4291", name = "CS2")
        val typed = GameChoice(catalogId = null, name = "Truco")
        assertTrue(GameplayFormUiState(mode = GameplayMode.FIXED, fixedGame = catalog).showsCatalogGame)
        assertFalse(GameplayFormUiState(mode = GameplayMode.FIXED, fixedGame = typed).showsCatalogGame)
        assertTrue(GameplayFormUiState(mode = GameplayMode.VOTING, votingGames = listOf(typed, catalog)).showsCatalogGame)
        // Na edição, os jogos da votação ficam na tela da gameplay, não no formulário.
        assertFalse(
            GameplayFormUiState(isEdit = true, mode = GameplayMode.VOTING, votingGames = listOf(catalog)).showsCatalogGame
        )
        assertFalse(GameplayFormUiState(mode = GameplayMode.FREE).showsCatalogGame)
        assertFalse(GameplayFormUiState().showsCatalogGame)
    }

    @Test
    fun previaDoConvite_semOJogo_naoPoe() {
        fun preview(game: GameInfo?, leading: List<GameInfo>?) = GameplayInvitePreview(
            id = "g1", name = "Sexta", mode = if (game != null) GameplayMode.FIXED else GameplayMode.VOTING,
            platforms = emptyList(), scheduledAt = Instant.parse("2026-11-28T00:00:00Z"),
            status = GameplayStatus.ACTIVE, creator = GameplayUser("ana", "ana", "", null),
            goingCount = 1, joined = false, game = game, leading = leading,
        )
        assertTrue(preview(GameInfo("4291", "CS2", null), leading = emptyList()).showsCatalogGame())
        assertFalse(preview(null, leading = null).showsCatalogGame()) // a API não mandou o jogo
        assertFalse(preview(null, leading = listOf(GameInfo(null, "Truco", null))).showsCatalogGame())
    }
}
