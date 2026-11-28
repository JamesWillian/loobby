package app.loobby.feature.gameplays.domain.model

import kotlin.time.Instant

/** O que o convite de uma gameplay única mostra antes de a pessoa entrar. */
data class GameplayInvitePreview(
    val id: String,
    val name: String,
    val mode: GameplayMode,
    val platforms: List<Platform>,
    val scheduledAt: Instant,
    val status: GameplayStatus,
    val creator: GameplayUser,
    val goingCount: Int,
    /** A pessoa já está nela: o botão vira "Abrir". */
    val joined: Boolean,
    /** O jogo definido, no modo [GameplayMode.FIXED]. */
    val game: GameInfo? = null,
    /**
     * Na votação, os finalistas, como nas listas; [tie] é empate no 1º lugar. Null
     * quando a API não manda o jogo na prévia: aí a prévia não diz qual é.
     */
    val leading: List<GameInfo>? = null,
    val tie: Boolean = false,
) {
    val platform: Platform? get() = platforms.firstOrNull()
    val isEnded: Boolean get() = status == GameplayStatus.ENDED
}
