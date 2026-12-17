package com.duoc.galpones.data.remote

import com.duoc.galpones.domain.model.EstadoAlerta
import com.duoc.galpones.domain.model.Rol
import com.google.gson.annotations.SerializedName

// Cuerpos JSON que se envían o reciben y que no son un modelo de dominio.

data class UmbralesRequest(
    val tempMin: Double,
    val tempMax: Double,
    val humMin: Double,
    val humMax: Double
)

data class EstadoRequest(val estado: EstadoAlerta)

data class LoginRequest(val correo: String, val clave: String)

data class RegistroRequest(val nombre: String, val correo: String, val clave: String)

data class RecuperarRequest(val correo: String)

/** Simula el correo de recuperación: trae la clave temporal. */
data class RecuperarResponse(val mensaje: String, val claveTemporal: String)

/** claveNueva null = no cambiar la clave (Gson no envía los campos null). */
data class PerfilRequest(val nombre: String, val correo: String, val claveNueva: String?)

data class RolRequest(val rol: Rol)

/** Respuesta de Open-Meteo: solo se leen los campos que la app necesita. */
data class ClimaResponse(val current: ClimaActual)

data class ClimaActual(
    // SerializedName une el nombre del JSON con el nombre de la propiedad.
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("relative_humidity_2m") val humedad: Double
)
