package app.loobby.feature.home.presentation

import app.loobby.feature.groups.domain.model.GroupDomain
import kotlin.test.Test
import kotlin.test.assertEquals

/** O grupo renomeado ou com foto nova troca na lista da barra lateral, no mesmo lugar. */
class GroupListUpdateTest {

    private fun group(id: String, name: String, imageUrl: String? = null) =
        GroupDomain(id = id, name = name, inviteCode = "ABC123", imageUrl = imageUrl, ownerId = "dono")

    private val groups = listOf(group("a", "My First Group"), group("b", "Turma da Sexta"))

    @Test
    fun grupoMudado_trocaNoMesmoLugar() {
        val renamed = group("a", "Galera do Fim de Semana", imageUrl = "https://f/a.jpg")

        val result = groups.withUpdated(renamed)

        assertEquals(listOf("Galera do Fim de Semana", "Turma da Sexta"), result.map { it.name })
        assertEquals("https://f/a.jpg", result.first().imageUrl)
    }

    @Test
    fun grupoQueNaoEstaNaLista_naoEntra() {
        assertEquals(groups, groups.withUpdated(group("c", "Outro")))
    }
}
