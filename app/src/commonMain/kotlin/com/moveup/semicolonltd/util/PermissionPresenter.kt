package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable

interface LocationPermissionPresenter {
    val allPermissionsGranted: Boolean
    fun launchPermissionRequest()
}

@Composable
expect fun rememberLocationPermissionPresenter(): LocationPermissionPresenter
