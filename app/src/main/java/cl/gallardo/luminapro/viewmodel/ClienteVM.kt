package cl.gallardo.luminapro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.gallardo.luminapro.data.Cliente
import cl.gallardo.luminapro.domain.ClienteRepo
import cl.gallardo.luminapro.data.ClientCreateDto
import cl.gallardo.luminapro.data.createClientsApi
import cl.gallardo.luminapro.data.ClientDto
import cl.gallardo.luminapro.data.toCliente
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClienteVM(private val repo: ClienteRepo) : ViewModel() {
    val clientes = repo.clientes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    fun addCliente(c: Cliente) = viewModelScope.launch { repo.add(c) }

    fun addClienteRemote(c: Cliente, baseUrl: String? = null) = viewModelScope.launch {
        val api = if (baseUrl == null) createClientsApi() else createClientsApi(baseUrl)
        val body = ClientCreateDto(
            nombre = c.nombre,
            telefono = c.telefono,
            correo = c.correo,
            fotoUri = c.fotoUri
        )
        val res = kotlin.runCatching { api.createClient(body) }.getOrNull()
        val withRemote = if (res != null) c.copy(remoteId = res.id) else c
        repo.add(withRemote)
    }

    fun syncClientes(baseUrl: String? = null) = viewModelScope.launch {
        val api = if (baseUrl == null) createClientsApi() else createClientsApi(baseUrl)
        val remotos: List<ClientDto> = kotlin.runCatching { api.getClients() }.getOrDefault(emptyList())
        remotos.forEach { repo.add(it.toCliente()) }
    }

    fun updateCliente(c: Cliente) = viewModelScope.launch { repo.update(c) }

    fun deleteCliente(c: Cliente) = viewModelScope.launch { repo.delete(c) }

    fun updateClienteRemote(c: Cliente, baseUrl: String? = null) = viewModelScope.launch {
        val api = if (baseUrl == null) createClientsApi() else createClientsApi(baseUrl)
        if (c.remoteId != null) {
            val body = ClientCreateDto(c.nombre, c.telefono, c.correo, c.fotoUri)
            kotlin.runCatching { api.updateClient(c.remoteId, body) }
        }
        repo.update(c)
    }

    fun deleteClienteRemote(c: Cliente, baseUrl: String? = null) = viewModelScope.launch {
        val api = if (baseUrl == null) createClientsApi() else createClientsApi(baseUrl)
        if (c.remoteId != null) kotlin.runCatching { api.deleteClient(c.remoteId) }
        repo.delete(c)
    }
}
