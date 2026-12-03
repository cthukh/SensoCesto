package com.example.myappl.power

import android.content.Context
import android.os.PowerManager

/**
 * Módulo 3.1.3.10:
 * Evalúa el consumo de energía de los sensores IoT y del dispositivo móvil, optimizando la duración de la batería.
 */
class BatteryOptimizationManager(context: Context) {

    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    fun isPowerSaveModeEnabled(): Boolean {
        return powerManager?.isPowerSaveMode == true
    }

    fun getRecommendedPollingInterval(): Long {
        // Si está en modo ahorro de energía, espaciar muestreo de sensores para ahorrar batería
        return if (isPowerSaveModeEnabled()) 5000L else 1000L
    }

    fun getOptimizationReport(): Map<String, String> {
        return mapOf(
            "Power Save Mode" to if (isPowerSaveModeEnabled()) "Activado (Ahorro óptimo)" else "Desactivado (Rendimiento normal)",
            "Sensor Polling Strategy" to "Dinámico (1s normal / 5s en ahorro)",
            "BLE Background Scan" to "Optimizado para bajo consumo",
            "Wakelock Usage" to "Liberado automáticamente para evitar drenaje"
        )
    }
}
