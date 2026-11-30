package com.duoc.galpones.dobles

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Los ViewModels usan el hilo principal de Android, que no existe en las pruebas.
 * Esta regla lo reemplaza por uno de prueba que ejecuta las corrutinas de inmediato.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReglaCorrutinas : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
