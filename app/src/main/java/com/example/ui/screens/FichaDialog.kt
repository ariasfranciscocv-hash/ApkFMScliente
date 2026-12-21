package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RequestRecord
import com.example.ui.theme.FmsCharcoal
import com.example.ui.theme.FmsOrange

@Composable
fun FichaDialog(
    record: RequestRecord?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = FmsOrange)
            ) {
                Text("Cerrar")
            }
        },
        text = {
            if (record == null) {
                Text("No hay expediente disponible.")
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Header #FF6600
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(FmsOrange)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "FMS AUTOMOTIVE SOLUTIONS",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Expediente / Ficha de Solicitud",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp
                                )
                            }
                        }

                        // Content details
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Folio:", fontWeight = FontWeight.Bold, color = FmsCharcoal)
                                Text(text = record.folio, color = FmsOrange, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Tipo:", fontWeight = FontWeight.Bold, color = FmsCharcoal)
                                Text(text = record.type, color = FmsCharcoal)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Fecha (CDMX):", fontWeight = FontWeight.Bold, color = FmsCharcoal)
                                Text(text = record.dateString, fontSize = 13.sp, color = FmsCharcoal)
                            }

                            Divider()

                            Text(text = "Datos del Cliente:", fontWeight = FontWeight.Bold, color = FmsCharcoal)
                            Text(text = "• Nombre: ${record.userName}", fontSize = 13.sp, color = FmsCharcoal)
                            Text(text = "• Teléfono: ${record.userPhone}", fontSize = 13.sp, color = FmsCharcoal)

                            Divider()

                            Text(text = "Vehículo:", fontWeight = FontWeight.Bold, color = FmsCharcoal)
                            Text(text = record.vehicleInfo, fontSize = 13.sp, color = FmsCharcoal)

                            Divider()

                            Text(text = "Detalles de la Solicitud:", fontWeight = FontWeight.Bold, color = FmsCharcoal)
                            Text(text = record.details, fontSize = 12.sp, color = FmsCharcoal)

                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "https://fms-automotive.app/orden/${record.folio}",
                                    fontSize = 11.sp,
                                    color = FmsOrange,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    )
}
