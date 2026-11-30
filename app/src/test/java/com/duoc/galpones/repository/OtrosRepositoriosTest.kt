package com.duoc.galpones.repository

import com.duoc.galpones.data.repository.AccionRepositoryImpl
import com.duoc.galpones.data.repository.AlertaRepositoryImpl
import com.duoc.galpones.data.repository.ClimaRepositoryImpl
import com.duoc.galpones.data.repository.UsuarioRepositoryImpl
import com.duoc.galpones.dobles.AccionDaoFalso
import com.duoc.galpones.dobles.AlertaDaoFalso
import com.duoc.galpones.dobles.AlertasApiFalsa
import com.duoc.galpones.dobles.ClimaApiFalsa
import com.duoc.galpones.domain.intentar
import com.duoc.galpones.domain.model.Accion
import com.duoc.galpones.domain.model.EstadoAlerta
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.TipoAccion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class OtrosRepositoriosTest {

    private val api = AlertasApiFalsa()

    @Test
    fun `alertas se sincronizan y cambian de estado`() = runTest {
        val repositorio = AlertaRepositoryImpl(AlertaDaoFalso(), api)

        repositorio.sincronizar()
        repositorio.actualizarEstado(1, EstadoAlerta.RESUELTA)

        assertEquals(EstadoAlerta.RESUELTA, api.estadoEnviado!!.estado)
        assertEquals(1, repositorio.observarActivas().first().size)
        assertEquals(1, repositorio.contarPorEstado(EstadoAlerta.RESUELTA).first())
        assertNotNull(repositorio.obtenerPorId(2))
        assertNull(repositorio.obtenerPorId(9))
    }

    @Test
    fun `accion se envia y se guarda con su id`() = runTest {
        val dao = AccionDaoFalso()

        AccionRepositoryImpl(dao, api).registrar(
            Accion(alertaId = 1, usuarioId = 1, tipo = TipoAccion.OTRA,
                descripcion = "Se revisó el galpón", fechaHora = 1_000L)
        )

        assertEquals(50L, dao.filas.single().id)
    }

    @Test
    fun `login correcto devuelve el usuario`() = runTest {
        val usuario = UsuarioRepositoryImpl(api).iniciarSesion("a@b.cl", "x", Rol.OPERARIO)

        assertEquals("a@b.cl", usuario!!.correo)
    }

    @Test
    fun `login con 401 devuelve null`() = runTest {
        api.codigoLogin = 401

        assertNull(UsuarioRepositoryImpl(api).iniciarSesion("a@b.cl", "x", Rol.OPERARIO))
    }

    @Test
    fun `login con error del servidor lanza la excepcion`() = runTest {
        api.codigoLogin = 500

        assertFalse(intentar { UsuarioRepositoryImpl(api).iniciarSesion("a@b.cl", "x", Rol.OPERARIO) })
    }

    @Test
    fun `clima convierte la respuesta de la API externa`() = runTest {
        val clima = ClimaRepositoryImpl(ClimaApiFalsa()).obtenerClimaActual()

        assertEquals(21.0, clima.temperatura, 0.0)
        assertEquals(40.0, clima.humedad, 0.0)
    }
}
