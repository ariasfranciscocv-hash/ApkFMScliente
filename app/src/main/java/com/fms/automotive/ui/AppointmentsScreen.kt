package com.fms.automotive.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fms.automotive.R
import com.fms.automotive.data.OperationType
import com.fms.automotive.data.handleFirestoreError
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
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
    onConsumeInitialService: () -> Unit = {},
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedService by remember { mutableStateOf(initialService ?: FmsCatalog.SERVICES.first().title) }
    var serviceMenuExpanded by remember { mutableStateOf(false) }

    var clientName by remember { mutableStateOf(currentUser.displayName.orEmpty()) }
    var phone by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf("") }
    var preferredDate by remember { mutableStateOf("") }
    var couponCode by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var createdFolio by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialService) {
        if (!initialService.isNullOrBlank()) {
            selectedService = initialService
            createdFolio = null
            onConsumeInitialService()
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
                val descBuilder = StringBuilder("Servicio: $selectedService")
                if (preferredDate.isNotBlank()) descBuilder.append(" | Horario: ${preferredDate.trim()}")
                if (couponCode.isNotBlank()) descBuilder.append(" | Cupón: $couponCode")
                if (notes.isNotBlank()) descBuilder.append(" | Notas: ${notes.trim()}")

                val payload = mapOf(
                    "userId" to currentUser.uid,
                    "folio" to folio,
                    "tipo" to "cotizacion",
                    "cliente" to trimmedName,
                    "telefono" to trimmedPhone,
                    "vehiculo" to trimmedVehicle,
                    "items" to listOf(
                        mapOf(
                            "cat" to "Cita",
                            "pieza" to selectedService,
                            "nivel" to preferredDate.trim(),
                            "notas" to descBuilder.toString()
                        )
                    ),
                    "descripcion" to descBuilder.toString(),
                    "fecha" to fechaMx,
                    "timestamp" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp()
                )

                scope.launch {
                    try {
                        val db = FirebaseFirestore.getInstance(
                            context.applicationContext.getString(R.string.firestore_database_id)
                        )
                        db.collection("solicitudes").document(folio).set(payload).await()
                        createdFolio = folio
                        notes = ""
                        couponCode = ""
                        preferredDate = ""
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        handleFirestoreError(e, OperationType.CREATE, "solicitudes/$folio")
                        errorMessage = e.localizedMessage ?: "No se pudo guardar la cita. Intenta de nuevo."
                    } finally {
                        isSubmitting = false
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
                    modifier = Modifier.size(22.dp)
                )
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
