package app.loobby.feature.auth.presentation

import app.loobby.feature.auth.data.model.UserMeResponse
import app.loobby.feature.auth.data.model.UserProfileResponse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * O perfil que o shell lê, o da AuthViewModel, acompanha o que se salva no Perfil: o
 * "Escolher apelido" cumprimenta pelo apelido novo, e a barra de baixo mostra a foto nova.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthProfileUpdatesTest {

    @Test
    fun salvarOApelido_mudaONomeQueOShellLe() = runTest {
        val repository = FakeProfileRepository()
        val auth = authViewModel(repository)
        val profile = profileViewModel(repository)

        profile.onDisplaynameChanged("Capivara Veloz")
        profile.saveProfile()
        advanceUntilIdle()

        assertEquals("Capivara Veloz", auth.uiState.value.profile?.displayname)
    }

    @Test
    fun fotoNova_mudaOAvatarDaBarra() = runTest {
        val repository = FakeProfileRepository()
        val auth = authViewModel(repository)
        val profile = profileViewModel(repository)

        profile.uploadAvatar(byteArrayOf(1, 2, 3), "rosto.jpg")
        advanceUntilIdle()

        assertEquals("https://cdn.test/avatars/rosto.jpg", auth.uiState.value.profile?.avatarUrl)
    }

    @Test
    fun perfilSalvoDeOutraConta_naoMudaOAtual() {
        val current = UserMeResponse(
            id = "u1",
            username = "user_abc123",
            displayname = "Capivara Veloz",
            isAnonymous = true,
            roles = emptyList(),
        )
        val other = UserProfileResponse(id = "u2", username = "outra", displayname = "Outra Pessoa")

        assertEquals(current, current.withSaved(other))
    }
}
