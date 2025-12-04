package cl.gallardo.luminapro

import cl.gallardo.luminapro.data.ProjectDto
import cl.gallardo.luminapro.data.toProyecto
import org.junit.Assert.assertEquals
import org.junit.Test

class ProyectoMappingTest {
    @Test
    fun `mapea ISO con hora a Proyecto`() {
        val dto = ProjectDto(
            id = "abc",
            title = "Boda",
            client = "Gonzales",
            date = "2025-12-01T15:00:00Z",
            location = "Santiago",
            description = "Sesión",
            photos = listOf("https://ejemplo/foto1.jpg"),
            tags = listOf("boda")
        )
        val p = dto.toProyecto()
        assertEquals("Boda", p.nombre)
        assertEquals("Sesión", p.notas)
        assertEquals("https://ejemplo/foto1.jpg", p.fotoUri)
    }

    @Test
    fun `mapea fecha simple a Proyecto`() {
        val dto = ProjectDto(
            id = "def",
            title = "Sesión",
            client = "Perez",
            date = "2025-12-02",
            location = "Providencia",
            description = "Descripción",
            photos = emptyList(),
            tags = emptyList()
        )
        val p = dto.toProyecto()
        assertEquals("Sesión", p.nombre)
        assertEquals(null, p.fotoUri)
    }
}

