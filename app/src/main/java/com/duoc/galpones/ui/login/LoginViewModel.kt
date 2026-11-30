package com.duoc.galpones.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.domain.repository.UsuarioRepository
import com.duoc.galpones.domain.validation.ValidadorLogin
import com.duoc.galpones.domain.model.Rol
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado del formulario de login: lo escrito, el perfil elegido, errores y carga. */
data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val perfil: Rol? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorPerfil: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val ingresoExitoso: Boolean = false
)

/** Valida el formulario y consulta el microservicio. Si las credenciales sirven, inicia la sesión. */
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

    fun onPerfilChange(valor: Rol) {
        _estado.update { it.copy(perfil = valor, errorPerfil = null, errorGeneral = null) }
    }

    /** Valida los campos y luego busca al usuario. Con errores no consulta el servidor. */
    fun onIngresar() {
        val actual = _estado.value
        if (actual.cargando) return

        val resultado = ValidadorLogin.validar(actual.correo, actual.clave, actual.perfil)
        val perfil = actual.perfil
        if (!resultado.esValido || perfil == null) {
            _estado.update {
                it.copy(
                    errorCorreo = resultado.errorCorreo,
                    errorClave = resultado.errorClave,
                    errorPerfil = resultado.errorPerfil
                )
            }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            try {
                val usuario = repositorio.iniciarSesion(
                    actual.correo.trim(), actual.clave, perfil
                )
                if (usuario == null) {
                    mostrarError("Correo, clave o perfil incorrectos")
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

    /** Apaga la señal de ingreso para que no se repita al volver a la pantalla. */
    fun ingresoProcesado() {
        _estado.update { it.copy(ingresoExitoso = false) }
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
