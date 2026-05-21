package com.example.lab_6.ViewModel

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.location.Location
import com.example.lab_6.Model.LocationState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocationViewModel(
    application: Application
) : AndroidViewModel(application) {

    companion object {
        const val RESTAURANT_LAT = 48.2915
        const val RESTAURANT_LON = 25.9403
    }

    private val fusedClient =
        LocationServices.getFusedLocationProviderClient(application)

    private val _state = MutableStateFlow(LocationState())
    val state: StateFlow<LocationState> = _state

    fun hasLocationPermission(): Boolean {

        val context = getApplication<Application>()

        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun loadLocation() {

        _state.value = _state.value.copy(
            isLoading = true,
            error = null
        )

        val locationManager = getApplication<Application>()
            .getSystemService(android.content.Context.LOCATION_SERVICE)
                as android.location.LocationManager

        val isGpsEnabled =
            locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)

        if (!isGpsEnabled) {

            _state.value = LocationState(
                isLoading = false,
                error = "Увімкніть GPS"
            )

            return
        }

        fusedClient.getCurrentLocation(
            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
            null
        )
            .addOnSuccessListener { location ->

                if (location != null) {

                    val results = FloatArray(1)

                    Location.distanceBetween(
                        location.latitude,
                        location.longitude,
                        RESTAURANT_LAT,
                        RESTAURANT_LON,
                        results
                    )

                    val time = SimpleDateFormat(
                        "HH:mm:ss",
                        Locale.getDefault()
                    ).format(Date())

                    _state.value = LocationState(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracy = location.accuracy,
                        lastUpdate = time,
                        distanceToRestaurant = results[0],
                        isLoading = false,
                        error = null
                    )

                } else {

                    _state.value = LocationState(
                        isLoading = false,
                        error = "Локація недоступна"
                    )
                }
            }
            .addOnFailureListener {

                _state.value = LocationState(
                    isLoading = false,
                    error = it.message ?: "Помилка отримання локації"
                )
            }
    }
}