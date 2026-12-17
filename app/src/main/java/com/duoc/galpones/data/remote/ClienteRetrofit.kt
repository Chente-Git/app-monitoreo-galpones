package com.duoc.galpones.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Crea los clientes Retrofit de los dos microservicios propios y de la API externa. */
object ClienteRetrofit {

    /**
     * 10.0.2.2 es la forma en que el EMULADOR llega al computador (localhost).
     * Con un celular físico hay que poner la IP del computador, por ejemplo 192.168.1.50.
     */
    private const val SERVIDOR = "http://10.0.2.2"

    private const val URL_GALPONES = "$SERVIDOR:8081/"
    private const val URL_ALERTAS = "$SERVIDOR:8082/"
    private const val URL_CLIMA = "https://api.open-meteo.com/"

    val galponesApi: GalponesApiService by lazy {
        crear(URL_GALPONES).create(GalponesApiService::class.java)
    }

    val alertasApi: AlertasApiService by lazy {
        crear(URL_ALERTAS).create(AlertasApiService::class.java)
    }

    /** Usuarios también vive en ms-alertas (puerto 8082). */
    val usuariosApi: UsuariosApiService by lazy {
        crear(URL_ALERTAS).create(UsuariosApiService::class.java)
    }

    val climaApi: ClimaApiService by lazy {
        crear(URL_CLIMA).create(ClimaApiService::class.java)
    }

    /** Gson convierte el JSON en objetos Kotlin y viceversa. */
    private fun crear(urlBase: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(urlBase)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}
