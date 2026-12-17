package com.duoc.galpones.ui.galpones.detalle

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import com.duoc.galpones.ui.components.EstadoVacio
import com.duoc.galpones.ui.components.MensajeErrorAnimado
import com.duoc.galpones.ui.components.SemaforoEstado
import com.duoc.galpones.ui.components.contenedorApp

/** Detalle de un galpón: estado, última medición, umbrales y observaciones, con botones a otras pantallas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    galponId: Int,
    onVolver: () -> Unit,
    onHistorial: () -> Unit,
    onUmbrales: (() -> Unit)?,
    onObservacion: () -> Unit,
    onEditarObservacion: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetalleViewModel = viewModel(
        factory = DetalleViewModel.Factory(
            galponId,
            contenedorApp().galponRepository,
            contenedorApp().observacionRepository
        )
    )
) {
    val estado by viewModel.estado.collectAsState()
    // Id de la observación que se quiere eliminar; null mientras no hay diálogo abierto.
    var idPorEliminar by remember { mutableStateOf<Long?>(null) }

    idPorEliminar?.let { id ->
        DialogoEliminar(
            onConfirmar = {
                viewModel.eliminarObservacion(id)
                idPorEliminar = null
            },
            onCancelar = { idPorEliminar = null }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(estado.nombre.ifEmpty { "Detalle del galpón" }) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                estado.cargando -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
                !estado.encontrado -> EstadoVacio(
                    titulo = "No se encontró el galpón",
                    mensaje = "Vuelve a la lista e intenta de nuevo."
                )
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = estado.granja,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                SemaforoEstado(estado = estado.estado)
                            }
                            Text(
                                text = "Temperatura: ${estado.temperatura}",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Humedad: ${estado.humedad}",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Actualizado: ${estado.actualizacion}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Umbrales configurados",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Temperatura: ${estado.umbralTemperatura}")
                            Text("Humedad: ${estado.umbralHumedad}")
                        }
                    }

                    Button(onClick = onHistorial, modifier = Modifier.fillMaxWidth()) {
                        Text("Ver historial")
                    }
                    if (onUmbrales != null) {
                        OutlinedButton(onClick = onUmbrales, modifier = Modifier.fillMaxWidth()) {
                            Text("Editar umbrales")
                        }
                    }
                    OutlinedButton(onClick = onObservacion, modifier = Modifier.fillMaxWidth()) {
                        Text("Registrar observación")
                    }

                    Text(
                        text = "Observaciones recientes",
                        style = MaterialTheme.typography.titleMedium
                    )
                    MensajeErrorAnimado(estado.errorEliminar)
                    if (estado.observaciones.isEmpty()) {
                        Text(
                            text = "Aún no hay observaciones para este galpón.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        // animateContentSize suaviza el cambio de tamaño al borrar o agregar.
                        Column(
                            modifier = Modifier.animateContentSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            estado.observaciones.take(5).forEach { observacion ->
                                TarjetaObservacion(
                                    observacion = observacion,
                                    onEditar = { onEditarObservacion(observacion.id) },
                                    onEliminar = { idPorEliminar = observacion.id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Una observación con sus botones de editar y eliminar. */
@Composable
private fun TarjetaObservacion(
    observacion: ObservacionUi,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(observacion.texto)
                Text(
                    text = observacion.fecha,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEditar) {
                Icon(imageVector = Icons.Filled.Edit, contentDescription = "Editar observación")
            }
            IconButton(onClick = onEliminar) {
                Icon(imageVector = Icons.Filled.Delete, contentDescription = "Eliminar observación")
            }
        }
    }
}

/** Pide confirmación antes de borrar. */
@Composable
private fun DialogoEliminar(onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Eliminar observación") },
        text = { Text("Esta acción no se puede deshacer.") },
        confirmButton = { TextButton(onClick = onConfirmar) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
