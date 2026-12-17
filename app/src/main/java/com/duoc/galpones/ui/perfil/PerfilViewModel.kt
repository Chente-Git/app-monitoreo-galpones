package com.duoc.galpones.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.galpones.domain.CorreoEnUsoException
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.domain.repository.UsuarioRepository
import com.duoc.galpones.domain.validation.ValidadorUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de "Mi perfil". La clave nueva es opcional. */
data class PerfilUiState(
    val nombreRol: String = "",
    val permisos: List<String> = emptyList(),
    val nombre: String = "",
    val correo: String = "",
    val claveNueva: String = "",
    val confirmacion: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val guardadoExitoso: Boolean = false
)

/** Muestra y edita los datos del usuario que inició sesión. */
class PerfilViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(estadoInicial())
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    /** Llena el formulario con el usuario de la sesión. perfil usa polimorfismo (ver Perfil.kt). */
    private fun estadoInicial(): PerfilUiState {
        val usuario = SesionActual.usuario ?: return PerfilUiState()
        val perfil = SesionActual.perfil
        return PerfilUiState(
            nombreRol = perfil?.nombre.orEmpty(),
            permisos = perfil?.permisos().orEmpty(),
            nombre = usuario.nombre,
            correo = usuario.correo
        )
    }

    fun onNombreChange(valor: String) = _estado.update { it.copy(nombre = valor, errorNombre = null) }
    fun onCorreoChange(valor: String) = _estado.update { it.copy(correo = valor, errorCorreo = null) }
    fun onClaveChange(valor: String) = _estado.update { it.copy(claveNueva = valor, errorClave = null) }
    fun onConfirmacionChange(valor: String) =
        _estado.update { it.copy(confirmacion = valor, errorConfirmacion = null) }

    fun onGuardar() {
        val actual = _estado.value
        val usuario = SesionActual.usuario ?: return
        if (actual.cargando) return

        val conErrores = actual.copy(
            errorNombre = ValidadorUsuario.validarNombre(actual.nombre),
            errorCorreo = ValidadorUsuario.validarCorreo(actual.correo),
            errorClave = ValidadorUsuario.validarClaveOpcional(actual.claveNueva),
            errorConfirmacion = ValidadorUsuario.validarConfirmacion(actual.claveNueva, actual.confirmacion)
        )
        val hayErrores = conErrores.errorNombre != null || conErrores.errorCorreo != null ||
                conErrores.errorClave != null || conErrores.errorConfirmacion != null
        if (hayErrores) {
            _estado.value = conErrores
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null, guardadoExitoso = false) }
            try {
                val actualizado = repositorio.actualizarPerfil(
                    id = usuario.id,
                    nombre = actual.nombre.trim(),
                    correo = actual.correo.trim(),
                    claveNueva = actual.claveNueva.ifEmpty { null }
                )
                SesionActual.iniciar(actualizado) // la sesión queda con los datos nuevos
                _estado.update {
                    it.copy(cargando = false, guardadoExitoso = true, claveNueva = "", confirmacion = "")
                }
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
        override fun <T : ViewModel> create(modelClass: Class<T>): T = PerfilViewModel(repositorio) as T
    }
}
