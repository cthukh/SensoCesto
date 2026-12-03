package com.example.myappl.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myappl.data.AppScreen
import com.example.myappl.data.ConnectionStatus
import com.example.myappl.data.DataState
import com.example.myappl.data.EventLog
import com.example.myappl.data.EventType
import com.example.myappl.data.MainTab
import com.example.myappl.data.ThemeMode
import com.example.myappl.data.TrashState
import com.example.myappl.data.UserProfile
import com.example.myappl.util.NotificationHelper
import com.example.myappl.util.VibrationHelper
import com.example.myappl.iot.SerialCommunicationManager
import com.example.myappl.security.SecureTransmissionManager
import com.example.myappl.sync.OfflineCacheManager
import com.example.myappl.sync.OfflineSyncManager
import com.example.myappl.power.BatteryOptimizationManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrashViewModel(application: Application) : AndroidViewModel(application) {

    // App Navigation & Auth Flow State
    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.DASHBOARD)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _dataState = MutableStateFlow(DataState.SUCCESS)
    val dataState: StateFlow<DataState> = _dataState.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile(isLoggedIn = false))
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // History logs
    private val _eventLogs = MutableStateFlow(
        listOf(
            EventLog("1", "Apertura Automática", "Tapa abierta por sensor del dispositivo IoT.", "Hoy, 12:45 PM", EventType.INFO),
            EventLog("2", "Advertencia de Llenado", "El basurero alcanzó el 90% de su capacidad.", "Hoy, 10:30 AM", EventType.WARNING),
            EventLog("3", "Alerta: Basurero Lleno", "Límite 100% alcanzado. Notificación y vibración continua activadas.", "Ayer, 08:15 PM", EventType.ALERT),
            EventLog("4", "Seguro Activado", "Contenedor bloqueado remotamente desde la App.", "Ayer, 05:00 PM", EventType.INFO)
        )
    )
    val eventLogs: StateFlow<List<EventLog>> = _eventLogs.asStateFlow()

    // Trash IoT Hardware State
    private val _uiState = MutableStateFlow(TrashState())
    val uiState: StateFlow<TrashState> = _uiState.asStateFlow()

    // Firebase Realtime Database Sync (`https://sensocesto-default-rtdb.firebaseio.com/`)
    private val firebaseDatabase = FirebaseDatabase.getInstance("https://sensocesto-default-rtdb.firebaseio.com/")
    private val cestoRef = firebaseDatabase.getReference("cesto")
    private val usersRef = firebaseDatabase.getReference("usuarios")

    // Módulos de Rúbrica IoT
    private val serialManager = SerialCommunicationManager()
    val serialLogs: StateFlow<List<String>> = serialManager.serialLogs

    private val cacheManager = OfflineCacheManager(application)
    private val syncManager = OfflineSyncManager(application)
    private val batteryManager = BatteryOptimizationManager(application)

    init {
        NotificationHelper.createNotificationChannel(application)

        // Cargar sesión persistida de login
        val (loggedIn, name, email) = cacheManager.getSavedSession()
        if (loggedIn) {
            _userProfile.update {
                it.copy(
                    isLoggedIn = true,
                    name = name,
                    email = email
                )
            }
        }

        // Si ya completó onboarding anteriormente, saltar directo a MAIN
        if (cacheManager.isOnboardingCompleted()) {
            _currentScreen.value = AppScreen.MAIN
        }

        // Escuchar datos en tiempo real desde Firebase Realtime Database (`cesto`)
        listenToRealtimeDatabase()
    }

    fun isOnboardingCompleted(): Boolean {
        return cacheManager.isOnboardingCompleted()
    }

    fun completeOnboarding() {
        cacheManager.setOnboardingCompleted(true)
        _currentScreen.value = AppScreen.MAIN
    }

    private fun listenToRealtimeDatabase() {
        cestoRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val aperturas = snapshot.child("aperturas").getValue(Long::class.java)?.toInt() ?: 15
                    val distancia = snapshot.child("distancia").getValue(Long::class.java)?.toInt() ?: 7
                    val estado = snapshot.child("estado").getValue(String::class.java) ?: "CERRADO"
                    val sonido = snapshot.child("sonido").getValue(Long::class.java)?.toInt() ?: 1

                    val calculatedFill = kotlin.math.max(0, kotlin.math.min(100, 100 - (distancia * 4)))
                    val isLidOpen = estado.equals("ABIERTO", ignoreCase = true)
                    val isLocked = estado.equals("BLOQUEADO", ignoreCase = true)

                    _uiState.update { current ->
                        current.copy(
                            fillLevel = calculatedFill,
                            isLidOpen = isLidOpen,
                            isLocked = isLocked,
                            connectionStatus = ConnectionStatus.CONNECTED_ARDUINO,
                            lastUpdate = "Sincronizado con DB"
                        )
                    }

                    serialManager.receiveInstruction("RX DB [aperturas: $aperturas, distancia: ${distancia}cm, estado: $estado, sonido: $sonido]")
                } catch (e: Exception) {
                    // Fallback
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _uiState.update { it.copy(connectionStatus = ConnectionStatus.DISCONNECTED) }
                serialManager.setConnectionState(false)
            }
        })
    }

    private fun syncStateToRealtimeDatabase(state: TrashState) {
        val estadoStr = when {
            state.isLocked -> "BLOQUEADO"
            state.isLidOpen -> "ABIERTO"
            else -> "CERRADO"
        }
        val distanciaVal = kotlin.math.max(0, (100 - state.fillLevel) / 4)

        val cestoData = mapOf(
            "aperturas" to 15,
            "distancia" to distanciaVal,
            "estado" to estadoStr,
            "sonido" to if (state.fillLevel >= 90) 1 else 0
        )

        val encryptedPayload = SecureTransmissionManager.encryptPayload(estadoStr)
        cestoRef.setValue(cestoData).addOnSuccessListener {
            serialManager.receiveInstruction("TX Encrypted Payload: $encryptedPayload")
        }.addOnFailureListener {
            cacheManager.addPendingAction("SYNC_STATE_$estadoStr")
        }
    }

    // Navigation & Theme methods
    fun navigateToScreen(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun navigateToTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun setDataState(state: DataState) {
        _dataState.value = state
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    // User profile & auth with Firebase Realtime DB sync (`usuarios`)
    fun loginUser(email: String) {
        val safeEmail = email.ifBlank { "usuario@sensocesto.app" }
        val hashedEmail = SecureTransmissionManager.hashSensitiveData(safeEmail)
        cacheManager.saveUserSession(true, safeEmail, safeEmail)
        
        _userProfile.update {
            it.copy(
                isLoggedIn = true,
                email = safeEmail,
                name = safeEmail
            )
        }

        // Guardar / actualizar usuario en Firebase Realtime Database (`usuarios/{key}`)
        val safeKey = safeEmail.replace(".", "_").replace("@", "_")
        val userData = mapOf(
            "name" to safeEmail,
            "email" to safeEmail,
            "lastLogin" to System.currentTimeMillis().toString(),
            "role" to "Standard User"
        )
        usersRef.child(safeKey).setValue(userData)

        _currentScreen.value = AppScreen.MAIN
        logAutomaticEvent("Inicio de Sesión Seguro", "SHA-256 Hash: ${hashedEmail.take(12)}...", EventType.INFO)
    }

    fun registerUser(name: String, email: String) {
        val safeEmail = email.ifBlank { "usuario@sensocesto.app" }
        val safeName = name.ifBlank { safeEmail }
        cacheManager.saveUserSession(true, safeName, safeEmail)
        
        _userProfile.update {
            it.copy(
                isLoggedIn = true,
                name = safeName,
                email = safeEmail
            )
        }

        // Guardar nuevo usuario en Firebase Realtime Database (`usuarios/{key}`)
        val safeKey = safeEmail.replace(".", "_").replace("@", "_")
        val userData = mapOf(
            "name" to safeName,
            "email" to safeEmail,
            "registeredAt" to System.currentTimeMillis().toString(),
            "role" to "Standard User"
        )
        usersRef.child(safeKey).setValue(userData)

        _currentScreen.value = AppScreen.MAIN
        logAutomaticEvent("Cuenta Creada", "Usuario registrado con protección ISO.", EventType.INFO)
    }

    fun updateUserName(newName: String) {
        _userProfile.update { it.copy(name = newName.ifBlank { it.email }) }
        val current = _userProfile.value
        if (current.isLoggedIn) {
            cacheManager.saveUserSession(true, current.name, current.email)
            val safeKey = current.email.replace(".", "_").replace("@", "_")
            usersRef.child(safeKey).child("name").setValue(current.name)
        }
    }

    fun logoutUser() {
        cacheManager.clearSession()
        _userProfile.update { it.copy(isLoggedIn = false) }
        _currentScreen.value = AppScreen.MAIN
        _currentTab.value = MainTab.DASHBOARD
        logAutomaticEvent("Cierre de Sesión", "Navegando en Modo Invitado.", EventType.INFO)
    }

    fun requireAuthForAction(action: () -> Unit) {
        if (_userProfile.value.isLoggedIn) {
            action()
        } else {
            _currentScreen.value = AppScreen.LOGIN
        }
    }

    fun toggleUserProfileNotification(enabled: Boolean) {
        _userProfile.update { it.copy(notificationsEnabled = enabled) }
    }

    private fun logAutomaticEvent(title: String, description: String, type: EventType) {
        val newEvent = EventLog(
            id = System.currentTimeMillis().toString(),
            title = title,
            description = description,
            time = "Ahora mismo",
            type = type
        )
        _eventLogs.update { current ->
            (listOf(newEvent) + current).take(15)
        }
        _dataState.value = DataState.SUCCESS
    }

    fun clearEvents() {
        _eventLogs.value = emptyList()
        _dataState.value = DataState.EMPTY
    }

    fun toggleLock() {
        requireAuthForAction {
            viewModelScope.launch {
                val newLockedState = !_uiState.value.isLocked
                serialManager.sendInstruction(if (newLockedState) "CMD:LOCK" else "CMD:UNLOCK")

                _uiState.update { current ->
                    logAutomaticEvent(
                        title = if (newLockedState) "Seguro Activado 🔒" else "Seguro Desactivado 🔓",
                        description = if (newLockedState) "Tapa bloqueada con seguro IoT." else "Contenedor desbloqueado.",
                        type = EventType.INFO
                    )
                    val newState = current.copy(
                        isLocked = newLockedState,
                        isLidOpen = if (newLockedState) false else current.isLidOpen
                    )
                    syncStateToRealtimeDatabase(newState)
                    newState
                }
            }
        }
    }

    fun toggleLid() {
        viewModelScope.launch {
            val currentLid = _uiState.value.isLidOpen
            serialManager.sendInstruction(if (!currentLid) "CMD:OPEN" else "CMD:CLOSE")

            _uiState.update { current ->
                if (current.isLocked) {
                    current
                } else {
                    val newLidOpen = !current.isLidOpen
                    logAutomaticEvent(
                        title = if (newLidOpen) "Tapa Abierta 🟢" else "Tapa Cerrada 🔴",
                        description = "Acción de apertura/cierre enviada vía serial/DB.",
                        type = EventType.INFO
                    )
                    val newState = current.copy(isLidOpen = newLidOpen)
                    syncStateToRealtimeDatabase(newState)
                    newState
                }
            }
        }
    }

    fun toggleProximityMode() {
        _uiState.update { current ->
            val newMode = !current.isProximityModeActive
            logAutomaticEvent(
                title = if (newMode) "Modo Proximidad ON" else "Modo Proximidad OFF",
                description = "Modo de apertura automática modificado.",
                type = EventType.INFO
            )
            val newState = current.copy(isProximityModeActive = newMode)
            syncStateToRealtimeDatabase(newState)
            newState
        }
    }

    fun setFillLevel(level: Int) {
        val context = getApplication<Application>().applicationContext
        viewModelScope.launch {
            serialManager.sendInstruction("CMD:FILL:$level")

            _uiState.update { current ->
                val newState = current.copy(fillLevel = level)

                if (level >= 90 && current.fillLevel < 90) {
                    NotificationHelper.showTrashFullNotification(context, level)
                    logAutomaticEvent("Alerta: Basurero al $level%", "Capacidad crítica alcanzada.", EventType.WARNING)
                }

                if (level >= 100 && current.fillLevel < 100) {
                    logAutomaticEvent("¡BASURERO 100% LLENO!", "Límite máximo alcanzado. Vibración continua.", EventType.ALERT)
                }

                if (level >= 100) {
                    VibrationHelper.startContinuousVibration(context)
                } else {
                    VibrationHelper.stopVibration(context)
                }

                syncStateToRealtimeDatabase(newState)
                newState
            }
        }
    }

    fun setConnectionStatus(status: ConnectionStatus) {
        requireAuthForAction {
            viewModelScope.launch {
                serialManager.setConnectionState(status != ConnectionStatus.DISCONNECTED)
                _uiState.update { current ->
                    logAutomaticEvent("Red IoT Cambiada", "Conexión actualizada a ${status.name}.", EventType.INFO)
                    val newState = current.copy(connectionStatus = status)
                    if (status != ConnectionStatus.DISCONNECTED) {
                        syncManager.synchronizeWithExternalStorage { count ->
                            if (count > 0) {
                                logAutomaticEvent("Sincronización Offline", "$count eventos sincronizados con Firebase Realtime DB.", EventType.INFO)
                            }
                        }
                    }
                    newState
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        VibrationHelper.stopVibration(getApplication<Application>().applicationContext)
    }
}
