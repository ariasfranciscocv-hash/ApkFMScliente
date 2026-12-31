package com.fms.automotive.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CarRepair
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TireRepair
import androidx.compose.ui.graphics.vector.ImageVector
import com.fms.automotive.data.Cupon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ServiceItem(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val estimatedTime: String,
    val icon: ImageVector,
    val highlights: List<String>
)

data class BranchItem(
    val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val schedule: String,
    val mapsQuery: String,
    val tags: List<String>
)

data class ClientVehicle(
    val id: String,
    val vehicleType: String = "",
    val brand: String,
    val model: String,
    val year: String,
    val plates: String,
    val color: String
)

data class SolicitudQuoteDraft(
    val folio: String,
    val clientName: String,
    val clientPhone: String,
    val vehicleInfo: String,
    val faultOrService: String,
    val tipo: String = "cotizacion",
    val category: String = "",
    val status: String = "pendiente",
    val existingDiagnosis: String = "",
    val existingQuoteAmount: String = "",
    val internalNotes: String = "",
    val photos: List<String> = emptyList()
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val isUnread: Boolean = true,
    val targetAction: NotificationAction = NotificationAction.NONE
)

enum class NotificationAction {
    NONE,
    GO_TO_SERVICES,
    GO_TO_APPOINTMENTS,
    GO_TO_HISTORY
}

enum class SecondaryDestination {
    NONE,
    VEHICLES,
    HISTORY,
    BRANCHES
}

object FmsCatalog {
    val SERVICES: List<ServiceItem> = listOf(
        ServiceItem(
            id = "hojalateria",
            title = "Hojalatería",
            category = "Carrocería",
            summary = "Enderezado estructural, reparación de abolladuras y ajuste de lámina con equipo profesional.",
            estimatedTime = "2 a 5 días",
            icon = Icons.Default.CarRepair,
            highlights = listOf(
                "Evaluación de daños estructurales",
                "Reparación de fascias, puertas y cofres",
                "Cuadratura y alineación de paneles"
            )
        ),
        ServiceItem(
            id = "pintura_general",
            title = "Pintura General",
            category = "Carrocería",
            summary = "Aplicación en cabina presurizada con igualación computarizada de color original de fábrica.",
            estimatedTime = "3 a 6 días",
            icon = Icons.Default.FormatPaint,
            highlights = listOf(
                "Igualación de tono con espectrofotómetro",
                "Horneado controlado en cabina",
                "Acabado transparente de alta durabilidad"
            )
        ),
        ServiceItem(
            id = "detallado",
            title = "Detallado",
            category = "Estética",
            summary = "Pulido de carrocería, corrección de brillo, limpieza profunda de interiores y protección cerámica.",
            estimatedTime = "1 a 2 días",
            icon = Icons.Default.AutoAwesome,
            highlights = listOf(
                "Descontaminado y pulido multipaso",
                "Higienización de vestiduras y consola",
                "Sellador protector UV"
            )
        ),
        ServiceItem(
            id = "frenos",
            title = "Frenos",
            category = "Mecánica",
            summary = "Revisión, rectificado o cambio de discos y balatas, purgado de líneas y diagnóstico ABS.",
            estimatedTime = "2 a 4 horas",
            icon = Icons.Default.Speed,
            highlights = listOf(
                "Inspección de balatas y espesor de discos",
                "Purga y renovación de líquido de frenos",
                "Prueba de frenado en ruta"
            )
        ),
        ServiceItem(
            id = "alineacion",
            title = "Alineación",
            category = "Mecánica",
            summary = "Alineación computarizada, balanceo electrónico y revisión preventiva de suspensión y llantas.",
            estimatedTime = "1 a 2 horas",
            icon = Icons.Default.TireRepair,
            highlights = listOf(
                "Ajuste de convergencia y camber",
                "Balanceo en 4 ruedas",
                "Revisión de rótulas y amortiguadores"
            )
        ),
        ServiceItem(
            id = "servicio_mayor",
            title = "Servicio Mayor",
            category = "Mecánica",
            summary = "Mantenimiento preventivo integral: aceite sintético, filtros, bujías y revisión multipunto.",
            estimatedTime = "3 a 5 horas",
            icon = Icons.Default.Build,
            highlights = listOf(
                "Cambio de aceite y filtros completos",
                "Revisión de 25 puntos de seguridad",
                "Escaneo preventivo OBD-II"
            )
        ),
        ServiceItem(
            id = "diagnostico",
            title = "Diagnóstico Computarizado",
            category = "Mecánica",
            summary = "Lectura avanzada de códigos de falla, sensores electrónicos y sistemas de motor o transmisión.",
            estimatedTime = "1 a 2 horas",
            icon = Icons.Default.DirectionsCar,
            highlights = listOf(
                "Escaneo completo de módulos",
                "Reporte técnico detallado",
                "Presupuesto sin sorpresas"
            )
        )
    )

    val FEATURED_SERVICE_TITLES: List<String> = listOf(
        "Hojalatería",
        "Pintura General",
        "Detallado",
        "Frenos",
        "Alineación"
    )

    val SERVICE_CATEGORIES: List<String> = listOf("Todos", "Carrocería", "Estética", "Mecánica")

    val BRANCHES: List<BranchItem> = listOf(
        BranchItem(
            id = "matriz_qro",
            name = "FMS Matriz Querétaro",
            address = "Av. Tecnológico 124, Centro Sur, Santiago de Querétaro, Qro.",
            phone = "+52 442 000 0000",
            schedule = "Lun - Vie: 08:30 - 19:00 | Sáb: 09:00 - 14:00",
            mapsQuery = "FMS Automotive Solutions Queretaro",
            tags = listOf("Hojalatería", "Pintura", "Mecánica", "Diagnóstico")
        ),
        BranchItem(
            id = "express_juriquilla",
            name = "FMS Express Norte",
            address = "Blvd. Universitario 450, Juriquilla, Santiago de Querétaro, Qro.",
            phone = "+52 442 000 0001",
            schedule = "Lun - Vie: 09:00 - 18:30 | Sáb: 09:00 - 14:00",
            mapsQuery = "FMS Automotive Juriquilla Queretaro",
            tags = listOf("Frenos", "Alineación", "Detallado", "Servicio Mayor")
        )
    )

    fun buildNotifications(cupones: List<Cupon>): List<NotificationItem> {
        val list = mutableListOf<NotificationItem>()
        cupones.take(3).forEachIndexed { index, cupon ->
            val codeText = if (cupon.codigo.isNotBlank()) " Código: ${cupon.codigo}." else ""
            list.add(
                NotificationItem(
                    id = "cupon_${cupon.id}_$index",
                    title = "Promoción activa: ${cupon.titulo}",
                    message = "${cupon.descuento.ifBlank { "Beneficio FMS" }}.$codeText",
                    timeLabel = cupon.fechaVencimiento.takeIf { it.isNotBlank() }?.let { "Vigente hasta $it" } ?: "Disponible ahora",
                    isUnread = true,
                    targetAction = NotificationAction.GO_TO_APPOINTMENTS
                )
            )
        }
        list.add(
            NotificationItem(
                id = "welcome_fms",
                title = "Bienvenido a FMS Automotive",
                message = "Agenda tu cita de mantenimiento, hojalatería o diagnóstico desde la app.",
                timeLabel = "Hoy",
                isUnread = cupones.isEmpty(),
                targetAction = NotificationAction.GO_TO_SERVICES
            )
        )
        list.add(
            NotificationItem(
                id = "history_tip",
                title = "Consulta tus solicitudes",
                message = "Revisa el estado de tus cotizaciones y citas registradas en la sección Historial.",
                timeLabel = "Recordatorio",
                isUnread = false,
                targetAction = NotificationAction.GO_TO_HISTORY
            )
        )
        return list
    }

    fun nowMexicoCityFormatted(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.forLanguageTag("es-MX")).apply {
            timeZone = TimeZone.getTimeZone("America/Mexico_City")
        }
        return sdf.format(Date())
    }
}
