package com.duoc.galpones.ui.perfil

import android.Manifest
import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.platform.camara.FotoPerfil
import com.duoc.galpones.ui.components.BarraSuperiorVolver
import com.duoc.galpones.ui.components.BotonPrincipal
import com.duoc.galpones.ui.components.CampoFormulario
import com.duoc.galpones.ui.components.ConfirmacionGuardado
import com.duoc.galpones.ui.components.MensajeErrorAnimado
import com.duoc.galpones.ui.components.contenedorApp
import com.duoc.galpones.ui.permisos.ResultadoPermiso
import com.duoc.galpones.ui.permisos.rememberManejadorPermiso

/** Mi perfil: foto con la cámara, rol con sus permisos y formulario para editar los datos. */
@Composable
fun PerfilScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PerfilViewModel = viewModel(
        factory = PerfilViewModel.Factory(contenedorApp().usuarioRepository)
    )
) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = { BarraSuperiorVolver(titulo = "Mi perfil", onVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FotoConCamara(usuarioId = SesionActual.usuario?.id ?: 0)

            // Rol y permisos: la lista sale de Perfil.permisos() (polimorfismo).
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Rol: ${estado.nombreRol}", style = MaterialTheme.typography.titleMedium)
                    estado.permisos.forEach { permiso ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle, contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp)
                            )
                            Text(permiso, modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                }
            }

            CampoFormulario(
                valor = estado.nombre,
                onValorChange = viewModel::onNombreChange,
                etiqueta = "Nombre completo",
                icono = Icons.Filled.Person,
                error = estado.errorNombre
            )
            CampoFormulario(
                valor = estado.correo,
                onValorChange = viewModel::onCorreoChange,
                etiqueta = "Correo",
                icono = Icons.Filled.Email,
                error = estado.errorCorreo,
                tipoTeclado = KeyboardType.Email
            )
            CampoFormulario(
                valor = estado.claveNueva,
                onValorChange = viewModel::onClaveChange,
                etiqueta = "Clave nueva (opcional)",
                icono = Icons.Filled.Lock,
                error = estado.errorClave,
                ayuda = "Déjala vacía para mantener la actual",
                tipoTeclado = KeyboardType.Password,
                ocultarTexto = true
            )
            CampoFormulario(
                valor = estado.confirmacion,
                onValorChange = viewModel::onConfirmacionChange,
                etiqueta = "Repite la clave nueva",
                icono = Icons.Filled.Lock,
                error = estado.errorConfirmacion,
                tipoTeclado = KeyboardType.Password,
                ocultarTexto = true
            )
            MensajeErrorAnimado(estado.errorGeneral)
            BotonPrincipal(texto = "Guardar cambios", cargando = estado.cargando, onClick = viewModel::onGuardar)
            ConfirmacionGuardado(visible = estado.guardadoExitoso, texto = "Perfil actualizado")
        }
    }
}

/**
 * Recurso nativo: CÁMARA. Pide el permiso CAMERA, abre la cámara y guarda la foto
 * en el teléfono con FotoPerfil.
 */
@Composable
private fun FotoConCamara(usuarioId: Int) {
    val contexto = LocalContext.current
    var foto by remember { mutableStateOf<Bitmap?>(FotoPerfil.cargar(contexto, usuarioId)) }
    var aviso by remember { mutableStateOf<String?>(null) }

    // TakePicturePreview abre la cámara y devuelve una foto pequeña (null si se cancela).
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { nueva ->
        if (nueva != null) {
            FotoPerfil.guardar(contexto, usuarioId, nueva)
            foto = nueva
        }
    }

    val permisoCamara = rememberManejadorPermiso(Manifest.permission.CAMERA) { resultado ->
        if (resultado == ResultadoPermiso.CONCEDIDO) {
            aviso = null
            try {
                camara.launch(null)
            } catch (e: ActivityNotFoundException) {
                aviso = "Este dispositivo no tiene una app de cámara"
            }
        } else {
            aviso = "Sin permiso de cámara no se puede tomar la foto"
        }
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        // Crossfade: cambia de ícono a foto con una transición suave.
        Crossfade(targetState = foto, label = "fotoPerfil") { imagen ->
            if (imagen != null) {
                Image(
                    bitmap = imagen.asImageBitmap(),
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(112.dp).clip(CircleShape)
                )
            } else {
                Icon(
                    Icons.Filled.AccountCircle, contentDescription = "Sin foto de perfil",
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(112.dp)
                )
            }
        }
        OutlinedButton(onClick = { permisoCamara.solicitar() }) {
            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("Tomar foto", modifier = Modifier.padding(start = 8.dp))
        }
        MensajeErrorAnimado(aviso)
    }
}
