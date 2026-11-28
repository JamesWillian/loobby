package app.loobby.feature.gameplays.presentation.grouphome

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** As abas do Início do grupo. */
enum class GroupHomeTab(val label: String) {
    ACTIVE("Ativas"),
    ENDED("Finalizadas"),
}

/** A troca entre as gameplays ativas e as encerradas do grupo, logo abaixo do topo. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupHomeTabs(
    selected: GroupHomeTab,
    onSelect: (GroupHomeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    PrimaryTabRow(selectedTabIndex = selected.ordinal, modifier = modifier) {
        GroupHomeTab.entries.forEach { tab ->
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                text = { Text(tab.label) },
                // Por padrão a aba de fora fica da cor da escolhida; o cinza mostra qual está aberta.
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
