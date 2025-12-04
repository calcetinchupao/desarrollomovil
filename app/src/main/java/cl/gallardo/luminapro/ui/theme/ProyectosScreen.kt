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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cl.gallardo.luminapro.data.Proyecto
import cl.gallardo.luminapro.viewmodel.ProyectoVM

@Composable
fun ProyectosScreen(vm: ProyectoVM, nav: NavHostController) {
    val proyectos by vm.proyectos.collectAsState()
    val syncing by vm.syncing.collectAsState(initial = false)
    val syncError by vm.syncError.collectAsState()
    val healthMessage by vm.healthMessage.collectAsState()
    var serverUrl by rememberSaveable { mutableStateOf("") }
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate("NuevoProyecto") }) { Text("+") }
        }
    ) { pad ->
        LazyColumn(contentPadding = pad) {
            item {
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("Servidor (http://IP:8000)") },
                    modifier = Modifier.padding(12.dp)
                )
                Button(onClick = {
                    if (serverUrl.isNotBlank()) cl.gallardo.luminapro.data.setDefaultBaseUrl(serverUrl)
                    vm.syncFromRemote(if (serverUrl.isBlank()) null else serverUrl)
                }, enabled = !syncing, modifier = Modifier.padding(12.dp)) {
                    Text("Sincronizar remoto")
                }
                Button(onClick = {
                    if (serverUrl.isNotBlank()) cl.gallardo.luminapro.data.setDefaultBaseUrl(serverUrl)
                    vm.testConnection(if (serverUrl.isBlank()) null else serverUrl)
                }, modifier = Modifier.padding(12.dp)) {
                    Text("Probar conexión")
                }
                if (syncing) {
                    CircularProgressIndicator()
                }
                if (syncError != null) {
                    Text(syncError!!, color = MaterialTheme.colorScheme.error)
                }
                if (healthMessage != null) {
                    Text(healthMessage!!)
                }
            }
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
