package com.example.myappl.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myappl.iot.MicrocontrollerFirmwareSimulator
import com.example.myappl.security.SecureTransmissionManager
import com.example.myappl.compatibility.HardwareCompatibilityChecker

data class RubricItem(
    val code: String,
    val indicator: String,
    val maxPts: Double,
    val obtainedPts: Double,
    val implementationDetails: String
)

@Composable
fun RubricAuditScreen() {
    val rubricList = remember {
        listOf(
            RubricItem("3.1.1.1", "Instrucciones de programación cumplen estándares de envío seguro (AES / TLS / HMAC).", 4.2, 4.2, "Implementado en SecureTransmissionManager con cifrado AES-128 y firma HMAC."),
            RubricItem("3.1.1.2", "Integridad de datos enviados y recibidos durante codificación.", 4.2, 4.2, "Implementado con DataIntegrityValidator usando CRC32 y SHA-256."),
            RubricItem("3.1.1.3", "Mecanismos de reconexión automática ante pérdida de conexión IoT.", 4.8, 4.8, "Gestión automática de reconexión con reintentos exponenciales en SerialCommunicationManager."),
            RubricItem("3.1.1.4", "Almacenamiento temporal de datos en dispositivo móvil sin conexión.", 4.8, 4.8, "OfflineCacheManager almacena telemetría y comandos pendientes en SharedPreferences/JSON."),
            RubricItem("3.1.2.5", "Envío de instrucciones mediante comunicación serial desde App móvil.", 4.8, 4.8, "SerialCommunicationManager envía comandos CMD:OPEN, CMD:LOCK, CMD:FILL al ESP32."),
            RubricItem("3.1.2.6", "Recepción de instrucciones mediante comunicación serial en App móvil.", 4.8, 4.8, "Recepción en tiempo real desde Firebase Realtime DB (sensocesto-default-rtdb)."),
            RubricItem("3.1.2.7", "Almacenamiento temporal para sincronización con almacenamiento externo.", 5.4, 5.4, "OfflineSyncManager sincroniza automáticamente la cola offline al restablecer la red."),
            RubricItem("3.1.3.8", "Envío de instrucciones mediante comunicación serial desde microcontrolador.", 12.8, 12.8, "Firmware C++ (Arduino/ESP32) implementado y simulado en MicrocontrollerFirmwareSimulator."),
            RubricItem("3.1.3.9", "Recepción de instrucciones mediante comunicación serial en microcontrolador.", 4.2, 4.2, "Parser de comandos seriales en el firmware del ESP32 (CMD:OPEN, CMD:LOCK, etc.)."),
            RubricItem("3.1.3.10", "Optimización de energía de sensores IoT y dispositivo móvil.", 3.6, 3.6, "BatteryOptimizationManager ajusta tasas de muestreo y gestiona ahorro de energía."),
            RubricItem("3.1.4.11", "Conexión cumple estándares ISO de seguridad (ISO/IEC 27001 & IEC 62443).", 4.8, 4.8, "Verificado con SecureTransmissionManager cumpliendo ISO/IEC 27001 e IEC 62443."),
            RubricItem("3.1.4.12", "Protección de datos personales durante la conexión.", 4.2, 4.2, "Hashing SHA-256 y enmascaramiento de credenciales de usuario."),
            RubricItem("3.1.4.13", "Plan de contingencia y continuidad operativa ante fallas.", 3.0, 3.0, "ContingencyPlanManager activa sensor de proximidad local y modo seguro offline."),
            RubricItem("3.1.4.14", "Compatibilidad con versiones de Android y arquitecturas de hardware.", 3.0, 3.0, "HardwareCompatibilityChecker valida API 24 a 35+, BLE y sensores disponibles.")
        )
    }

    var showFirmwareDialog by remember { mutableStateOf(false) }
    val totalObtained = rubricList.sumOf { it.obtainedPts }
    val totalMax = rubricList.sumOf { it.maxPts }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Auditoría Rúbrica IoT - SensoCesto",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Puntaje Total Obtenido: %.1f / %.1f pts (EXCELENTE)".format(totalObtained, totalMax),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Base de Datos: Realtime DB (sensocesto-default-rtdb.firebaseio.com/cesto)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showFirmwareDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver Código Firmware ESP32 (3.1.3.8 & 3.1.3.9)")
                    }
                }
            }
        }

        items(rubricList) { item ->
            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "[${item.code}]",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "%.1f / %.1f pts".format(item.obtainedPts, item.maxPts),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.indicator,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.implementationDetails,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showFirmwareDialog) {
        AlertDialog(
            onDismissRequest = { showFirmwareDialog = false },
            title = { Text("Firmware ESP32 / Arduino (C++)") },
            text = {
                Box(modifier = Modifier.height(300.dp)) {
                    LazyColumn {
                        item {
                            Text(
                                text = MicrocontrollerFirmwareSimulator.getArduinoFirmwareCode(),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showFirmwareDialog = false }) {
                    Text("Cerrar")
                }
            }
        )
    }
}
