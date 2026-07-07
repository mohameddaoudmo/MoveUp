package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

class IosLocationPermissionPresenter : LocationPermissionPresenter {
    override val allPermissionsGranted: Boolean
        get() = true

    override fun launchPermissionRequest() {
        // iOS requests permission dynamically on location query
    }
}

@Composable
actual fun rememberLocationPermissionPresenter(): LocationPermissionPresenter {
    return remember { IosLocationPermissionPresenter() }
}
