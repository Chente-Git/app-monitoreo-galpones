package com.duoc.galpones.domain

import com.duoc.galpones.domain.model.Administrador
import com.duoc.galpones.domain.model.Jefatura
import com.duoc.galpones.domain.model.Operario
import com.duoc.galpones.domain.model.Perfil
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Supervisor
import com.duoc.galpones.domain.model.Usuario
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Prueba la herencia y el polimorfismo de los perfiles. */
class PerfilTest {

    @After
    fun cerrarSesion() = SesionActual.cerrar()

    @Test
    fun `cada rol crea su perfil`() {
        Rol.entries.forEach { rol -> assertEquals(rol, Perfil.desdeRol(rol).rol) }
        assertTrue(Perfil.desdeRol(Rol.OPERARIO) is Operario)
        assertTrue(Perfil.desdeRol(Rol.ADMINISTRADOR) is Administrador)
    }

    @Test
    fun `operario solo tiene los permisos basicos`() {
        val operario = Operario()
        assertFalse(operario.puedeEditarUmbrales())
        assertFalse(operario.puedeVerResumen())
        assertFalse(operario.puedeAdministrarUsuarios())
        assertEquals(2, operario.permisos().size)
    }

    @Test
    fun `supervisor puede editar umbrales`() {
        val supervisor = Supervisor()
        assertTrue(supervisor.puedeEditarUmbrales())
        assertFalse(supervisor.puedeVerResumen())
    }

    @Test
    fun `jefatura hereda de supervisor y ademas ve el resumen`() {
        val jefatura = Jefatura()
        assertTrue(jefatura is Supervisor) // herencia
        assertTrue(jefatura.puedeEditarUmbrales())
        assertTrue(jefatura.puedeVerResumen())
        assertFalse(jefatura.puedeAdministrarUsuarios())
    }

    @Test
    fun `administrador tiene todos los permisos`() {
        val admin: Perfil = Administrador() // polimorfismo: variable de tipo Perfil
        assertTrue(admin.puedeEditarUmbrales())
        assertTrue(admin.puedeVerResumen())
        assertTrue(admin.puedeAdministrarUsuarios())
        assertEquals(5, admin.permisos().size)
        assertEquals("Administrador", admin.nombre)
    }

    @Test
    fun `la sesion entrega el perfil del usuario`() {
        assertNull(SesionActual.perfil)
        SesionActual.iniciar(Usuario(1, "Ana", "a@b.cl", Rol.JEFATURA))
        assertEquals("Jefatura", SesionActual.perfil!!.nombre)
    }
}
