package com.duoc.galpones.ui.usuarios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.galpones.domain.model.Perfil
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario
import com.duoc.galpones.ui.components.BarraSuperiorVolver
import com.duoc.galpones.ui.components.MensajeErrorAnimado
import com.duoc.galpones.ui.components.contenedorApp

/** Administración de usuarios (solo rol Administrador): ver, cambiar rol y eliminar. */
@Composable
fun UsuariosScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UsuariosViewModel = viewModel(
        factory = UsuariosViewModel.Factory(contenedorApp().usuarioRepository)
    )
) {
    val estado by viewModel.estado.collectAsState()
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = { BarraSuperiorVolver(titulo = "Usuarios", onVolver = onVolver) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            MensajeErrorAnimado(estado.mensaje, modifier = Modifier.padding(horizontal = 16.dp))
            if (estado.cargando) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // animateItem: las tarjetas se mueven suave al cambiar o eliminar un usuario.
                    items(estado.usuarios, key = { it.id }) { usuario ->
                        TarjetaUsuario(
                            usuario = usuario,
                            onCambiarRol = { rol -> viewModel.cambiarRol(usuario, rol) },
                            onEliminar = { porEliminar = usuario },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    // Confirmación antes de eliminar.
    porEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar a ${usuario.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { viewModel.eliminar(usuario); porEliminar = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    onCambiarRol: (Rol) -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Card(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                Text(usuario.correo, style = MaterialTheme.typography.bodySmall)
                Box {
                    // El nombre del rol lo da la clase Perfil.
                    AssistChip(
                        onClick = { menuAbierto = true },
                        label = { Text(Perfil.desdeRol(usuario.rol).nombre) }
                    )
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        Rol.entries.forEach { rol ->
                            DropdownMenuItem(
                                text = { Text(Perfil.desdeRol(rol).nombre) },
                                onClick = { menuAbierto = false; onCambiarRol(rol) }
                            )
                        }
                    }
                }
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar a ${usuario.nombre}")
            }
        }
    }
}
