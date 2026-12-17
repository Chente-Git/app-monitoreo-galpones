package com.duoc.galpones.ui.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.galpones.domain.CorreoEnUsoException
import com.duoc.galpones.domain.repository.UsuarioRepository
import com.duoc.galpones.domain.validation.ValidadorUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado del formulario de registro. */
data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmacion: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val registroExitoso: Boolean = false
)

/** Crea una cuenta nueva. El servidor la deja como Operario. */
class RegistroViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    // Al escribir en un campo se borra su error.
    fun onNombreChange(valor: String) = _estado.update { it.copy(nombre = valor, errorNombre = null) }
    fun onCorreoChange(valor: String) = _estado.update { it.copy(correo = valor, errorCorreo = null) }
    fun onClaveChange(valor: String) = _estado.update { it.copy(clave = valor, errorClave = null) }
    fun onConfirmacionChange(valor: String) =
        _estado.update { it.copy(confirmacion = valor, errorConfirmacion = null) }

    fun onRegistrar() {
        val actual = _estado.value
        if (actual.cargando) return

        // 1. Validar todos los campos a la vez, para mostrar todos los errores juntos.
        val conErrores = actual.copy(
            errorNombre = ValidadorUsuario.validarNombre(actual.nombre),
            errorCorreo = ValidadorUsuario.validarCorreo(actual.correo),
            errorClave = ValidadorUsuario.validarClaveNueva(actual.clave),
            errorConfirmacion = ValidadorUsuario.validarConfirmacion(actual.clave, actual.confirmacion)
        )
        val hayErrores = conErrores.errorNombre != null || conErrores.errorCorreo != null ||
                conErrores.errorClave != null || conErrores.errorConfirmacion != null
        if (hayErrores) {
            _estado.value = conErrores
            return
        }

        // 2. Enviar al microservicio.
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            try {
                repositorio.registrar(actual.nombre.trim(), actual.correo.trim(), actual.clave)
                _estado.update { it.copy(cargando = false, registroExitoso = true) }
            } catch (e: CorreoEnUsoException) {
                _estado.update { it.copy(cargando = false, errorCorreo = "Ese correo ya está registrado") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, errorGeneral = "No se pudo conectar con el servidor") }
            }
        }
    }

    class Factory(private val repositorio: UsuarioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = RegistroViewModel(repositorio) as T
    }
}
