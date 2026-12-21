package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DiagnosisRequest
import com.example.ui.theme.FmsCharcoal
import com.example.ui.theme.FmsOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosisScreen(
    onBack: () -> Unit,
    onSubmitDiagnosis: (DiagnosisRequest) -> Unit
) {
    val affectedSystems = listOf("Motor", "Frenos", "Suspensión", "Transmisión", "Eléctrico", "A/C", "Testigos en tablero", "Ruidos extraños", "Otro")
    var selectedSystem by remember { mutableStateOf(affectedSystems[0]) }

    val whenOccursOptions = listOf("En frío", "Al acelerar", "Al frenar", "En ralentí (en alto total)", "Al girar el volante", "Todo el tiempo", "Otro")
    var selectedWhen by remember { mutableStateOf(whenOccursOptions[0]) }

    var description by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solicitar Diagnóstico", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FmsCharcoal,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Detalla la falla o síntoma mecánico para que nuestros expertos realicen un diagnóstico preciso.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Text("Sistema o componente afectado", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            DropdownSelector(
                items = affectedSystems,
                selectedItem = selectedSystem,
                onItemSelected = { selectedSystem = it }
            )

            Text("¿Cuándo ocurre el problema?", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            DropdownSelector(
                items = whenOccursOptions,
                selectedItem = selectedWhen,
                onItemSelected = { selectedWhen = it }
            )

            Text("Descripción detallada de la falla", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Describe ruidos, vibraciones, testigos encendidos, etc.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (description.isNotBlank()) {
                        onSubmitDiagnosis(
                            DiagnosisRequest(
                                affectedSystem = selectedSystem,
                                whenOccurs = selectedWhen,
                                description = description
                            )
                        )
                    }
                },
                enabled = description.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FmsOrange),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Enviar Solicitud de Diagnóstico", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
