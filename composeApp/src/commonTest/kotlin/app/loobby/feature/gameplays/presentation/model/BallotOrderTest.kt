package app.loobby.feature.gameplays.presentation.model

import app.loobby.feature.gameplays.data.mapper.toDomain
import app.loobby.feature.gameplays.data.model.GameplayResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

/** A cédula fica na ordem em que os jogos entraram, com qualquer contagem de votos. */
class BallotOrderTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun gameplayWithVotes(a: Int, b: Int, c: Int) = json.decodeFromString<GameplayResponse>(
        """
        {"id":"g1","name":"Sexta","mode":"VOTING","platforms":["PC"],
         "scheduledAt":"2026-11-28T00:00:00Z","autoEndAt":"2026-11-29T00:00:00Z","status":"ACTIVE",
         "creator":{"id":"ana","username":"ana","displayname":"","avatarUrl":null},
         "createdAt":"2026-11-25T10:00:00Z","myStatus":"GOING",
         "voting":{"finalists":1,"multiVote":true,"round":1,"games":[
           {"id":"a","name":"Counter-Strike 2","candidate":true,"rounds":[{"round":1,"votes":$a,"voters":[]}]},
           {"id":"b","name":"Valorant","candidate":true,"rounds":[{"round":1,"votes":$b,"voters":[]}]},
           {"id":"c","name":"Rocket League","candidate":true,"rounds":[{"round":1,"votes":$c,"voters":[]}]}],
           "result":{"round":1,"finalistIds":[],"tie":false}}}
        """.trimIndent(),
    ).toDomain().voting!!

    @Test
    fun votar_naoMudaALinhaDeLugar() {
        val before = gameplayWithVotes(a = 0, b = 1, c = 0).ballot().map { it.votingGameId }
        val after = gameplayWithVotes(a = 0, b = 1, c = 3).ballot().map { it.votingGameId }

        assertEquals(listOf("a", "b", "c"), before)
        assertEquals(before, after)
    }
}
