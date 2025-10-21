package cl.gallardo.luminapro.domain

import cl.gallardo.luminapro.data.Cliente
import cl.gallardo.luminapro.data.ClienteDao
import kotlinx.coroutines.flow.Flow

class ClienteRepo(private val dao: ClienteDao) {
    val clientes: Flow<List<Cliente>> = dao.observeAll()

    suspend fun add(c: Cliente) = dao.insert(c)
    suspend fun update(c: Cliente) = dao.update(c)
    suspend fun delete(c: Cliente) = dao.delete(c)
}