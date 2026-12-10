package com.example.practica15

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionScreen() {

    val context = LocalContext.current

    var fcmToken by remember {
        mutableStateOf("Obteniendo token...")
    }

    var permisoConcedido by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= 33) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    var estado by remember {
        mutableStateOf("Aplicación lista")
    }

    // Solicitud del permiso de notificaciones
    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->

        permisoConcedido = concedido

        estado = if (concedido) {
            "Permiso de notificaciones concedido"
        } else {
            "Permiso de notificaciones denegado"
        }
    }

    // Obtener el token de Firebase
    fun obtenerToken() {

        fcmToken = "Obteniendo token..."

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { tarea ->

                if (tarea.isSuccessful) {

                    fcmToken = tarea.result

                    Log.d(
                        "FCM_TOKEN",
                        "Token del dispositivo: $fcmToken"
                    )

                } else {

                    fcmToken = "Error al obtener el token"

                    Log.e(
                        "FCM_TOKEN",
                        "No se pudo obtener el token",
                        tarea.exception
                    )
                }
            }
    }

    // Inicialización de canales y token
    LaunchedEffect(Unit) {

        NotificacionesUtils.crearCanalesNotificacion(context)

        obtenerToken()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Notificaciones y Push FCM")
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Práctica 15",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Estado de permisos
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Permisos de notificación",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (permisoConcedido) {
                            "Permiso concedido"
                        } else {
                            "Permiso pendiente"
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {

                            if (Build.VERSION.SDK_INT >= 33) {

                                permisoLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )

                            } else {

                                permisoConcedido = true
                                estado = "Permiso no requerido en esta versión"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Solicitar permiso")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Token de Firebase
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Tu Token de Firebase:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SelectionContainer {

                        Text(
                            text = fcmToken,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            obtenerToken()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Actualizar Token")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Notificacion local
            Button(
                onClick = {

                    if (NotificacionesUtils.tienePermisoNotificaciones(
                            context
                        )
                    ) {

                        val resultado =
                            NotificacionesUtils.mostrarNotificacion(
                                context = context,
                                titulo = "Fase A",
                                mensaje = "¡Notificación Local Exitosa!"
                            )

                        estado = if (resultado) {
                            "Notificación local enviada"
                        } else {
                            "No se pudo mostrar la notificación"
                        }

                    } else {

                        estado = "Primero debes conceder el permiso"

                        if (Build.VERSION.SDK_INT >= 33) {
                            permisoLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Lanzar Notificación Local")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = estado,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}