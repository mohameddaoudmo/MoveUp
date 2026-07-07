package com.moveup.semicolonltd.util

class IosLocationHelper : LocationHelper {
    override fun hasLocationPermission(): Boolean {
        return true
    }

    override suspend fun getCurrentLocation(): LocationCoordinates? {
        return getDefaultLocation()
    }

    override fun getDefaultLocation(): LocationCoordinates {
        // Cairo, Egypt coordinates
        return LocationCoordinates(latitude = 30.0444, longitude = 31.2357)
    }
}
