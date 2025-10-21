package cl.gallardo.luminapro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.gallardo.luminapro.data.Proyecto
import cl.gallardo.luminapro.domain.ProyectoRepo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProyectoVM(private val repo: ProyectoRepo) : ViewModel() {

    // Flujo con la lista de proyectos
    val proyectos = repo.proyectos.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Agregar un proyecto
    fun addProyecto(p: Proyecto) = viewModelScope.launch {
        repo.add(p)
    }

    // Editar proyecto existente
    fun updateProyecto(p: Proyecto) = viewModelScope.launch {
        repo.update(p)
    }

    // ✅ Eliminar proyecto
    fun deleteProyecto(p: Proyecto) = viewModelScope.launch {
        repo.delete(p)
    }
}