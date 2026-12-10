package com.example.practica15

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.practica15.ui.theme.Practica15Theme

class MainActivity : ComponentActivity() {

    private var notificacionActual by mutableStateOf<NotificacionData?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Procesar los datos si la aplicacion se abrio desde la notificacion
        notificacionActual = DeepLinkHandler.procesarIntent(intent)

        enableEdgeToEdge()

        setContent {
            Practica15Theme {
                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {
                    val detalle = notificacionActual

                    BackHandler(enabled = detalle != null) {
                        notificacionActual = null
                    }

                    if (detalle != null) {
                        DetalleNotificacionScreen(
                            notificacion = detalle,
                            onVolver = {
                                notificacionActual = null
                            }
                        )
                    } else {
                        NotificacionScreen()
                    } }
            } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        setIntent(intent)

        // Procesar nnotificaciones mientras la aplicacion esta abierta
        val nuevaNotificacion =
            DeepLinkHandler.procesarIntent(intent)

        if (nuevaNotificacion != null) {
            notificacionActual = nuevaNotificacion
        }
    }

}
