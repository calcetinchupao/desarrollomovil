package cl.gallardo.luminapro.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cl.gallardo.luminapro.data.Proyecto
import cl.gallardo.luminapro.notify.scheduleReminder
import cl.gallardo.luminapro.viewmodel.ClienteVM
import cl.gallardo.luminapro.viewmodel.ProyectoVM
import coil.compose.AsyncImage
import java.time.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoProyectoScreen(
    proyectoVM: ProyectoVM,
    clienteVM: ClienteVM,
    nav: NavHostController
) {
    val clientes by clienteVM.clientes.collectAsState()
    val context = LocalContext.current

    // Variables de formulario
    var nombre by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("Pendiente") }

    // Selector de cliente
    var clienteExpanded by remember { mutableStateOf(false) }
    var clienteNombre by remember { mutableStateOf("Seleccionar cliente") }
    var clienteId by remember { mutableStateOf(0) }

    // Fecha y hora
    var fecha by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())

    // Hora manual (24h)
    var hora by remember { mutableStateOf(LocalTime.now().hour) }
    var minutos by remember { mutableStateOf(LocalTime.now().minute) }
    var showHoraDialog by remember { mutableStateOf(false) }

    // Imagen
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    val pickImage = rememberLauncherForActivityResult(GetContent()) { uri ->
        if (uri != null) fotoUri = uri
    }

    // Validación
    var nombreErr by remember { mutableStateOf<String?>(null) }
    fun validar(): Boolean {
        nombreErr = if (nombre.trim().length < 3) "Mínimo 3 caracteres" else null
        return nombreErr == null
    }

    // Dialogo de fecha
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        fecha = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = datePickerState) }
    }

    // Diálogo de hora (formato 24h)
    if (showHoraDialog) {
        AlertDialog(
            onDismissRequest = { showHoraDialog = false },
            confirmButton = {
                TextButton(onClick = { showHoraDialog = false }) { Text("Aceptar") }
            },
            title = { Text("Seleccionar hora (24h)") },
            text = {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = hora.toString(),
                        onValueChange = {
                            val n = it.toIntOrNull()
                            if (n != null && n in 0..23) hora = n
                        },
                        label = { Text("Hora (0–23)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = minutos.toString(),
                        onValueChange = {
                            val n = it.toIntOrNull()
                            if (n != null && n in 0..59) minutos = n
                        },
                        label = { Text("Minutos (0–59)") },
                        singleLine = true
                    )
                    Text(
                        text = "Seleccionado: %02d:%02d".format(hora, minutos),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        )
    }

    // Interfaz
    Column(Modifier.padding(16.dp)) {
        Text("Nuevo proyecto", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del proyecto") },
            isError = nombreErr != null,
            supportingText = { nombreErr?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // Selector de cliente
        ExposedDropdownMenuBox(
            expanded = clienteExpanded,
            onExpandedChange = { clienteExpanded = it }
        ) {
            OutlinedTextField(
                value = clienteNombre,
                onValueChange = {},
                readOnly = true,
                label = { Text("Cliente") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clienteExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = clienteExpanded,
                onDismissRequest = { clienteExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("— Sin asignar —") },
                    onClick = {
                        clienteId = 0
                        clienteNombre = "— Sin asignar —"
                        clienteExpanded = false
                    }
                )
                clientes.forEach { c ->
                    DropdownMenuItem(
                        text = { Text(c.nombre) },
                        onClick = {
                            clienteId = c.id
                            clienteNombre = c.nombre
                            clienteExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Estado simple
        OutlinedTextField(
            value = estado,
            onValueChange = { estado = it },
            label = { Text("Estado (Pendiente / En progreso / Finalizado)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // Fecha
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Fecha: ${fecha}", style = MaterialTheme.typography.bodyLarge)
            TextButton(onClick = { showDatePicker = true }) { Text("Elegir fecha") }
        }

        // Hora
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Hora: %02d:%02d".format(hora, minutos),
                style = MaterialTheme.typography.bodyLarge
            )
            TextButton(onClick = { showHoraDialog = true }) { Text("Editar hora") }
        }

        Spacer(Modifier.height(8.dp))

        // Notas
        OutlinedTextField(
            value = notas,
            onValueChange = { notas = it },
            label = { Text("Notas") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // Imagen
        Button(onClick = { pickImage.launch("image/*") }) { Text("Agregar foto de referencia") }
        fotoUri?.let {
            Spacer(Modifier.height(8.dp))
            AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(12.dp))

        // Guardar
        Button(
            onClick = {
                if (validar()) {
                    proyectoVM.addProyecto(
                        Proyecto(
                            nombre = nombre,
                            clienteId = clienteId,
                            fecha = fecha.toEpochDay(),
                            hora = hora,
                            minutos = minutos,
                            estado = estado,
                            notas = notas,
                            fotoUri = fotoUri?.toString()
                        )
                    )
                    scheduleReminder(context, 1)
                    nav.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar y programar recordatorio")
        }
    }
}