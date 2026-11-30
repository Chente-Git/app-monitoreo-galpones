package com.duoc.galpones.repository

import com.duoc.galpones.data.repository.ObservacionRepositoryImpl
import com.duoc.galpones.dobles.GalponesApiFalsa
import com.duoc.galpones.dobles.ObservacionDaoFalso
import com.duoc.galpones.dobles.observacionDePrueba
import com.duoc.galpones.domain.intentar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Prueba el CRUD completo: crear, leer, actualizar y eliminar. */
class ObservacionRepositoryTest {

    private val dao = ObservacionDaoFalso()
    private val api = GalponesApiFalsa()
    private val repositorio = ObservacionRepositoryImpl(dao, api)

    @Test
    fun `crear guarda con el id que asigna el servidor`() = runTest {
        repositorio.registrar(observacionDePrueba(0))

        assertNotNull(repositorio.obtenerPorId(99))
    }

    @Test
    fun `leer trae las observaciones del servidor`() = runTest {
        repositorio.sincronizar()

        assertEquals(1, repositorio.observarPorGalpon(1).first().size)
    }

    @Test
    fun `actualizar reemplaza el texto`() = runTest {
        repositorio.sincronizar()

        repositorio.actualizar(observacionDePrueba(1).copy(descripcion = "Texto corregido"))

        assertEquals("Texto corregido", repositorio.obtenerPorId(1)!!.descripcion)
    }

    @Test
    fun `eliminar borra en el servidor y en la base local`() = runTest {
        repositorio.sincronizar()

        repositorio.eliminar(1)

        assertEquals(1L, api.observacionEliminada)
        assertNull(repositorio.obtenerPorId(1))
    }

    @Test
    fun `sin servidor no se elimina nada`() = runTest {
        repositorio.sincronizar()
        api.sinServidor = true

        intentar { repositorio.eliminar(1) }

        assertNotNull(repositorio.obtenerPorId(1))
    }
}
