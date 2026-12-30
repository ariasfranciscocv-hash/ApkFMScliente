package com.fms.automotive

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.fms.automotive.auth.FmsAdminConfig
import com.fms.automotive.auth.authStateFlow
import com.fms.automotive.auth.signOutFullSession
import com.fms.automotive.data.Cupon
import com.fms.automotive.data.CuponesRepository
import com.fms.automotive.ui.AppointmentsScreen
import com.fms.automotive.ui.AuthScreen
import com.fms.automotive.ui.BranchesScreen
import com.fms.automotive.ui.FmsCatalog
import com.fms.automotive.ui.HistoryScreen
import com.fms.automotive.ui.NotificationAction
import com.fms.automotive.ui.NotificationsBottomSheet
import com.fms.automotive.ui.SecondaryDestination
import com.fms.automotive.ui.ServicesScreen
import com.fms.automotive.ui.UserProfileData
import com.fms.automotive.ui.UserProfileGate
import com.fms.automotive.ui.VehiclesScreen
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                val app = FirebaseApp.initializeApp(this)
                if (app == null) {
                    Log.w("MainActivity", "FirebaseApp.initializeApp devolvió null (falta app/google-services.json).")
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error inicializando FirebaseApp: ${e.message}", e)
        }
        enableEdgeToEdge()
        setContent {
            FmsAppRoot(
                onOpenWorkshopBandeja = {
                    // Open legacy XML Bandeja activity or intent if needed
                },
                onOpenWhatsAppConfig = {
                    startActivity(Intent(this, ConfigWhatsAppActivity::class.java))
                }
            )
        }
    }
}

@Composable
fun FmsAppRoot(
    onOpenWorkshopBandeja: () -> Unit,
    onOpenWhatsAppConfig: () -> Unit
) {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            UserProfileGate(currentUser = user) { userProfile ->
                FmsClientApp(
                    currentUser = user,
                    userProfile = userProfile,
                    onOpenWorkshopBandeja = onOpenWorkshopBandeja,
                    onOpenWhatsAppConfig = onOpenWhatsAppConfig
                )
            }
        }
    }
}

@Composable
fun FmsClientApp(
    currentUser: FirebaseUser,
    userProfile: UserProfileData,
    onOpenWorkshopBandeja: () -> Unit,
    onOpenWhatsAppConfig: () -> Unit
) {
    val isAdmin = remember(currentUser.uid, currentUser.email, currentUser.isEmailVerified) {
        FmsAdminConfig.isAdmin(currentUser)
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var secondaryDestination by remember { mutableStateOf(SecondaryDestination.NONE) }
    var selectedServiceTitle by remember { mutableStateOf<String?>(null) }
    var prefilledAppointmentService by remember { mutableStateOf<String?>(null) }
    var prefilledAppointmentVehicle by remember { mutableStateOf<String?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var notificationsRead by remember { mutableStateOf(false) }
    var liveCupones by remember { mutableStateOf<List<Cupon>>(emptyList()) }

    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = Color(0xFFFF6B00),
        selectedTextColor = Color(0xFFFF6B00),
        unselectedIconColor = Color(0xFF757575),
        unselectedTextColor = Color(0xFF757575),
        indicatorColor = Color(0xFFFF6B00).copy(alpha = 0.1f)
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") },
                    selected = secondaryDestination == SecondaryDestination.NONE && selectedTab == 0,
                    onClick = {
                        secondaryDestination = SecondaryDestination.NONE
                        selectedTab = 0
                    },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_home")
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Build, contentDescription = "Servicios") },
                    label = { Text("Servicios") },
                    selected = secondaryDestination == SecondaryDestination.NONE && selectedTab == 1,
                    onClick = {
                        secondaryDestination = SecondaryDestination.NONE
                        selectedTab = 1
                    },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_services")
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Citas") },
                    label = { Text("Citas") },
                    selected = secondaryDestination == SecondaryDestination.NONE && selectedTab == 2,
                    onClick = {
                        secondaryDestination = SecondaryDestination.NONE
                        selectedTab = 2
                    },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_appointments")
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil") },
                    selected = secondaryDestination == SecondaryDestination.NONE && selectedTab == 3,
                    onClick = {
                        secondaryDestination = SecondaryDestination.NONE
                        selectedTab = 3
                    },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (secondaryDestination) {
                SecondaryDestination.VEHICLES -> VehiclesScreen(
                    currentUserId = currentUser.uid,
                    onBack = { secondaryDestination = SecondaryDestination.NONE },
                    onBookForVehicle = { vehicleText ->
                        prefilledAppointmentVehicle = vehicleText.trim()
                        secondaryDestination = SecondaryDestination.NONE
                        selectedTab = 2
                    }
                )

                SecondaryDestination.HISTORY -> HistoryScreen(
                    currentUserId = currentUser.uid,
                    isAdmin = isAdmin,
                    onBack = { secondaryDestination = SecondaryDestination.NONE },
                    onScheduleNew = {
                        secondaryDestination = SecondaryDestination.NONE
                        selectedTab = 2
                    }
                )

                SecondaryDestination.BRANCHES -> BranchesScreen(
                    onBack = { secondaryDestination = SecondaryDestination.NONE }
                )

                SecondaryDestination.NONE -> when (selectedTab) {
                    0 -> HomeScreen(
                        currentUserId = currentUser.uid,
                        hasUnreadNotifications = !notificationsRead,
                        onCuponesUpdated = { liveCupones = it },
                        onOpenNotifications = {
                            notificationsRead = true
                            showNotificationsSheet = true
                        },
                        onScheduleAppointment = {
                            secondaryDestination = SecondaryDestination.NONE
                            selectedTab = 2
                        },
                        onOpenVehicles = {
                            secondaryDestination = SecondaryDestination.VEHICLES
                        },
                        onOpenHistory = {
                            secondaryDestination = SecondaryDestination.HISTORY
                        },
                        onOpenBranches = {
                            secondaryDestination = SecondaryDestination.BRANCHES
                        },
                        onOpenService = { serviceTitle ->
                            selectedServiceTitle = serviceTitle
                            secondaryDestination = SecondaryDestination.NONE
                            selectedTab = 1
                        },
                        onUseCupon = { cupon ->
                            prefilledAppointmentService = cupon.titulo.ifBlank { null }
                            secondaryDestination = SecondaryDestination.NONE
                            selectedTab = 2
                        }
                    )

                    1 -> ServicesScreen(
                        initialServiceTitle = selectedServiceTitle,
                        onConsumeInitialService = { selectedServiceTitle = null },
                        onBookService = { serviceTitle ->
                            prefilledAppointmentService = serviceTitle
                            selectedTab = 2
                        }
                    )

                    2 -> AppointmentsScreen(
                        currentUser = currentUser,
                        initialService = prefilledAppointmentService,
                        initialClientName = userProfile.nombre,
                        initialClientPhone = userProfile.telefono,
                        initialVehicle = prefilledAppointmentVehicle,
                        onConsumeInitialService = { prefilledAppointmentService = null },
                        onConsumeInitialVehicle = { prefilledAppointmentVehicle = null },
                        onOpenHistory = {
                            secondaryDestination = SecondaryDestination.HISTORY
                        }
                    )

                    3 -> ProfileScreen(
                        currentUser = currentUser,
                        userProfile = userProfile,
                        onOpenWhatsAppConfig = onOpenWhatsAppConfig
                    )
                }
            }
        }
    }

    if (showNotificationsSheet) {
        val notifications = remember(liveCupones, notificationsRead) {
            FmsCatalog.buildNotifications(liveCupones).map { item ->
                if (notificationsRead) item.copy(isUnread = false) else item
            }
        }
        NotificationsBottomSheet(
            notifications = notifications,
            onDismiss = { showNotificationsSheet = false },
            onActionClick = { action ->
                when (action) {
                    NotificationAction.GO_TO_SERVICES -> {
                        secondaryDestination = SecondaryDestination.NONE
                        selectedTab = 1
                    }
                    NotificationAction.GO_TO_APPOINTMENTS -> {
                        secondaryDestination = SecondaryDestination.NONE
                        selectedTab = 2
                    }
                    NotificationAction.GO_TO_HISTORY -> {
                        secondaryDestination = SecondaryDestination.HISTORY
                    }
                    NotificationAction.NONE -> Unit
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    currentUserId: String,
    hasUnreadNotifications: Boolean,
    onCuponesUpdated: (List<Cupon>) -> Unit,
    onOpenNotifications: () -> Unit,
    onScheduleAppointment: () -> Unit,
    onOpenVehicles: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBranches: () -> Unit,
    onOpenService: (String) -> Unit,
    onUseCupon: (Cupon) -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context, currentUserId) {
        CuponesRepository(context.applicationContext)
    }
    var cupones by remember { mutableStateOf<List<Cupon>>(emptyList()) }
    var isLoadingCupones by remember { mutableStateOf(true) }
    var cuponesError by remember { mutableStateOf<String?>(null) }
    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(currentUserId, retryKey) {
        isLoadingCupones = true
        cuponesError = null
        try {
            repository.observeCuponesActivos().collect { result ->
                isLoadingCupones = false
                result.onSuccess { liveCupones ->
                    cuponesError = null
                    cupones = liveCupones
                    onCuponesUpdated(liveCupones)
                }.onFailure { error ->
                    val detail = when (error) {
                        is FirebaseFirestoreException -> {
                            if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                                "Sin permisos para leer los cupones activos (PERMISSION_DENIED). Verifica las reglas de Firestore y tu sesión."
                            } else {
                                "${error.code}: ${error.message}"
                            }
                        }
                        else -> error.message ?: "Error al conectar con Firestore"
                    }
                    cuponesError = detail
                    cupones = emptyList()
                    onCuponesUpdated(emptyList())
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            cuponesError = e.message ?: "Error inesperado al cargar cupones"
            cupones = emptyList()
            onCuponesUpdated(emptyList())
        } finally {
            isLoadingCupones = false
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        // 2. Encabezado (Header superior compacto)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Hola,",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = "bienvenido",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "FMS",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFFFF6B00)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFF5F5F7), CircleShape)
                            .testTag("notifications_bell_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notificaciones",
                            tint = Color(0xFF1A1A1A)
                        )
                    }
                    if (hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(8.dp)
                                .background(Color(0xFFFF6B00), CircleShape)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Carrusel de promociones en tiempo real desde Firestore ("cupones", activo == true)
        if (isLoadingCupones) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1A1A1A)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFF6B00))
            }
        } else if (cuponesError != null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "No se pudieron cargar los cupones",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = cuponesError.orEmpty(),
                        fontSize = 12.sp,
                        color = Color(0xFFE0E0E0),
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Button(
                        onClick = { retryKey++ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Reintentar", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        } else if (cupones.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF222222), Color(0xFF111111))
                        )
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No hay cupones activos por ahora",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Cuando FMS Taller active nuevas promociones aparecerán aquí automáticamente.",
                        fontSize = 12.sp,
                        color = Color(0xFFE0E0E0),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { cupones.size })

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                pageSpacing = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) { page ->
                val cupon = cupones[page]
                CuponPromoCard(cupon = cupon, onClick = { onUseCupon(cupon) })
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Indicador dinámico de puntos acorde a la cantidad de cupones activos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(cupones.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .width(if (isSelected) 24.dp else 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) Color(0xFFFF6B00) else Color(0xFFE0E0E0))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Cuadrícula de accesos rápidos (2x2)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAccessCard(
                    title = "Agendar cita",
                    icon = Icons.Default.CalendarMonth,
                    onClick = onScheduleAppointment,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_action_schedule")
                )
                QuickAccessCard(
                    title = "Mis vehículos",
                    icon = Icons.Default.DirectionsCar,
                    onClick = onOpenVehicles,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_action_vehicles")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAccessCard(
                    title = "Historial",
                    icon = Icons.Default.History,
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_action_history")
                )
                QuickAccessCard(
                    title = "Sucursales",
                    icon = Icons.Default.LocationOn,
                    onClick = onOpenBranches,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_action_branches")
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 5. Sección inferior: Servicios destacados
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Servicios destacados",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(FmsCatalog.FEATURED_SERVICE_TITLES) { service ->
                    Card(
                        onClick = { onOpenService(service) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9FB)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .width(130.dp)
                            .height(100.dp)
                            .testTag("featured_service_$service")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFFF6B00).copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = service,
                                    tint = Color(0xFFFF6B00),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = service,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A1A1A)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CuponPromoCard(
    cupon: Cupon,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF222222), Color(0xFF111111))
                )
            )
            .clickable(onClick = onClick)
    ) {
        if (cupon.imagenUrl.isNotBlank()) {
            AsyncImage(
                model = cupon.imagenUrl,
                contentDescription = cupon.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Degradado oscuro encima para mantener legible el texto del cupón
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = cupon.titulo.ifBlank { "Promoción FMS" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (cupon.descuento.isNotBlank()) {
                    Text(
                        text = cupon.descuento,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFF6B00)
                    )
                }
            }

            // Etiqueta blanca tipo boleto/cinta inferior interna
            if (cupon.codigo.isNotBlank() || cupon.fechaVencimiento.isNotBlank()) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                if (cupon.codigo.isNotBlank()) {
                                    append("CUPÓN: ")
                                    withStyle(
                                        style = SpanStyle(
                                            color = Color(0xFFFF6B00),
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append(cupon.codigo)
                                    }
                                }
                                if (cupon.fechaVencimiento.isNotBlank()) {
                                    if (cupon.codigo.isNotBlank()) append(" | ")
                                    append("Válido hasta ${cupon.fechaVencimiento}")
                                }
                            },
                            fontSize = 12.sp,
                            color = Color(0xFF1A1A1A),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAccessCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.height(72.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFF5F5F7), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF1A1A1A),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
        }
    }
}

@Composable
fun ProfileScreen(
    currentUser: FirebaseUser,
    userProfile: UserProfileData,
    onOpenWhatsAppConfig: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningOut by remember { mutableStateOf(false) }
    val isAdmin = remember(currentUser.uid, currentUser.email, currentUser.isEmailVerified) {
        FmsAdminConfig.isAdmin(currentUser)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Perfil del Cliente",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = userProfile.nombre.ifBlank { currentUser.displayName.orEmpty() },
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1A1A1A),
            textAlign = TextAlign.Center
        )
        if (userProfile.telefono.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tel: ${userProfile.telefono}",
                fontSize = 14.sp,
                color = Color(0xFF757575),
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = currentUser.email.orEmpty(),
            fontSize = 13.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center
        )
        if (isAdmin) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = Color(0xFFFF6B00).copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Administrador FMS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF6B00),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onOpenWhatsAppConfig,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_whatsapp_config_button")
            ) {
                Text("Configurar WhatsApp / Taller", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = {
                isSigningOut = true
                signOutFullSession(
                    context = context,
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = { isSigningOut = false }
                )
            },
            enabled = !isSigningOut,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("sign_out_button")
        ) {
            if (isSigningOut) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(
                    text = "Cerrar sesión",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
            }
        }
    }
}
