package com.example.ecofood.data.remote

import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.model.fechaIsoAMillis
import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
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

data class GuardarAlimentoDto(
    val nombre: String,
    val categoria: String,
    val cantidad: Int,
    val fechaVencimiento: String,
    val nota: String
)

data class AlimentoDto(
    val id: Long,
    val idUsuario: Long,
    val nombre: String,
    val categoria: String,
    val cantidad: Int,
    val fechaVencimiento: String,
    val estado: String,
    val nota: String?
)

interface EcoFoodRestService {
    @GET("api/usuarios/{idUsuario}")
    suspend fun obtenerUsuario(@Path("idUsuario") idUsuario: Long): Response<UsuarioApi>

    @GET("api/usuarios/{idUsuario}/alimentos")
    suspend fun listar(@Path("idUsuario") idUsuario: Long): Response<List<AlimentoDto>>

    @POST("api/usuarios/{idUsuario}/alimentos")
    suspend fun crear(
        @Path("idUsuario") idUsuario: Long,
        @Body alimento: GuardarAlimentoDto
    ): Response<AlimentoDto>

    @PUT("api/alimentos/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body alimento: GuardarAlimentoDto
    ): Response<AlimentoDto>

    @DELETE("api/alimentos/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Void>

    @PATCH("api/alimentos/{id}/consumido")
    suspend fun marcarConsumido(@Path("id") id: Long): Response<AlimentoDto>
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

    private val servicio = Retrofit.Builder()
        .baseUrl(conexion.url.trimEnd('/') + "/")
        .client(cliente)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(EcoFoodRestService::class.java)

    override suspend fun obtenerUsuario(): UsuarioApi {
        val usuario = solicitar(200) {
            servicio.obtenerUsuario(conexion.idUsuario)
        } ?: throw ApiException(null, "El servidor devolvió una respuesta vacía.")

        if (usuario.id != conexion.idUsuario) {
            throw ApiException(null, "El servidor devolvió otro usuario.")
        }
        return usuario
    }

    override suspend fun listar(): List<AlimentoApi> {
        val lista = solicitar(200) {
            servicio.listar(conexion.idUsuario)
        } ?: throw ApiException(null, "La lista del servidor no tiene el formato esperado.")

        return try {
            lista.map(::alimento)
        } catch (error: ApiException) {
            throw error
        } catch (_: Exception) {
            throw ApiException(null, "La lista del servidor no tiene el formato esperado.")
        }
    }

    override suspend fun guardar(producto: Producto): AlimentoApi {
        val datos = GuardarAlimentoDto(
            producto.nombre,
            producto.categoria,
            producto.cantidad,
            producto.fechaVencimiento,
            producto.nota
        )
        val nuevo = producto.id == 0L
        val recibido = if (nuevo) {
            solicitar(201) { servicio.crear(conexion.idUsuario, datos) }
        } else {
            solicitar(200) { servicio.actualizar(producto.id, datos) }
        } ?: throw ApiException(null, "El servidor devolvió una respuesta vacía.")

        return alimento(recibido)
    }

    override suspend fun eliminar(id: Long) {
        solicitar(204) { servicio.eliminar(id) }
    }

    override suspend fun marcarConsumido(id: Long): AlimentoApi {
        val recibido = solicitar(200) {
            servicio.marcarConsumido(id)
        } ?: throw ApiException(null, "El servidor devolvió una respuesta vacía.")

        return alimento(recibido)
    }

    private fun alimento(dto: AlimentoDto): AlimentoApi = try {
        if (dto.idUsuario != conexion.idUsuario) {
            throw ApiException(null, "El alimento pertenece a otro usuario.")
        }
        require(fechaIsoAMillis(dto.fechaVencimiento) != null)
        require(dto.estado in listOf("vigente", "proximo", "vencido", "consumido"))

        AlimentoApi(
            producto = Producto(
                id = dto.id,
                nombre = dto.nombre,
                categoria = dto.categoria,
                cantidad = dto.cantidad,
                fechaVencimiento = dto.fechaVencimiento,
                nota = dto.nota ?: ""
            ),
            estado = dto.estado
        )
    } catch (error: ApiException) {
        throw error
    } catch (_: Exception) {
        throw ApiException(null, "El alimento del servidor no tiene el formato esperado.")
    }

    private suspend fun <T> solicitar(
        esperado: Int,
        llamada: suspend () -> Response<T>
    ): T? = try {
        val respuesta = llamada()
        val codigo = respuesta.code()

        if (codigo != esperado) {
            val detalle = respuesta.errorBody()?.string()
            val mensaje = runCatching {
                JSONObject(detalle ?: "{}").optString("message")
            }.getOrDefault("")

            val texto = when (codigo) {
                400 -> "El servidor rechazó los datos. Revisa los campos."
                404 -> "No existe el usuario o producto indicado. Revisa su ID."
                409 -> "El servidor encontró un dato duplicado."
                else -> "El servidor respondió HTTP $codigo."
            }
            throw ApiException(codigo, if (mensaje.isBlank()) texto else "$texto $mensaje")
        }

        respuesta.body()
    } catch (error: ApiException) {
        throw error
    } catch (_: SocketTimeoutException) {
        throw ApiException(null, "El servidor no respondió a tiempo. Revisa la conexión.")
    } catch (_: IOException) {
        throw ApiException(
            null,
            "No se pudo contactar al servidor. Revisa la dirección, " +
                "el permiso de red y que el backend esté encendido."
        )
    } catch (_: Exception) {
        throw ApiException(null, "La respuesta del servidor no tiene el formato esperado.")
    }
}
