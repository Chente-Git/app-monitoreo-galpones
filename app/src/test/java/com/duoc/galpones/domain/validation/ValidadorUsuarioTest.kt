package com.duoc.galpones.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorUsuarioTest {

    @Test
    fun `nombre vacio, corto o largo da error`() {
        assertEquals("Ingresa tu nombre", ValidadorUsuario.validarNombre(" "))
        assertEquals("El nombre debe tener al menos 3 caracteres", ValidadorUsuario.validarNombre("Al"))
        assertEquals("El nombre puede tener hasta 50 caracteres", ValidadorUsuario.validarNombre("a".repeat(51)))
        assertNull(ValidadorUsuario.validarNombre("Ana Pérez"))
    }

    @Test
    fun `correo usa la regla del login`() {
        assertEquals("Ingresa tu correo", ValidadorUsuario.validarCorreo(""))
        assertNull(ValidadorUsuario.validarCorreo("ana@galpones.cl"))
    }

    @Test
    fun `clave nueva exige 8 caracteres y un numero`() {
        assertEquals("Ingresa una clave", ValidadorUsuario.validarClaveNueva(""))
        assertEquals("La clave debe tener al menos 8 caracteres", ValidadorUsuario.validarClaveNueva("Ab1"))
        assertEquals("La clave debe tener al menos un número", ValidadorUsuario.validarClaveNueva("SinNumeros"))
        assertNull(ValidadorUsuario.validarClaveNueva("Clave1234"))
    }

    @Test
    fun `las claves deben coincidir`() {
        assertEquals("Las claves no coinciden", ValidadorUsuario.validarConfirmacion("Clave1234", "Clave12345"))
        assertNull(ValidadorUsuario.validarConfirmacion("Clave1234", "Clave1234"))
    }

    @Test
    fun `clave opcional vacia es valida`() {
        assertNull(ValidadorUsuario.validarClaveOpcional(""))
        assertEquals("La clave debe tener al menos un número", ValidadorUsuario.validarClaveOpcional("SinNumeros"))
    }
}
