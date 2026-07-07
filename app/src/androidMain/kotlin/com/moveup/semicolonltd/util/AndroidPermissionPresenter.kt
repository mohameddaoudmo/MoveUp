package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalPermissionsApi::class)
class AndroidLocationPermissionPresenter(
    private val permissionState: com.google.accompanist.permissions.MultiplePermissionsState
) : LocationPermissionPresenter {
    override val allPermissionsGranted: Boolean
        get() = permissionState.allPermissionsGranted

    override fun launchPermissionRequest() {
        permissionState.launchMultiplePermissionRequest()
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
actual fun rememberLocationPermissionPresenter(): LocationPermissionPresenter {
    val state = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )
    return remember(state) { AndroidLocationPermissionPresenter(state) }
}
