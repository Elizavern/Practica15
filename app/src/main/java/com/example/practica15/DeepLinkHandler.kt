package com.example.practica15

import android.content.Intent

data class NotificacionData(
    val titulo: String,
    val mensaje: String,
    val origen: String
)

object DeepLinkHandler {

    fun procesarIntent(intent: Intent?): NotificacionData? {
        if (intent == null) return null

        // Obtención de datos desde deep link
        val uri = intent.data

        if (
            uri != null &&
            uri.scheme == "practica15" &&
            uri.host == "notificacion" &&
            uri.pathSegments.contains("detalle")
        ) {
            return NotificacionData(
                titulo = uri.getQueryParameter("titulo")
                    ?: "Notificación",
                mensaje = uri.getQueryParameter("mensaje")
                    ?: "Sin contenido",
                origen = uri.getQueryParameter("origen")
                    ?: "desconocido"
            )
        }

        // Si no obtener los datos de firebase
        val extras = intent.extras

        if (extras != null) {
            val titulo = extras.getString("titulo")
                ?: extras.getString("titulo_oculto")
                ?: extras.getString("gcm.n.title")

            val mensaje = extras.getString("mensaje")
                ?: extras.getString("mensaje_oculto")
                ?: extras.getString("gcm.n.body")

            if (titulo != null || mensaje != null) {
                return NotificacionData(
                    titulo = titulo ?: "Notificación",
                    mensaje = mensaje ?: "Sin contenido",
                    origen = extras.getString("origen") ?: "push"
                )
            }
        }
        return null
    }
}
