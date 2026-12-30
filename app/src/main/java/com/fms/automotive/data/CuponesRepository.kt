package com.fms.automotive.data

import android.content.Context
import android.util.Log
import com.fms.automotive.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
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
class CuponesRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        private const val TAG = "CuponesRepository"
    }

    /**
     * Escucha en tiempo real los cupones donde "activo" == true.
     * Maneja documentos antiguos con campos opcionales faltantes y evita cierres inesperados.
     */
    fun observeCuponesActivos(): Flow<Result<List<Cupon>>> = callbackFlow {
        var registration: ListenerRegistration? = null
        val path = Cupon.COLLECTION_CUPONES
        try {
            val uid = Firebase.auth.currentUser?.uid
            if (uid.isNullOrBlank()) {
                trySend(Result.failure(IllegalStateException("Debes iniciar sesión para consultar cupones.")))
                awaitClose { registration?.remove() }
                return@callbackFlow
            }

            registration = db.collection(Cupon.COLLECTION_CUPONES)
                .whereEqualTo(Cupon.FIELD_ACTIVO, true)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        if (Firebase.auth.currentUser?.uid == uid) {
                            handleFirestoreError(error, OperationType.LIST, path)
                        }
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
                        ?.filter { it.activo }
                        ?.sortedByDescending {
                            it.updatedAt?.seconds ?: it.fechaCreacion?.seconds ?: 0L
                        }
                        ?: emptyList()

                    trySend(Result.success(cupones))
                }
        } catch (e: CancellationException) {
            registration?.remove()
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            trySend(Result.failure(e))
        }

        awaitClose {
            registration?.remove()
        }
    }

    /**
     * Escritura de referencia con los campos exactos del ecosistema FMS (Taller / Cliente).
     * Devuelve id del documento creado/actualizado o error con code y message.
     */
    suspend fun guardarCupon(cupon: Cupon): Result<String> {
        val docPath = if (cupon.id.isNotBlank()) {
            "${Cupon.COLLECTION_CUPONES}/${cupon.id}"
        } else {
            Cupon.COLLECTION_CUPONES
        }
        return try {
            val uid = Firebase.auth.currentUser?.uid
                ?: return Result.failure(IllegalStateException("Debes iniciar sesión para guardar cupones."))
            if (uid.isBlank()) {
                return Result.failure(IllegalStateException("Sesión inválida."))
            }

            val payload = cupon.toFirestoreMap(ownerUserId = cupon.userId.ifBlank { uid })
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
            handleFirestoreError(e, OperationType.WRITE, docPath)
            val detalle = "${e.code}: ${e.message}"
            Result.failure(Exception(detalle, e))
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            val detalle = "ERROR: ${e.message ?: "Error desconocido"}"
            Result.failure(Exception(detalle, e))
        } finally {
            // Bloque finally garantizado para evitar estados de carga infinitos en la UI.
        }
    }
}
