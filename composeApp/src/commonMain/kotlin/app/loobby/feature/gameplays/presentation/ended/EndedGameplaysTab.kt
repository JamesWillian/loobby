package app.loobby.feature.gameplays.presentation.ended

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.loobby.core.analytics.AppScreen
import app.loobby.core.analytics.TrackScreen
import app.loobby.core.lifecycle.OnResumeEffect
import app.loobby.core.ui.components.EmptyState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * A aba Finalizadas do Início do grupo: as encerradas, da mais recente, com o que
 * cada uma jogou. Tocar abre a gameplay, só para ver. Carrega quando a aba aparece.
 */
@Composable
fun EndedGameplaysTab(
    groupId: String,
    listState: LazyListState,
    onOpenGameplay: (gameplayId: String) -> Unit,
    vm: EndedGameplaysViewModel = koinViewModel(key = "group-ended:$groupId") { parametersOf(groupId) },
) {
    val state by vm.state.collectAsState()

    TrackScreen(screen = AppScreen.GROUP_ENDED_GAMEPLAYS, key = "${AppScreen.GROUP_ENDED_GAMEPLAYS.id}:$groupId")
    LaunchedEffect(Unit) { vm.refresh() }
    OnResumeEffect { vm.refresh() }

    EndedGameplaysList(
        state = state,
        showGroup = false,
        onRefresh = { vm.refresh(pulled = true) },
        onLoadMore = vm::loadMore,
        onOpenGameplay = onOpenGameplay,
        listState = listState,
    ) {
        EmptyState(
            icon = Icons.Outlined.History,
            title = "Nenhuma encerrada ainda",
            message = "As gameplays do grupo aparecem aqui quando encerram, com o que cada uma jogou.",
        )
    }
}
