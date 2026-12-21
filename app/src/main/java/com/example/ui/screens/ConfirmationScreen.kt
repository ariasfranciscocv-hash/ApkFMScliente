package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RequestRecord
import com.example.ui.theme.FmsGreen
import com.example.ui.theme.FmsOrange
import kotlinx.coroutines.delay

@Composable
fun ConfirmationScreen(
    record: RequestRecord?,
    tallerWhatsApp: String,
    onAnimationFinished: () -> Unit
) {
    val context = LocalContext.current
    var isCheckingDone by remember { mutableStateOf(false) }

    // Infinite rotation for 3 full turns then stop or transition
    val infiniteTransition = rememberInfiniteTransition(label = "spinner")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1080f, // 3 full turns (3 * 360)
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    LaunchedEffect(Unit) {
        // Wait 3 seconds (duration of 3 spins)
        delay(3200)
        isCheckingDone = true
        delay(1000) // show checkmark

        // Launch WhatsApp
        record?.let { r ->
            val link = "https://fms-automotive.app/orden/${r.folio}"
            val message = "Hola FMS Automotive, nueva solicitud ${r.type}.\nFolio: ${r.folio}\nCliente: ${r.userName}\nTeléfono: ${r.userPhone}\nVehículo: ${r.vehicleInfo}\nDetalles:\n${r.details}\nEnlace expediente: $link"
            try {
                val url = "https://wa.me/$tallerWhatsApp?text=${Uri.encode(message)}"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            } catch (e: Exception) {
                // Ignore if browser intent fails
            }
        }

        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            if (!isCheckingDone) {
                // Circular spinner
                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(rotation),
                        color = FmsOrange,
                        strokeWidth = 6.dp
                    )
                    Text(
                        text = "FMS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Generando solicitud y expediente...",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Folio: ${record?.folio ?: "..."}",
                    fontSize = 16.sp,
                    color = FmsOrange,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                // Green checkmark
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(FmsGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(56.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "¡Solicitud Exitosa!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Folio: ${record?.folio}",
                    fontSize = 18.sp,
                    color = FmsOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
