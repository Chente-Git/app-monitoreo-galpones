package com.duoc.galpones.viewmodel

import com.duoc.galpones.dobles.GalponRepositoryFalso
import com.duoc.galpones.dobles.ObservacionRepositoryFalso
import com.duoc.galpones.dobles.ReglaCorrutinas
import com.duoc.galpones.dobles.galponDePrueba
import com.duoc.galpones.dobles.observacionDePrueba
import com.duoc.galpones.ui.galpones.observacion.ObservacionViewModel
import com.duoc.galpones.ui.galpones.umbrales.UmbralesViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FormulariosViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val galpones = GalponRepositoryFalso(galpones = listOf(galponDePrueba(1)))
    private val observaciones = ObservacionRepositoryFalso()

    // ---- Umbrales ----

    @Test
    fun `al elegir galpon se cargan sus umbrales`() {
        val viewModel = UmbralesViewModel(galpones)

        viewModel.onGalponChange(1)

        assertEquals("20", viewModel.estado.value.tempMin)
        assertEquals("80", viewModel.estado.value.humMax)
    }

    @Test
    fun `umbrales invalidos no se guardan`() {
        val viewModel = UmbralesViewModel(galpones)
        viewModel.onGalponChange(1)
        viewModel.onTempMaxChange("10")

        viewModel.onGuardar()

        assertNotNull(viewModel.estado.value.errorTempMax)
        assertNull(galpones.umbralesGuardados)
    }

    @Test
    fun `umbrales validos se guardan y el formulario se limpia`() {
        val viewModel = UmbralesViewModel(galpones)
        viewModel.onGalponChange(1)
        viewModel.onTempMinChange("18,5")
        viewModel.onTempMaxChange("30")
        viewModel.onHumMinChange("40")
        viewModel.onHumMaxChange("70")

        viewModel.onGuardar()

        assertEquals(listOf(18.5, 30.0, 40.0, 70.0), galpones.umbralesGuardados)
        assertTrue(viewModel.estado.value.guardadoExitoso)

        viewModel.guardadoProcesado()
        assertEquals("", viewModel.estado.value.tempMin)
    }

    @Test
    fun `umbrales sin servidor muestran error`() {
        galpones.sinServidor = true
        val viewModel = UmbralesViewModel(galpones)
        viewModel.onGalponChange(1)

        viewModel.onGuardar()

        assertNotNull(viewModel.estado.value.errorGeneral)
    }

    // ---- Observaciones ----

    @Test
    fun `observacion corta muestra error`() {
        val viewModel = ObservacionViewModel(galpones, observaciones)
        viewModel.onDescripcionChange("corta")

        viewModel.onGuardar()

        assertNotNull(viewModel.estado.value.errorGalpon)
        assertNotNull(viewModel.estado.value.errorDescripcion)
        assertTrue(observaciones.observaciones.value.isEmpty())
    }

    @Test
    fun `observacion nueva se registra`() {
        val viewModel = ObservacionViewModel(galpones, observaciones)
        viewModel.onGalponChange(1)
        viewModel.onDescripcionChange("  Bebedero con filtración  ")

        viewModel.onGuardar()

        assertEquals("Bebedero con filtración", observaciones.observaciones.value.single().descripcion)
        viewModel.guardadoProcesado()
        assertEquals("", viewModel.estado.value.descripcion)
    }

    @Test
    fun `editar carga los datos y actualiza sin duplicar`() {
        observaciones.observaciones.value = listOf(observacionDePrueba(7))
        val viewModel = ObservacionViewModel(galpones, observaciones, observacionId = 7)
        assertTrue(viewModel.estado.value.editando)

        viewModel.onDescripcionChange("Ventilador ya reparado")
        viewModel.onGuardar()

        val guardada = observaciones.observaciones.value.single()
        assertEquals("Ventilador ya reparado", guardada.descripcion)
        assertEquals(1_000L, guardada.fechaHora)
    }

    @Test
    fun `observacion sin servidor muestra error`() {
        observaciones.sinServidor = true
        val viewModel = ObservacionViewModel(galpones, observaciones)
        viewModel.onGalponChange(1)
        viewModel.onDescripcionChange("Bebedero con filtración")

        viewModel.onGuardar()

        assertNotNull(viewModel.estado.value.errorGeneral)
    }
}
