package com.fms.automotive.data

import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Instancia única y nombrada de Cloud Firestore compartida entre
 * FMS Cliente, FMS Taller y la app Web.
 */
object FmsFirestore {
    const val DATABASE_ID = "ai-studio-android-fmsautom-86eb8938-4948-48d2-a15b-5869be4c0e62"

    fun getDb(): FirebaseFirestore {
        return FirebaseFirestore.getInstance(FirebaseApp.getInstance(), DATABASE_ID)
    }
}
