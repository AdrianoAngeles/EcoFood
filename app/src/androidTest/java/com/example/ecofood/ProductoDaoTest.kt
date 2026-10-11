package com.example.ecofood

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ecofood.data.local.AppDatabase
import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.repository.ProductoRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductoDaoTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val nombreDb = "ecofood_prueba_crud.db"
    private lateinit var db: AppDatabase

    @Before
    fun preparar() {
        context.deleteDatabase(nombreDb)
        db = abrirDb()
    }

    @After
    fun limpiar() {
        db.close()
        context.deleteDatabase(nombreDb)
    }

    private fun abrirDb(): AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, nombreDb).build()

    @Test
    fun registraOrdenaEditaYEliminaSinPerderLosOtrosProductos() = runBlocking {
        val dao = db.productoDao()
        val repositorio = ProductoRepository(dao)
        val lecheId = repositorio.guardar(Producto(nombre = "Leche", categoria = "Lácteos", cantidad = 8, fechaVencimiento = "2026-10-10"))
        val panId = repositorio.guardar(Producto(nombre = "Pan", categoria = "Panadería", cantidad = 2, fechaVencimiento = "2026-10-05", nota = "En la cocina"))
        val productos = dao.getProductos().first()
        assertEquals(listOf(panId, lecheId), productos.map { it.id })
        assertEquals(2, productos.size)

        val panEditado = productos.first().copy(nombre = "Pan integral", cantidad = 3)
        assertEquals(panId, repositorio.guardar(panEditado))
        val actualizados = dao.getProductos().first()
        assertEquals(2, actualizados.size)
        assertEquals("Pan integral", actualizados.first().nombre)
        assertEquals(3, actualizados.first().cantidad)
        assertEquals("En la cocina", actualizados.first().nota)

        repositorio.eliminar(panEditado)
        assertEquals(listOf(lecheId), dao.getProductos().first().map { it.id })
    }

    @Test
    fun conservaLosDatosAlCerrarYAbrirLaBaseDeDatos() = runBlocking {
        val id = ProductoRepository(db.productoDao()).guardar(Producto(nombre = "Yogur", categoria = "Lácteos", cantidad = 8, fechaVencimiento = "2026-10-08"))
        db.close()
        db = abrirDb()
        val guardados = db.productoDao().getProductos().first()
        assertEquals(1, guardados.size)
        assertEquals(id, guardados.single().id)
        assertEquals(8, guardados.single().cantidad)
    }
}
