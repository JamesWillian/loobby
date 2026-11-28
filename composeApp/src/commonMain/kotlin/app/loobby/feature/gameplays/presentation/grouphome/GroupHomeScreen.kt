package app.loobby.feature.gameplays.presentation.grouphome

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import app.loobby.core.lifecycle.OnResumeEffect
import app.loobby.core.ui.LocalAppSnackbar
import app.loobby.feature.gameplays.presentation.ended.EndedGameplaysTab
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * O Início de um grupo, em duas abas: as Ativas, respondidas e votadas no próprio
 * card, e as Finalizadas, só para ver. Deslizar para o lado também troca de aba.
 */
@Composable
fun GroupHomeScreen(
    groupId: String,
    groupName: String,
    isRailOpen: Boolean,
    canCreate: Boolean,
    onToggleRail: () -> Unit,
    onOpenGroupDetail: () -> Unit,
    onOpenGameplay: (gameplayId: String) -> Unit,
    onNewGameplay: () -> Unit,
    vm: GroupHomeViewModel = koinViewModel(key = "group-home:$groupId") { parametersOf(groupId) },
) {
    val state by vm.state.collectAsState()
    val snackbar = LocalAppSnackbar.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { GroupHomeTab.entries.size }
    // As listas ficam aqui para cada aba voltar onde estava depois de trocar.
    val activeListState = rememberLazyListState()
    val endedListState = rememberLazyListState()

    LaunchedEffect(Unit) { vm.refresh() }
    OnResumeEffect { vm.refresh() }
    LaunchedEffect(vm) { vm.messages.collect { snackbar.showSnackbar(it) } }

    Column(modifier = Modifier.fillMaxSize()) {
        GroupHomeHeader(
            groupName = groupName,
            memberCount = state.memberCount,
            isRailOpen = isRailOpen,
            onToggleRail = onToggleRail,
            onOpenGroupDetail = onOpenGroupDetail,
        )
        GroupHomeTabs(
            selected = GroupHomeTab.entries[pagerState.currentPage],
            onSelect = { tab -> scope.launch { pagerState.animateScrollToPage(tab.ordinal) } },
        )
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when (GroupHomeTab.entries[page]) {
                GroupHomeTab.ACTIVE -> GroupActiveGameplays(
                    state = state,
                    listState = activeListState,
                    canCreate = canCreate,
                    onRefresh = { vm.refresh(pulled = true) },
                    onOpenGameplay = onOpenGameplay,
                    onRespond = { gameplayId, status -> vm.respond(gameplayId, status) },
                    onVote = { gameplayId, votingGameId -> vm.vote(gameplayId, votingGameId) },
                    onNewGameplay = onNewGameplay,
                )
                GroupHomeTab.ENDED -> EndedGameplaysTab(
                    groupId = groupId,
                    listState = endedListState,
                    onOpenGameplay = onOpenGameplay,
                )
            }
        }
    }
}
