package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuoteItem
import com.example.ui.theme.FmsCharcoal
import com.example.ui.theme.FmsOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteScreen(
    onBack: () -> Unit,
    onSubmitQuote: (List<QuoteItem>) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Hojalatería y Pintura, 1: Limpieza y Detallado
    val quoteItems = remember { mutableStateListOf<QuoteItem>() }

    // State for adding item
    val bodyParts = listOf("Cofre", "Defensa Delantera", "Defensa Trasera", "Puerta Piloto", "Puerta Copiloto", "Salpicadera Izq", "Salpicadera Der", "Techo", "Cajuela", "Otro")
    var selectedPart by remember { mutableStateOf(bodyParts[0]) }

    val levels = listOf("Leve", "Medio", "Fuerte", "Reemplazo")
    var selectedLevel by remember { mutableStateOf(levels[0]) }

    val detailingServices = listOf("Pulido y encerado", "Lavado de interiores", "Tratamiento cerámico", "Detallado de motor", "Lavado general y descontaminado")
    var selectedDetailing by remember { mutableStateOf(detailingServices[0]) }

    var itemNotes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cotizar Servicio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FmsOrange,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            if (quoteItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Button(
                        onClick = { onSubmitQuote(quoteItems.toList()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FmsOrange),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Enviar Cotización (${quoteItems.size} ítems)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = FmsOrange
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Hojalatería y Pintura", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Limpieza y Detallado", fontWeight = FontWeight.Bold) }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Add item card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (selectedTab == 0) "Agregar Pieza para Hojalatería y Pintura" else "Agregar Servicio de Detallado",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = FmsOrange
                        )

                        if (selectedTab == 0) {
                            Text("Pieza afectada", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            DropdownSelector(items = bodyParts, selectedItem = selectedPart, onItemSelected = { selectedPart = it })

                            Text("Nivel de daño / trabajo", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            DropdownSelector(items = levels, selectedItem = selectedLevel, onItemSelected = { selectedLevel = it })
                        } else {
                            Text("Servicio", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            DropdownSelector(items = detailingServices, selectedItem = selectedDetailing, onItemSelected = { selectedDetailing = it })
                        }

                        OutlinedTextField(
                            value = itemNotes,
                            onValueChange = { itemNotes = it },
                            label = { Text("Notas o detalles específicos (opcional)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Button(
                            onClick = {
                                val category = if (selectedTab == 0) "Hojalatería y Pintura" else "Limpieza y Detallado"
                                val partService = if (selectedTab == 0) selectedPart else selectedDetailing
                                val level = if (selectedTab == 0) selectedLevel else ""
                                quoteItems.add(QuoteItem(category, partService, level, itemNotes))
                                itemNotes = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = FmsCharcoal),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Agregar a la Solicitud")
                        }
                    }
                }

                Text(
                    text = "Ítems Agregados (${quoteItems.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (quoteItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Aún no has agregado piezas o servicios.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(quoteItems) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "[${item.category}] ${item.partOrService}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        if (item.level.isNotEmpty()) {
                                            Text(text = "Nivel: ${item.level}", fontSize = 13.sp, color = FmsOrange)
                                        }
                                        if (item.notes.isNotEmpty()) {
                                            Text(text = "Notas: ${item.notes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                        }
                                    }
                                    IconButton(onClick = { quoteItems.remove(item) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
