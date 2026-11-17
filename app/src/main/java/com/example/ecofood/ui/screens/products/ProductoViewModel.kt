package com.example.ecofood.ui.screens.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.model.ErroresProducto
import com.example.ecofood.data.model.fechaActualLima
import com.example.ecofood.data.model.fechaMillisAIso
import com.example.ecofood.data.model.validarProducto
import com.example.ecofood.data.remote.ApiException
import com.example.ecofood.data.remote.ConexionServidor
import com.example.ecofood.data.remote.PreferenciasServidor
import com.example.ecofood.data.repository.ProductoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductoViewModel(
    private val repositorio: ProductoRepository,
    private val preferencias: PreferenciasServidor? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProductosUiState(conexion = repositorio.conexion)
    )

    val uiState: StateFlow<ProductosUiState> = _uiState.asStateFlow()

    private var carga: Job? = null

    init {
        cargarProductos()
    }

    fun cargarProductos() {
        cargarProductos(refrescar = true)
    }

    private fun cargarProductos(refrescar: Boolean) {
        if (
            _uiState.value.guardando ||
            _uiState.value.eliminandoId != null ||
            _uiState.value.conectando
        ) return

        carga?.cancel()
        _uiState.update {
            it.copy(cargando = true, errorLista = null)
        }

        carga = viewModelScope.launch {
            var errorActualizacion: String? = null

            try {
                if (refrescar) {
                    try {
                        repositorio.refrescar()
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        errorActualizacion = mensajeError(
                            error,
                            "No se pudieron cargar los productos. Intenta de nuevo."
                        )
                    }
                }

                repositorio.inventario.collect { inventario ->
                    _uiState.update {
                        it.copy(
                            productos = inventario.productos,
                            estadosServidor = inventario.estados,
                            conexion = inventario.conexion,
                            nombreUsuario = inventario.nombreUsuario,
                            correoUsuario = inventario.correoUsuario,
                            cargando = false,
                            errorLista = errorActualizacion
                        )
                    }

                    errorActualizacion = null
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorLista = mensajeError(
                            error,
                            "No se pudieron cargar los productos. Intenta de nuevo."
                        )
                    )
                }
            }
        }
    }

    fun conectarServidor(direccion: String, idUsuario: String) {
        if (
            _uiState.value.guardando ||
            _uiState.value.eliminandoId != null ||
            _uiState.value.conectando
        ) return

        val config = try {
            ConexionServidor.crear(direccion, idUsuario)
        } catch (error: IllegalArgumentException) {
            _uiState.update {
                it.copy(errorConexion = error.message)
            }
            return
        }

        carga?.cancel()
        _uiState.update {
            it.copy(
                conectando = true,
                cargando = false,
                errorConexion = null
            )
        }

        viewModelScope.launch {
            try {
                repositorio.conectar(config)
                preferencias?.guardar(config)

                _uiState.update {
                    it.copy(
                        conectando = false,
                        errorLista = null,
                        mensaje = "Conectado al inventario del servidor."
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        conectando = false,
                        errorConexion = mensajeError(
                            error,
                            "No se pudo conectar al servidor."
                        )
                    )
                }
            }

            cargarProductos(refrescar = false)
        }
    }

    fun usarInventarioLocal() {
        if (
            _uiState.value.guardando ||
            _uiState.value.eliminandoId != null ||
            _uiState.value.conectando
        ) return

        carga?.cancel()
        repositorio.usarLocal()
        preferencias?.guardar(null)

        _uiState.update {
            it.copy(
                errorConexion = null,
                mensaje = "Inventario de este dispositivo."
            )
        }

        cargarProductos(refrescar = false)
    }

    fun informarPermisoDenegado() {
        _uiState.update {
            it.copy(
                errorConexion =
                    "Permite el acceso a la red local para conectarte al servidor del grupo."
            )
        }
    }

    private fun mensajeError(
        error: Exception,
        alternativa: String
    ): String =
        if (error is ApiException) {
            error.message ?: alternativa
        } else {
            alternativa
        }
    fun marcarConsumido(producto: Producto) {
        if (
            _uiState.value.eliminandoId != null ||
            _uiState.value.guardando ||
            _uiState.value.conectando ||
            _uiState.value.cargando
        ) return

        _uiState.update {
            it.copy(
                eliminandoId = producto.id,
                marcandoConsumido = true
            )
        }

        viewModelScope.launch {
            try {
                repositorio.marcarConsumido(producto)

                _uiState.update {
                    it.copy(
                        mensaje = "Producto marcado como consumido en el servidor."
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        mensaje = mensajeError(
                            error,
                            "No se pudo marcar el producto."
                        )
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(
                        eliminandoId = null,
                        marcandoConsumido = false
                    )
                }
            }
        }
    }

    fun actualizarFecha() {
        _uiState.update {
            it.copy(fechaHoy = fechaActualLima())
        }
    }

    fun prepararFormulario() {
        _uiState.update {
            it.copy(
                errores = ErroresProducto(),
                errorFormulario = null,
                guardadoId = null
            )
        }
    }

    fun guardarProducto(
        productoEditar: Producto?,
        nombre: String,
        categoria: String,
        cantidad: String,
        fechaMillis: Long?,
        nota: String
    ) {
        if (
            _uiState.value.guardando ||
            _uiState.value.eliminandoId != null ||
            _uiState.value.conectando ||
            _uiState.value.cargando
        ) return

        val fecha = fechaMillis?.let { fechaMillisAIso(it) }
        val errores = validarProducto(
            nombre, categoria, cantidad, fecha, nota
        )

        _uiState.update {
            it.copy(
                errores = errores,
                errorFormulario = null,
                guardadoId = null
            )
        }

        if (errores.tieneErrores) return

        val producto = Producto(
            id = productoEditar?.id ?: 0,
            nombre = nombre.trim(),
            categoria = categoria.trim(),
            cantidad = cantidad.toInt(),
            fechaVencimiento = requireNotNull(fecha),
            nota = nota.trim()
        )

        _uiState.update {
            it.copy(guardando = true)
        }

        viewModelScope.launch {
            try {
                val id = repositorio.guardar(producto)

                _uiState.update {
                    it.copy(
                        guardando = false,
                        guardadoId = id,
                        fechaHoy = fechaActualLima(),
                        mensaje = (
                                if (productoEditar == null) {
                                    "Producto guardado"
                                } else {
                                    "Producto actualizado"
                                }
                                ) + (
                                if (repositorio.conexion == null) {
                                    " en este dispositivo."
                                } else {
                                    " en el servidor."
                                }
                                )
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val aviso = if (
                    error is ApiException && error.codigo == null
                ) {
                    " Consulta el inventario antes de volver a guardar " +
                            "para comprobar si el servidor recibió el cambio."
                } else {
                    ""
                }

                _uiState.update {
                    it.copy(
                        guardando = false,
                        errorFormulario = mensajeError(
                            error,
                            "No se pudo guardar el producto. Intenta de nuevo."
                        ) + aviso
                    )
                }
            }
        }
    }

    fun consumirGuardado() {
        _uiState.update {
            it.copy(guardadoId = null)
        }
    }

    fun eliminarProducto(producto: Producto) {
        if (
            _uiState.value.eliminandoId != null ||
            _uiState.value.guardando ||
            _uiState.value.conectando ||
            _uiState.value.cargando
        ) return

        _uiState.update {
            it.copy(eliminandoId = producto.id)
        }

        viewModelScope.launch {
            try {
                repositorio.eliminar(producto)

                _uiState.update {
                    it.copy(
                        eliminandoId = null,
                        mensaje = "Producto eliminado del inventario."
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        eliminandoId = null,
                        mensaje = mensajeError(
                            error,
                            "No se pudo eliminar el producto. Intenta de nuevo."
                        )
                    )
                }
            }
        }
    }

    fun consumirMensaje() {
        _uiState.update {
            it.copy(mensaje = null)
        }
    }
}
