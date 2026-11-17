package com.example.ecofood.data.repository

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.ecofood.data.local.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Query("SELECT * FROM productos ORDER BY fechaVencimiento ASC, id ASC")
    fun getProductos(): Flow<List<Producto>>

    @Query("SELECT * FROM productos ORDER BY fechaVencimiento ASC, id ASC")
    suspend fun listarParaAvisos(): List<Producto>

    @Insert
    suspend fun insertar(producto: Producto): Long

    @Update
    suspend fun actualizar(producto: Producto): Int

    @Delete
    suspend fun eliminar(producto: Producto): Int
}
