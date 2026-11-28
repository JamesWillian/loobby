package app.loobby.feature.groups.domain.usecase

import app.loobby.feature.groups.domain.model.GroupDomain
import app.loobby.feature.groups.domain.repository.GroupsRepository
import kotlinx.coroutines.flow.Flow

/** Cada grupo que mudou de nome ou de foto neste aparelho, já como ficou. */
class ObserveGroupUpdatesUseCase(private val repository: GroupsRepository) {
    operator fun invoke(): Flow<GroupDomain> = repository.updates
}
