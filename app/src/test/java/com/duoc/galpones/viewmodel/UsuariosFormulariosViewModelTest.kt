package com.duoc.galpones.viewmodel

import com.duoc.galpones.dobles.ReglaCorrutinas
import com.duoc.galpones.dobles.UsuarioRepositoryFalso
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario
import com.duoc.galpones.ui.perfil.PerfilViewModel
import com.duoc.galpones.ui.recuperar.RecuperarClaveViewModel
import com.duoc.galpones.ui.registro.RegistroViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Registro, recuperar clave y mi perfil. */
class UsuariosFormulariosViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val repositorio = UsuarioRepositoryFalso()

    @After
    fun cerrarSesion() = SesionActual.cerrar()

    // ---------- Registro ----------

    private fun registroCompleto(correo: String = "ana@galpones.cl") = RegistroViewModel(repositorio).apply {
        onNombreChange("Ana Pérez")
        onCorreoChange(correo)
        onClaveChange("Clave1234")
        onConfirmacionChange("Clave1234")
    }

    @Test
    fun `registro vacio muestra un error por campo`() {
        val vm = RegistroViewModel(repositorio)
        vm.onConfirmacionChange("otra")
        vm.onRegistrar()

        val e = vm.estado.value
        assertNotNull(e.errorNombre)
        assertNotNull(e.errorCorreo)
        assertNotNull(e.errorClave)
        assertEquals("Las claves no coinciden", e.errorConfirmacion)
    }

    @Test
    fun `registro correcto crea la cuenta`() {
        val vm = registroCompleto()
        vm.onRegistrar()

        assertTrue(vm.estado.value.registroExitoso)
        assertTrue(repositorio.usuarios.any { it.correo == "ana@galpones.cl" })
    }

    @Test
    fun `registro con correo existente marca el campo correo`() {
        val vm = registroCompleto(correo = "admin@galpones.cl")
        vm.onRegistrar()

        assertEquals("Ese correo ya está registrado", vm.estado.value.errorCorreo)
        assertFalse(vm.estado.value.registroExitoso)
    }

    @Test
    fun `registro sin servidor muestra error general`() {
        repositorio.sinServidor = true
        val vm = registroCompleto()
        vm.onRegistrar()

        assertEquals("No se pudo conectar con el servidor", vm.estado.value.errorGeneral)
    }

    // ---------- Recuperar clave ----------

    @Test
    fun `recuperar con correo invalido no consulta`() {
        val vm = RecuperarClaveViewModel(repositorio)
        vm.onCorreoChange("malo")
        vm.onRecuperar()

        assertNotNull(vm.estado.value.errorCorreo)
        assertNull(vm.estado.value.claveTemporal)
    }

    @Test
    fun `recuperar con correo registrado entrega la clave temporal`() {
        val vm = RecuperarClaveViewModel(repositorio)
        vm.onCorreoChange("admin@galpones.cl")
        vm.onRecuperar()

        assertEquals("Galpon1234", vm.estado.value.claveTemporal)
    }

    @Test
    fun `recuperar con correo desconocido avisa`() {
        val vm = RecuperarClaveViewModel(repositorio)
        vm.onCorreoChange("nadie@galpones.cl")
        vm.onRecuperar()

        assertEquals("No existe una cuenta con ese correo", vm.estado.value.errorCorreo)
    }

    @Test
    fun `recuperar sin servidor muestra error general`() {
        repositorio.sinServidor = true
        val vm = RecuperarClaveViewModel(repositorio)
        vm.onCorreoChange("admin@galpones.cl")
        vm.onRecuperar()

        assertEquals("No se pudo conectar con el servidor", vm.estado.value.errorGeneral)
    }

    // ---------- Mi perfil ----------

    private fun perfilDeOperario(): PerfilViewModel {
        SesionActual.iniciar(Usuario(1, "Carlos", "operario@galpones.cl", Rol.OPERARIO))
        return PerfilViewModel(repositorio)
    }

    @Test
    fun `perfil se llena con el usuario de la sesion y sus permisos`() {
        val e = perfilDeOperario().estado.value

        assertEquals("Carlos", e.nombre)
        assertEquals("Operario", e.nombreRol)
        assertEquals(2, e.permisos.size)
    }

    @Test
    fun `perfil sin sesion queda vacio`() {
        val vm = PerfilViewModel(repositorio)
        vm.onGuardar()
        assertEquals("", vm.estado.value.nombre)
    }

    @Test
    fun `perfil con datos invalidos muestra errores`() {
        val vm = perfilDeOperario()
        vm.onNombreChange("")
        vm.onCorreoChange("malo")
        vm.onClaveChange("corta")
        vm.onConfirmacionChange("")
        vm.onGuardar()

        val e = vm.estado.value
        assertNotNull(e.errorNombre)
        assertNotNull(e.errorCorreo)
        assertNotNull(e.errorClave)
        assertNotNull(e.errorConfirmacion)
    }

    @Test
    fun `perfil guardado actualiza la sesion`() {
        val vm = perfilDeOperario()
        vm.onNombreChange("Carlos Rojas")
        vm.onClaveChange("Nueva1234")
        vm.onConfirmacionChange("Nueva1234")
        vm.onGuardar()

        assertTrue(vm.estado.value.guardadoExitoso)
        assertEquals("Carlos Rojas", SesionActual.usuario!!.nombre)
        assertEquals("", vm.estado.value.claveNueva)
    }

    @Test
    fun `perfil con correo de otro usuario marca el correo`() {
        val vm = perfilDeOperario()
        vm.onCorreoChange("admin@galpones.cl")
        vm.onGuardar()

        assertEquals("Ese correo ya está registrado", vm.estado.value.errorCorreo)
    }

    @Test
    fun `perfil sin servidor muestra error general`() {
        val vm = perfilDeOperario()
        repositorio.sinServidor = true
        vm.onGuardar()

        assertEquals("No se pudo conectar con el servidor", vm.estado.value.errorGeneral)
    }
}
