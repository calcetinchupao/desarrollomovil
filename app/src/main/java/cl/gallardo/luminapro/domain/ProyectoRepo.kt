package cl.gallardo.luminapro.domain

import cl.gallardo.luminapro.data.Proyecto
import cl.gallardo.luminapro.data.ProyectoDao
import kotlinx.coroutines.flow.Flow

class ProyectoRepo(private val dao: ProyectoDao) {

    val proyectos: Flow<List<Proyecto>> = dao.observeAll()

    suspend fun add(p: Proyecto) = dao.insert(p)

    suspend fun update(p: Proyecto) = dao.update(p)

    suspend fun delete(p: Proyecto) = dao.delete(p)
}