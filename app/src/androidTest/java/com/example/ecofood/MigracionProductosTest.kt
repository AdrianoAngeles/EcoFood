package com.example.ecofood

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ecofood.data.local.AppDatabase
import com.example.ecofood.data.local.Producto
import com.example.ecofood.data.repository.ProductoRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigracionProductosTest {
    private fun comprobarMigracion(version: Int) = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val nombre = "ecofood_prueba_migracion_$version.db"
        context.deleteDatabase(nombre)
        try {
            val archivo = context.getDatabasePath(nombre)
            archivo.parentFile?.mkdirs()
            SQLiteDatabase.openOrCreateDatabase(archivo, null).use { anterior ->
                anterior.execSQL("CREATE TABLE productos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, categoria TEXT NOT NULL, cantidad INTEGER NOT NULL, fechaVencimiento TEXT NOT NULL, nota TEXT NOT NULL)")
                anterior.execSQL("INSERT INTO productos (id,nombre,categoria,cantidad,fechaVencimiento,nota) VALUES (8,'Carne','Carnes',7,'2026-10-23','En la refri')")
                if (version == 2) {
                    anterior.execSQL("ALTER TABLE productos ADD COLUMN servidorId INTEGER DEFAULT NULL")
                    anterior.execSQL("ALTER TABLE productos ADD COLUMN claveCliente TEXT NOT NULL DEFAULT ''")
                    anterior.execSQL("ALTER TABLE productos ADD COLUMN accionPendiente TEXT NOT NULL DEFAULT 'crear'")
                    anterior.execSQL("ALTER TABLE productos ADD COLUMN revision INTEGER NOT NULL DEFAULT 0")
                    anterior.execSQL("CREATE UNIQUE INDEX index_productos_servidorId ON productos(servidorId)")
                    anterior.execSQL("UPDATE productos SET servidorId=42, accionPendiente='actualizar', revision=2 WHERE id=8")
                    anterior.execSQL("INSERT INTO productos (id,nombre,categoria,cantidad,fechaVencimiento,nota,accionPendiente) VALUES (9,'Pan','Panadería',2,'2026-10-05','','crear')")
                    anterior.execSQL("INSERT INTO productos (id,nombre,categoria,cantidad,fechaVencimiento,nota,accionPendiente) VALUES (10,'Eliminado','Otros',1,'2026-10-05','','eliminar')")
                }
                anterior.version = version
            }
            val db = Room.databaseBuilder(context, AppDatabase::class.java, nombre)
                .addMigrations(AppDatabase.MIGRACION_1_2, AppDatabase.MIGRACION_2_3).build()
            try {
                val dao = db.productoDao()
                val productos = dao.getProductos().first()
                val conservado = productos.single { it.id == 8L }
                assertEquals("Carne", conservado.nombre)
                assertEquals(7, conservado.cantidad)
                assertEquals("En la refri", conservado.nota)
                assertEquals("2026-10-23", conservado.fechaVencimiento)
                assertEquals(if (version == 2) 2 else 1, productos.size)
                assertFalse(productos.any { it.id == 10L })
                val repositorio = ProductoRepository(dao)
                repositorio.guardar(conservado.copy(cantidad = 3))
                assertEquals(3, dao.getProductos().first().single { it.id == 8L }.cantidad)
                val nuevoId = repositorio.guardar(Producto(nombre = "Yogur", categoria = "Lácteos", cantidad = 1, fechaVencimiento = "2026-10-15"))
                assertTrue(nuevoId > productos.maxOf { it.id })
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(nombre)
        }
    }

    @Test
    fun conservaLosProductosDeRoomVersionUno() = comprobarMigracion(1)

    @Test
    fun conservaAltasYEdicionesDeVersionDosSinRestaurarEliminados() = comprobarMigracion(2)
}
