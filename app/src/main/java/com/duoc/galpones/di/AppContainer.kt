package com.duoc.galpones.di

import android.content.Context
import com.duoc.galpones.data.local.AppDatabase
import com.duoc.galpones.data.red.MonitorRed
import com.duoc.galpones.data.remote.ClienteRetrofit
import com.duoc.galpones.data.repository.AccionRepositoryImpl
import com.duoc.galpones.data.repository.AlertaRepositoryImpl
import com.duoc.galpones.data.repository.ClimaRepositoryImpl
import com.duoc.galpones.data.repository.GalponRepositoryImpl
import com.duoc.galpones.data.repository.ObservacionRepositoryImpl
import com.duoc.galpones.data.repository.UsuarioRepositoryImpl
import com.duoc.galpones.domain.repository.AccionRepository
import com.duoc.galpones.domain.repository.AlertaRepository
import com.duoc.galpones.domain.repository.ClimaRepository
import com.duoc.galpones.domain.repository.GalponRepository
import com.duoc.galpones.domain.repository.ObservacionRepository
import com.duoc.galpones.domain.repository.UsuarioRepository
import com.duoc.galpones.platform.notificaciones.NotificadorCritico
import com.duoc.galpones.platform.vibracion.Vibrador

/**
 * Contenedor de dependencias manual. Los ViewModels obtienen de aquí
 * los repositorios y los recursos nativos.
 */
class AppContainer(context: Context) {

    /** Todo se crea con lazy: cada objeto nace la primera vez que alguien lo usa. */
    val database: AppDatabase by lazy { AppDatabase.obtener(context) }

    val alertaRepository: AlertaRepository by lazy {
        AlertaRepositoryImpl(database.alertaDao(), ClienteRetrofit.alertasApi)
    }

    val accionRepository: AccionRepository by lazy {
        AccionRepositoryImpl(database.accionDao(), ClienteRetrofit.alertasApi)
    }

    val usuarioRepository: UsuarioRepository by lazy {
        UsuarioRepositoryImpl(ClienteRetrofit.usuariosApi)
    }

    val galponRepository: GalponRepository by lazy {
        GalponRepositoryImpl(
            database.galponDao(), database.medicionDao(), ClienteRetrofit.galponesApi
        )
    }

    val observacionRepository: ObservacionRepository by lazy {
        ObservacionRepositoryImpl(database.observacionDao(), ClienteRetrofit.galponesApi)
    }

    val climaRepository: ClimaRepository by lazy { ClimaRepositoryImpl(ClienteRetrofit.climaApi) }

    val monitorRed: MonitorRed by lazy { MonitorRed(context.applicationContext) }

    val notificadorCritico: NotificadorCritico by lazy {
        NotificadorCritico(context.applicationContext)
    }

    val vibrador: Vibrador by lazy { Vibrador(context.applicationContext) }
}
