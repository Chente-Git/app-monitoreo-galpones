package com.duoc.galpones.ui.recuperar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.galpones.ui.components.BarraSuperiorVolver
import com.duoc.galpones.ui.components.BotonPrincipal
import com.duoc.galpones.ui.components.CampoFormulario
import com.duoc.galpones.ui.components.MensajeErrorAnimado
import com.duoc.galpones.ui.components.contenedorApp

/**
 * Recuperar clave: la persona escribe su correo y el servidor genera una clave temporal.
 * La tarjeta verde simula el correo que le llegaría.
 */
@Composable
fun RecuperarClaveScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecuperarClaveViewModel = viewModel(
        factory = RecuperarClaveViewModel.Factory(contenedorApp().usuarioRepository)
    )
) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = { BarraSuperiorVolver(titulo = "Recuperar clave", onVolver = onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Escribe el correo de tu cuenta y te enviaremos una clave temporal.",
                style = MaterialTheme.typography.bodyMedium
            )
            CampoFormulario(
                valor = estado.correo,
                onValorChange = viewModel::onCorreoChange,
                etiqueta = "Correo",
                icono = Icons.Filled.Email,
                error = estado.errorCorreo,
                tipoTeclado = KeyboardType.Email
            )
            MensajeErrorAnimado(estado.errorGeneral)
            BotonPrincipal(texto = "Enviar clave temporal", cargando = estado.cargando, onClick = viewModel::onRecuperar)

            // Aparece con animación cuando el servidor responde.
            AnimatedVisibility(
                visible = estado.claveTemporal != null,
                enter = fadeIn() + expandVertically()
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Correo enviado (simulado)", style = MaterialTheme.typography.titleMedium)
                        Text("Tu clave temporal es:")
                        Text(
                            text = estado.claveTemporal.orEmpty(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Úsala para entrar y luego cámbiala en Mi perfil.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                            Text("Volver a iniciar sesión")
                        }
                    }
                }
            }
        }
    }
}
