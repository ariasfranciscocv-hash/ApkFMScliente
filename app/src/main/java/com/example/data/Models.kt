package com.example.data

data class UserProfile(
    val name: String = "",
    val phone: String = ""
)

data class Vehicle(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: String = "", // Auto/Sedán, SUV, Pickup/Comercial, Moto
    val brand: String = "",
    val modelAndFuel: String = "", // e.g. "NP300 Frontier (Gasolina)"
    val year: String = "",
    val color: String = ""
)

data class QuoteItem(
    val category: String, // "Hojalatería y Pintura" or "Limpieza y Detallado"
    val partOrService: String, // e.g. "Cofre" or "Pulido y encerado"
    val level: String = "", // Leve, Medio, Fuerte, Reemplazo (for Hojalatería)
    val notes: String = "",
    val photoUris: List<String> = emptyList()
)

data class DiagnosisRequest(
    val affectedSystem: String, // Motor, Frenos, Suspensión, Transmisión, Eléctrico, A/C, Testigos, Ruidos, Otro
    val whenOccurs: String, // En frío, Al acelerar, Al frenar, En ralentí, Al girar, Todo el tiempo, Otro
    val description: String,
    val photoUris: List<String> = emptyList()
)

data class RequestRecord(
    val folio: String,
    val type: String, // "COTIZACION" or "DIAGNOSTICO"
    val userName: String,
    val userPhone: String,
    val vehicleInfo: String,
    val details: String,
    val timestamp: Long,
    val dateString: String
)
