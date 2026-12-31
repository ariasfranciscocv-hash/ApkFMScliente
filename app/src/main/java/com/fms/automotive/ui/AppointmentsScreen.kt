package com.fms.automotive.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.fms.automotive.data.CloudinaryUploader
import com.fms.automotive.data.FmsFirestore
import com.fms.automotive.data.OperationType
import com.fms.automotive.data.handleFirestoreError
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentsScreen(
    currentUser: FirebaseUser,
    initialService: String? = null,
    initialClientName: String = "",
    initialClientPhone: String = "",
    initialVehicle: String? = null,
    onConsumeInitialService: () -> Unit = {},
    onConsumeInitialVehicle: () -> Unit = {},
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedService by remember { mutableStateOf(initialService ?: FmsCatalog.SERVICES.first().title) }
    var serviceMenuExpanded by remember { mutableStateOf(false) }

    var clientName by remember { mutableStateOf(initialClientName.ifBlank { currentUser.displayName.orEmpty() }) }
    var phone by remember { mutableStateOf(initialClientPhone) }
    var vehicle by remember { mutableStateOf(initialVehicle.orEmpty()) }
    var preferredDate by remember { mutableStateOf("") }
    var couponCode by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedPhotoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    var isSubmitting by remember { mutableStateOf(false) }
    var submitStatusText by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var createdFolio by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedPhotoUris = (selectedPhotoUris + uris).distinct().take(4)
            errorMessage = null
        }
    }

    LaunchedEffect(initialService) {
        if (!initialService.isNullOrBlank()) {
            selectedService = initialService
            createdFolio = null
            onConsumeInitialService()
        }
    }

    LaunchedEffect(initialVehicle) {
        if (!initialVehicle.isNullOrBlank()) {
            vehicle = initialVehicle
            createdFolio = null
            onConsumeInitialVehicle()
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Agendar cita",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Text(
            text = "Envía tu solicitud de servicio o cotización directamente al taller FMS.",
            fontSize = 13.sp,
            color = Color(0xFF757575)
        )

        if (createdFolio != null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1FAF3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Cita registrada",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "¡Solicitud enviada!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    Text(
                        text = "Folio: ${createdFolio.orEmpty()}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF6B00)
                    )
                    Text(
                        text = "Nuestro equipo confirmará tu cita por WhatsApp o teléfono.",
                        fontSize = 13.sp,
                        color = Color(0xFF555555),
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { createdFolio = null },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Nueva cita", color = Color(0xFF1A1A1A))
                        }
                        Button(
                            onClick = onOpenHistory,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("go_to_history_after_booking")
                        ) {
                            Text("Ver historial", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return@Column
        }

        ExposedDropdownMenuBox(
            expanded = serviceMenuExpanded,
            onExpandedChange = { serviceMenuExpanded = !serviceMenuExpanded }
        ) {
            OutlinedTextField(
                value = selectedService,
                onValueChange = {},
                readOnly = true,
                label = { Text("Servicio solicitado") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = serviceMenuExpanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("appointment_service_selector")
            )
            ExposedDropdownMenu(
                expanded = serviceMenuExpanded,
                onDismissRequest = { serviceMenuExpanded = false }
            ) {
                FmsCatalog.SERVICES.forEach { service ->
                    DropdownMenuItem(
                        text = { Text("${service.title} (${service.category})") },
                        onClick = {
                            selectedService = service.title
                            serviceMenuExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = clientName,
            onValueChange = { if (it.length <= 120) clientName = it },
            label = { Text("Nombre completo *") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("appointment_name_input")
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.length <= 20) phone = it },
            label = { Text("Teléfono / WhatsApp *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("appointment_phone_input")
        )

        OutlinedTextField(
            value = vehicle,
            onValueChange = { if (it.length <= 200) vehicle = it },
            label = { Text("Vehículo (marca, modelo, año) *") },
            placeholder = { Text("Ej. Nissan Sentra 2022") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("appointment_vehicle_input")
        )

        OutlinedTextField(
            value = preferredDate,
            onValueChange = { if (it.length <= 40) preferredDate = it },
            label = { Text("Fecha y horario preferido") },
            placeholder = { Text("Ej. Lunes 10:00 AM") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("appointment_date_input")
        )

        OutlinedTextField(
            value = couponCode,
            onValueChange = { raw ->
                val clean = raw.uppercase(Locale.ROOT).filter { it.isLetterOrDigit() }.take(8)
                couponCode = clean
            },
            label = { Text("Código de cupón (opcional, 8 caracteres)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("appointment_coupon_input")
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { if (it.length <= 500) notes = it },
            label = { Text("Notas o detalles adicionales") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("appointment_notes_input")
        )

        // Selector de hasta 4 fotos (Android Photo Picker, cero permisos)
        OutlinedButton(
            onClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            enabled = !isSubmitting && selectedPhotoUris.size < 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("add_photos_button")
        ) {
            Icon(
                imageVector = Icons.Default.AddPhotoAlternate,
                contentDescription = null,
                tint = if (selectedPhotoUris.size < 4) Color(0xFFFF6B00) else Color(0xFF9E9E9E)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (selectedPhotoUris.isEmpty()) {
                    "Agregar fotos (máx. 4)"
                } else {
                    "Agregar fotos (${selectedPhotoUris.size}/4)"
                },
                color = if (selectedPhotoUris.size < 4) Color(0xFF1A1A1A) else Color(0xFF9E9E9E),
                fontWeight = FontWeight.SemiBold
            )
        }

        if (selectedPhotoUris.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("selected_photos_row")
            ) {
                items(selectedPhotoUris, key = { it.toString() }) { uri ->
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF5F5F7))
                    ) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "Foto seleccionada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = {
                                if (!isSubmitting) {
                                    selectedPhotoUris = selectedPhotoUris.filterNot { it == uri }
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("remove_photo_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Quitar foto",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3EB)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage.orEmpty(),
                    fontSize = 13.sp,
                    color = Color(0xFF9E3800),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = {
                val trimmedName = clientName.trim()
                val trimmedPhone = phone.trim()
                val trimmedVehicle = vehicle.trim()
                if (trimmedName.isEmpty() || trimmedPhone.isEmpty() || trimmedVehicle.isEmpty()) {
                    errorMessage = "Completa nombre, teléfono y vehículo para enviar tu cita."
                    return@Button
                }
                errorMessage = null
                isSubmitting = true
                val folio = "FMS-${Random.nextInt(100000, 999999)}"
                val fechaMx = FmsCatalog.nowMexicoCityFormatted()
                val serviceCategory = FmsCatalog.SERVICES
                    .firstOrNull { it.title.equals(selectedService, ignoreCase = true) }
                    ?.category
                    ?: "cotizacion"
                val descBuilder = StringBuilder("Servicio: $selectedService")
                if (preferredDate.isNotBlank()) descBuilder.append(" | Horario: ${preferredDate.trim()}")
                if (couponCode.isNotBlank()) descBuilder.append(" | Cupón: $couponCode")
                if (notes.isNotBlank()) descBuilder.append(" | Notas: ${notes.trim()}")
                val photosSnapshot = selectedPhotoUris.toList()

                scope.launch {
                    try {
                        val uploadedUrls = if (photosSnapshot.isNotEmpty()) {
                            submitStatusText = "Subiendo fotos (0/${photosSnapshot.size})..."
                            CloudinaryUploader.uploadMultiple(
                                context = context,
                                uris = photosSnapshot,
                                onProgress = { uploaded, total ->
                                    submitStatusText = "Subiendo fotos ($uploaded/$total)..."
                                }
                            )
                        } else {
                            emptyList()
                        }

                        submitStatusText = "Guardando solicitud..."
                        val payload = mapOf(
                            "userId" to currentUser.uid,
                            "clientName" to trimmedName,
                            "clientPhone" to trimmedPhone,
                            "vehicleInfo" to trimmedVehicle,
                            "category" to serviceCategory,
                            "faultOrService" to descBuilder.toString(),
                            "date" to fechaMx,
                            "status" to "pendiente",
                            "diagnosis" to "",
                            "quoteAmount" to 0.0,
                            "internalNotes" to "",
                            "photos" to uploadedUrls,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )

                        val db = FmsFirestore.getDb()
                        db.collection("solicitudes").document(folio).set(payload).await()
                        createdFolio = folio
                        notes = ""
                        couponCode = ""
                        preferredDate = ""
                        selectedPhotoUris = emptyList()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        handleFirestoreError(e, OperationType.CREATE, "solicitudes/$folio")
                        errorMessage = e.localizedMessage ?: "No se pudo guardar la solicitud. Intenta de nuevo."
                    } finally {
                        isSubmitting = false
                        submitStatusText = null
                    }
                }
            },
            enabled = !isSubmitting,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("submit_appointment_button")
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
                if (!submitStatusText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = submitStatusText.orEmpty(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Text(
                    text = "Confirmar solicitud de cita",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun QuoteSolicitudDialog(
    draft: SolicitudQuoteDraft,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var clientName by remember(draft.folio) { mutableStateOf(draft.clientName) }
    var clientPhone by remember(draft.folio) { mutableStateOf(draft.clientPhone) }
    var vehicleInfo by remember(draft.folio) { mutableStateOf(draft.vehicleInfo) }
    var faultOrService by remember(draft.folio) { mutableStateOf(draft.faultOrService) }
    var diagnosis by remember(draft.folio) { mutableStateOf(draft.existingDiagnosis) }
    var quoteAmount by remember(draft.folio) { mutableStateOf(draft.existingQuoteAmount) }
    var internalNotes by remember(draft.folio) { mutableStateOf(draft.internalNotes) }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = Color.White,
        title = {
            Column {
                Text(
                    text = if (isAdmin) "Cotizar solicitud" else "Detalle de solicitud",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = "${draft.folio} • ${draft.status.uppercase(Locale.ROOT)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFF6B00)
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                if (draft.photos.isNotEmpty()) {
                    Text(
                        text = "Fotos adjuntas (${draft.photos.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF757575)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(draft.photos) { photoUrl ->
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Foto de la solicitud",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF5F5F7))
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { if (it.length <= 120) clientName = it },
                    readOnly = !isAdmin,
                    label = { Text("Cliente (opcional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quote_client_name_input")
                )
                OutlinedTextField(
                    value = clientPhone,
                    onValueChange = { if (it.length <= 30) clientPhone = it },
                    readOnly = !isAdmin,
                    label = { Text("Teléfono (opcional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quote_client_phone_input")
                )
                OutlinedTextField(
                    value = vehicleInfo,
                    onValueChange = { if (it.length <= 300) vehicleInfo = it },
                    readOnly = !isAdmin,
                    label = { Text("Vehículo (opcional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quote_vehicle_input")
                )
                OutlinedTextField(
                    value = faultOrService,
                    onValueChange = { if (it.length <= 1000) faultOrService = it },
                    readOnly = !isAdmin,
                    label = { Text("Falla o servicio (opcional)") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quote_fault_input")
                )
                OutlinedTextField(
                    value = diagnosis,
                    onValueChange = {
                        if (it.length <= 1000) {
                            diagnosis = it
                            errorMessage = null
                        }
                    },
                    readOnly = !isAdmin,
                    label = { Text("Diagnóstico") },
                    placeholder = { Text("Describe el diagnóstico del taller") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quote_diagnosis_input")
                )
                OutlinedTextField(
                    value = quoteAmount,
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() || it == '.' }
                        if (clean.count { it == '.' } <= 1 && clean.length <= 12) {
                            quoteAmount = clean
                            errorMessage = null
                        }
                    },
                    readOnly = !isAdmin,
                    label = { Text("Monto de cotización (MXN)") },
                    placeholder = { Text("Ej. 2500.00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quote_amount_input")
                )

                if (isAdmin) {
                    OutlinedTextField(
                        value = internalNotes,
                        onValueChange = { if (it.length <= 1000) internalNotes = it },
                        label = { Text("Notas internas (opcional)") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_internal_notes_input")
                    )
                    Text(
                        text = "Solo necesitas capturar el diagnóstico o el monto para guardar.",
                        fontSize = 11.sp,
                        color = Color(0xFF757575)
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        fontSize = 12.sp,
                        color = Color(0xFF9E3800)
                    )
                }
            }
        },
        confirmButton = {
            if (isAdmin) {
                Button(
                    onClick = {
                        val trimmedDiagnosis = diagnosis.trim()
                        val trimmedAmount = quoteAmount.trim()
                        val parsedAmount = if (trimmedAmount.isNotEmpty()) trimmedAmount.toDoubleOrNull() else null

                        if (trimmedAmount.isNotEmpty() && (parsedAmount == null || parsedAmount < 0.0 || parsedAmount > 10_000_000.0)) {
                            errorMessage = "Ingresa un monto numérico válido."
                            return@Button
                        }
                        if (trimmedDiagnosis.isBlank() && parsedAmount == null) {
                            errorMessage = "Escribe el diagnóstico o el monto de la cotización."
                            return@Button
                        }

                        errorMessage = null
                        isSaving = true
                        val updates = mutableMapOf<String, Any>(
                            "clientName" to clientName.trim(),
                            "clientPhone" to clientPhone.trim(),
                            "vehicleInfo" to vehicleInfo.trim(),
                            "faultOrService" to faultOrService.trim(),
                            "diagnosis" to trimmedDiagnosis,
                            "internalNotes" to internalNotes.trim(),
                            "status" to "cotizado",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        if (parsedAmount != null) {
                            updates["quoteAmount"] = parsedAmount
                        }

                        scope.launch {
                            try {
                                val db = FmsFirestore.getDb()
                                db.collection("solicitudes")
                                    .document(draft.folio)
                                    .update(updates)
                                    .await()
                                onSaved()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                handleFirestoreError(e, OperationType.UPDATE, "solicitudes/${draft.folio}")
                                errorMessage = e.localizedMessage
                                    ?: "No se pudo guardar la cotización."
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("save_quote_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text("Guardar cotización", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isAdmin) "Cancelar" else "Cerrar", color = Color(0xFF757575))
            }
        }
    )
}
