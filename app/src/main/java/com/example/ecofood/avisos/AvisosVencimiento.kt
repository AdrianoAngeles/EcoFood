package com.example.ecofood.avisos

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.ecofood.MainActivity
import com.example.ecofood.data.local.AppDatabase
import com.example.ecofood.data.model.diasParaVencer
import com.example.ecofood.data.model.fechaActualLima
import com.example.ecofood.data.remote.EcoFoodApi
import com.example.ecofood.data.remote.PreferenciasServidor
import kotlinx.coroutines.CancellationException
import java.util.concurrent.TimeUnit

object AvisosVencimiento {
    private const val CANAL = "ecofood_vencimientos"

    fun permitidos(contexto: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    fun programar(contexto: Context) {
        val manager = WorkManager.getInstance(contexto.applicationContext)
        manager.enqueueUniquePeriodicWork(
            "revisar_vencimientos",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<RevisarVencimientosWorker>(1, TimeUnit.DAYS).build()
        )
        revisarAhora(contexto)
    }

    fun revisarAhora(contexto: Context) {
        WorkManager.getInstance(contexto.applicationContext).enqueueUniqueWork(
            "revisar_vencimientos_ahora",
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<RevisarVencimientosWorker>().build()
        )
    }

    internal fun publicar(contexto: Context, nombres: List<String>): Boolean {
        if (nombres.isEmpty() || !permitidos(contexto)) return false

        val manager = contexto.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CANAL,
                    "Vencimientos de alimentos",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }

        val intent = PendingIntent.getActivity(
            contexto,
            0,
            Intent(contexto, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val titulo = if (nombres.size == 1) "Un alimento vence pronto"
            else "${nombres.size} alimentos vencen pronto"
        val detalle = if (nombres.size <= 2) nombres.joinToString(", ")
            else nombres.take(2).joinToString(", ") + " y otros ${nombres.size - 2}"
        val aviso = NotificationCompat.Builder(contexto, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(detalle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detalle))
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        // El permiso puede revocarse entre la comprobación y la publicación.
        if (!permitidos(contexto)) return false
        manager.notify(101, aviso)
        return true
    }
}

class RevisarVencimientosWorker(
    contexto: Context,
    parametros: WorkerParameters
) : CoroutineWorker(contexto, parametros) {
    override suspend fun doWork(): Result {
        if (!AvisosVencimiento.permitidos(applicationContext)) return Result.success()

        val conexion = PreferenciasServidor(applicationContext).leer()
        val productos = try {
            if (conexion == null) {
                AppDatabase.obtenerInstancia(applicationContext)
                    .productoDao().listarParaAvisos()
                    .map { Triple(it.id, it.nombre, it.fechaVencimiento) }
            } else {
                EcoFoodApi(conexion).listar()
                    .filter { it.estado != "consumido" }
                    .map { Triple(it.producto.id, it.producto.nombre, it.producto.fechaVencimiento) }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            // Si el servidor está apagado, se volverá a revisar en la próxima ejecución.
            return Result.success()
        }

        val hoy = fechaActualLima()
        val proximos = productos.mapNotNull { (id, nombre, fecha) ->
            val dias = runCatching { diasParaVencer(fecha, hoy) }.getOrNull()
            if (dias != null && dias in 0..3) Triple(id, nombre, fecha) else null
        }
        if (proximos.isEmpty()) return Result.success()

        val origen = conexion?.let { "${it.url}:${it.idUsuario}" } ?: "local"
        val clave = "$hoy|$origen|" + proximos.joinToString("|") { "${it.first}:${it.third}" }
        val preferencias = applicationContext.getSharedPreferences(
            "avisos_ecofood", Context.MODE_PRIVATE
        )
        synchronized(AvisosVencimiento) {
            if (preferencias.getString("ultimo_aviso", null) != clave) {
                try {
                    if (AvisosVencimiento.publicar(applicationContext, proximos.map { it.second })) {
                        preferencias.edit().putString("ultimo_aviso", clave).commit()
                    }
                } catch (_: SecurityException) {
                    // El usuario puede desactivar las notificaciones en Ajustes.
                }
            }
        }
        return Result.success()
    }
}
