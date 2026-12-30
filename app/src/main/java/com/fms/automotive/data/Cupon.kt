package com.fms.automotive.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Modelo canónico compartido entre FMS Taller y FMS Cliente.
 *
 * Colección exacta en Firestore: "cupones"
 * Campos exactos:
 *  - activo (Boolean)
 *  - codigo (String)
 *  - descuento (String)
 *  - fechaCreacion (Timestamp)
 *  - imagenUrl (String)
 *  - titulo (String)
 *  - updatedAt (Timestamp)
 *  - userId (String)
 *  - fechaVencimiento (String o Timestamp, opcional por compatibilidad)
 */
@Keep
@IgnoreExtraProperties
data class Cupon(
    val id: String = "",
    val activo: Boolean = false,
    val codigo: String = "",
    val descuento: String = "",
    val fechaCreacion: Timestamp? = null,
    val imagenUrl: String = "",
    val titulo: String = "",
    val updatedAt: Timestamp? = null,
    val userId: String = "",
    val fechaVencimiento: String = ""
) {
    /**
     * Serializa únicamente los campos exactos del esquema compartido para escribir en Firestore.
     */
    fun toFirestoreMap(
        ownerUserId: String = userId,
        fechaVencimientoRaw: Any? = fechaVencimiento.takeIf { it.isNotBlank() }
    ): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            FIELD_ACTIVO to activo,
            FIELD_CODIGO to codigo.trim().uppercase(Locale.ROOT),
            FIELD_DESCUENTO to descuento.trim(),
            FIELD_FECHA_CREACION to FieldValue.serverTimestamp(),
            FIELD_IMAGEN_URL to imagenUrl.trim(),
            FIELD_TITULO to titulo.trim(),
            FIELD_UPDATED_AT to FieldValue.serverTimestamp()
        )
        if (ownerUserId.isNotBlank()) {
            map[FIELD_USER_ID] = ownerUserId.trim()
        }
        if (fechaVencimientoRaw != null) {
            map[FIELD_FECHA_VENCIMIENTO] = fechaVencimientoRaw
        }
        return map
    }

    companion object {
        const val COLLECTION_CUPONES = "cupones"

        const val FIELD_ACTIVO = "activo"
        const val FIELD_CODIGO = "codigo"
        const val FIELD_DESCUENTO = "descuento"
        const val FIELD_FECHA_CREACION = "fechaCreacion"
        const val FIELD_IMAGEN_URL = "imagenUrl"
        const val FIELD_TITULO = "titulo"
        const val FIELD_UPDATED_AT = "updatedAt"
        const val FIELD_USER_ID = "userId"
        const val FIELD_FECHA_VENCIMIENTO = "fechaVencimiento"

        private val MEXICO_CITY_TZ: TimeZone = TimeZone.getTimeZone("America/Mexico_City")

        private fun formatTimestampMx(timestamp: Timestamp): String {
            return try {
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-MX")).apply {
                    timeZone = MEXICO_CITY_TZ
                }
                sdf.format(timestamp.toDate()).replace(".", "")
            } catch (_: Exception) {
                ""
            }
        }

        /**
         * Deserialización segura para documentos creados desde FMS Taller y FMS Cliente.
         */
        fun fromDocument(doc: DocumentSnapshot): Cupon {
            val activo = try {
                doc.getBoolean(FIELD_ACTIVO) ?: (doc.get(FIELD_ACTIVO) as? Boolean) ?: false
            } catch (_: Exception) {
                false
            }
            val codigo = (doc.get(FIELD_CODIGO) as? String)?.trim().orEmpty()
            val descuento = (doc.get(FIELD_DESCUENTO) as? String)?.trim().orEmpty()
            val imagenUrl = (doc.get(FIELD_IMAGEN_URL) as? String)?.trim().orEmpty()
            val titulo = (doc.get(FIELD_TITULO) as? String)?.trim().orEmpty()
            val userId = (doc.get(FIELD_USER_ID) as? String)?.trim().orEmpty()

            val fechaCreacion = try {
                doc.getTimestamp(FIELD_FECHA_CREACION, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } catch (_: Exception) {
                null
            }

            val updatedAt = try {
                doc.getTimestamp(FIELD_UPDATED_AT, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } catch (_: Exception) {
                null
            }

            val fechaVencimiento = when (val rawVencimiento = doc.get(FIELD_FECHA_VENCIMIENTO)) {
                is Timestamp -> formatTimestampMx(rawVencimiento)
                is String -> rawVencimiento.trim()
                else -> ""
            }

            return Cupon(
                id = doc.id,
                activo = activo,
                codigo = codigo,
                descuento = descuento,
                fechaCreacion = fechaCreacion,
                imagenUrl = imagenUrl,
                titulo = titulo.ifBlank { "Promoción FMS" },
                updatedAt = updatedAt,
                userId = userId,
                fechaVencimiento = fechaVencimiento
            )
        }

        /**
         * Datos locales de respaldo para vista previa sin configuración Firebase.
         */
        fun defaultMockCupones(): List<Cupon> = listOf(
            Cupon(
                id = "mock_fms15",
                titulo = "15% en Servicio Mayor",
                descuento = "15%",
                codigo = "FMS15",
                imagenUrl = "",
                activo = true,
                fechaVencimiento = "31 dic 2026"
            ),
            Cupon(
                id = "mock_freealin",
                titulo = "Alineación y Balanceo Gratis",
                descuento = "100%",
                codigo = "FREEALIN",
                imagenUrl = "",
                activo = true,
                fechaVencimiento = "31 dic 2026"
            ),
            Cupon(
                id = "mock_diag50",
                titulo = "Diagnóstico Computarizado 50%",
                descuento = "50%",
                codigo = "DIAG50",
                imagenUrl = "",
                activo = true,
                fechaVencimiento = "31 dic 2026"
            )
        )
    }
}
