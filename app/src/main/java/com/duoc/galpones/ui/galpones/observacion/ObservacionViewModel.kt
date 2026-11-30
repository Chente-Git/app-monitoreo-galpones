package com.duoc.galpones.ui.galpones.observacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.galpones.domain.model.Observacion
import com.duoc.galpones.domain.repository.GalponRepository
import com.duoc.galpones.domain.repository.ObservacionRepository
import com.duoc.galpones.domain.validation.ValidadorObservacion
import com.duoc.galpones.ui.components.OpcionGalpon
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado del formulario de observación: galpón, texto, errores y si está guardando. */
data class ObservacionUiState(
    val editando: Boolean = false,
    val galpones: List<OpcionGalpon> = emptyList(),
    val galponId: Int? = null,
    val descripcion: String = "",
    val errorGalpon: String? = null,
    val errorDescripcion: String? = null,
    val errorGeneral: String? = null,
    val guardando: Boolean = false,
    val guardadoExitoso: Boolean = false
)

/**
 * Formulario de observación. Sirve para crear (observacionId = 0) o para editar una existente.
 */
class ObservacionViewModel(
    galponRepositorio: GalponRepository,
    private val observacionRepositorio: ObservacionRepository,
    private val observacionId: Long = 0
) : ViewModel() {

    private val _estado = MutableStateFlow(ObservacionUiState())
    val estado: StateFlow<ObservacionUiState> = _estado.asStateFlow()

    /** Al editar se conserva la fecha en que se creó la observación. */
    private var fechaOriginal: Long? = null

    init {
        viewModelScope.launch {
            galponRepositorio.observarGalpones().collect { lista ->
                _estado.update {
                    it.copy(galpones = lista.map { g -> OpcionGalpon(g.id, "${g.nombre} · ${g.granja}") })
                }
            }
        }
        if (observacionId != 0L) cargarParaEditar()
    }

    /** Rellena el formulario con los datos de la observación que se va a editar. */
    private fun cargarParaEditar() {
        viewModelScope.launch {
            val observacion = observacionRepositorio.obtenerPorId(observacionId) ?: return@launch
            fechaOriginal = observacion.fechaHora
            _estado.update {
                it.copy(
                    editando = true,
                    galponId = observacion.galponId,
                    descripcion = observacion.descripcion
                )
            }
        }
    }

    /** Guarda el galpón elegido y borra el error de ese campo. */
    fun onGalponChange(id: Int) {
        _estado.update { it.copy(galponId = id, errorGalpon = null, errorGeneral = null) }
    }

    /** Guarda lo escrito y borra el error de ese campo. */
    fun onDescripcionChange(valor: String) {
        _estado.update { it.copy(descripcion = valor, errorDescripcion = null, errorGeneral = null) }
    }

    /** Valida y, si todo está bien, guarda. Si hay errores los muestra y no toca la base de datos. */
    fun onGuardar() {
        val actual = _estado.value
        // Ignora un segundo toque mientras ya se está guardando.
        if (actual.guardando) return

        val resultado = ValidadorObservacion.validar(actual.galponId, actual.descripcion)
        val galponId = actual.galponId
        if (!resultado.esValido || galponId == null) {
            _estado.update {
                it.copy(
                    errorGalpon = resultado.errorGalpon,
                    errorDescripcion = resultado.errorDescripcion
                )
            }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, errorGeneral = null) }
            try {
                val observacion = Observacion(
                    id = observacionId,
                    galponId = galponId,
                    descripcion = actual.descripcion.trim(),
                    fechaHora = fechaOriginal ?: System.currentTimeMillis()
                )
                // Con id 0 es una observación nueva; con otro id se actualiza.
                if (observacionId == 0L) {
                    observacionRepositorio.registrar(observacion)
                } else {
                    observacionRepositorio.actualizar(observacion)
                }
                _estado.update { it.copy(guardando = false, guardadoExitoso = true) }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        guardando = false,
                        errorGeneral = "No se pudo guardar la observación. Intenta de nuevo."
                    )
                }
            }
        }
    }

    /**
     * Se llama después de cerrar el formulario: limpia los campos editados
     * para que al reabrir no aparezcan la descripción y el galpón anteriores.
     */
    fun guardadoProcesado() {
        _estado.update {
            it.copy(
                guardadoExitoso = false,
                galponId = null,
                descripcion = "",
                errorGalpon = null,
                errorDescripcion = null,
                errorGeneral = null
            )
        }
    }

    /** Fábrica que entrega las dependencias al ViewModel, porque Android no le pasa parámetros solo. */
    class Factory(
        private val galponRepositorio: GalponRepository,
        private val observacionRepositorio: ObservacionRepository,
        private val observacionId: Long = 0
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ObservacionViewModel(galponRepositorio, observacionRepositorio, observacionId) as T
    }
}
