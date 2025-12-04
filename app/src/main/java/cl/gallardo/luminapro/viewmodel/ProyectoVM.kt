package cl.gallardo.luminapro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.gallardo.luminapro.data.Proyecto
import cl.gallardo.luminapro.domain.ProyectoRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import cl.gallardo.luminapro.data.createLuminaApi
import cl.gallardo.luminapro.data.toProyecto

class ProyectoVM(private val repo: ProyectoRepo) : ViewModel() {

    // Lista de proyectos
    val proyectos = repo.proyectos.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Estado de validación centralizada
    private val _nombreError = MutableStateFlow<String?>(null)
    val nombreError: StateFlow<String?> = _nombreError

    private val _estadoError = MutableStateFlow<String?>(null)
    val estadoError: StateFlow<String?> = _estadoError

    private val _formValid = MutableStateFlow(false)
    val formValid: StateFlow<Boolean> = _formValid

    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError

    private val _healthMessage = MutableStateFlow<String?>(null)
    val healthMessage: StateFlow<String?> = _healthMessage

    /** --- VALIDACIÓN CENTRALIZADA --- */
    fun validarFormulario(
        nombre: String,
        estado: String,
        fecha: Long,
        hora: Int,
        minutos: Int
    ): Boolean {
        var esValido = true

        // Validar nombre
        if (nombre.trim().length < 3) {
            _nombreError.value = "Debe tener al menos 3 caracteres"
            esValido = false
        } else {
            _nombreError.value = null
        }

        // Validar estado
        if (estado.isBlank()) {
            _estadoError.value = "Campo obligatorio"
            esValido = false
        } else {
            _estadoError.value = null
        }

        // Validar fecha/hora (puedes expandir más adelante)
        if (fecha <= 0L) esValido = false
        if (hora !in 0..23 || minutos !in 0..59) esValido = false

        _formValid.value = esValido
        return esValido
    }

    /** --- CRUD --- */
    fun addProyecto(p: Proyecto) = viewModelScope.launch { repo.add(p) }

    fun updateProyecto(p: Proyecto) = viewModelScope.launch { repo.update(p) }

    fun deleteProyecto(p: Proyecto) = viewModelScope.launch { repo.delete(p) }

    fun updateProyectoRemote(p: Proyecto, baseUrl: String? = null) = viewModelScope.launch {
        val api = if (baseUrl == null) createLuminaApi() else createLuminaApi(baseUrl)
        if (p.remoteId != null) {
            val dto = cl.gallardo.luminapro.data.ProjectCreateDto(
                clientId = null,
                title = p.nombre,
                client = "",
                date = java.time.LocalDate.ofEpochDay(p.fecha).toString(),
                location = "N/A",
                description = p.notas,
                photos = emptyList(),
                tags = listOf(p.estado)
            )
            kotlin.runCatching { api.updateProject(p.remoteId, dto) }
        }
        repo.update(p)
    }

    fun deleteProyectoRemote(p: Proyecto, baseUrl: String? = null) = viewModelScope.launch {
        val api = if (baseUrl == null) createLuminaApi() else createLuminaApi(baseUrl)
        if (p.remoteId != null) kotlin.runCatching { api.deleteProject(p.remoteId) }
        repo.delete(p)
    }

    /** --- REMOTO --- */
    fun syncFromRemote(baseUrl: String? = null) {
        viewModelScope.launch {
            try {
                _syncError.value = null
                _syncing.value = true
                val api = if (baseUrl == null) createLuminaApi() else createLuminaApi(baseUrl)
                val remotos = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { api.getProjects() }.map { it.toProyecto() }
                val existentes = proyectos.value.map { it.nombre to it.fecha }.toSet()
                remotos.filter { (it.nombre to it.fecha) !in existentes }
                    .forEach { repo.add(it) }
            } catch (e: Exception) {
                _formValid.value = false
                _syncError.value = e.message
            } finally {
                _syncing.value = false
            }
        }
    }

    fun testConnection(baseUrl: String? = null) {
        viewModelScope.launch {
            try {
                val api = if (baseUrl == null) createLuminaApi() else createLuminaApi(baseUrl)
                val h = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { api.health() }
                _healthMessage.value = if (h.mongo == "ok") {
                    "Conexión OK (proyectos: ${h.proyectos_count ?: 0})"
                } else {
                    "Mongo desconectado: ${h.error ?: "verifica el servidor de MongoDB"}"
                }
            } catch (e: Exception) {
                _healthMessage.value = "Error de conexión: ${e.message}"
            }
        }
    }
}
