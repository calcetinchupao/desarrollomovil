package cl.gallardo.luminapro.domain

import cl.gallardo.luminapro.data.Usuario
import cl.gallardo.luminapro.data.UsuarioDao
import kotlinx.coroutines.flow.Flow

class UsuarioRepo(private val dao: UsuarioDao) {
    val usuario: Flow<Usuario?> = dao.observe()
    suspend fun upsert(u: Usuario) = dao.upsert(u)
}

