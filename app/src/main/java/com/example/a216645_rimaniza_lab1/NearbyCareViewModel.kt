package com.example.a216645_rimaniza_lab1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a216645_rimaniza_lab1.data.remote.CareFacility
import com.example.a216645_rimaniza_lab1.data.remote.DeviceLocationSource
import com.example.a216645_rimaniza_lab1.data.remote.NearbyCareRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class NearbyCareState(
    val loading: Boolean = false, val status: String = "",
    val provider: String? = null, val accuracyMetres: Int? = null,
    val facilities: List<CareFacility> = emptyList(),
    val searched: Boolean = false, val error: String? = null
)
class NearbyCareViewModel(application: Application) : AndroidViewModel(application) {
    private val locationSource = DeviceLocationSource(application)
    private val _state = MutableStateFlow(NearbyCareState())
    val state = _state.asStateFlow()

    fun search() {
        if (_state.value.loading) return
        _state.value = NearbyCareState(loading = true, status = "Getting current location…")
        viewModelScope.launch {
            try {
                val fix = locationSource.currentLocation()
                _state.value = NearbyCareState(
                    loading = true,
                    status = "Loading nearby facilities from Geoapify…",
                    provider = fix.provider?.uppercase() ?: "Device location",
                    accuracyMetres = if (fix.hasAccuracy()) fix.accuracy.toInt() else null
                )
                val facilities = NearbyCareRepository.findNearby(fix.latitude, fix.longitude)
                _state.value = _state.value.copy(
                    loading = false, searched = true, status = "", facilities = facilities
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = when (e) {
                    is HttpException -> "Map service unavailable (HTTP ${e.code()}). Please try again later."
                    is IOException -> "Couldn't reach the map service. Check your internet and retry."
                    is SecurityException -> "Location permission was denied. Allow access and retry."
                    else -> e.message ?: "Unable to find nearby care. Please try again."
                }
                _state.value = _state.value.copy(loading = false, error = message)
            }
        }
    }

    fun permissionDenied() {
        _state.value = NearbyCareState(error = "Location permission is needed. You can allow it in Settings.")
    }
}
