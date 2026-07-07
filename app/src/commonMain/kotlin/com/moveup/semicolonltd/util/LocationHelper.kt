package com.moveup.semicolonltd.util

data class LocationCoordinates(
    val latitude: Double,
    val longitude: Double
)

interface LocationHelper {
    fun hasLocationPermission(): Boolean
    suspend fun getCurrentLocation(): LocationCoordinates?
    fun getDefaultLocation(): LocationCoordinates
}
