package com.duoc.galpones.viewmodel

import com.duoc.galpones.dobles.ReglaCorrutinas
import com.duoc.galpones.dobles.UsuarioRepositoryFalso
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.ui.login.LoginViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val repositorio = UsuarioRepositoryFalso()
    private val viewModel = LoginViewModel(repositorio)

    @After
    fun cerrarSesion() = SesionActual.cerrar()

    private fun escribir(clave: String) {
        viewModel.onCorreoChange("operario@galpones.cl")
        viewModel.onClaveChange(clave)
        viewModel.onPerfilChange(Rol.OPERARIO)
    }

    @Test
    fun `formulario vacio muestra errores`() {
        viewModel.onIngresar()

        val estado = viewModel.estado.value
        assertNotNull(estado.errorCorreo)
        assertNotNull(estado.errorClave)
        assertNotNull(estado.errorPerfil)
    }

    @Test
    fun `credenciales correctas inician la sesion`() {
        escribir("Operario123")
        viewModel.onIngresar()

        assertTrue(viewModel.estado.value.ingresoExitoso)
        assertNotNull(SesionActual.usuario)

        viewModel.ingresoProcesado()
        assertEquals(false, viewModel.estado.value.ingresoExitoso)
    }

    @Test
    fun `clave equivocada muestra error`() {
        escribir("Equivocada1")
        viewModel.onIngresar()

        assertEquals("Correo, clave o perfil incorrectos", viewModel.estado.value.errorGeneral)
        assertNull(SesionActual.usuario)
    }

    @Test
    fun `sin servidor avisa que no hay conexion`() {
        repositorio.sinServidor = true
        escribir("Operario123")
        viewModel.onIngresar()

        assertEquals("No se pudo conectar con el servidor", viewModel.estado.value.errorGeneral)
    }
}
