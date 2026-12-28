package com.example.a216645_rimaniza_lab1

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

@Composable
fun NearbyCareScreen(
    viewModel: NearbyCareViewModel,
    favouriteClinicsViewModel: FavouriteClinicsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val favourites by favouriteClinicsViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var mapError by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) viewModel.search() else viewModel.permissionDenied()
    }

    fun searchWithPermission() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        selectedCategory = "All"
        mapError = false
        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            viewModel.search()
        } else {
            permissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    val filtered = state.facilities.filter {
        selectedCategory == "All" || selectedCategory == it.category
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(WildBerry),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ProjectPageHeader("Nearby Care", onBack) }
        item {
            ProjectPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = WildBerry, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Find care near you", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Text("Search mapped clinics, hospitals and pharmacies within about 5 km of your current location.")
                Text("When you search, approximate coordinates are sent to Geoapify. Saving a favourite stores the facility's location, not your current GPS coordinates, in your private favourites list.", style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = { searchWithPermission() },
                    enabled = !state.loading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = WildBerry, contentColor = White)
                ) {
                    Text(if (state.searched || state.error != null) "Search again" else "Use my location")
                }
                if (state.loading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = WildBerry)
                    Text(state.status, style = MaterialTheme.typography.bodySmall)
                }
                state.provider?.let { provider ->
                    Text(
                        "Location source: $provider" + (state.accuracyMetres?.let { " · ±$it m" } ?: ""),
                        style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium
                    )
                }
                state.error?.let { error ->
                    Text(error, color = DarkPurple)
                    Row {
                        TextButton(onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
                        }) { Text("Location settings") }
                        TextButton(onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${context.packageName}")))
                            }
                        }) { Text("App permissions") }
                    }
                }
            }
        }
        if (favourites.error != null || favourites.message != null ||
            favourites.hasPendingWrites || favourites.fromCache ||
            (!favourites.isLoading && !favourites.hasLoaded)
        ) {
            item { FavouriteClinicsStatus(favourites, favouriteClinicsViewModel) }
        }

        if (state.searched) {
            item {
                Text("Nearby results", color = White, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Clinic", "Hospital", "Pharmacy").forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CardBerry, labelColor = White,
                                selectedContainerColor = Pink, selectedLabelColor = DarkPurple
                            )
                        )
                    }
                }
                Text("${filtered.size} results shown · approximate straight-line distance",
                    color = GreyText, style = MaterialTheme.typography.bodySmall)
            }
            if (filtered.isEmpty()) {
                item {
                    ProjectPanel {
                        Text("No mapped facilities found for this filter.")
                        Text("Choose another category or try again from a different location.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            items(filtered, key = { it.id }) { facility ->
                ProjectPanel {
                    Text(facility.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${facility.category} · ${String.format(Locale.US, "%.1f", facility.distanceKm)} km")
                    OutlinedButton(
                        onClick = {
                            mapError = !openFacilityMap(
                                context, facility.latitude, facility.longitude
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View on map")
                    }

                    val isSaved = favourites.isSaved(facility)
                    val isBusy = favourites.isBusy(facility)

                    if (isSaved) {
                        Text(
                            "♥ Saved to Favourites",
                            color = WildBerry,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            favouriteClinicsViewModel.toggleClinic(facility)
                        },
                        enabled = favourites.hasLoaded &&
                                !favourites.isLoading && !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = WildBerry
                        )
                    ) {
                        Text(
                            when {
                                favourites.isLoading -> "Loading favourites..."
                                isBusy -> "Saving changes..."
                                !favourites.hasLoaded -> "Favourites unavailable"
                                isSaved -> "♥ Remove Favourite"
                                else -> "♡ Save to Favourites"
                            }
                        )
                    }
                }
            }
        }
        if (mapError) item { Text("No browser is available to open the map.", color = White) }
        item {
            Text("Data provided by Geoapify and © OpenStreetMap contributors. Coverage may be incomplete; confirm services directly. Not an emergency locator.",
                color = GreyText, style = MaterialTheme.typography.bodySmall)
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
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.geoapify.com/"))
                        )
                    }.isFailure
                },
                colors = ButtonDefaults.textButtonColors(contentColor = White)
            ) { Text("Powered by Geoapify") }
        }
    }
}
