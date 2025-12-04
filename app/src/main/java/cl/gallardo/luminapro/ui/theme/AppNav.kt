package cl.gallardo.luminapro.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.gallardo.luminapro.viewmodel.ClienteVM
import cl.gallardo.luminapro.viewmodel.ProyectoVM
import cl.gallardo.luminapro.viewmodel.UsuarioVM
import androidx.compose.foundation.layout.padding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(proyectoVM: ProyectoVM, clienteVM: ClienteVM, usuarioVM: UsuarioVM) {
    val nav = rememberNavController()
    val items = listOf(
        BottomItem("Dashboard", "Inicio", Icons.Filled.Home),
        BottomItem("Proyectos", "Proyectos", Icons.Filled.List),
        BottomItem("Agenda", "Agenda", Icons.Filled.DateRange),
        BottomItem("Clientes", "Clientes", Icons.Filled.Person),
        BottomItem("Perfil", "Perfil", Icons.Filled.Settings),
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        when (nav.currentBackStackEntry?.destination?.route) {
                            "Dashboard" -> "Panel Principal"
                            "Proyectos" -> "Gestión de Proyectos"
                            "NuevoProyecto" -> "Nuevo Proyecto"
                            "Clientes" -> "Clientes"
                            "Agenda" -> "Agenda"
                            "Perfil" -> "Perfil"
                            else -> "LuminaPro"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    val canGoBack = nav.previousBackStackEntry != null
                    if (canGoBack) {
                        IconButton(onClick = { nav.navigateUp() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = { BottomBar(nav, items) }
    ) { pad ->
        NavHost(nav, startDestination = "Dashboard", modifier = Modifier.padding(pad)) {
            composable("Dashboard") { DashboardScreen(proyectoVM, nav) }
            composable("Proyectos") { ProyectosScreen(proyectoVM, nav) }
            composable("NuevoProyecto") { NuevoProyectoScreen(proyectoVM, clienteVM, nav) }
            composable("EditarProyecto/{id}") { back ->
                val id = back.arguments?.getString("id")?.toIntOrNull() ?: return@composable
                EditarProyectoScreen(proyectoVM, nav, id)
            }
            composable("DetalleProyecto/{id}") { back ->
                val id = back.arguments?.getString("id")?.toIntOrNull() ?: return@composable
                DetalleProyectoScreen(proyectoVM, clienteVM, nav, id)
            }
            composable("Agenda") { AgendaScreen(proyectoVM, clienteVM, nav) }
            composable("Clientes") { ClientesScreen(clienteVM) }
            composable("Perfil") { PerfilScreen(usuarioVM) }
        }
    }
}
