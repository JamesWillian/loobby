package app.loobby.feature.auth.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * O aviso de perfil salvo, que fecha o sheet do apelido: sai quando a API salva e quando
 * não há nada a mudar, e não sai quando a API falha.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileSavedTest {

    @Test
    fun salvarOApelido_avisaUmaVez() = runTest {
        val repository = FakeProfileRepository()
        val vm = profileViewModel(repository)
        val saved = collectSaved(vm)

        vm.onDisplaynameChanged("Galinha Pintadinha")
        vm.saveProfile()
        advanceUntilIdle()

        assertEquals(1, saved.size)
        assertEquals(listOf<String?>("Galinha Pintadinha"), repository.savedDisplaynames)
    }

    @Test
    fun semNadaAMudar_avisaSemChamarAApi() = runTest {
        val repository = FakeProfileRepository()
        val vm = profileViewModel(repository)
        val saved = collectSaved(vm)

        vm.saveProfile()
        advanceUntilIdle()

        assertEquals(1, saved.size)
        assertTrue(repository.savedDisplaynames.isEmpty())
    }

    @Test
    fun falhaAoSalvar_naoAvisa_eMostraOErro() = runTest {
        val repository = FakeProfileRepository(failUpdate = true)
        val vm = profileViewModel(repository)
        val saved = collectSaved(vm)

        vm.onDisplaynameChanged("Galinha Pintadinha")
        vm.saveProfile()
        advanceUntilIdle()

        assertTrue(saved.isEmpty())
        assertNotNull(vm.uiState.value.errorMessage)
    }

    /** Ouve o aviso desde já: sem replay, o que sair antes de alguém ouvir se perde. */
    private fun TestScope.collectSaved(vm: ProfileViewModel): List<Unit> {
        val saved = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.profileSaved.toList(saved) }
        return saved
    }
}
