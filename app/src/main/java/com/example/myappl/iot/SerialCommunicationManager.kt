package com.example.myappl.iot

import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Módulos 3.1.1.3, 3.1.2.5, 3.1.2.6:
 * Comunicación serial simulada / BLE / Firebase Realtime DB, con reconexión automática y envío/recepción de instrucciones.
 */
class SerialCommunicationManager {

    private val _serialLogs = MutableStateFlow<List<String>>(emptyList())
    val serialLogs: StateFlow<List<String>> = _serialLogs.asStateFlow()

    private val _isDeviceConnected = MutableStateFlow(true)
    val isDeviceConnected: StateFlow<Boolean> = _isDeviceConnected.asStateFlow()

    private var reconnectAttempts = 0

    suspend fun sendInstruction(command: String): Boolean {
        return if (_isDeviceConnected.value) {
            val logMsg = "[TX -> ESP32 Serial] $command"
            appendLog(logMsg)
            true
        } else {
            appendLog("[ERROR TX] Dispositivo desconectado. Intentando reconexión automática...")
            attemptReconnection()
            false
        }
    }

    fun receiveInstruction(response: String) {
        val logMsg = "[RX <- ESP32 Serial] $response"
        appendLog(logMsg)
    }

    suspend fun attemptReconnection(): Boolean {
        reconnectAttempts++
        appendLog("[RECONEXIÓN] Intento #$reconnectAttempts de reconexión con el dispositivo IoT...")
        delay(1500)
        // Simular éxito de reconexión
        _isDeviceConnected.value = true
        appendLog("[RECONEXIÓN] ¡Conexión establecida con éxito!")
        reconnectAttempts = 0
        return true
    }

    fun setConnectionState(connected: Boolean) {
        _isDeviceConnected.value = connected
        if (!connected) {
            appendLog("[ALERTA] Pérdida de conexión detectada con el dispositivo IoT.")
        }
    }

    private fun appendLog(msg: String) {
        Log.d("SensoCestoSerial", msg)
        _serialLogs.update { current ->
            (listOf(msg) + current).take(25)
        }
    }
}
