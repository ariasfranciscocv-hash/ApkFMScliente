package com.fms.automotive.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.VehicleDatabase
import com.fms.automotive.data.FmsFirestore
import com.fms.automotive.data.OperationType
import com.fms.automotive.data.handleFirestoreError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

@Composable
private fun SecondaryHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("secondary_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Regresar",
                tint = Color(0xFF1A1A1A)
            )
        }
        Column(modifier = Modifier.padding(start = 4.dp)) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color(0xFF757575)
            )
        }
    }
}

// --- 1. MIS VEHÍCULOS ---
@Composable
fun VehiclesScreen(
    currentUserId: String,
    onBack: () -> Unit,
    onBookForVehicle: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val prefsKey = "client_vehicles_$currentUserId"
    var vehicles by remember(currentUserId) {
        mutableStateOf(loadVehicles(context, prefsKey))
    }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<ClientVehicle?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryHeader(
                title = "Mis vehículos",
                subtitle = "Administra los vehículos de tu garaje FMS",
                onBack = onBack
            )

            if (vehicles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = Color(0xFFFF6B00),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Aún no tienes vehículos registrados",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Agrega tu auto para agilizar citas y cotizaciones.",
                            fontSize = 13.sp,
                            color = Color(0xFF757575),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("add_first_vehicle_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Agregar vehículo", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(vehicles, key = { it.id }) { vehicle ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9FB)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(
                                                Color(0xFFFF6B00).copy(alpha = 0.12f),
                                                RoundedCornerShape(12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DirectionsCar,
                                            contentDescription = vehicle.brand,
                                            tint = Color(0xFFFF6B00)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${vehicle.brand} ${vehicle.model}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A1A1A)
                                        )
                                        Text(
                                            text = listOf(vehicle.vehicleType, vehicle.year, vehicle.color, vehicle.plates)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" • "),
                                            fontSize = 13.sp,
                                            color = Color(0xFF757575)
                                        )
                                    }
                                    IconButton(
                                        onClick = { editingVehicle = vehicle },
                                        modifier = Modifier.testTag("edit_vehicle_${vehicle.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editar vehículo",
                                            tint = Color(0xFF757575)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val updated = vehicles.filterNot { it.id == vehicle.id }
                                            vehicles = updated
                                            saveVehicles(context, prefsKey, updated)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Eliminar vehículo",
                                            tint = Color(0xFF757575)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { onBookForVehicle("${vehicle.brand} ${vehicle.model} ${vehicle.year}") },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = "Agendar servicio",
                                        color = Color(0xFFFF6B00),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = Color(0xFFFF6B00),
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_vehicle_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Agregar vehículo")
        }
    }

    if (showAddDialog || editingVehicle != null) {
        VehicleFormDialog(
            existing = editingVehicle,
            onDismiss = {
                showAddDialog = false
                editingVehicle = null
            },
            onSave = { savedVehicle ->
                val updated = if (editingVehicle == null) {
                    vehicles + savedVehicle
                } else {
                    vehicles.map { if (it.id == savedVehicle.id) savedVehicle else it }
                }
                vehicles = updated
                saveVehicles(context, prefsKey, updated)
                showAddDialog = false
                editingVehicle = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleFormDialog(
    existing: ClientVehicle?,
    onDismiss: () -> Unit,
    onSave: (ClientVehicle) -> Unit
) {
    val dbMap = VehicleDatabase.vehicleDbMap
    val typeOptions = remember { dbMap.keys.toList() }

    val inferredType = remember(existing) {
        existing?.vehicleType?.takeIf { it in dbMap.keys }
            ?: existing?.brand?.let { b ->
                dbMap.entries.firstOrNull { b in it.value.keys }?.key
            }.orEmpty()
    }

    var selectedType by remember(existing) { mutableStateOf(inferredType) }
    var selectedBrand by remember(existing) { mutableStateOf(existing?.brand.orEmpty()) }
    var selectedModel by remember(existing) { mutableStateOf(existing?.model.orEmpty()) }
    var year by remember(existing) { mutableStateOf(existing?.year.orEmpty()) }
    var plates by remember(existing) { mutableStateOf(existing?.plates.orEmpty()) }
    var color by remember(existing) { mutableStateOf(existing?.color.orEmpty()) }
    var formError by remember { mutableStateOf<String?>(null) }

    var typeExpanded by remember { mutableStateOf(false) }
    var brandExpanded by remember { mutableStateOf(false) }
    var modelExpanded by remember { mutableStateOf(false) }

    val brandOptions = remember(selectedType) {
        dbMap[selectedType]?.keys?.toList().orEmpty()
    }
    val modelOptions = remember(selectedType, selectedBrand) {
        dbMap[selectedType]?.get(selectedBrand).orEmpty()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = if (existing == null) "Agregar vehículo" else "Editar vehículo",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                // 1. Tipo de vehículo
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = !typeExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo *") },
                        placeholder = { Text("Selecciona el tipo") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        singleLine = true,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("vehicle_type_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        typeOptions.forEach { typeOption ->
                            DropdownMenuItem(
                                text = { Text(typeOption) },
                                onClick = {
                                    if (selectedType != typeOption) {
                                        selectedType = typeOption
                                        selectedBrand = ""
                                        selectedModel = ""
                                    }
                                    typeExpanded = false
                                    formError = null
                                }
                            )
                        }
                    }
                }

                // 2. Marca (depende de Tipo)
                ExposedDropdownMenuBox(
                    expanded = brandExpanded,
                    onExpandedChange = {
                        if (selectedType.isNotBlank()) brandExpanded = !brandExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = selectedBrand,
                        onValueChange = {},
                        readOnly = true,
                        enabled = selectedType.isNotBlank(),
                        label = { Text("Marca *") },
                        placeholder = {
                            Text(if (selectedType.isBlank()) "Primero elige un tipo" else "Selecciona la marca")
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandExpanded) },
                        singleLine = true,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("vehicle_brand_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = brandExpanded,
                        onDismissRequest = { brandExpanded = false }
                    ) {
                        brandOptions.forEach { brandOption ->
                            DropdownMenuItem(
                                text = { Text(brandOption) },
                                onClick = {
                                    if (selectedBrand != brandOption) {
                                        selectedBrand = brandOption
                                        selectedModel = ""
                                    }
                                    brandExpanded = false
                                    formError = null
                                }
                            )
                        }
                    }
                }

                // 3. Modelo / Variante (depende de Marca)
                ExposedDropdownMenuBox(
                    expanded = modelExpanded,
                    onExpandedChange = {
                        if (selectedBrand.isNotBlank()) modelExpanded = !modelExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = selectedModel,
                        onValueChange = {},
                        readOnly = true,
                        enabled = selectedBrand.isNotBlank(),
                        label = { Text("Modelo / Variante *") },
                        placeholder = {
                            Text(if (selectedBrand.isBlank()) "Primero elige una marca" else "Selecciona modelo / variante")
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                        singleLine = false,
                        maxLines = 2,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("vehicle_model_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = modelExpanded,
                        onDismissRequest = { modelExpanded = false }
                    ) {
                        modelOptions.forEach { modelOption ->
                            DropdownMenuItem(
                                text = { Text(modelOption, fontSize = 13.sp) },
                                onClick = {
                                    selectedModel = modelOption
                                    modelExpanded = false
                                    formError = null
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = year,
                    onValueChange = { if (it.length <= 4) year = it.filter(Char::isDigit) },
                    label = { Text("Año") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = plates,
                    onValueChange = { if (it.length <= 12) plates = it },
                    label = { Text("Placas") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = color,
                    onValueChange = { if (it.length <= 30) color = it },
                    label = { Text("Color") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (formError != null) {
                    Text(
                        text = formError.orEmpty(),
                        fontSize = 12.sp,
                        color = Color(0xFF9E3800)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedType.isBlank() || selectedBrand.isBlank() || selectedModel.isBlank()) {
                        formError = "Selecciona tipo, marca y modelo / variante."
                        return@Button
                    }
                    onSave(
                        ClientVehicle(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            vehicleType = selectedType,
                            brand = selectedBrand,
                            model = selectedModel,
                            year = year.trim(),
                            plates = plates.trim().uppercase(Locale.ROOT),
                            color = color.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_vehicle_button")
            ) {
                Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = Color(0xFF757575))
            }
        }
    )
}

private fun loadVehicles(context: Context, key: String): List<ClientVehicle> {
    val prefs = context.getSharedPreferences("fms_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString(key, null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    ClientVehicle(
                        id = obj.optString("id"),
                        vehicleType = obj.optString("vehicleType"),
                        brand = obj.optString("brand"),
                        model = obj.optString("model"),
                        year = obj.optString("year"),
                        plates = obj.optString("plates"),
                        color = obj.optString("color")
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveVehicles(context: Context, key: String, vehicles: List<ClientVehicle>) {
    val arr = JSONArray()
    vehicles.forEach { v ->
        arr.put(
            JSONObject().apply {
                put("id", v.id)
                put("vehicleType", v.vehicleType)
                put("brand", v.brand)
                put("model", v.model)
                put("year", v.year)
                put("plates", v.plates)
                put("color", v.color)
            }
        )
    }
    context.getSharedPreferences("fms_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString(key, arr.toString())
        .apply()
}

// --- 2. HISTORIAL DE SOLICITUDES / CITAS ---
private data class HistoryEntry(
    val folio: String,
    val category: String,
    val status: String,
    val clientName: String,
    val clientPhone: String,
    val vehicleInfo: String,
    val faultOrService: String,
    val diagnosis: String,
    val quoteAmount: String,
    val internalNotes: String,
    val photos: List<String>,
    val date: String,
    val sortKey: Long
) {
    fun toQuoteDraft(): SolicitudQuoteDraft = SolicitudQuoteDraft(
        folio = folio,
        clientName = clientName,
        clientPhone = clientPhone,
        vehicleInfo = vehicleInfo,
        faultOrService = faultOrService,
        tipo = category,
        category = category,
        status = status,
        existingDiagnosis = diagnosis,
        existingQuoteAmount = quoteAmount,
        internalNotes = internalNotes,
        photos = photos
    )
}

@Composable
fun HistoryScreen(
    currentUserId: String,
    isAdmin: Boolean = false,
    onBack: () -> Unit,
    onScheduleNew: () -> Unit
) {
    BackHandler(onBack = onBack)

    var items by remember { mutableStateOf<List<HistoryEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var retryKey by remember { mutableIntStateOf(0) }
    var activeQuoteDraft by remember { mutableStateOf<SolicitudQuoteDraft?>(null) }

    LaunchedEffect(currentUserId, isAdmin, retryKey) {
        isLoading = true
        errorMessage = null
        try {
            val db = FmsFirestore.getDb()
            val query = if (isAdmin) {
                db.collection("solicitudes")
            } else {
                db.collection("solicitudes").whereEqualTo("userId", currentUserId)
            }
            val snapshot = query.get().await()

            items = snapshot.documents
                .map { doc ->
                    val amountRaw = doc.get("quoteAmount")
                    val formattedAmount = when (amountRaw) {
                        is Number -> {
                            val d = amountRaw.toDouble()
                            if (d <= 0.0) "" else if (d % 1.0 == 0.0) d.toLong().toString() else String.format(Locale.US, "%.2f", d)
                        }
                        is String -> amountRaw.trim().takeUnless { it == "0" || it == "0.0" }.orEmpty()
                        else -> ""
                    }
                    val clientName = doc.getString("clientName")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("cliente").orEmpty()
                    val clientPhone = doc.getString("clientPhone")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("telefono").orEmpty()
                    val vehicleInfo = doc.getString("vehicleInfo")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("vehiculo").orEmpty()
                    val faultOrService = doc.getString("faultOrService")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("descripcion").orEmpty()
                    val category = doc.getString("category")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("tipo")
                        ?: "cotizacion"
                    val status = doc.getString("status")?.takeIf { it.isNotBlank() } ?: "pendiente"
                    val diagnosis = doc.getString("diagnosis")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("diagnostico").orEmpty()
                    val internalNotes = doc.getString("internalNotes").orEmpty()
                    val date = doc.getString("date")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("fecha").orEmpty()
                    val photos = (doc.get("photos") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?.filter { it.isNotBlank() }
                        .orEmpty()
                    val sortKey = try {
                        doc.getTimestamp("updatedAt")?.seconds?.times(1000L)
                            ?: doc.getTimestamp("createdAt")?.seconds?.times(1000L)
                            ?: (doc.get("timestamp") as? Number)?.toLong()
                            ?: 0L
                    } catch (_: Exception) {
                        (doc.get("timestamp") as? Number)?.toLong() ?: 0L
                    }

                    HistoryEntry(
                        folio = doc.getString("folio") ?: doc.id,
                        category = category,
                        status = status,
                        clientName = clientName,
                        clientPhone = clientPhone,
                        vehicleInfo = vehicleInfo,
                        faultOrService = faultOrService,
                        diagnosis = diagnosis,
                        quoteAmount = formattedAmount,
                        internalNotes = internalNotes,
                        photos = photos,
                        date = date,
                        sortKey = sortKey
                    )
                }
                .sortedByDescending { it.sortKey }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "solicitudes")
            errorMessage = e.localizedMessage ?: "No se pudo cargar el historial."
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SecondaryHeader(
            title = "Historial",
            subtitle = "Tus citas, cotizaciones y diagnósticos enviados",
            onBack = onBack
        )

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFFF6B00))
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = Color(0xFF9E3800),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { retryKey++ },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            items.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = Color(0xFFFF6B00),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Sin registros aún",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        )
                        Text(
                            text = "Cuando agendes una cita o cotización aparecerá aquí.",
                            fontSize = 13.sp,
                            color = Color(0xFF757575),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onScheduleNew,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Agendar primera cita", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items, key = { it.folio }) { entry ->
                        Card(
                            onClick = { activeQuoteDraft = entry.toQuoteDraft() },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9FB)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_card_${entry.folio}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = entry.folio,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF6B00)
                                    )
                                    Surface(
                                        color = Color(0xFF1A1A1A),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = entry.status.uppercase(Locale.ROOT),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                if (entry.category.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.category,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF757575)
                                    )
                                }
                                if (entry.clientName.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = listOf(entry.clientName, entry.clientPhone)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" • "),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF1A1A1A)
                                    )
                                }
                                if (entry.vehicleInfo.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.vehicleInfo,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1A1A1A)
                                    )
                                }
                                if (entry.faultOrService.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.faultOrService,
                                        fontSize = 13.sp,
                                        color = Color(0xFF555555)
                                    )
                                }
                                if (entry.photos.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(entry.photos) { photoUrl ->
                                            AsyncImage(
                                                model = photoUrl,
                                                contentDescription = "Foto de solicitud",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFEEEEEE))
                                            )
                                        }
                                    }
                                }
                                if (entry.diagnosis.isNotBlank() || entry.quoteAmount.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        color = Color(0xFFFFF5EE),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            if (entry.quoteAmount.isNotBlank()) {
                                                Text(
                                                    text = "Cotización: $${entry.quoteAmount} MXN",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFFF6B00)
                                                )
                                            }
                                            if (entry.diagnosis.isNotBlank()) {
                                                Text(
                                                    text = "Diagnóstico: ${entry.diagnosis}",
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF1A1A1A)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = entry.date,
                                        fontSize = 11.sp,
                                        color = Color(0xFF757575)
                                    )
                                    Text(
                                        text = if (isAdmin) "Tocar para cotizar" else "Ver detalle",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFFF6B00)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeQuoteDraft?.let { draft ->
        QuoteSolicitudDialog(
            draft = draft,
            isAdmin = isAdmin,
            onDismiss = { activeQuoteDraft = null },
            onSaved = {
                activeQuoteDraft = null
                retryKey++
            }
        )
    }
}

// --- 3. SUCURSALES ---
@Composable
fun BranchesScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SecondaryHeader(
            title = "Sucursales FMS",
            subtitle = "Horarios en hora del Centro de México (CDMX)",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(FmsCatalog.BRANCHES, key = { it.id }) { branch ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9FB)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        Color(0xFFFF6B00).copy(alpha = 0.12f),
                                        RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = branch.name,
                                    tint = Color(0xFFFF6B00)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = branch.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A1A1A)
                            )
                        }

                        Text(
                            text = branch.address,
                            fontSize = 13.sp,
                            color = Color(0xFF444444)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = Color(0xFF757575),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = branch.schedule,
                                fontSize = 12.sp,
                                color = Color(0xFF757575)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val dialIntent = Intent(
                                        Intent.ACTION_DIAL,
                                        Uri.parse("tel:${branch.phone.filter { it.isDigit() || it == '+' }}")
                                    )
                                    context.startActivity(dialIntent)
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("call_branch_${branch.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = null,
                                    tint = Color(0xFF1A1A1A),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Llamar", color = Color(0xFF1A1A1A), fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val geoUri = Uri.parse("geo:0,0?q=${Uri.encode(branch.mapsQuery)}")
                                    val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
                                    try {
                                        context.startActivity(mapIntent)
                                    } catch (_: Exception) {
                                        val webIntent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(branch.mapsQuery)}")
                                        )
                                        context.startActivity(webIntent)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("map_branch_${branch.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cómo llegar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 4. NOTIFICACIONES (MODAL BOTTOM SHEET) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
    notifications: List<NotificationItem>,
    onDismiss: () -> Unit,
    onActionClick: (NotificationAction) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color(0xFFFF6B00)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Notificaciones",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text("Cerrar", color = Color(0xFFFF6B00), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            notifications.forEach { item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isUnread) Color(0xFFFFF5EE) else Color(0xFFF9F9FB)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable {
                            onDismiss()
                            onActionClick(item.targetAction)
                        }
                        .testTag("notification_item_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        if (item.isUnread) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(8.dp)
                                    .background(Color(0xFFFF6B00), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A1A1A)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.message,
                                fontSize = 13.sp,
                                color = Color(0xFF555555)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.timeLabel,
                                fontSize = 11.sp,
                                color = Color(0xFF757575)
                            )
                        }
                    }
                }
            }
        }
    }
}
