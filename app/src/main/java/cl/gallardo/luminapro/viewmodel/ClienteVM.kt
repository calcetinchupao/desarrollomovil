package cl.gallardo.luminapro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.gallardo.luminapro.data.Cliente
import cl.gallardo.luminapro.domain.ClienteRepo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClienteVM(private val repo: ClienteRepo) : ViewModel() {
    val clientes = repo.clientes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    fun addCliente(c: Cliente) = viewModelScope.launch { repo.add(c) }

    fun updateCliente(c: Cliente) = viewModelScope.launch { repo.update(c) }

    fun deleteCliente(c: Cliente) = viewModelScope.launch { repo.delete(c) }
}