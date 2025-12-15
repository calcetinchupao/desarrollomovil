package cl.gallardo.luminapro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.gallardo.luminapro.data.AppDb
import cl.gallardo.luminapro.domain.ClienteRepo
import cl.gallardo.luminapro.domain.ProyectoRepo
import cl.gallardo.luminapro.domain.UsuarioRepo
import cl.gallardo.luminapro.ui.AppScaffold
import cl.gallardo.luminapro.ui.theme.LuminaProTheme
import cl.gallardo.luminapro.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDb.build(this)
        val proyectoRepo = ProyectoRepo(db.proyectoDao())
        val clienteRepo = ClienteRepo(db.clienteDao())
        val usuarioRepo = UsuarioRepo(db.usuarioDao())

        val proyectoFactory = ProyectoVMFactory(proyectoRepo)
        val clienteFactory = ClienteVMFactory(clienteRepo)
        val usuarioFactory = UsuarioVMFactory(usuarioRepo)

        setContent {
            LuminaProTheme {
                val proyectoVM: ProyectoVM = viewModel(factory = proyectoFactory)
                val clienteVM: ClienteVM = viewModel(factory = clienteFactory)
                val usuarioVM: UsuarioVM = viewModel(factory = usuarioFactory)
                AppScaffold(proyectoVM = proyectoVM, clienteVM = clienteVM, usuarioVM = usuarioVM)
            }
        }
    }
}
    