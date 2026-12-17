package com.duoc.galpones.repository

import com.duoc.galpones.data.repository.UsuarioRepositoryImpl
import com.duoc.galpones.dobles.UsuariosApiFalsa
import com.duoc.galpones.domain.CorreoEnUsoException
import com.duoc.galpones.domain.intentar
import com.duoc.galpones.domain.model.Rol
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/** Prueba cómo el repositorio traduce las respuestas HTTP del microservicio. */
class UsuarioRepositoryTest {

    private val api = UsuariosApiFalsa()
    private val repositorio = UsuarioRepositoryImpl(api)

    @Test
    fun `login correcto devuelve el usuario`() = runTest {
        assertEquals("a@b.cl", repositorio.iniciarSesion("a@b.cl", "x")!!.correo)
    }

    @Test
    fun `login con 401 devuelve null`() = runTest {
        api.codigoError = 401
        assertNull(repositorio.iniciarSesion("a@b.cl", "x"))
    }

    @Test
    fun `login con error del servidor lanza la excepcion`() = runTest {
        api.codigoError = 500
        assertFalse(intentar { repositorio.iniciarSesion("a@b.cl", "x") })
    }

    @Test
    fun `registro devuelve el usuario como operario`() = runTest {
        val nuevo = repositorio.registrar("Ana", "ana@galpones.cl", "Clave1234")
        assertEquals(Rol.OPERARIO, nuevo.rol)
    }

    @Test(expected = CorreoEnUsoException::class)
    fun `registro con 409 lanza CorreoEnUsoException`() = runTest {
        api.codigoError = 409
        repositorio.registrar("Ana", "ana@galpones.cl", "Clave1234")
    }

    @Test
    fun `registro con otro error lanza la excepcion original`() = runTest {
        api.codigoError = 500
        assertFalse(intentar { repositorio.registrar("Ana", "ana@galpones.cl", "Clave1234") })
    }

    @Test
    fun `recuperar clave devuelve la clave temporal`() = runTest {
        assertEquals("Galpon1234", repositorio.recuperarClave("ana@galpones.cl"))
    }

    @Test
    fun `recuperar clave con 404 devuelve null`() = runTest {
        api.codigoError = 404
        assertNull(repositorio.recuperarClave("nadie@galpones.cl"))
    }

    @Test
    fun `recuperar clave con error del servidor lanza la excepcion`() = runTest {
        api.codigoError = 500
        assertFalse(intentar { repositorio.recuperarClave("ana@galpones.cl") })
    }

    @Test
    fun `actualizar perfil envia los datos nuevos`() = runTest {
        val usuario = repositorio.actualizarPerfil(1, "Carlos R", "c@galpones.cl", null)

        assertEquals("Carlos R", usuario.nombre)
        assertNull(api.perfilEnviado!!.claveNueva)
    }

    @Test(expected = CorreoEnUsoException::class)
    fun `actualizar perfil con 409 lanza CorreoEnUsoException`() = runTest {
        api.codigoError = 409
        repositorio.actualizarPerfil(1, "Carlos", "otro@galpones.cl", null)
    }

    @Test
    fun `actualizar perfil con error del servidor lanza la excepcion`() = runTest {
        api.codigoError = 500
        assertFalse(intentar { repositorio.actualizarPerfil(1, "Carlos", "c@galpones.cl", null) })
    }

    @Test
    fun `listar, cambiar rol y eliminar llaman al servidor`() = runTest {
        assertEquals(1, repositorio.listar().size)

        repositorio.cambiarRol(1, Rol.SUPERVISOR)
        assertEquals(Rol.SUPERVISOR, api.rolEnviado)

        repositorio.eliminar(1)
        assertEquals(1, api.idEliminado)
    }
}
