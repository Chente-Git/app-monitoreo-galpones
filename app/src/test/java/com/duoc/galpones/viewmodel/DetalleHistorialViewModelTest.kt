package com.duoc.galpones.viewmodel

import com.duoc.galpones.dobles.GalponRepositoryFalso
import com.duoc.galpones.dobles.ObservacionRepositoryFalso
import com.duoc.galpones.dobles.ReglaCorrutinas
import com.duoc.galpones.dobles.galponDePrueba
import com.duoc.galpones.dobles.medicionDePrueba
import com.duoc.galpones.dobles.observacionDePrueba
import com.duoc.galpones.ui.galpones.detalle.DetalleViewModel
import com.duoc.galpones.ui.galpones.historial.HistorialViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetalleHistorialViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val galpones = GalponRepositoryFalso(
        galpones = listOf(galponDePrueba(1), galponDePrueba(2)),
        mediciones = listOf(medicionDePrueba(1), medicionDePrueba(2))
    )
    private val observaciones = ObservacionRepositoryFalso(listOf(observacionDePrueba(1)))

    @Test
    fun `detalle junta galpon medicion y observaciones`() = runTest {
        val estado = DetalleViewModel(1, galpones, observaciones).estado.first { !it.cargando }

        assertEquals("Galpón 1", estado.nombre)
        assertEquals("27,0 °C", estado.temperatura)
        assertEquals(1, estado.observaciones.size)
    }

    @Test
    fun `detalle de un galpon inexistente`() = runTest {
        val estado = DetalleViewModel(9, galpones, observaciones).estado.first { !it.cargando }

        assertFalse(estado.encontrado)
    }

    @Test
    fun `eliminar quita la observacion`() = runTest {
        val viewModel = DetalleViewModel(1, galpones, observaciones)

        viewModel.eliminarObservacion(1)

        assertTrue(viewModel.estado.first { !it.cargando }.observaciones.isEmpty())
    }

    @Test
    fun `eliminar sin servidor muestra error`() = runTest {
        observaciones.sinServidor = true
        val viewModel = DetalleViewModel(1, galpones, observaciones)

        viewModel.eliminarObservacion(1)

        val estado = viewModel.estado.first { !it.cargando }
        assertNotNull(estado.errorEliminar)
        assertEquals(1, estado.observaciones.size)
    }

    @Test
    fun `historial filtra por galpon`() = runTest {
        val viewModel = HistorialViewModel(galpones)
        assertEquals(2, viewModel.estado.first { !it.cargando }.mediciones.size)

        viewModel.seleccionar(2)

        val filtrado = viewModel.estado.first { it.seleccionado == 2 }
        assertEquals("Galpón 2", filtrado.mediciones.single().galpon)
    }
}
