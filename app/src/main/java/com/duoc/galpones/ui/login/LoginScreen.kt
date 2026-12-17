package com.duoc.galpones.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.galpones.ui.components.BotonPrincipal
import com.duoc.galpones.ui.components.CampoFormulario
import com.duoc.galpones.ui.components.LogoApp
import com.duoc.galpones.ui.components.MensajeErrorAnimado
import com.duoc.galpones.ui.components.contenedorApp

/** Pantalla de inicio de sesión: logo, correo y clave. Desde aquí se va a registro y a recuperar clave. */
@Composable
fun LoginScreen(
    onIngresoExitoso: () -> Unit,
    onRegistrarse: () -> Unit,
    onRecuperarClave: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(
        factory = LoginViewModel.Factory(contenedorApp().usuarioRepository)
    )
) {
    val estado by viewModel.estado.collectAsState()

    // ingresoProcesado evita que el ingreso se repita si la pantalla se redibuja.
    LaunchedEffect(estado.ingresoExitoso) {
        if (estado.ingresoExitoso) {
            viewModel.ingresoProcesado()
            onIngresoExitoso()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoApp()
        Text(text = "Monitoreo de Galpones", style = MaterialTheme.typography.headlineMedium)
        Text(text = "Inicia sesión para continuar", style = MaterialTheme.typography.bodyMedium)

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
            tipoTeclado = KeyboardType.Password,
            ocultarTexto = true
        )

        MensajeErrorAnimado(estado.errorGeneral)

        BotonPrincipal(texto = "Entrar", cargando = estado.cargando, onClick = viewModel::onIngresar)

        TextButton(onClick = onRecuperarClave, modifier = Modifier.fillMaxWidth()) {
            Text("¿Olvidaste tu clave?")
        }
        TextButton(onClick = onRegistrarse, modifier = Modifier.fillMaxWidth()) {
            Text("¿No tienes cuenta? Regístrate")
        }
    }
}
