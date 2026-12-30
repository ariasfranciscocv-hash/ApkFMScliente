package com.fms.automotive.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.fms.automotive.R
import com.fms.automotive.auth.signOutFullSession
import com.fms.automotive.data.OperationType
import com.fms.automotive.data.handleFirestoreError
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val PHONE_10_DIGITS_REGEX = Regex("^[0-9]{10}$")

data class UserProfileData(
    val uid: String,
    val nombre: String,
    val telefono: String,
    val email: String = ""
)

private sealed interface ProfileGateState {
    data object Loading : ProfileGateState
    data class Complete(val profile: UserProfileData) : ProfileGateState
    data class Incomplete(
        val initialName: String,
        val initialPhone: String,
        val hasExistingDoc: Boolean
    ) : ProfileGateState
    data class Error(val message: String) : ProfileGateState
}

@Composable
fun UserProfileGate(
    currentUser: FirebaseUser,
    content: @Composable (UserProfileData) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var state by remember(currentUser.uid) { mutableStateOf<ProfileGateState>(ProfileGateState.Loading) }
    var retryKey by remember(currentUser.uid) { mutableIntStateOf(0) }

    LaunchedEffect(currentUser.uid, retryKey) {
        state = ProfileGateState.Loading
        try {
            val db = FirebaseFirestore.getInstance(
                context.applicationContext.getString(R.string.firestore_database_id)
            )
            val snapshot = db.collection("users")
                .document(currentUser.uid)
                .get()
                .await()

            if (snapshot.exists()) {
                val nombre = snapshot.getString("nombre")?.trim().orEmpty()
                val telefono = snapshot.getString("telefono")?.filter { it.isDigit() }.orEmpty()
                val email = snapshot.getString("email")?.trim()
                    .takeUnless { it.isNullOrBlank() }
                    ?: currentUser.email.orEmpty()

                if (nombre.isNotBlank() && PHONE_10_DIGITS_REGEX.matches(telefono)) {
                    state = ProfileGateState.Complete(
                        UserProfileData(
                            uid = currentUser.uid,
                            nombre = nombre,
                            telefono = telefono,
                            email = email
                        )
                    )
                } else {
                    state = ProfileGateState.Incomplete(
                        initialName = nombre.ifBlank { currentUser.displayName.orEmpty().trim() },
                        initialPhone = telefono.take(10),
                        hasExistingDoc = true
                    )
                }
            } else {
                state = ProfileGateState.Incomplete(
                    initialName = currentUser.displayName.orEmpty().trim(),
                    initialPhone = "",
                    hasExistingDoc = false
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/${currentUser.uid}")
            state = ProfileGateState.Error(
                e.localizedMessage ?: "No se pudo verificar tu perfil. Intenta de nuevo."
            )
        }
    }

    when (val current = state) {
        is ProfileGateState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = Color(0xFFFF6B00))
                    Text(
                        text = "Verificando tu perfil...",
                        fontSize = 14.sp,
                        color = Color(0xFF757575)
                    )
                }
            }
        }

        is ProfileGateState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "No pudimos cargar tu perfil",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = current.message,
                        fontSize = 13.sp,
                        color = Color(0xFF757575),
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { retryKey++ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("retry_profile_check_button")
                    ) {
                        Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = {
                            signOutFullSession(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("profile_error_sign_out_button")
                    ) {
                        Text("Cerrar sesión", color = Color(0xFF757575))
                    }
                }
            }
        }

        is ProfileGateState.Incomplete -> {
            CompleteProfileScreen(
                currentUser = currentUser,
                initialName = current.initialName,
                initialPhone = current.initialPhone,
                hasExistingDoc = current.hasExistingDoc,
                onProfileSaved = { savedProfile ->
                    state = ProfileGateState.Complete(savedProfile)
                },
                onSignOut = {
                    signOutFullSession(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }
            )
        }

        is ProfileGateState.Complete -> {
            content(current.profile)
        }
    }
}

@Composable
private fun CompleteProfileScreen(
    currentUser: FirebaseUser,
    initialName: String,
    initialPhone: String,
    hasExistingDoc: Boolean,
    onProfileSaved: (UserProfileData) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nombre by remember(initialName) { mutableStateOf(initialName) }
    var telefono by remember(initialPhone) { mutableStateOf(initialPhone) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "FMS",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                color = Color(0xFFFF6B00)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Completa tu perfil",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Para continuar, confirma tu nombre y agrega tu número telefónico de 10 dígitos.",
                fontSize = 14.sp,
                color = Color(0xFF757575),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9FB)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            if (it.length <= 120) {
                                nombre = it
                                errorMessage = null
                            }
                        },
                        label = { Text("Nombre completo *") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color(0xFFFF6B00)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complete_profile_name_input")
                    )

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(10)
                            telefono = digits
                            errorMessage = null
                        },
                        label = { Text("Teléfono (10 dígitos) *") },
                        placeholder = { Text("Ej. 4421234567") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = Color(0xFFFF6B00)
                            )
                        },
                        supportingText = {
                            Text("${telefono.length}/10 dígitos")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complete_profile_phone_input")
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage.orEmpty(),
                            fontSize = 13.sp,
                            color = Color(0xFF9E3800)
                        )
                    }

                    Button(
                        onClick = {
                            val cleanName = nombre.trim()
                            val cleanPhone = telefono.filter { it.isDigit() }
                            if (cleanName.isBlank()) {
                                errorMessage = "Ingresa tu nombre completo."
                                return@Button
                            }
                            if (!PHONE_10_DIGITS_REGEX.matches(cleanPhone)) {
                                errorMessage = "Ingresa un teléfono válido de exactamente 10 dígitos."
                                return@Button
                            }

                            errorMessage = null
                            isSaving = true
                            val userEmail = currentUser.email?.trim().orEmpty()

                            scope.launch {
                                try {
                                    val db = FirebaseFirestore.getInstance(
                                        context.applicationContext.getString(R.string.firestore_database_id)
                                    )
                                    val userRef = db.collection("users").document(currentUser.uid)

                                    if (hasExistingDoc) {
                                        val updates = mutableMapOf<String, Any>(
                                            "nombre" to cleanName,
                                            "telefono" to cleanPhone,
                                            "updatedAt" to FieldValue.serverTimestamp()
                                        )
                                        if (userEmail.isNotBlank()) {
                                            updates["email"] = userEmail
                                        }
                                        userRef.update(updates).await()
                                    } else {
                                        val payload = mutableMapOf<String, Any>(
                                            "uid" to currentUser.uid,
                                            "nombre" to cleanName,
                                            "telefono" to cleanPhone,
                                            "createdAt" to FieldValue.serverTimestamp(),
                                            "updatedAt" to FieldValue.serverTimestamp()
                                        )
                                        if (userEmail.isNotBlank()) {
                                            payload["email"] = userEmail
                                        }
                                        userRef.set(payload).await()
                                    }

                                    onProfileSaved(
                                        UserProfileData(
                                            uid = currentUser.uid,
                                            nombre = cleanName,
                                            telefono = cleanPhone,
                                            email = userEmail
                                        )
                                    )
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    val op = if (hasExistingDoc) OperationType.UPDATE else OperationType.CREATE
                                    handleFirestoreError(e, op, "users/${currentUser.uid}")
                                    errorMessage = e.localizedMessage
                                        ?: "No se pudo guardar tu perfil. Intenta de nuevo."
                                } finally {
                                    isSaving = false
                                }
                            }
                        },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("complete_profile_save_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = "Guardar y continuar",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onSignOut,
                enabled = !isSaving,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("complete_profile_sign_out_button")
            ) {
                Text(
                    text = "Usar otra cuenta",
                    color = Color(0xFF757575),
                    fontSize = 14.sp
                )
            }
        }
    }
}
