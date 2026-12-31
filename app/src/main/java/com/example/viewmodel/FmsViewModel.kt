package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DiagnosisRequest
import com.example.data.QuoteItem
import com.example.data.RequestRecord
import com.example.data.UserProfile
import com.example.data.Vehicle
import com.fms.automotive.data.FmsFirestore
import com.fms.automotive.data.OperationType
import com.fms.automotive.data.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

enum class AppScreen {
    IDENTIFICATION,
    GARAGE,
    VEHICLE_FORM,
    HUB,
    QUOTE_FLOW,
    DIAGNOSIS_FLOW,
    CONFIRMATION,
    SUCCESS_RESULT
}

class FmsViewModel @JvmOverloads constructor(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("fms_prefs", Context.MODE_PRIVATE)
    private val db: FirebaseFirestore by lazy {
        FmsFirestore.getDb()
    }

    private val _currentScreen = MutableStateFlow(AppScreen.IDENTIFICATION)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile(
        name = prefs.getString("user_name", "") ?: "",
        phone = prefs.getString("user_phone", "") ?: ""
    ))
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _vehicles = MutableStateFlow<List<Vehicle>>(emptyList())
    val vehicles: StateFlow<List<Vehicle>> = _vehicles.asStateFlow()

    private val _activeVehicle = MutableStateFlow<Vehicle?>(null)
    val activeVehicle: StateFlow<Vehicle?> = _activeVehicle.asStateFlow()

    // Current request state
    private val _lastFolio = MutableStateFlow("")
    val lastFolio: StateFlow<String> = _lastFolio.asStateFlow()

    private val _lastRecord = MutableStateFlow<RequestRecord?>(null)
    val lastRecord: StateFlow<RequestRecord?> = _lastRecord.asStateFlow()

    private val _tallerWhatsApp = MutableStateFlow("524420000000")
    val tallerWhatsApp: StateFlow<String> = _tallerWhatsApp.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadVehiclesFromPrefs()
        fetchWhatsAppFromFirestore()
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun saveUserProfile(name: String, phone: String) {
        prefs.edit().putString("user_name", name).putString("user_phone", phone).apply()
        _userProfile.value = UserProfile(name, phone)
    }

    private fun loadVehiclesFromPrefs() {
        val count = prefs.getInt("vehicle_count", 0)
        val list = mutableListOf<Vehicle>()
        for (i in 0 until count) {
            val id = prefs.getString("v_${i}_id", "") ?: ""
            val type = prefs.getString("v_${i}_type", "") ?: ""
            val brand = prefs.getString("v_${i}_brand", "") ?: ""
            val modelAndFuel = prefs.getString("v_${i}_modelAndFuel", "") ?: ""
            val year = prefs.getString("v_${i}_year", "") ?: ""
            val color = prefs.getString("v_${i}_color", "") ?: ""
            if (id.isNotEmpty()) {
                list.add(Vehicle(id, type, brand, modelAndFuel, year, color))
            }
        }
        _vehicles.value = list
        if (list.isNotEmpty() && _activeVehicle.value == null) {
            _activeVehicle.value = list.first()
        }
    }

    private fun saveVehiclesToPrefs(list: List<Vehicle>) {
        val editor = prefs.edit()
        editor.putInt("vehicle_count", list.size)
        list.forEachIndexed { index, v ->
            editor.putString("v_${index}_id", v.id)
            editor.putString("v_${index}_type", v.type)
            editor.putString("v_${index}_brand", v.brand)
            editor.putString("v_${index}_modelAndFuel", v.modelAndFuel)
            editor.putString("v_${index}_year", v.year)
            editor.putString("v_${index}_color", v.color)
        }
        editor.apply()
        _vehicles.value = list
    }

    fun addVehicle(vehicle: Vehicle) {
        val currentList = _vehicles.value.toMutableList()
        if (currentList.size >= 3) {
            currentList.removeAt(0) // keep max 3
        }
        currentList.add(vehicle)
        saveVehiclesToPrefs(currentList)
        _activeVehicle.value = vehicle
    }

    fun deleteVehicle(vehicleId: String) {
        val currentList = _vehicles.value.toMutableList()
        currentList.removeAll { it.id == vehicleId }
        saveVehiclesToPrefs(currentList)
        if (_activeVehicle.value?.id == vehicleId) {
            _activeVehicle.value = currentList.lastOrNull()
        }
    }

    fun setActiveVehicle(vehicle: Vehicle) {
        _activeVehicle.value = vehicle
    }

    private fun fetchWhatsAppFromFirestore() {
        viewModelScope.launch {
            try {
                if (Firebase.auth.currentUser == null) return@launch
                val doc = db.collection("configuracion").document("whatsapp").get().await()
                val numero = doc.getString("numeroActivo")
                if (!numero.isNullOrEmpty()) {
                    _tallerWhatsApp.value = numero
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, "configuracion/whatsapp")
            } finally {
                // Ensure no loading lock
            }
        }
    }

    fun submitQuote(quoteItems: List<QuoteItem>, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val randomNum = Random.nextInt(100000, 999999)
            val folio = "FMS-$randomNum"
            _lastFolio.value = folio

            val tz = TimeZone.getTimeZone("America/Mexico_City")
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply {
                timeZone = tz
            }
            val nowStr = sdf.format(Date())

            val user = _userProfile.value
            val v = _activeVehicle.value
            val vInfo = if (v != null) "${v.type} ${v.brand} ${v.modelAndFuel} (${v.year}) - ${v.color}" else "Vehículo no especificado"

            val detailsBuilder = StringBuilder("COTIZACIÓN DE SERVICIOS:\n")
            quoteItems.forEach { item ->
                detailsBuilder.append("- [${item.category}] ${item.partOrService}")
                if (item.level.isNotEmpty()) detailsBuilder.append(" | Nivel: ${item.level}")
                if (item.notes.isNotEmpty()) detailsBuilder.append(" | Notas: ${item.notes}")
                detailsBuilder.append("\n")
            }

            val record = RequestRecord(
                folio = folio,
                type = "COTIZACION",
                userName = user.name,
                userPhone = user.phone,
                vehicleInfo = vInfo,
                details = detailsBuilder.toString(),
                timestamp = System.currentTimeMillis(),
                dateString = nowStr
            )
            _lastRecord.value = record

            try {
                val uid = Firebase.auth.currentUser?.uid
                if (uid.isNullOrBlank()) {
                    return@launch
                }
                val data = mapOf(
                    "userId" to uid,
                    "clientName" to user.name,
                    "clientPhone" to user.phone,
                    "vehicleInfo" to vInfo,
                    "category" to "cotizacion",
                    "faultOrService" to detailsBuilder.toString().trim(),
                    "date" to nowStr,
                    "status" to "pendiente",
                    "diagnosis" to "",
                    "quoteAmount" to 0.0,
                    "internalNotes" to "",
                    "photos" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("solicitudes").document(folio).set(data).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, "solicitudes/$folio")
            } finally {
                _isLoading.value = false
                onComplete(folio)
            }
        }
    }

    fun submitDiagnosis(diag: DiagnosisRequest, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val randomNum = Random.nextInt(100000, 999999)
            val folio = "FMS-DX-$randomNum"
            _lastFolio.value = folio

            val tz = TimeZone.getTimeZone("America/Mexico_City")
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply {
                timeZone = tz
            }
            val nowStr = sdf.format(Date())

            val user = _userProfile.value
            val v = _activeVehicle.value
            val vInfo = if (v != null) "${v.type} ${v.brand} ${v.modelAndFuel} (${v.year}) - ${v.color}" else "Vehículo no especificado"

            val details = "DIAGNÓSTICO AUTOMOTRIZ:\nSistema Afectado: ${diag.affectedSystem}\nCuándo ocurre: ${diag.whenOccurs}\nDescripción: ${diag.description}"

            val record = RequestRecord(
                folio = folio,
                type = "DIAGNOSTICO",
                userName = user.name,
                userPhone = user.phone,
                vehicleInfo = vInfo,
                details = details,
                timestamp = System.currentTimeMillis(),
                dateString = nowStr
            )
            _lastRecord.value = record

            try {
                val uid = Firebase.auth.currentUser?.uid
                if (uid.isNullOrBlank()) {
                    return@launch
                }
                val data = mapOf(
                    "userId" to uid,
                    "clientName" to user.name,
                    "clientPhone" to user.phone,
                    "vehicleInfo" to vInfo,
                    "category" to "diagnostico",
                    "faultOrService" to details,
                    "date" to nowStr,
                    "status" to "pendiente",
                    "diagnosis" to "",
                    "quoteAmount" to 0.0,
                    "internalNotes" to "",
                    "photos" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("solicitudes").document(folio).set(data).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, "solicitudes/$folio")
            } finally {
                _isLoading.value = false
                onComplete(folio)
            }
        }
    }

    fun resetSession() {
        _activeVehicle.value = null
        _lastFolio.value = ""
        _lastRecord.value = null
        _currentScreen.value = AppScreen.GARAGE
    }
}
