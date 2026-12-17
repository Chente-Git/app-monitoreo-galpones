package com.duoc.galpones.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.duoc.galpones.domain.SesionActual
import com.duoc.galpones.ui.accion.AccionScreen
import com.duoc.galpones.ui.alertas.AlertasScreen
import com.duoc.galpones.ui.galpones.detalle.DetalleScreen
import com.duoc.galpones.ui.galpones.historial.HistorialScreen
import com.duoc.galpones.ui.galpones.inicio.InicioScreen
import com.duoc.galpones.ui.galpones.observacion.ObservacionScreen
import com.duoc.galpones.ui.galpones.umbrales.UmbralesScreen
import com.duoc.galpones.ui.login.LoginScreen
import com.duoc.galpones.ui.perfil.PerfilScreen
import com.duoc.galpones.ui.recuperar.RecuperarClaveScreen
import com.duoc.galpones.ui.registro.RegistroScreen
import com.duoc.galpones.ui.usuarios.UsuariosScreen
import com.duoc.galpones.ui.resumen.ResumenScreen

private const val DURACION_TRANSICION = 300

/** Mapa de navegación: cada ruta abre su pantalla. Parte en Login y usa transiciones de 300 ms. */
@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {

    val volver: () -> Unit = { navController.popBackStack() }

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(DURACION_TRANSICION)
            ) + fadeIn(animationSpec = tween(DURACION_TRANSICION))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(DURACION_TRANSICION)
            ) + fadeOut(animationSpec = tween(DURACION_TRANSICION))
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(DURACION_TRANSICION)
            ) + fadeIn(animationSpec = tween(DURACION_TRANSICION))
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(DURACION_TRANSICION)
            ) + fadeOut(animationSpec = tween(DURACION_TRANSICION))
        }
    ) {

        // ---- Módulo Usuarios: login, registro, recuperar clave, perfil y administración ----
        composable(Rutas.LOGIN) {
            LoginScreen(
                // Al ingresar se borra Login de la pila, para que "atrás" no vuelva al formulario.
                onIngresoExitoso = {
                    navController.navigate(Rutas.INICIO) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onRegistrarse = { navController.navigate(Rutas.REGISTRO) },
                onRecuperarClave = { navController.navigate(Rutas.RECUPERAR_CLAVE) },
                modifier = Modifier.statusBarsPadding()
            )
        }

        composable(Rutas.REGISTRO) {
            RegistroScreen(onVolver = volver, modifier = Modifier.statusBarsPadding())
        }

        composable(Rutas.RECUPERAR_CLAVE) {
            RecuperarClaveScreen(onVolver = volver, modifier = Modifier.statusBarsPadding())
        }

        composable(Rutas.PERFIL) {
            PerfilScreen(onVolver = volver, modifier = Modifier.statusBarsPadding())
        }

        composable(Rutas.USUARIOS) {
            UsuariosScreen(onVolver = volver, modifier = Modifier.statusBarsPadding())
        }

        // ---- Módulo Alertas y Acciones ----

        composable(Rutas.ALERTAS) {
            AlertasScreen(
                onVolver = volver,
                onAlertaClick = { id -> navController.navigate(Rutas.accion(id)) },
                modifier = Modifier.statusBarsPadding()
            )
        }

        composable(
            route = Rutas.ACCION,
            arguments = listOf(navArgument(Rutas.ARG_ALERTA_ID) { type = NavType.LongType })
        ) { entrada ->
            val alertaId = entrada.arguments?.getLong(Rutas.ARG_ALERTA_ID) ?: 0L
            AccionScreen(
                alertaId = alertaId,
                onGuardado = volver,
                onCancelar = volver,
                modifier = Modifier.statusBarsPadding()
            )
        }

        composable(Rutas.RESUMEN) {
            ResumenScreen(onVolver = volver, modifier = Modifier.statusBarsPadding())
        }

        // ---- Módulo Monitoreo ----
        composable(Rutas.INICIO) {
            // Permisos por rol (polimorfismo): si el perfil no tiene el permiso, la acción
            // queda en null y el menú no muestra esa opción.
            val perfil = SesionActual.perfil
            InicioScreen(
                onGalponClick = { id -> navController.navigate(Rutas.detalle(id)) },
                onAlertas = { navController.navigate(Rutas.ALERTAS) },
                onHistorial = { navController.navigate(Rutas.HISTORIAL) },
                onUmbrales = if (perfil?.puedeEditarUmbrales() == true) {
                    { navController.navigate(Rutas.UMBRALES) }
                } else null,
                onObservacion = { navController.navigate(Rutas.OBSERVACION) },
                onResumen = if (perfil?.puedeVerResumen() == true) {
                    { navController.navigate(Rutas.RESUMEN) }
                } else null,
                onUsuarios = if (perfil?.puedeAdministrarUsuarios() == true) {
                    { navController.navigate(Rutas.USUARIOS) }
                } else null,
                onPerfil = { navController.navigate(Rutas.PERFIL) },
                // Cerrar sesión borra al usuario y deja Login como única pantalla de la pila.
                onCerrarSesion = {
                    SesionActual.cerrar()
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.INICIO) { inclusive = true }
                    }
                },
                modifier = Modifier.statusBarsPadding()
            )
        }

        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument(Rutas.ARG_GALPON_ID) { type = NavType.IntType })
        ) { entrada ->
            val galponId = entrada.arguments?.getInt(Rutas.ARG_GALPON_ID) ?: 0
            DetalleScreen(
                galponId = galponId,
                onVolver = volver,
                onHistorial = { navController.navigate(Rutas.HISTORIAL) },
                // Solo quien puede editar umbrales ve el botón.
                onUmbrales = if (SesionActual.perfil?.puedeEditarUmbrales() == true) {
                    { navController.navigate(Rutas.UMBRALES) }
                } else null,
                onObservacion = { navController.navigate(Rutas.OBSERVACION) },
                onEditarObservacion = { id -> navController.navigate(Rutas.editarObservacion(id)) },
                modifier = Modifier.statusBarsPadding()
            )
        }

        composable(Rutas.HISTORIAL) {
            HistorialScreen(onVolver = volver, modifier = Modifier.statusBarsPadding())
        }

        composable(Rutas.UMBRALES) {
            UmbralesScreen(
                onGuardado = volver,
                onCancelar = volver,
                modifier = Modifier.statusBarsPadding()
            )
        }

        composable(Rutas.OBSERVACION) {
            ObservacionScreen(
                onGuardado = volver,
                onCancelar = volver,
                modifier = Modifier.statusBarsPadding()
            )
        }

        // Misma pantalla que registrar, pero con el id de la observación a editar.
        composable(
            route = Rutas.EDITAR_OBSERVACION,
            arguments = listOf(navArgument(Rutas.ARG_OBSERVACION_ID) { type = NavType.LongType })
        ) { entrada ->
            ObservacionScreen(
                observacionId = entrada.arguments?.getLong(Rutas.ARG_OBSERVACION_ID) ?: 0L,
                onGuardado = volver,
                onCancelar = volver,
                modifier = Modifier.statusBarsPadding()
            )
        }
    }
}
