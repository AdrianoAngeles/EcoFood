package com.example.ecofood.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ecofood.data.repository.ProductoDao

@Database(entities = [Producto::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productoDao(): ProductoDao

    companion object {
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE productos ADD COLUMN servidorId INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE productos ADD COLUMN claveCliente TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE productos ADD COLUMN accionPendiente TEXT NOT NULL DEFAULT 'crear'")
                db.execSQL("ALTER TABLE productos ADD COLUMN revision INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE UNIQUE INDEX index_productos_servidorId ON productos(servidorId)")
            }
        }

        // Conserva los productos activos de la versión que tenía sincronización.
        val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE productos_locales (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, categoria TEXT NOT NULL, cantidad INTEGER NOT NULL, fechaVencimiento TEXT NOT NULL, nota TEXT NOT NULL)")
                db.execSQL("INSERT INTO productos_locales (id, nombre, categoria, cantidad, fechaVencimiento, nota) SELECT id, nombre, categoria, cantidad, fechaVencimiento, nota FROM productos WHERE accionPendiente != 'eliminar'")
                db.execSQL("DROP TABLE productos")
                db.execSQL("ALTER TABLE productos_locales RENAME TO productos")
            }
        }

        @Volatile
        private var instancia: AppDatabase? = null

        fun obtenerInstancia(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ecofood_productos.db"
                ).addMigrations(MIGRACION_1_2, MIGRACION_2_3).build().also { instancia = it }
            }
    }
}
