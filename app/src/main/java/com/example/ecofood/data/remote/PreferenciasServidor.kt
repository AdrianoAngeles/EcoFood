package com.example.ecofood.data.remote

import android.content.Context

class PreferenciasServidor(context: Context) {
    private val preferencias = context.getSharedPreferences(
        "conexion_ecofood",
        Context.MODE_PRIVATE
    )

    fun leer(): ConexionServidor? {
        if (!preferencias.getBoolean("usar_servidor", false)) return null

        return runCatching {
            ConexionServidor.crear(
                preferencias.getString("url", "") ?: "",
                preferencias.getLong("id_usuario", 0).toString()
            )
        }.getOrNull()
    }

    fun guardar(conexion: ConexionServidor?) {
        preferencias.edit().apply {
            putBoolean("usar_servidor", conexion != null)

            if (conexion != null) {
                putString("url", conexion.url)
                putLong("id_usuario", conexion.idUsuario)
            }
        }.apply()
    }
}