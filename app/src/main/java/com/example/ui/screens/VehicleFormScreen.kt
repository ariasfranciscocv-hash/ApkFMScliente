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
import com.example.data.Vehicle
import com.example.data.VehicleDatabase
import com.example.ui.theme.FmsOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleFormScreen(
    onBack: () -> Unit,
    onVehicleCreated: (Vehicle) -> Unit
) {
    val db = VehicleDatabase.vehicleDbMap
    val types = db.keys.toList()
    var selectedType by remember { mutableStateOf(types.firstOrNull() ?: "") }

    val brands = remember(selectedType) {
        val typeMap = db[selectedType]
        typeMap?.keys?.toList() ?: emptyList()
    }
    var selectedBrand by remember { mutableStateOf(brands.firstOrNull() ?: "") }

    LaunchedEffect(brands) {
        if (brands.isNotEmpty() && !brands.contains(selectedBrand)) {
            selectedBrand = brands.first()
        }
    }

    val modelFuels = remember(selectedType, selectedBrand) {
        val typeMap = db[selectedType]
        typeMap?.get(selectedBrand) ?: emptyList()
    }
    var selectedModelFuel by remember { mutableStateOf(modelFuels.firstOrNull() ?: "") }

    LaunchedEffect(modelFuels) {
        if (modelFuels.isNotEmpty() && !modelFuels.contains(selectedModelFuel)) {
            selectedModelFuel = modelFuels.first()
        }
    }

    var customBrand by remember { mutableStateOf("") }
    var customModelFuel by remember { mutableStateOf("") }

    val years = (2027 downTo 1995).map { it.toString() }
    var selectedYear by remember { mutableStateOf(years[0]) }

    val colors = listOf("Blanco", "Negro", "Gris", "Plata", "Rojo", "Azul", "Otro")
    var selectedColor by remember { mutableStateOf(colors[0]) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Nuevo Vehículo", fontWeight = FontWeight.Bold) },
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
                text = "Selecciona las características de tu vehículo (sin placas):",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            // Tipo
            Text("Tipo de Vehículo", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            DropdownSelector(
                items = types,
                selectedItem = selectedType,
                onItemSelected = { selectedType = it }
            )

            // Marca
            Text("Marca", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            DropdownSelector(
                items = brands,
                selectedItem = selectedBrand,
                onItemSelected = { selectedBrand = it }
            )

            if (selectedBrand == "Otro") {
                OutlinedTextField(
                    value = customBrand,
                    onValueChange = { customBrand = it },
                    label = { Text("Especifica la marca (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )
            }

            // Modelo y Variante / Combustible
            Text("Modelo, Variante y Combustible", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            DropdownSelector(
                items = modelFuels,
                selectedItem = selectedModelFuel,
                onItemSelected = { selectedModelFuel = it }
            )

            if (selectedModelFuel.contains("Especificar") || selectedModelFuel == "Otro") {
                OutlinedTextField(
                    value = customModelFuel,
                    onValueChange = { customModelFuel = it },
                    label = { Text("Especifica modelo, versión, combustible y transmisión (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )
            }

            // Año
            Text("Año", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            DropdownSelector(
                items = years,
                selectedItem = selectedYear,
                onItemSelected = { selectedYear = it }
            )

            // Color
            Text("Color", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            DropdownSelector(
                items = colors,
                selectedItem = selectedColor,
                onItemSelected = { selectedColor = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val finalBrand = if (selectedBrand == "Otro") {
                        customBrand.ifBlank { selectedBrand }
                    } else {
                        selectedBrand
                    }
                    val finalModelFuel = if (selectedModelFuel.contains("Especificar") || selectedModelFuel == "Otro") {
                        customModelFuel.ifBlank { selectedModelFuel }
                    } else {
                        selectedModelFuel
                    }
                    val newVehicle = Vehicle(
                        type = selectedType,
                        brand = finalBrand,
                        modelAndFuel = finalModelFuel,
                        year = selectedYear,
                        color = selectedColor
                    )
                    onVehicleCreated(newVehicle)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FmsOrange),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Guardar y Usar Vehículo", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    items: List<String>,
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedItem,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        onItemSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
