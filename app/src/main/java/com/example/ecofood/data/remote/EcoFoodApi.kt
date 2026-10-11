package com.example.ecofood.data.remote

import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.model.fechaIsoAMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

data class UsuarioApi(
    val id: Long,
    val nombre: String,
    val correo: String
)

data class AlimentoApi(
    val producto: Producto,
    val estado: String
)

class ApiException(
    val codigo: Int?,
    mensaje: String
) : IOException(mensaje)

interface ProductosApi {
    suspend fun obtenerUsuario(): UsuarioApi
    suspend fun listar(): List<AlimentoApi>
    suspend fun guardar(producto: Producto): AlimentoApi
    suspend fun eliminar(id: Long)
    suspend fun marcarConsumido(id: Long): AlimentoApi
}

class EcoFoodApi(
    private val conexion: ConexionServidor
) : ProductosApi {

    companion object {
        private val cliente = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .callTimeout(12, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    override suspend fun obtenerUsuario(): UsuarioApi {
        val json = objeto(
            solicitar(
                "GET",
                "/api/usuarios/${conexion.idUsuario}",
                esperado = 200
            )
        )

        val usuario = UsuarioApi(
            json.getLong("id"),
            json.getString("nombre"),
            json.getString("correo")
        )

        if (usuario.id != conexion.idUsuario) {
            throw ApiException(null, "El servidor devolvió otro usuario.")
        }

        return usuario
    }

    override suspend fun listar(): List<AlimentoApi> {
        val texto = solicitar(
            "GET",
            "/api/usuarios/${conexion.idUsuario}/alimentos",
            esperado = 200
        )

        return try {
            val lista = JSONArray(texto)
            List(lista.length()) {
                alimento(lista.getJSONObject(it))
            }
        } catch (error: ApiException) {
            throw error
        } catch (_: Exception) {
            throw ApiException(
                null,
                "La lista del servidor no tiene el formato esperado."
            )
        }
    }

    override suspend fun guardar(producto: Producto): AlimentoApi {
        val cuerpo = JSONObject().apply {
            put("nombre", producto.nombre)
            put("categoria", producto.categoria)
            put("cantidad", producto.cantidad)
            put("fechaVencimiento", producto.fechaVencimiento)
            put("nota", producto.nota)
        }.toString()

        val nuevo = producto.id == 0L
        val ruta = if (nuevo) {
            "/api/usuarios/${conexion.idUsuario}/alimentos"
        } else {
            "/api/alimentos/${producto.id}"
        }

        return alimento(
            objeto(
                solicitar(
                    if (nuevo) "POST" else "PUT",
                    ruta,
                    cuerpo,
                    if (nuevo) 201 else 200
                )
            )
        )
    }

    override suspend fun eliminar(id: Long) {
        solicitar("DELETE", "/api/alimentos/$id", esperado = 204)
    }

    override suspend fun marcarConsumido(id: Long): AlimentoApi =
        alimento(
            objeto(
                solicitar(
                    "PATCH",
                    "/api/alimentos/$id/consumido",
                    esperado = 200
                )
            )
        )

    private fun objeto(texto: String): JSONObject =
        try {
            JSONObject(texto)
        } catch (_: Exception) {
            throw ApiException(
                null,
                "La respuesta del servidor no tiene el formato esperado."
            )
        }

    private fun alimento(json: JSONObject): AlimentoApi =
        try {
            if (json.getLong("idUsuario") != conexion.idUsuario) {
                throw ApiException(
                    null,
                    "El alimento pertenece a otro usuario."
                )
            }

            val fecha = json.getString("fechaVencimiento")
            require(fechaIsoAMillis(fecha) != null)

            val estado = json.getString("estado")
            require(
                estado in listOf("vigente", "proximo", "vencido", "consumido")
            )

            AlimentoApi(
                Producto(
                    id = json.getLong("id"),
                    nombre = json.getString("nombre"),
                    categoria = json.getString("categoria"),
                    cantidad = json.getInt("cantidad"),
                    fechaVencimiento = fecha,
                    nota = if (json.isNull("nota")) "" else json.getString("nota")
                ),
                estado
            )
        } catch (error: ApiException) {
            throw error
        } catch (_: Exception) {
            throw ApiException(
                null,
                "El alimento del servidor no tiene el formato esperado."
            )
        }

    private suspend fun solicitar(
        metodo: String,
        ruta: String,
        cuerpo: String? = null,
        esperado: Int
    ): String = withContext(Dispatchers.IO) {
        try {
            val body =
                if (cuerpo != null || metodo in listOf("POST", "PUT", "PATCH")) {
                    (cuerpo ?: "").toRequestBody(
                        "application/json; charset=utf-8".toMediaType()
                    )
                } else {
                    null
                }

            val pedido = Request.Builder()
                .url(conexion.url + ruta)
                .header("Accept", "application/json")
                .method(metodo, body)
                .build()

            cliente.newCall(pedido).execute().use { respuesta ->
                val codigo = respuesta.code

                if (codigo != esperado) {
                    val detalle = respuesta.body?.string()
                    val mensaje = runCatching {
                        JSONObject(detalle ?: "{}").optString("message")
                    }.getOrDefault("")

                    val texto = when (codigo) {
                        400 -> "El servidor rechazó los datos. Revisa los campos."
                        404 -> "No existe el usuario o producto indicado. Revisa su ID."
                        409 -> "El servidor encontró un dato duplicado."
                        else -> "El servidor respondió HTTP $codigo."
                    }

                    throw ApiException(
                        codigo,
                        if (mensaje.isBlank()) texto else "$texto $mensaje"
                    )
                }

                if (codigo == 204) {
                    ""
                } else {
                    respuesta.body?.string()
                        ?: throw ApiException(
                            null,
                            "El servidor devolvió una respuesta vacía."
                        )
                }
            }
        } catch (error: ApiException) {
            throw error
        } catch (_: SocketTimeoutException) {
            throw ApiException(
                null,
                "El servidor no respondió a tiempo. Revisa la conexión."
            )
        } catch (_: IOException) {
            throw ApiException(
                null,
                "No se pudo contactar al servidor. Revisa la dirección, " +
                        "el permiso de red y que el backend esté encendido."
            )
        }
    }
}