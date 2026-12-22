package com.fms.automotive.data

import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para lectura en tiempo real y escritura de la colección exacta "cupones"
 * compatible con FMS Taller y FMS Cliente.
 */
class CuponesRepository {

    companion object {
        private const val TAG = "CuponesRepository"
    }

    /**
     * Escucha en tiempo real los cupones donde "activo" == true.
     * Maneja documentos antiguos con campos opcionales faltantes y evita cierres inesperados.
     */
    fun observeCuponesActivos(): Flow<Result<List<Cupon>>> = callbackFlow {
        var registration: ListenerRegistration? = null
        try {
            // Verifica que Firebase esté inicializado (requiere app/google-services.json válido)
            FirebaseApp.getInstance()
            val db = FirebaseFirestore.getInstance()
            registration = db.collection(Cupon.COLLECTION_CUPONES)
                .whereEqualTo(Cupon.FIELD_ACTIVO, true)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(
                            TAG,
                            "Error Firestore leyendo '${Cupon.COLLECTION_CUPONES}': " +
                                "${error.code} - ${error.message}",
                            error
                        )
                        trySend(Result.failure(error))
                        return@addSnapshotListener
                    }

                    val cupones = snapshot?.documents
                        ?.mapNotNull { doc ->
                            try {
                                Cupon.fromDocument(doc)
                            } catch (e: Exception) {
                                Log.w(TAG, "Documento de cupón omitido (${doc.id}): ${e.message}")
                                null
                            }
                        }
                        ?.sortedByDescending { it.fechaCreacion?.seconds ?: 0L }
                        ?: emptyList()

                    trySend(Result.success(cupones))
                }
        } catch (e: CancellationException) {
            registration?.remove()
            throw e
        } catch (e: Exception) {
            val code = (e as? FirebaseFirestoreException)?.code?.name ?: "UNAVAILABLE"
            Log.e(TAG, "No se pudo iniciar listener de '${Cupon.COLLECTION_CUPONES}': $code - ${e.message}", e)
            trySend(Result.failure(e))
        }

        awaitClose {
            registration?.remove()
        }
    }

    /**
     * Escritura de referencia con los campos exactos del ecosistema FMS (Taller / Cliente).
     * Devuelve mensaje de éxito o error con code y message.
     */
    suspend fun guardarCupon(cupon: Cupon): Result<String> {
        return try {
            val db = FirebaseFirestore.getInstance()
            val payload = cupon.toFirestoreMap()
            val docRef = if (cupon.id.isNotBlank()) {
                val ref = db.collection(Cupon.COLLECTION_CUPONES).document(cupon.id)
                ref.set(payload).await()
                ref
            } else {
                db.collection(Cupon.COLLECTION_CUPONES).add(payload).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            val detalle = "${e.code}: ${e.message}"
            Log.e(TAG, "Error Firestore al guardar cupón: $detalle", e)
            Result.failure(Exception(detalle, e))
        } catch (e: Exception) {
            val detalle = "ERROR: ${e.message ?: "Error desconocido"}"
            Log.e(TAG, "Error al guardar cupón: $detalle", e)
            Result.failure(Exception(detalle, e))
        } finally {
            // Bloque finally garantizado para evitar estados de carga infinitos en la UI.
        }
    }
}
