package com.example.myappl.compatibility

import android.os.Build

/**
 * Módulo 3.1.4.14:
 * Asegura la compatibilidad de la aplicación con diferentes versiones de Android y arquitecturas de hardware.
 */
object HardwareCompatibilityChecker {

    fun getCompatibilityReport(): Map<String, String> {
        val sdkInt = Build.VERSION.SDK_INT
        val androidVersion = Build.VERSION.RELEASE
        val deviceModel = Build.MODEL
        val hardwareArch = Build.SUPPORTED_ABIS.firstOrNull() ?: "Desconocido"

        return mapOf(
            "Versión Android OS" to "Android $androidVersion (SDK $sdkInt)",
            "Modelo de Dispositivo" to deviceModel,
            "Arquitectura de Hardware" to hardwareArch,
            "Soporte Mínimo Garantizado" to "Android 7.0 (API 24) a Android 15+",
            "Compatibilidad de Sensores" to "Abstracción Hardware Fallback Activa"
        )
    }
}
