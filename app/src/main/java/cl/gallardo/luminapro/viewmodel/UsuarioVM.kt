package cl.gallardo.luminapro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.gallardo.luminapro.domain.UsuarioRepo
import cl.gallardo.luminapro.data.createUsersApi
import cl.gallardo.luminapro.data.UserCreateDto
import cl.gallardo.luminapro.data.toUsuario
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UsuarioVM(private val repo: UsuarioRepo) : ViewModel() {
    val usuario = repo.usuario.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun sync(baseUrl: String? = null) {
        viewModelScope.launch {
            try {
                val api = if (baseUrl == null) createUsersApi() else createUsersApi(baseUrl)
                val list = api.getUsers()
                val first = list.firstOrNull()
                if (first != null) repo.upsert(first.toUsuario())
            } catch (e: Exception) {
                // Ignorar errores de red para evitar crash; se puede mostrar feedback en UI si se requiere
            }
        }
    }

    fun createRemoteUser(nombre: String, especialidad: String?, bio: String?, baseUrl: String? = null) {
        viewModelScope.launch {
            try {
                val api = if (baseUrl == null) createUsersApi() else createUsersApi(baseUrl)
                val body = UserCreateDto(nombre = nombre, especialidad = especialidad, bio = bio)
                val res = api.createUser(body)
                repo.upsert(res.toUsuario())
            } catch (e: Exception) {
                // Ignorar errores de red para evitar crash
            }
        }
    }
}
