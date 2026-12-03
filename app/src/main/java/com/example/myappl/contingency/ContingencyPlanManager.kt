package com.example.myappl.contingency

/**
 * Módulo 3.1.4.13:
 * Implementa un plan de contingencia y continuidad operativa en caso de fallas en la comunicación entre la aplicación móvil y los sensores.
 */
object ContingencyPlanManager {

    data class ContingencyStatus(
        val isFallbackActive: Boolean,
        val fallbackSource: String,
        val operationalMessage: String
    )

    fun evaluateContingency(isCommunicationOnline: Boolean): ContingencyStatus {
        return if (isCommunicationOnline) {
            ContingencyStatus(
                isFallbackActive = false,
                fallbackSource = "Sensores IoT Externos (ESP32 / Firebase Realtime DB)",
                operationalMessage = "Operación normal conectada al dispositivo IoT."
            )
        } else {
            ContingencyStatus(
                isFallbackActive = true,
                fallbackSource = "Sensor de Proximidad Local del Smartphone / Modo Seguro Offline",
                operationalMessage = "¡Falla de comunicación detectada! Activando plan de contingencia: uso de sensor local y caché offline."
            )
        }
    }
}
