package app.loobby.feature.gameplays.presentation.model

import app.loobby.feature.gameplays.data.mapper.toDomain
import app.loobby.feature.gameplays.data.model.InvitePreviewResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** A prévia do convite no formato da API (invitePreview, internal/gameplays/types.go). */
class InvitePreviewModelTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun preview(mode: String, gameFields: String) = json.decodeFromString<InvitePreviewResponse>(
        """
        {"id":"g1","name":"Zerar o Hades","mode":"$mode","platforms":["PC"],
         "scheduledAt":"2026-11-28T00:00:00Z","autoEndAt":"2026-11-29T00:00:00Z","status":"ACTIVE",
         "endedAt":null,"creator":{"id":"u1","username":"ana","displayname":"Ana","avatarUrl":null},
         "goingCount":1,"joined":false$gameFields}
        """.trimIndent(),
    ).toDomain()

    @Test
    fun jogoDefinido_mostraOJogoEACapa() {
        val p = preview("FIXED", ""","game":{"gameId":"7","name":"Hades","coverUrl":"https://c/h.jpg"},"leading":[],"tie":false""")

        assertEquals(ModeHighlight.Game("Hades"), p.highlight())
        assertEquals("https://c/h.jpg", p.coverUrl())
    }

    @Test
    fun votacao_mostraQuemEstaNaFrente_eOEmpate() {
        val p = preview(
            "VOTING",
            ""","game":null,"leading":[{"gameId":null,"name":"A","coverUrl":null},{"gameId":"9","name":"B","coverUrl":"https://c/b.jpg"}],"tie":true""",
        )

        assertEquals(ModeHighlight.Leading(listOf("A", "B"), isTie = true), p.highlight())
        assertEquals("https://c/b.jpg", p.coverUrl())
    }

    @Test
    fun votacaoSemVoto_dizQueNaoHaVotos() {
        val p = preview("VOTING", ""","game":null,"leading":[],"tie":false""")

        assertEquals(ModeHighlight.NoVotes, p.highlight())
    }

    @Test
    fun apiAnterior_semOJogo_naoInventaALinha() {
        // A API de antes não manda game, leading nem tie: a prévia fica como era.
        assertNull(preview("FIXED", "").highlight())
        assertNull(preview("VOTING", "").highlight())
        assertNull(preview("VOTING", "").coverUrl())
    }
}
