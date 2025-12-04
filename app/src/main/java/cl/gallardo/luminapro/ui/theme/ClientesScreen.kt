package cl.gallardo.luminapro.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.gallardo.luminapro.data.Cliente
import cl.gallardo.luminapro.viewmodel.ClienteVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientesScreen(vm: ClienteVM) {
    val clientes by vm.clientes.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    // Estados para editar cliente
    var editando by remember { mutableStateOf<Cliente?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var clienteAEliminar by remember { mutableStateOf<Cliente?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Gestión de clientes", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        Button(onClick = { vm.syncClientes() }, modifier = Modifier.fillMaxWidth()) { Text("Sincronizar clientes remotos") }
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre del cliente") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = correo, onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = telefono, onValueChange = { telefono = it },
            label = { Text("Teléfono o contacto") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                if (nombre.isNotBlank()) {
                    if (editando == null) {
                        // Agregar nuevo cliente
                        vm.addClienteRemote(
                            Cliente(
                                nombre = nombre.trim(),
                                correo = if (correo.isNotBlank()) correo.trim() else null,
                                telefono = if (telefono.isNotBlank()) telefono.trim() else null
                            )
                        )
                    } else {
                        // Editar cliente existente
                        vm.updateClienteRemote(
                            editando!!.copy(
                                nombre = nombre.trim(),
                                correo = correo.ifBlank { null },
                                telefono = telefono.ifBlank { null }
                            )
                        )
                        editando = null
                    }
                    nombre = ""
                    correo = ""
                    telefono = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editando == null) "Agregar cliente" else "Guardar cambios")
        }

        Spacer(Modifier.height(16.dp))
        Divider()
        Spacer(Modifier.height(8.dp))

        Text("Clientes registrados", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        LazyColumn {
            items(clientes) { c ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(c.nombre, style = MaterialTheme.typography.titleMedium)
                            if (!c.correo.isNullOrBlank()) {
                                Text("Correo: ${c.correo}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (!c.telefono.isNullOrBlank()) {
                                Text("Teléfono: ${c.telefono}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row {
                            IconButton(onClick = {
                                // Editar
                                editando = c
                                nombre = c.nombre
                                correo = c.correo ?: ""
                                telefono = c.telefono ?: ""
                            }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = {
                                clienteAEliminar = c
                                showDialog = true
                            }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }

        // Diálogo de confirmación para eliminar
        if (showDialog && clienteAEliminar != null) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                confirmButton = {
                    TextButton(onClick = {
                        vm.deleteClienteRemote(clienteAEliminar!!)
                        clienteAEliminar = null
                        showDialog = false
                    }) { Text("Eliminar") }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                },
                title = { Text("Confirmar eliminación") },
                text = { Text("¿Seguro que deseas eliminar a este cliente?") }
            )
        }
    }
}
