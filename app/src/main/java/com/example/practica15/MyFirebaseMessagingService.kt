package com.example.practica15

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCM_TOKEN"
    }

    // Cuando firebase genere un nuevo token
    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.d(TAG, "Nuevo token generado: $token")
    }

    // Cuando se reciba un mensaje
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "Mensaje recibido desde: ${remoteMessage.from}")

        // Obtener datos del mensaje
        val datos = remoteMessage.data

        // Obtener título y mensaje
        val titulo = remoteMessage.notification?.title
            ?: datos["titulo"]
            ?: "Nueva notificación"

        val mensaje = remoteMessage.notification?.body
            ?: datos["mensaje"]
            ?: "Has recibido un mensaje nuevo"

        // Mostrar los datos recibidos en Logcat
        Log.d(TAG, "Título: $titulo")
        Log.d(TAG, "Mensaje: $mensaje")
        Log.d(TAG, "Data Payload: $datos")

        // Procesar el mensaje recibido
        if (datos.isNotEmpty()) {

            val tituloPersonalizado =
                datos["titulo_oculto"] ?: titulo

            val mensajePersonalizado =
                datos["mensaje_oculto"] ?: mensaje

            Log.d(TAG, "Procesando Data Payload")

            NotificacionesUtils.mostrarNotificacion(
                context = this,
                titulo = tituloPersonalizado,
                mensaje = mensajePersonalizado,
                origen = "push"
            )

        } else if (remoteMessage.notification != null) {

            NotificacionesUtils.mostrarNotificacion(
                context = this,
                titulo = titulo,
                mensaje = mensaje,
                origen = "push"
            )
        }
    }
}