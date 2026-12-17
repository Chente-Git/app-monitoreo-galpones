package com.duoc.galpones.dobles

import com.duoc.galpones.data.remote.AlertasApiService
import com.duoc.galpones.data.remote.ClimaActual
import com.duoc.galpones.data.remote.ClimaApiService
import com.duoc.galpones.data.remote.ClimaResponse
import com.duoc.galpones.data.remote.EstadoRequest
import com.duoc.galpones.data.remote.GalponesApiService
import com.duoc.galpones.data.remote.LoginRequest
import com.duoc.galpones.data.remote.PerfilRequest
import com.duoc.galpones.data.remote.RecuperarRequest
import com.duoc.galpones.data.remote.RecuperarResponse
import com.duoc.galpones.data.remote.RegistroRequest
import com.duoc.galpones.data.remote.RolRequest
import com.duoc.galpones.data.remote.UsuariosApiService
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
    var estadoEnviado: EstadoRequest? = null

    override suspend fun obtenerAlertas() = listOf(alertaDePrueba(1), alertaDePrueba(2))

    override suspend fun actualizarEstado(id: Long, estado: EstadoRequest) =
        alertaDePrueba(id).also { estadoEnviado = estado }

    override suspend fun crearAccion(accion: Accion) = accion.copy(id = 50)
}

/** Simula ms-alertas/usuarios. codigoError != null hace que todo responda con ese código HTTP. */
class UsuariosApiFalsa : UsuariosApiService {
    var codigoError: Int? = null
    var idEliminado: Int? = null
    var rolEnviado: Rol? = null
    var perfilEnviado: PerfilRequest? = null

    private fun revisar() {
        codigoError?.let { throw HttpException(Response.error<Any>(it, "".toResponseBody(null))) }
    }

    override suspend fun iniciarSesion(datos: LoginRequest): Usuario {
        revisar()
        return Usuario(1, "Carlos", datos.correo, Rol.OPERARIO)
    }

    override suspend fun registrar(datos: RegistroRequest): Usuario {
        revisar()
        return Usuario(9, datos.nombre, datos.correo, Rol.OPERARIO)
    }

    override suspend fun recuperarClave(datos: RecuperarRequest): RecuperarResponse {
        revisar()
        return RecuperarResponse("Te enviamos una clave temporal", "Galpon1234")
    }

    override suspend fun listar(): List<Usuario> {
        revisar()
        return listOf(Usuario(1, "Carlos", "c@galpones.cl", Rol.OPERARIO))
    }

    override suspend fun actualizarPerfil(id: Int, datos: PerfilRequest): Usuario {
        revisar()
        perfilEnviado = datos
        return Usuario(id, datos.nombre, datos.correo, Rol.OPERARIO)
    }

    override suspend fun cambiarRol(id: Int, datos: RolRequest): Usuario {
        revisar()
        rolEnviado = datos.rol
        return Usuario(id, "Carlos", "c@galpones.cl", datos.rol)
    }

    override suspend fun eliminar(id: Int) {
        revisar()
        idEliminado = id
    }
}

class ClimaApiFalsa : ClimaApiService {
    override suspend fun obtenerClima(latitud: Double, longitud: Double, variables: String) =
        ClimaResponse(ClimaActual(temperatura = 21.0, humedad = 40.0))
}
