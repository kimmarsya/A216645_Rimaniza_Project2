package com.example.a216645_rimaniza_lab1

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

internal fun openFacilityMap(
    context: Context,
    latitude: Double,
    longitude: Double
): Boolean {
    if (!latitude.isFinite() || latitude !in -90.0..90.0 ||
        !longitude.isFinite() || longitude !in -180.0..180.0
    ) return false

    val url = "https://www.openstreetmap.org/?mlat=$latitude&mlon=$longitude#map=17/$latitude/$longitude"

    return runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.isSuccess
}

@Composable
internal fun FavouriteClinicsStatus(
    state: FavouriteClinicsState,
    viewModel: FavouriteClinicsViewModel
) {
    if (state.error != null || state.message != null ||
        state.hasPendingWrites || state.fromCache || (!state.isLoading && !state.hasLoaded)
    ) {
        ProjectPanel {
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Row {
                    TextButton(onClick = { viewModel.loadClinics() }) {
                        Text("Reload favourites", color = WildBerry)
                    }
                    TextButton(onClick = { viewModel.clearMessages() }) {
                        Text("Dismiss", color = WildBerry)
                    }
                }
            }
            if (state.error == null && !state.isLoading && !state.hasLoaded) {
                Text("Favourites are unavailable.")
                TextButton(onClick = { viewModel.loadClinics() }) {
                    Text("Reload favourites", color = WildBerry)
                }
            }
            state.message?.let {
                Text(it, color = WildBerry, fontWeight = FontWeight.Medium)
                TextButton(onClick = { viewModel.clearMessages() }) {
                    Text("Dismiss", color = WildBerry)
                }
            }
            if (state.hasPendingWrites) {
                Text("Waiting to sync changes...", style = MaterialTheme.typography.bodySmall)
            } else if (state.fromCache) {
                Text("Showing cached favourites.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun FavouriteClinicsScreen(
    viewModel: FavouriteClinicsViewModel,
    onBack: () -> Unit,
    onFindCare: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var clinicToRemove by remember { mutableStateOf<FavouriteClinic?>(null) }
    var mapError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(WildBerry),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ProjectPageHeader("Favourite Clinics", onBack) }

        item {
            ProjectPanel {
                Text(
                    "Your saved care locations",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("Access clinics, hospitals and pharmacies you have bookmarked.")
                Text(
                    "${state.clinics.size} saved locations",
                    color = WildBerry,
                    fontWeight = FontWeight.Medium
                )
                Button(
                    onClick = onFindCare,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WildBerry,
                        contentColor = White
                    )
                ) { Text("Find Nearby Care") }
            }
        }

        if (state.error != null || state.message != null ||
            state.hasPendingWrites || state.fromCache
        ) {
            item { FavouriteClinicsStatus(state, viewModel) }
        }

        if (state.isLoading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Pink) }
            }
        }

        if (!state.isLoading && state.hasLoaded && state.clinics.isEmpty()) {
            item {
                ProjectPanel {
                    Text(
                        "No favourite clinics yet",
                        fontWeight = FontWeight.Bold,
                        color = DarkPurple
                    )
                    Text("Find a care location, then tap Save to Favourites.")
                }
            }
        }

        if (!state.isLoading && !state.hasLoaded) {
            item {
                ProjectPanel {
                    Text("Your favourites could not be loaded.")
                    OutlinedButton(
                        onClick = { viewModel.loadClinics() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Try again") }
                }
            }
        }

        items(state.clinics, key = { it.id }) { clinic ->
            ProjectPanel {
                Text(
                    clinic.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                Text(clinic.category, color = WildBerry)

                Button(
                    onClick = {
                        mapError = !openFacilityMap(
                            context, clinic.latitude, clinic.longitude
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WildBerry,
                        contentColor = White
                    )
                ) { Text("View on Map") }

                OutlinedButton(
                    onClick = { clinicToRemove = clinic },
                    enabled = state.hasLoaded && clinic.id !in state.busyIds,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WildBerry)
                ) {
                    Text(
                        if (clinic.id in state.busyIds)
                            "Saving changes..."
                        else
                            "Remove Favourite"
                    )
                }
            }
        }

        if (mapError) {
            item {
                ProjectPanel {
                    Text("Unable to open the map.")
                    TextButton(onClick = { mapError = false }) { Text("Dismiss") }
                }
            }
        }

        item {
            Text(
                "Data provided by Geoapify and © OpenStreetMap contributors. " +
                        "Saved facility details may change; confirm services directly. " +
                        "Not an emergency locator.",
                color = GreyText,
                style = MaterialTheme.typography.bodySmall
            )
            TextButton(
                onClick = {
                    mapError = runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/copyright")))
                    }.isFailure
                },
                colors = ButtonDefaults.textButtonColors(contentColor = White)
            ) { Text("OpenStreetMap attribution") }
            TextButton(
                onClick = {
                    mapError = runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.geoapify.com/")))
                    }.isFailure
                },
                colors = ButtonDefaults.textButtonColors(contentColor = White)
            ) { Text("Powered by Geoapify") }
        }
    }

    clinicToRemove?.let { clinic ->
        AlertDialog(
            onDismissRequest = { clinicToRemove = null },
            containerColor = LightPurple,
            title = {
                Text("Remove Favourite?", color = DarkPurple, fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Remove ${clinic.name} from your saved locations?", color = DarkPurple)
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeClinic(clinic.id)
                    clinicToRemove = null
                }) { Text("Remove", color = WildBerry) }
            },
            dismissButton = {
                TextButton(onClick = { clinicToRemove = null }) {
                    Text("Cancel", color = WildBerry)
                }
            }
        )
    }
}
