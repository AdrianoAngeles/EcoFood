package com.example.ecofood.data.repository

import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.remote.AlimentoApi
import com.example.ecofood.data.remote.ConexionServidor
import com.example.ecofood.data.remote.EcoFoodApi
import com.example.ecofood.data.remote.ProductosApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

data class Inventario(
    val productos: List<Producto> = emptyList(),
    val estados: Map<Long, String> = emptyMap(),
    val conexion: ConexionServidor? = null,
    val nombreUsuario: String = "",
    val correoUsuario: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoRepository(
    private val dao: ProductoDao,
    inicial: ConexionServidor? = null,
    private val crearApi: (ConexionServidor) -> ProductosApi = {
        EcoFoodApi(it)
    }
) {
    private val origen = MutableStateFlow(inicial)
    private val remoto = MutableStateFlow(
        Inventario(conexion = inicial)
    )

    val conexion: ConexionServidor?
        get() = origen.value

    val inventario = origen.flatMapLatest { config ->
        if (config == null) {
            dao.getProductos().map { Inventario(productos = it) }
        } else {
            remoto
        }
    }

    val productos = inventario.map { it.productos }

    suspend fun conectar(config: ConexionServidor) {
        val api = crearApi(config)
        val usuario = api.obtenerUsuario()
        val alimentos = api.listar()

        remoto.value = snapshot(config, alimentos, usuario.nombre, usuario.correo)
        origen.value = config
    }

    fun usarLocal() {
        origen.value = null
    }

    suspend fun refrescar() {
        val config = conexion ?: return
        val api = crearApi(config)
        val actual = remoto.value
        val usuario = if (
            actual.nombreUsuario.isBlank() || actual.correoUsuario.isBlank()
        ) api.obtenerUsuario() else null

        remoto.value = snapshot(
            config,
            api.listar(),
            usuario?.nombre ?: actual.nombreUsuario,
            usuario?.correo ?: actual.correoUsuario
        )
    }

    private fun snapshot(
        config: ConexionServidor,
        lista: List<AlimentoApi>,
        nombre: String,
        correo: String
    ) = Inventario(
        productos = lista.map { it.producto }.sortedWith(
            compareBy<Producto> { it.fechaVencimiento }.thenBy { it.id }
        ),
        estados = lista.associate {
            it.producto.id to it.estado
        },
        conexion = config,
        nombreUsuario = nombre,
        correoUsuario = correo
    )

    private fun incorporar(alimento: AlimentoApi) {
        remoto.update { actual ->
            actual.copy(
                productos = (
                        actual.productos.filterNot {
                            it.id == alimento.producto.id
                        } + alimento.producto
                        ).sortedWith(
                        compareBy<Producto> {
                            it.fechaVencimiento
                        }.thenBy { it.id }
                    ),
                estados = actual.estados +
                        (alimento.producto.id to alimento.estado)
            )
        }
    }

    suspend fun guardar(producto: Producto): Long {
        conexion?.let { config ->
            val recibido = crearApi(config).guardar(producto)
            incorporar(recibido)
            return recibido.producto.id
        }

        if (producto.id == 0L) {
            return dao.insertar(producto)
        }

        check(dao.actualizar(producto) == 1) {
            "El producto ya no existe."
        }

        return producto.id
    }

    suspend fun eliminar(producto: Producto) {
        conexion?.let { config ->
            crearApi(config).eliminar(producto.id)

            remoto.update { actual ->
                actual.copy(
                    productos = actual.productos.filterNot {
                        it.id == producto.id
                    },
                    estados = actual.estados - producto.id
                )
            }

            return
        }

        check(dao.eliminar(producto) == 1) {
            "El producto ya no existe."
        }
    }

    suspend fun marcarConsumido(producto: Producto) {
        val config = checkNotNull(conexion) {
            "Esta opción requiere el servidor."
        }

        incorporar(
            crearApi(config).marcarConsumido(producto.id)
        )
    }
}
