package cl.gallardo.luminapro.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cl.gallardo.luminapro.viewmodel.ProyectoVM

@Composable
fun EditarProyectoScreen(vm: ProyectoVM, nav: NavHostController, proyectoId: Int) {
    val proyectos by vm.proyectos.collectAsState()
    val proyecto = proyectos.find { it.id == proyectoId } ?: return

    var nombre by remember { mutableStateOf(proyecto.nombre) }
    var notas by remember { mutableStateOf(proyecto.notas) }

    Column(Modifier.padding(16.dp)) {
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") })
        OutlinedTextField(notas, { notas = it }, label = { Text("Notas") })

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = {
                vm.updateProyectoRemote(proyecto.copy(nombre = nombre, notas = notas))
                nav.popBackStack()
            }) { Text("Guardar cambios") }

            Button(
                onClick = {
                    vm.deleteProyectoRemote(proyecto)
                    nav.popBackStack()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Eliminar") }
        }
    }
}
