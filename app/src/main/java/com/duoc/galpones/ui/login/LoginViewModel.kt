package com.duoc.galpones.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.domain.repository.UsuarioRepository
import com.duoc.galpones.domain.validation.ValidadorLogin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado del formulario de login: lo escrito, los errores y si está cargando. */
data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val ingresoExitoso: Boolean = false
)

/**
 * Valida el formulario y consulta el microservicio. Si las credenciales sirven, inicia la sesión.
 * El rol no se elige: lo manda el servidor junto con el usuario.
 */
class LoginViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errorClave = null, errorGeneral = null) }
    }

    /** Valida los campos y luego busca al usuario. Con errores no consulta el servidor. */
    fun onIngresar() {
        val actual = _estado.value
        if (actual.cargando) return

        val errorCorreo = ValidadorLogin.validarCorreo(actual.correo)
        val errorClave = ValidadorLogin.validarClave(actual.clave)
        if (errorCorreo != null || errorClave != null) {
            _estado.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            try {
                val usuario = repositorio.iniciarSesion(actual.correo.trim(), actual.clave)
                if (usuario == null) {
                    mostrarError("Correo o clave incorrectos")
                } else {
                    SesionActual.iniciar(usuario)
                    _estado.update { it.copy(cargando = false, ingresoExitoso = true) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mostrarError("No se pudo conectar con el servidor")
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _estado.update { it.copy(cargando = false, errorGeneral = mensaje) }
    }

    /** Apaga la señal de ingreso y limpia la clave, para cuando se vuelva al login. */
    fun ingresoProcesado() {
        _estado.update { it.copy(ingresoExitoso = false, clave = "") }
    }

    /** Fábrica que entrega las dependencias al ViewModel, porque Android no le pasa parámetros solo. */
    class Factory(
        private val repositorio: UsuarioRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LoginViewModel(repositorio) as T
    }
}
