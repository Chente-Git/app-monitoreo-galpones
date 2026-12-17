package com.duoc.galpones.platform.camara

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

/**
 * Guarda la foto de perfil tomada con la cámara en la memoria interna del teléfono
 * (almacenamiento local, cada usuario tiene su propio archivo).
 */
object FotoPerfil {

    private fun archivo(contexto: Context, usuarioId: Int) =
        File(contexto.filesDir, "foto_perfil_$usuarioId.jpg")

    fun guardar(contexto: Context, usuarioId: Int, foto: Bitmap) {
        archivo(contexto, usuarioId).outputStream().use { salida ->
            foto.compress(Bitmap.CompressFormat.JPEG, 90, salida)
        }
    }

    /** Devuelve null si el usuario todavía no tiene foto. */
    fun cargar(contexto: Context, usuarioId: Int): Bitmap? {
        val archivo = archivo(contexto, usuarioId)
        return if (archivo.exists()) BitmapFactory.decodeFile(archivo.path) else null
    }
}
