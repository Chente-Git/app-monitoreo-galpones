package com.duoc.galpones.viewmodel

import com.duoc.galpones.dobles.ReglaCorrutinas
import com.duoc.galpones.dobles.UsuarioRepositoryFalso
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.ui.usuarios.UsuariosViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Administración de usuarios. La sesión es del administrador (id 4). */
class UsuariosViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val repositorio = UsuarioRepositoryFalso()
    private val operario get() = repositorio.usuarios.first { it.id == 1 }
    private val admin get() = repositorio.usuarios.first { it.id == 4 }

    @Before
    fun iniciarComoAdmin() = SesionActual.iniciar(repositorio.usuarios.first { it.id == 4 })

    @After
    fun cerrarSesion() = SesionActual.cerrar()

    @Test
    fun `al abrir carga la lista`() {
        val vm = UsuariosViewModel(repositorio)

        assertEquals(2, vm.estado.value.usuarios.size)
        assertFalse(vm.estado.value.cargando)
        assertNull(vm.estado.value.mensaje)
    }

    @Test
    fun `sin servidor muestra mensaje`() {
        repositorio.sinServidor = true
        val vm = UsuariosViewModel(repositorio)

        assertEquals("No se pudo conectar con el servidor", vm.estado.value.mensaje)
    }

    @Test
    fun `cambiar rol de otro usuario lo actualiza`() {
        val vm = UsuariosViewModel(repositorio)
        vm.cambiarRol(operario, Rol.SUPERVISOR)

        assertEquals(Rol.SUPERVISOR, vm.estado.value.usuarios.first { it.id == 1 }.rol)
    }

    @Test
    fun `no puede cambiar su propio rol`() {
        val vm = UsuariosViewModel(repositorio)
        vm.cambiarRol(admin, Rol.OPERARIO)

        assertEquals("No puedes cambiar tu propio rol", vm.estado.value.mensaje)
        assertEquals(Rol.ADMINISTRADOR, admin.rol)
    }

    @Test
    fun `eliminar otro usuario lo quita de la lista`() {
        val vm = UsuariosViewModel(repositorio)
        vm.eliminar(operario)

        assertEquals(1, vm.estado.value.usuarios.size)
    }

    @Test
    fun `no puede eliminarse a si mismo`() {
        val vm = UsuariosViewModel(repositorio)
        vm.eliminar(admin)

        assertEquals("No puedes eliminar tu propia cuenta", vm.estado.value.mensaje)
        assertEquals(2, repositorio.usuarios.size)
    }

    @Test
    fun `errores del servidor al cambiar rol o eliminar muestran mensaje`() {
        val vm = UsuariosViewModel(repositorio)
        val usuario = operario
        repositorio.sinServidor = true

        vm.cambiarRol(usuario, Rol.JEFATURA)
        assertEquals("No se pudo cambiar el rol", vm.estado.value.mensaje)

        vm.eliminar(usuario)
        assertEquals("No se pudo eliminar el usuario", vm.estado.value.mensaje)
    }
}
