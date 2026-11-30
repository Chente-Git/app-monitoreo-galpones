package com.duoc.galpones.dobles

import com.duoc.galpones.data.remote.AlertasApiService
import com.duoc.galpones.data.remote.ClimaActual
import com.duoc.galpones.data.remote.ClimaApiService
import com.duoc.galpones.data.remote.ClimaResponse
import com.duoc.galpones.data.remote.EstadoRequest
import com.duoc.galpones.data.remote.GalponesApiService
import com.duoc.galpones.data.remote.LoginRequest
import com.duoc.galpones.data.remote.UmbralesRequest
import com.duoc.galpones.domain.model.Accion
import com.duoc.galpones.domain.model.Observacion
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario
import java.io.IOException
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

// APIs falsas: reemplazan a Retrofit para probar los repositorios sin red.

class GalponesApiFalsa : GalponesApiService {
    var sinServidor = false
    var observacionEliminada: Long? = null

    private fun revisar() {
        if (sinServidor) throw IOException("Servidor apagado")
    }

    override suspend fun obtenerGalpones() = listOf(galponDePrueba(1), galponDePrueba(2)).also { revisar() }
    override suspend fun actualizarUmbrales(id: Int, umbrales: UmbralesRequest) =
        galponDePrueba(id).also { revisar() }

    override suspend fun obtenerMediciones() =
        listOf(medicionDePrueba(1), medicionDePrueba(2)).also { revisar() }

    override suspend fun obtenerObservaciones() = listOf(observacionDePrueba(1)).also { revisar() }

    // El servidor asigna el id 99 a lo nuevo.
    override suspend fun crearObservacion(observacion: Observacion) =
        observacion.copy(id = 99).also { revisar() }

    override suspend fun actualizarObservacion(id: Long, observacion: Observacion) =
        observacion.also { revisar() }

    override suspend fun eliminarObservacion(id: Long) {
        revisar()
        observacionEliminada = id
    }
}

class AlertasApiFalsa : AlertasApiService {
    /** Código HTTP de error que debe devolver el login; null significa éxito. */
    var codigoLogin: Int? = null
    var estadoEnviado: EstadoRequest? = null

    override suspend fun obtenerAlertas() = listOf(alertaDePrueba(1), alertaDePrueba(2))

    override suspend fun actualizarEstado(id: Long, estado: EstadoRequest) =
        alertaDePrueba(id).also { estadoEnviado = estado }

    override suspend fun crearAccion(accion: Accion) = accion.copy(id = 50)

    override suspend fun iniciarSesion(credenciales: LoginRequest): Usuario {
        codigoLogin?.let {
            throw HttpException(Response.error<Usuario>(it, "".toResponseBody(null)))
        }
        return Usuario(1, "Carlos", credenciales.correo, Rol.OPERARIO)
    }
}

class ClimaApiFalsa : ClimaApiService {
    override suspend fun obtenerClima(latitud: Double, longitud: Double, variables: String) =
        ClimaResponse(ClimaActual(temperatura = 21.0, humedad = 40.0))
}
