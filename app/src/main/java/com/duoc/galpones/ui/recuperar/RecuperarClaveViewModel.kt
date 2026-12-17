package com.duoc.galpones.ui.recuperar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.galpones.domain.repository.UsuarioRepository
import com.duoc.galpones.domain.validation.ValidadorUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pantalla de recuperar clave. claveTemporal != null = ya se envió. */
data class RecuperarClaveUiState(
    val correo: String = "",
    val errorCorreo: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val claveTemporal: String? = null
)

/** Pide al servidor una clave temporal para el correo escrito. */
class RecuperarClaveViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperarClaveUiState())
    val estado: StateFlow<RecuperarClaveUiState> = _estado.asStateFlow()

    fun onCorreoChange(valor: String) =
        _estado.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }

    fun onRecuperar() {
        val actual = _estado.value
        if (actual.cargando) return

        val error = ValidadorUsuario.validarCorreo(actual.correo)
        if (error != null) {
            _estado.update { it.copy(errorCorreo = error) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, claveTemporal = null) }
            try {
                val clave = repositorio.recuperarClave(actual.correo.trim())
                if (clave == null) {
                    _estado.update { it.copy(cargando = false, errorCorreo = "No existe una cuenta con ese correo") }
                } else {
                    _estado.update { it.copy(cargando = false, claveTemporal = clave) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, errorGeneral = "No se pudo conectar con el servidor") }
            }
        }
    }

    class Factory(private val repositorio: UsuarioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = RecuperarClaveViewModel(repositorio) as T
    }
}
