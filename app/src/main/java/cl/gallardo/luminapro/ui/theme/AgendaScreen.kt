package cl.gallardo.luminapro.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cl.gallardo.luminapro.data.Proyecto
import cl.gallardo.luminapro.viewmodel.ClienteVM
import cl.gallardo.luminapro.viewmodel.ProyectoVM
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(proyectoVM: ProyectoVM, clienteVM: ClienteVM, nav: NavHostController) {
    val proyectos by proyectoVM.proyectos.collectAsState()
    val clientes by clienteVM.clientes.collectAsState()

    // Agrupar proyectos por fecha
    val grouped = proyectos.groupBy { LocalDate.ofEpochDay(it.fecha) }
    val fmt = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy")

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val today = LocalDate.now()
                    val hoy = proyectos.find { LocalDate.ofEpochDay(it.fecha) == today }
                    if (hoy != null) {
                        nav.navigate("DetalleProyecto/${hoy.id}")
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Today,
                    contentDescription = "Ir a hoy"
                )
            }
        }
    ) { pad ->

        if (proyectos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay sesiones agendadas",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            return@Scaffold
        }

        // 🔹 Animación de aparición de la lista (fade + slide)
        AnimatedVisibility(
            visible = proyectos.isNotEmpty(),
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + shrinkVertically()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .padding(horizontal = 12.dp)
            ) {
                grouped.toSortedMap().forEach { (fecha, lista) ->
                    item {
                        Text(
                            text = fecha.format(fmt),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    items(lista) { p ->
                        val cliente = clientes.find { it.id == p.clienteId }
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            AgendaItemCard(
                                proyecto = p,
                                clienteNombre = cliente?.nombre,
                                hora = p.hora,
                                minutos = p.minutos,
                                nav = nav
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgendaItemCard(
    proyecto: Proyecto,
    clienteNombre: String?,
    hora: Int,
    minutos: Int,
    nav: NavHostController
) {
    val estadoColor = when (proyecto.estado.lowercase()) {
        "pendiente" -> Color(0xFFFFC107)
        "en progreso" -> Color(0xFF03A9F4)
        "finalizado" -> Color(0xFF4CAF50)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { nav.navigate("DetalleProyecto/${proyecto.id}") },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(estadoColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = proyecto.nombre,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = clienteNombre ?: "Sin cliente asignado",
                    color = Color.Gray
                )
                Text(
                    text = "Hora: %02d:%02d".format(hora, minutos),
                    color = Color.DarkGray,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Estado: ${proyecto.estado}",
                    color = estadoColor,
                    style = MaterialTheme.typography.bodySmall
                )
                if (proyecto.notas.isNotBlank()) {
                    Text(
                        text = "Notas: ${proyecto.notas.take(60)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}