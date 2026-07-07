package com.moveup.semicolonltd.presentation.playground_details

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.interop.UIKitView
import platform.MapKit.MKMapView
import platform.MapKit.MKPointAnnotation
import platform.CoreLocation.CLLocationCoordinate2DMake

@OptIn(ExperimentalMaterial3Api::class, kotlinx.cinterop.ExperimentalForeignApi::class)
@Composable
actual fun FullScreenMapScreen(
    lat: String,
    lng: String,
    title: String,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black,
                    navigationIconContentColor = Color.Black
                )
            )
        }
    ) { padding ->
        UIKitView(
            factory = {
                MKMapView().apply {
                    val latitude = lat.toDoubleOrNull() ?: 0.0
                    val longitude = lng.toDoubleOrNull() ?: 0.0
                    val coord = CLLocationCoordinate2DMake(latitude, longitude)
                    val annotation = MKPointAnnotation()
                    annotation.setCoordinate(coord)
                    annotation.setTitle(title)
                    addAnnotation(annotation)
                    
                    // Center map around coordinate
                    val region = platform.MapKit.MKCoordinateRegionMakeWithDistance(coord, 1000.0, 1000.0)
                    setRegion(region, animated = false)
                }
            },
            modifier = Modifier.fillMaxSize().padding(padding)
        )
    }
}
