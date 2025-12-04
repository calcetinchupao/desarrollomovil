package cl.gallardo.luminapro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.gallardo.luminapro.domain.ProyectoRepo
import cl.gallardo.luminapro.domain.ClienteRepo
import cl.gallardo.luminapro.domain.UsuarioRepo

/**
 * Factory para crear ProyectoVM con su repositorio.
 */
class ProyectoVMFactory(private val repo: ProyectoRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProyectoVM::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProyectoVM(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

/**
 * Factory para crear ClienteVM con su repositorio.
 */
class ClienteVMFactory(private val repo: ClienteRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClienteVM::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClienteVM(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

class UsuarioVMFactory(private val repo: UsuarioRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsuarioVM::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsuarioVM(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
