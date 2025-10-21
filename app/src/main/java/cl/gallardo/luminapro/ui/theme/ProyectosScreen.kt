package cl.gallardo.luminapro.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cl.gallardo.luminapro.data.Proyecto
import cl.gallardo.luminapro.viewmodel.ProyectoVM

@Composable
fun ProyectosScreen(vm: ProyectoVM, nav: NavHostController) {
    val proyectos by vm.proyectos.collectAsState()
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate("NuevoProyecto") }) { Text("+") }
        }
    ) { pad ->
        LazyColumn(contentPadding = pad) {
            items(proyectos, key = { it.id }) { p ->
                AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                    ProjectCard(p)
                }
            }
        }
    }
}

@Composable
fun ProjectCard(p: Proyecto) {
    Card(Modifier.padding(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(p.nombre, style = MaterialTheme.typography.titleMedium)
            Text("Estado: ${p.estado}")
            Text("Notas: ${if (p.notas.isEmpty()) "—" else p.notas}")
        }
    }
}