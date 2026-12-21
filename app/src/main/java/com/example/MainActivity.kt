package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.FmsViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: FmsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
                    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
                    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
                    val activeVehicle by viewModel.activeVehicle.collectAsStateWithLifecycle()
                    val lastRecord by viewModel.lastRecord.collectAsStateWithLifecycle()
                    val tallerWhatsApp by viewModel.tallerWhatsApp.collectAsStateWithLifecycle()

                    var showFichaDialog by remember { mutableStateOf(false) }

                    // Determine initial screen flow or handle navigation
                    when (currentScreen) {
                        AppScreen.IDENTIFICATION -> {
                            IdentificationScreen(
                                initialName = userProfile.name,
                                initialPhone = userProfile.phone,
                                onSaveAndContinue = { name, phone ->
                                    viewModel.saveUserProfile(name, phone)
                                    // If user has vehicles, go to garage, else vehicle form or hub
                                    if (vehicles.isNotEmpty()) {
                                        viewModel.navigateTo(AppScreen.GARAGE)
                                    } else {
                                        viewModel.navigateTo(AppScreen.VEHICLE_FORM)
                                    }
                                }
                            )
                        }
                        AppScreen.GARAGE -> {
                            GarageScreen(
                                vehicles = vehicles,
                                userName = userProfile.name,
                                onSelectVehicle = { v ->
                                    viewModel.setActiveVehicle(v)
                                    viewModel.navigateTo(AppScreen.HUB)
                                },
                                onAddNewVehicle = {
                                    viewModel.navigateTo(AppScreen.VEHICLE_FORM)
                                },
                                onDeleteVehicle = { id ->
                                    viewModel.deleteVehicle(id)
                                },
                                onEditProfile = {
                                    viewModel.navigateTo(AppScreen.IDENTIFICATION)
                                }
                            )
                        }
                        AppScreen.VEHICLE_FORM -> {
                            VehicleFormScreen(
                                onBack = {
                                    if (vehicles.isNotEmpty()) {
                                        viewModel.navigateTo(AppScreen.GARAGE)
                                    } else {
                                        viewModel.navigateTo(AppScreen.IDENTIFICATION)
                                    }
                                },
                                onVehicleCreated = { newVehicle ->
                                    viewModel.addVehicle(newVehicle)
                                    viewModel.navigateTo(AppScreen.HUB)
                                }
                            )
                        }
                        AppScreen.HUB -> {
                            HubScreen(
                                userProfile = userProfile,
                                activeVehicle = activeVehicle,
                                onOpenGarage = {
                                    viewModel.navigateTo(AppScreen.GARAGE)
                                },
                                onOpenQuote = {
                                    viewModel.navigateTo(AppScreen.QUOTE_FLOW)
                                },
                                onOpenDiagnosis = {
                                    viewModel.navigateTo(AppScreen.DIAGNOSIS_FLOW)
                                },
                                onEditProfile = {
                                    viewModel.navigateTo(AppScreen.IDENTIFICATION)
                                }
                            )
                        }
                        AppScreen.QUOTE_FLOW -> {
                            QuoteScreen(
                                onBack = { viewModel.navigateTo(AppScreen.HUB) },
                                onSubmitQuote = { items ->
                                    viewModel.submitQuote(items) { folio ->
                                        viewModel.navigateTo(AppScreen.CONFIRMATION)
                                    }
                                }
                            )
                        }
                        AppScreen.DIAGNOSIS_FLOW -> {
                            DiagnosisScreen(
                                onBack = { viewModel.navigateTo(AppScreen.HUB) },
                                onSubmitDiagnosis = { diag ->
                                    viewModel.submitDiagnosis(diag) { folio ->
                                        viewModel.navigateTo(AppScreen.CONFIRMATION)
                                    }
                                }
                            )
                        }
                        AppScreen.CONFIRMATION -> {
                            ConfirmationScreen(
                                record = lastRecord,
                                tallerWhatsApp = tallerWhatsApp,
                                onAnimationFinished = {
                                    viewModel.navigateTo(AppScreen.SUCCESS_RESULT)
                                }
                            )
                        }
                        AppScreen.SUCCESS_RESULT -> {
                            SuccessScreen(
                                record = lastRecord,
                                onViewFicha = { showFichaDialog = true },
                                onExit = { viewModel.resetSession() }
                            )
                        }
                    }

                    if (showFichaDialog) {
                        FichaDialog(
                            record = lastRecord,
                            onDismiss = { showFichaDialog = false }
                        )
                    }
                }
            }
        }
    }
}
