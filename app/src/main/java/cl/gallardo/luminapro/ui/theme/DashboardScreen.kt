package cl.gallardo.luminapro.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cl.gallardo.luminapro.viewmodel.ProyectoVM
import cl.gallardo.luminapro.data.createExternalApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun DashboardScreen(vm: ProyectoVM, nav: NavHostController) {
    val proyectos by vm.proyectos.collectAsState()
    val proximos = proyectos.sortedBy { it.fecha }.take(3)

    Column(Modifier.padding(16.dp)) {
        Text("Próximos proyectos", style = MaterialTheme.typography.titleLarge)
        proximos.forEach {
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { nav.navigate("DetalleProyecto/${it.id}") }
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(it.nombre, style = MaterialTheme.typography.titleMedium)
                    Text("Fecha: ${LocalDate.ofEpochDay(it.fecha)}")
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.navigate("Proyectos") }, modifier = Modifier.fillMaxWidth()) {
            Text("Ver proyectos")
        }

        Spacer(Modifier.height(16.dp))
        Text("API externa", style = MaterialTheme.typography.titleLarge)
        val facts by produceState<List<String>>(initialValue = emptyList()) {
            val api = createExternalApi()
            val res = withContext(Dispatchers.IO) { kotlin.runCatching { api.getCatFacts(3) }.getOrNull() }
            value = res?.data?.map { it.fact } ?: emptyList()
        }
        facts.forEach { f ->
            Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Text(f, Modifier.padding(12.dp))
            }
        }
    }
}
