package com.example.myappl.sync

import android.content.Context
import android.util.Log
import kotlinx.coroutines.delay

/**
 * Módulo 3.1.2.7:
 * Sincronización automática de datos almacenados temporalmente cuando se restablece la conexión externa (Firebase Realtime DB).
 */
class OfflineSyncManager(context: Context) {

    private val cacheManager = OfflineCacheManager(context)

    suspend fun synchronizeWithExternalStorage(onSyncComplete: (Int) -> Unit) {
        val pendingQueue = cacheManager.getPendingQueue()
        if (pendingQueue.isNotEmpty()) {
            Log.d("SensoCestoSync", "Sincronizando ${pendingQueue.size} acciones pendientes con Firebase...")
            delay(1000) // Simular subida de datos pendientes
            cacheManager.clearPendingQueue()
            onSyncComplete(pendingQueue.size)
        } else {
            onSyncComplete(0)
        }
    }
}
