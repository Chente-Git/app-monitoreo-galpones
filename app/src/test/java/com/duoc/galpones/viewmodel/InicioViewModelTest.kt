package com.duoc.galpones.viewmodel

import com.duoc.galpones.dobles.ClimaRepositoryFalso
import com.duoc.galpones.dobles.GalponRepositoryFalso
import com.duoc.galpones.dobles.NotificadorFalso
import com.duoc.galpones.dobles.ReglaCorrutinas
import com.duoc.galpones.dobles.VibracionFalsa
import com.duoc.galpones.dobles.galponDePrueba
import com.duoc.galpones.dobles.medicionDePrueba
import com.duoc.galpones.domain.model.EstadoGalpon
import com.duoc.galpones.ui.galpones.inicio.InicioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InicioViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val clima = ClimaRepositoryFalso()
    private val notificador = NotificadorFalso()
    private val vibracion = VibracionFalsa()

    // Cada prueba usa un id distinto porque la app recuerda qué galpones ya avisó.
    private fun repositorioCon(id: Int, temperatura: Double) = GalponRepositoryFalso(
        galpones = listOf(galponDePrueba(id)),
        mediciones = listOf(medicionDePrueba(id, temperatura))
    )

    private fun crear(repositorio: GalponRepositoryFalso) =
        InicioViewModel(repositorio, clima, notificador, vibracion)

    @Test
    fun `muestra el galpon con textos y estado`() {
        val galpon = crear(repositorioCon(101, 27.0)).estado.value.galpones.single()

        assertEquals("27,0 °C", galpon.temperatura)
        assertEquals(EstadoGalpon.NORMAL, galpon.estado)
        assertTrue(notificador.avisados.isEmpty())
    }

    @Test
    fun `galpon critico notifica y vibra una sola vez`() {
        val viewModel = crear(repositorioCon(102, 40.0))
        viewModel.reintentarAvisos()

        assertEquals(listOf(102), notificador.avisados)
        assertEquals(1, vibracion.veces)
    }

    @Test
    fun `medicion nueva del servidor actualiza la pantalla`() {
        val repositorio = repositorioCon(103, 27.0)
        val viewModel = crear(repositorio)

        repositorio.mediciones.value = listOf(medicionDePrueba(103, 41.0))

        assertEquals(EstadoGalpon.CRITICO, viewModel.estado.value.galpones.single().estado)
    }

    @Test
    fun `actualizar indica si el servidor no responde`() {
        val repositorio = repositorioCon(104, 27.0)
        val viewModel = crear(repositorio)

        viewModel.actualizar()
        assertFalse(viewModel.estado.value.sinServidor)

        repositorio.sinServidor = true
        viewModel.actualizar()
        assertTrue(viewModel.estado.value.sinServidor)
    }

    @Test
    fun `muestra el clima de la API externa`() {
        val viewModel = crear(repositorioCon(105, 27.0))

        assertEquals("18,5 °C · Humedad 55 %", viewModel.estado.value.clima)
    }

    @Test
    fun `si la API externa falla los galpones se siguen viendo`() {
        clima.sinServidor = true

        val estado = crear(repositorioCon(106, 27.0)).estado.value

        assertEquals("No disponible", estado.clima)
        assertEquals(1, estado.galpones.size)
    }
}
