package com.example.practica15

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object NotificacionesUtils {

    const val CANAL_LOCAL = "canal_local"
    const val CANAL_GENERAL = "canal_general"

    // Crear los canales de notificacion
    fun crearCanalesNotificacion(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canalLocal = NotificationChannel(
                CANAL_LOCAL,
                "Notificaciones Locales",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones generadas dentro de la aplicación"
            }

            val canalGeneral = NotificationChannel(
                CANAL_GENERAL,
                "Notificaciones Generales",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones generales de la aplicación"
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(canalLocal)
            manager.createNotificationChannel(canalGeneral)
        }
    }

    // Comprobar si la aplicacion puede mostrar notificacioness
    fun tienePermisoNotificaciones(context: Context): Boolean {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permiso = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )

            if (permiso != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }

        return NotificationManagerCompat.from(context)
            .areNotificationsEnabled()
    }

    // Generar notificacion local
    fun mostrarNotificacion(
        context: Context,
        titulo: String,
        mensaje: String,
        origen: String = "local"
    ): Boolean {

        if (!tienePermisoNotificaciones(context)) {
            return false
        }

        // Preparar el Deep Link que abrirá la aplicación
        val deepLink = Uri.Builder()
            .scheme("practica15")
            .authority("notificacion")
            .appendPath("detalle")
            .appendQueryParameter("titulo", titulo)
            .appendQueryParameter("mensaje", mensaje)
            .appendQueryParameter("origen", origen)
            .build()

        val intent = Intent(
            Intent.ACTION_VIEW,
            deepLink,
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        // Crear el pendingintent
        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        // Hacer la notificacion
        val notificacion = NotificationCompat.Builder(
            context,
            CANAL_LOCAL
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(mensaje)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // Mostrar la notificacion
        NotificationManagerCompat.from(context).notify(
            System.currentTimeMillis().toInt(),
            notificacion
        )

        return true
    }
}