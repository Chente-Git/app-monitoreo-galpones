package com.duoc.galpones.ui.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.galpones.ui.components.BarraSuperiorVolver
import com.duoc.galpones.ui.components.BotonPrincipal
import com.duoc.galpones.ui.components.CampoFormulario
import com.duoc.galpones.ui.components.ConfirmacionGuardado
import com.duoc.galpones.ui.components.MensajeErrorAnimado
import com.duoc.galpones.ui.components.contenedorApp
import kotlinx.coroutines.delay

/** Formulario para crear una cuenta. Al terminar confirma y vuelve al login. */
@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegistroViewModel = viewModel(
        factory = RegistroViewModel.Factory(contenedorApp().usuarioRepository)
    )
) {
    val estado by viewModel.estado.collectAsState()

    // Muestra la confirmación 1,8 s y vuelve al login.
    LaunchedEffect(estado.registroExitoso) {
        if (estado.registroExitoso) {
            delay(1800)
            onVolver()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { BarraSuperiorVolver(titulo = "Crear cuenta", onVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tu cuenta parte con el rol Operario. El administrador puede cambiarlo.",
                style = MaterialTheme.typography.bodyMedium
            )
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
                valor = estado.clave,
                onValorChange = viewModel::onClaveChange,
                etiqueta = "Clave",
                icono = Icons.Filled.Lock,
                error = estado.errorClave,
                ayuda = "Mínimo 8 caracteres y al menos un número",
                tipoTeclado = KeyboardType.Password,
                ocultarTexto = true
            )
            CampoFormulario(
                valor = estado.confirmacion,
                onValorChange = viewModel::onConfirmacionChange,
                etiqueta = "Repite la clave",
                icono = Icons.Filled.Lock,
                error = estado.errorConfirmacion,
                tipoTeclado = KeyboardType.Password,
                ocultarTexto = true
            )
            MensajeErrorAnimado(estado.errorGeneral)
            BotonPrincipal(texto = "Crear cuenta", cargando = estado.cargando, onClick = viewModel::onRegistrar)
            ConfirmacionGuardado(visible = estado.registroExitoso, texto = "Cuenta creada. Ya puedes entrar.")
        }
    }
}
