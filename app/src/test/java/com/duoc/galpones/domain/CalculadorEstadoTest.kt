package com.duoc.galpones.domain

import com.duoc.galpones.dobles.galponDePrueba
import com.duoc.galpones.dobles.medicionDePrueba
import com.duoc.galpones.domain.model.EstadoGalpon
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadorEstadoTest {

    private fun estadoCon(temperatura: Double) = CalculadorEstado.calcular(
        medicionDePrueba(temperatura = temperatura), galponDePrueba()
    )

    @Test
    fun `dentro del rango es normal`() = assertEquals(EstadoGalpon.NORMAL, estadoCon(27.0))

    @Test
    fun `cerca del limite es advertencia`() = assertEquals(EstadoGalpon.ADVERTENCIA, estadoCon(34.5))

    @Test
    fun `fuera del rango es critico`() = assertEquals(EstadoGalpon.CRITICO, estadoCon(38.0))
}
