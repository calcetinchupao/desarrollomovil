package cl.gallardo.luminapro.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cl.gallardo.luminapro.viewmodel.ClienteVM
import cl.gallardo.luminapro.viewmodel.ProyectoVM
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@SuppressLint("DefaultLocale")
@Composable
fun DetalleProyectoScreen(
    proyectoVM: ProyectoVM,
    clienteVM: ClienteVM,
    nav: NavHostController,
    proyectoId: Int,
) {
    val proyectos by proyectoVM.proyectos.collectAsState()
    val clientes by clienteVM.clientes.collectAsState()
    val proyecto = proyectos.find { it.id == proyectoId } ?: run {
        Text("Proyecto no encontrado")
        return
    }

    val cliente = clientes.find { it.id == proyecto.clienteId }
    val fecha = LocalDate.ofEpochDay(proyecto.fecha)

    Column(Modifier.padding(16.dp)) {
        Text("Detalle del proyecto", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Nombre: ${proyecto.nombre}", style = MaterialTheme.typography.titleMedium)
        Text("Cliente: ${cliente?.nombre ?: "Sin asignar"}")
        Text("Correo: ${cliente?.correo ?: "-"}")
        Text("Teléfono: ${cliente?.telefono ?: "-"}")
        Text("Fecha: $fecha")
        Text("Estado: ${proyecto.estado}")
        Spacer(Modifier.height(8.dp))
        Text("Notas:")
        Text(proyecto.notas.ifBlank { "—" })

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { nav.navigate("EditarProyecto/${proyecto.id}") }) { Text("Editar") }
            Button(
                onClick = {
                    proyectoVM.deleteProyecto(proyecto)
                    nav.popBackStack()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Eliminar") }
        }
    }
}