package com.duoc.galpones.repository

import com.duoc.galpones.data.repository.GalponRepositoryImpl
import com.duoc.galpones.dobles.GalponDaoFalso
import com.duoc.galpones.dobles.GalponesApiFalsa
import com.duoc.galpones.dobles.MedicionDaoFalso
import com.duoc.galpones.domain.intentar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class GalponRepositoryTest {

    private val galponDao = GalponDaoFalso()
    private val medicionDao = MedicionDaoFalso()
    private val api = GalponesApiFalsa()
    private val repositorio = GalponRepositoryImpl(galponDao, medicionDao, api)

    @Test
    fun `sincronizar guarda en la base local lo que llega del servidor`() = runTest {
        repositorio.sincronizar()

        assertEquals(2, repositorio.observarGalpones().first().size)
        assertEquals(2, repositorio.observarUltimasMediciones().first().size)
    }

    @Test
    fun `sincronizar dos veces no duplica datos`() = runTest {
        repositorio.sincronizar()
        repositorio.sincronizar()

        assertEquals(2, repositorio.observarGalpones().first().size)
    }

    @Test
    fun `sin servidor se conservan los datos guardados`() = runTest {
        repositorio.sincronizar()
        api.sinServidor = true

        assertFalse(intentar { repositorio.sincronizar() })
        assertEquals(2, repositorio.observarGalpones().first().size)
    }

    @Test
    fun `actualizar umbrales cambia la base local`() = runTest {
        repositorio.sincronizar()

        repositorio.actualizarUmbrales(1, 15.0, 30.0, 40.0, 70.0)

        assertEquals(15.0, repositorio.observarGalpon(1).first()!!.tempMin, 0.0)
    }

    @Test
    fun `sin servidor los umbrales no cambian`() = runTest {
        repositorio.sincronizar()
        api.sinServidor = true

        intentar { repositorio.actualizarUmbrales(1, 15.0, 30.0, 40.0, 70.0) }

        assertEquals(20.0, repositorio.observarGalpon(1).first()!!.tempMin, 0.0)
    }

    @Test
    fun `observar mediciones filtra por galpon`() = runTest {
        repositorio.sincronizar()

        assertEquals(2, repositorio.observarMediciones(null).first().size)
        assertEquals(1, repositorio.observarMediciones(2).first().size)
        assertEquals(1, repositorio.observarUltimaMedicion(1).first()!!.galponId)
        assertNull(repositorio.observarGalpon(9).first())
    }
}
