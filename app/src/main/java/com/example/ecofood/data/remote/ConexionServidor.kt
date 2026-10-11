package com.example.ecofood.data.remote

import java.net.URI

data class ConexionServidor(val url: String, val idUsuario: Long) {
    companion object {
        fun crear(direccion: String, usuario: String): ConexionServidor {
            val uri = try {
                URI(direccion.trim().trimEnd('/'))
            } catch (_: Exception) {
                throw IllegalArgumentException(
                    "Escribe una dirección como http://10.0.2.2:8080."
                )
            }

            require(
                uri.scheme in listOf("http", "https") &&
                        !uri.host.isNullOrBlank() &&
                        uri.rawUserInfo == null &&
                        uri.rawQuery == null &&
                        uri.rawFragment == null &&
                        uri.path.isNullOrEmpty() &&
                        uri.port in -1..65535 &&
                        uri.port != 0
            ) {
                "Escribe solo la dirección del servidor, sin /api ni otras rutas."
            }

            val id = usuario.trim().toLongOrNull()
            require(id != null && id > 0) {
                "El ID del usuario debe ser un entero mayor que cero."
            }

            return ConexionServidor(uri.toString(), id)
        }
    }
}