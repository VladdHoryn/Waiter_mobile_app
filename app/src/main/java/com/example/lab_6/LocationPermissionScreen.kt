package com.example.lab_6

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LocationPermissionScreen() {

    val context = LocalContext.current

    val permissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    val allGranted = permissionState.allPermissionsGranted

    val permanentlyDenied =
        permissionState.permissions.any {
            !it.status.isGranted &&
                    !it.status.shouldShowRationale
        }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        when {

            // ✅ ДОЗВІЛ НАДАНО
            allGranted -> {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Геолокація доступна",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Функціонал геолокації активний"
                    )
                }
            }

            // ❌ ВІДХИЛЕНО НАЗАВЖДИ
            permanentlyDenied -> {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Доступ до геолокації відхилено",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Для роботи функції потрібно надати дозвіл у налаштуваннях"
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {

                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )

                            context.startActivity(intent)
                        }
                    ) {
                        Text("Перейти в налаштування")
                    }
                }
            }

            // ⚠️ ПЕРШИЙ ЗАПИТ / ТИМЧАСОВЕ ВІДХИЛЕННЯ
            else -> {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Потрібен доступ до геолокації",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Застосунок використовує геолокацію для визначення місцезнаходження користувача"
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            permissionState.launchMultiplePermissionRequest()
                        }
                    ) {
                        Text("Надати дозвіл")
                    }
                }
            }
        }
    }
}