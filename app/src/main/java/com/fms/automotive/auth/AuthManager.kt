package com.fms.automotive.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.fms.automotive.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Administradores fijos del ecosistema FMS Automotive Solutions.
 */
object FmsAdminConfig {
    val FIXED_ADMIN_UIDS: Set<String> = setOf(
        "7aFXbgvVxbXXusy6vRWcnl1otSa2",
        "VWxKPykS4jQfQvgYxhnxy9n8ciu1"
    )

    val FIXED_ADMIN_EMAILS: Set<String> = setOf(
        "arias.francisco.cv@gmail.com",
        "aenriquezcampod@gmail.com"
    )

    fun isAdmin(user: FirebaseUser?): Boolean {
        if (user == null) return false
        if (user.uid in FIXED_ADMIN_UIDS) return true
        val email = user.email?.lowercase()?.trim()
        return user.isEmailVerified && email != null && email in FIXED_ADMIN_EMAILS
    }
}

private const val AUTH_TAG = "Auth"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

/**
 * Inicio de sesión silencioso con Credential Manager (una sola opción por request).
 */
fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

/**
 * Inicio de sesión interactivo con Google (GetSignInWithGoogleOption exclusivo).
 */
fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("No se pudo iniciar Google Sign-In sin un contexto de Activity.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Falta configuración de Google Sign-In: default_web_client_id no encontrado.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Tipo de credencial inesperado.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialException) {
            val detail = formatAuthException(e)
            Log.e(AUTH_TAG, "Google Sign-In GetCredentialException: $detail", e)
            onAuthError(detail)
        } catch (e: FirebaseAuthException) {
            val detail = formatAuthException(e)
            Log.e(AUTH_TAG, "Google Sign-In FirebaseAuthException: $detail", e)
            onAuthError(detail)
        } catch (e: Exception) {
            val detail = formatAuthException(e)
            Log.e(AUTH_TAG, "Google Sign-In failed: $detail", e)
            onAuthError(detail)
        }
    }
}

private fun formatAuthException(e: Exception): String {
    return "${e.javaClass.simpleName}: ${e.localizedMessage ?: e.message ?: "Sin detalle"}"
}

/**
 * Cierre de sesión completo: limpia estado de Credential Manager, preferencias de sesión
 * y Firebase Auth dentro de NonCancellable para evitar fugas o errores PERMISSION_DENIED.
 */
fun signOutFullSession(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    val appContext = context.applicationContext
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    appContext.getSharedPreferences("fms_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .clear()
                        .apply()
                } catch (e: Exception) {
                    Log.w(AUTH_TAG, "Failed to clear session prefs: ${e.message}")
                }
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
