package com.duoc.galpones

import android.app.Application
import com.duoc.galpones.di.AppContainer

/** Clase de la aplicación: crea el contenedor de dependencias al abrir la app. */
class GalponesApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
