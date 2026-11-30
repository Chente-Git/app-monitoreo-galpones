package com.duoc.galpones.viewmodel

import com.duoc.galpones.dobles.AccionRepositoryFalso
import com.duoc.galpones.dobles.AlertaRepositoryFalso
import com.duoc.galpones.dobles.ReglaCorrutinas
import com.duoc.galpones.dobles.alertaDePrueba
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.domain.model.EstadoAlerta
import com.duoc.galpones.domain.model.EstadoGalpon
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.TipoAccion
import com.duoc.galpones.domain.model.Usuario
import com.duoc.galpones.ui.accion.AccionViewModel
import com.duoc.galpones.ui.alertas.AlertasViewModel
import com.duoc.galpones.ui.resumen.ResumenViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Alertas, registro de acciones y resumen. */
class AlertasViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val alertas = AlertaRepositoryFalso(
        listOf(
            alertaDePrueba(1),
            alertaDePrueba(2, EstadoGalpon.ADVERTENCIA, EstadoAlerta.EN_ATENCION),
            alertaDePrueba(3, estado = EstadoAlerta.RESUELTA)
        )
    )
    private val acciones = AccionRepositoryFalso()

    @After
    fun cerrarSesion() = SesionActual.cerrar()

    private fun iniciarSesion() =
        SesionActual.iniciar(Usuario(1, "Carlos", "operario@galpones.cl", Rol.OPERARIO))

    private fun accionCompleta(): AccionViewModel {
        val viewModel = AccionViewModel(1, alertas, acciones)
        viewModel.onTipoChange(TipoAccion.OTRA)
        viewModel.onDescripcionChange("Se encendió el ventilador")
        return viewModel
    }

    @Test
    fun `lista solo las alertas activas con sus textos`() {
        val estado = AlertasViewModel(alertas).estado.value

        assertEquals(2, estado.alertas.size)
        assertEquals("Crítico", estado.alertas.first().nivelTexto)
        assertEquals("En atención", estado.alertas.last().estadoTexto)
    }

    @Test
    fun `alertas sin servidor lo indica`() {
        alertas.sinServidor = true

        assertTrue(AlertasViewModel(alertas).estado.value.sinServidor)
    }

    @Test
    fun `registrar accion deja la alerta en atencion`() = runTest {
        iniciarSesion()
        val viewModel = accionCompleta()

        viewModel.onGuardar()

        assertEquals(1, acciones.registradas.size)
        assertEquals(EstadoAlerta.EN_ATENCION, alertas.obtenerPorId(1)!!.estado)
        assertTrue(viewModel.estado.value.guardadoExitoso)
        viewModel.guardadoProcesado()
    }

    @Test
    fun `accion incompleta muestra errores`() {
        val viewModel = AccionViewModel(1, alertas, acciones)

        viewModel.onGuardar()

        assertNotNull(viewModel.estado.value.errorTipo)
        assertNotNull(viewModel.estado.value.errorDescripcion)
    }

    @Test
    fun `accion sin sesion no se guarda`() {
        val viewModel = accionCompleta()

        viewModel.onGuardar()

        assertNotNull(viewModel.estado.value.errorGeneral)
        assertTrue(acciones.registradas.isEmpty())
    }

    @Test
    fun `accion sin servidor muestra error`() {
        iniciarSesion()
        acciones.sinServidor = true
        val viewModel = accionCompleta()

        viewModel.onGuardar()

        assertNotNull(viewModel.estado.value.errorGeneral)
    }

    @Test
    fun `accion sobre una alerta inexistente muestra error`() {
        assertNotNull(AccionViewModel(99, alertas, acciones).estado.value.errorAlerta)
    }

    @Test
    fun `resumen cuenta las alertas por estado`() = runTest {
        val estado = ResumenViewModel(alertas).estado.first { !it.cargando }

        assertEquals(1, estado.pendientes)
        assertEquals(1, estado.enAtencion)
        assertEquals(1, estado.resueltas)
        assertEquals(1, estado.criticas.size)
    }
}
