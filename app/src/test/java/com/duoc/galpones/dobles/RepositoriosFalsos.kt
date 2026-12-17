package com.duoc.galpones.dobles

import com.duoc.galpones.domain.Notificador
import com.duoc.galpones.domain.Vibracion
import com.duoc.galpones.domain.model.Accion
import com.duoc.galpones.domain.model.Alerta
import com.duoc.galpones.domain.model.ClimaExterior
import com.duoc.galpones.domain.model.EstadoAlerta
import com.duoc.galpones.domain.model.Galpon
import com.duoc.galpones.domain.model.Medicion
import com.duoc.galpones.domain.model.Observacion
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario
import com.duoc.galpones.domain.repository.AccionRepository
import com.duoc.galpones.domain.repository.AlertaRepository
import com.duoc.galpones.domain.repository.ClimaRepository
import com.duoc.galpones.domain.repository.GalponRepository
import com.duoc.galpones.domain.repository.ObservacionRepository
import com.duoc.galpones.domain.repository.UsuarioRepository
import com.duoc.galpones.domain.CorreoEnUsoException
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

// Repositorios falsos: guardan todo en listas en memoria.
// Con sinServidor = true simulan que el microservicio está apagado.

private fun revisarServidor(sinServidor: Boolean) {
    if (sinServidor) throw IOException("Servidor apagado")
}

class GalponRepositoryFalso(
    galpones: List<Galpon> = emptyList(),
    mediciones: List<Medicion> = emptyList()
) : GalponRepository {
    val galpones = MutableStateFlow(galpones)
    val mediciones = MutableStateFlow(mediciones)
    var sinServidor = false
    var umbralesGuardados: List<Double>? = null

    override fun observarGalpones() = galpones
    override fun observarGalpon(id: Int) = galpones.map { lista -> lista.firstOrNull { it.id == id } }
    override fun observarUltimasMediciones() = mediciones
    override fun observarUltimaMedicion(galponId: Int) =
        mediciones.map { lista -> lista.firstOrNull { it.galponId == galponId } }

    override fun observarMediciones(galponId: Int?) =
        mediciones.map { lista -> lista.filter { galponId == null || it.galponId == galponId } }

    override suspend fun actualizarUmbrales(
        id: Int, tempMin: Double, tempMax: Double, humMin: Double, humMax: Double
    ) {
        revisarServidor(sinServidor)
        umbralesGuardados = listOf(tempMin, tempMax, humMin, humMax)
    }

    override suspend fun sincronizar() = revisarServidor(sinServidor)
}

class AlertaRepositoryFalso(alertas: List<Alerta> = emptyList()) : AlertaRepository {
    val alertas = MutableStateFlow(alertas)
    var sinServidor = false

    override fun observarActivas() =
        alertas.map { lista -> lista.filter { it.estado != EstadoAlerta.RESUELTA } }

    override fun contarPorEstado(estado: EstadoAlerta) =
        alertas.map { lista -> lista.count { it.estado == estado } }

    override suspend fun obtenerPorId(id: Long) = alertas.value.firstOrNull { it.id == id }

    override suspend fun actualizarEstado(id: Long, estado: EstadoAlerta) {
        revisarServidor(sinServidor)
        alertas.value = alertas.value.map { if (it.id == id) it.copy(estado = estado) else it }
    }

    override suspend fun sincronizar() = revisarServidor(sinServidor)
}

class AccionRepositoryFalso : AccionRepository {
    val registradas = mutableListOf<Accion>()
    var sinServidor = false

    override suspend fun registrar(accion: Accion) {
        revisarServidor(sinServidor)
        registradas.add(accion)
    }
}

class ObservacionRepositoryFalso(observaciones: List<Observacion> = emptyList()) : ObservacionRepository {
    val observaciones = MutableStateFlow(observaciones)
    var sinServidor = false

    override fun observarPorGalpon(galponId: Int) =
        observaciones.map { lista -> lista.filter { it.galponId == galponId } }

    override suspend fun obtenerPorId(id: Long) = observaciones.value.firstOrNull { it.id == id }

    override suspend fun registrar(observacion: Observacion) {
        revisarServidor(sinServidor)
        observaciones.value = observaciones.value + observacion
    }

    override suspend fun actualizar(observacion: Observacion) {
        revisarServidor(sinServidor)
        observaciones.value = observaciones.value.map { if (it.id == observacion.id) observacion else it }
    }

    override suspend fun eliminar(id: Long) {
        revisarServidor(sinServidor)
        observaciones.value = observaciones.value.filter { it.id != id }
    }

    override suspend fun sincronizar() = revisarServidor(sinServidor)
}

/** Usuarios en una lista en memoria. Parte con un operario y un administrador. */
class UsuarioRepositoryFalso : UsuarioRepository {
    var sinServidor = false
    val usuarios = mutableListOf(
        Usuario(1, "Carlos", "operario@galpones.cl", Rol.OPERARIO),
        Usuario(4, "Paula", "admin@galpones.cl", Rol.ADMINISTRADOR)
    )

    override suspend fun iniciarSesion(correo: String, clave: String): Usuario? {
        revisarServidor(sinServidor)
        return if (clave == "Operario123") usuarios.first() else null
    }

    override suspend fun registrar(nombre: String, correo: String, clave: String): Usuario {
        revisarServidor(sinServidor)
        if (usuarios.any { it.correo == correo }) throw CorreoEnUsoException()
        return Usuario(usuarios.size + 10, nombre, correo, Rol.OPERARIO).also { usuarios.add(it) }
    }

    override suspend fun recuperarClave(correo: String): String? {
        revisarServidor(sinServidor)
        return if (usuarios.any { it.correo == correo }) "Galpon1234" else null
    }

    override suspend fun actualizarPerfil(
        id: Int, nombre: String, correo: String, claveNueva: String?
    ): Usuario {
        revisarServidor(sinServidor)
        if (usuarios.any { it.correo == correo && it.id != id }) throw CorreoEnUsoException()
        val nuevo = usuarios.first { it.id == id }.copy(nombre = nombre, correo = correo)
        usuarios.replaceAll { if (it.id == id) nuevo else it }
        return nuevo
    }

    override suspend fun listar(): List<Usuario> {
        revisarServidor(sinServidor)
        return usuarios.toList()
    }

    override suspend fun cambiarRol(id: Int, rol: Rol): Usuario {
        revisarServidor(sinServidor)
        usuarios.replaceAll { if (it.id == id) it.copy(rol = rol) else it }
        return usuarios.first { it.id == id }
    }

    override suspend fun eliminar(id: Int) {
        revisarServidor(sinServidor)
        usuarios.removeAll { it.id == id }
    }
}

class ClimaRepositoryFalso : ClimaRepository {
    var sinServidor = false

    override suspend fun obtenerClimaActual(): ClimaExterior {
        revisarServidor(sinServidor)
        return ClimaExterior(temperatura = 18.5, humedad = 55.0)
    }
}

class NotificadorFalso : Notificador {
    val avisados = mutableListOf<Int>()

    override fun notificarCritico(
        galponId: Int, nombre: String, temperatura: String, humedad: String
    ): Boolean {
        avisados.add(galponId)
        return true
    }
}

class VibracionFalsa : Vibracion {
    var veces = 0
    override fun vibrarAlerta() {
        veces++
    }
}
