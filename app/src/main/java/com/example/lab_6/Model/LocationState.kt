package com.example.lab_6.Model

data class LocationState(
    val isLoading: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracy: Float? = null,
    val lastUpdate: String = "",
    val distanceToRestaurant: Float? = null,
    val error: String? = null
)
