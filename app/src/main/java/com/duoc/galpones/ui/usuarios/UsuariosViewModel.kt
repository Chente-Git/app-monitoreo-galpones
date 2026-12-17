package com.duoc.galpones.ui.usuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.domain.intentar
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario
import com.duoc.galpones.domain.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pantalla de usuarios (solo Administrador). */
data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = true,
    val mensaje: String? = null
)

/** Lista los usuarios y permite cambiarles el rol o eliminarlos. */
class UsuariosViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(UsuariosUiState())
    val estado: StateFlow<UsuariosUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            val ok = intentar {
                val lista = repositorio.listar()
                _estado.update { it.copy(usuarios = lista, cargando = false, mensaje = null) }
            }
            if (!ok) _estado.update { it.copy(cargando = false, mensaje = "No se pudo conectar con el servidor") }
        }
    }

    /** Regla de negocio: el administrador no puede modificarse a sí mismo. */
    private fun esUnoMismo(usuario: Usuario) = usuario.id == SesionActual.usuario?.id

    fun cambiarRol(usuario: Usuario, rol: Rol) {
        if (esUnoMismo(usuario)) {
            _estado.update { it.copy(mensaje = "No puedes cambiar tu propio rol") }
            return
        }
        viewModelScope.launch {
            val ok = intentar { repositorio.cambiarRol(usuario.id, rol) }
            if (ok) cargar() else _estado.update { it.copy(mensaje = "No se pudo cambiar el rol") }
        }
    }

    fun eliminar(usuario: Usuario) {
        if (esUnoMismo(usuario)) {
            _estado.update { it.copy(mensaje = "No puedes eliminar tu propia cuenta") }
            return
        }
        viewModelScope.launch {
            val ok = intentar { repositorio.eliminar(usuario.id) }
            if (ok) cargar() else _estado.update { it.copy(mensaje = "No se pudo eliminar el usuario") }
        }
    }

    class Factory(private val repositorio: UsuarioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = UsuariosViewModel(repositorio) as T
    }
}
