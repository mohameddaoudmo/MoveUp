package com.moveup.semicolonltd.presentation.map

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.maps.android.compose.*
import com.google.android.gms.location.LocationServices
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.stringResource
import com.moveup.semicolonltd.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onBackClick: () -> Unit,
    onLocationSelected: (String) -> Unit
) {
    val cairo = LatLng(30.0444, 31.2357)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(cairo, 15f)
    }

    var searchText by remember { mutableStateOf("") }
    var selectedLocation by remember { mutableStateOf(cairo) }
    val context = LocalContext.current
    val geocoder = remember { android.location.Geocoder(context) }
    val scope = rememberCoroutineScope()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Permission State
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val placesClient = remember {
        try { Places.createClient(context) } catch (e: Exception) { null }
    }

    // Function to get current location and animate camera
    fun getCurrentLocation() {
        if (hasLocationPermission) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        val userLatLng = LatLng(location.latitude, location.longitude)
                        scope.launch {
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(userLatLng, 15f)
                            )
                        }
                    }
                }
            } catch (e: SecurityException) {
                // Should not happen if permission checked
            }
        }
    }

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        if (isGranted) {
            getCurrentLocation()
        } else {
            Toast.makeText(context, context.getString(R.string.toast_location_permission_needed), Toast.LENGTH_SHORT).show()
        }
    }

    // Initial check
    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            getCurrentLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    var predictions by remember { mutableStateOf<List<AutocompletePrediction>>(emptyList()) }

    // logic: Reverse Geocoding
    fun getAddressFromLocation(latLng: LatLng) {
        scope.launch(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    searchText = addresses[0].getAddressLine(0) ?: ""
                }
            } catch (e: Exception) {
                // Keep coordinates if geocoder fails
            }
        }
    }

    // Logic: Update address when map stops moving
    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            selectedLocation = cameraPositionState.position.target
            getAddressFromLocation(selectedLocation)
        }
    }

    // Existing Logic: Places Search
    fun searchPlaces(query: String) {
        if (query.isBlank() || placesClient == null) {
            predictions = emptyList()
            return
        }
        val request = FindAutocompletePredictionsRequest.builder().setQuery(query).build()
        placesClient.findAutocompletePredictions(request).addOnSuccessListener { response ->
            predictions = response.autocompletePredictions
        }.addOnFailureListener { predictions = emptyList() }
    }

    // Existing Logic: Handle Prediction Selection
    fun onPredictionSelected(prediction: AutocompletePrediction) {
        if (placesClient == null) return
        val placeFields = listOf(Place.Field.NAME, Place.Field.LAT_LNG, Place.Field.ADDRESS)
        val request = FetchPlaceRequest.builder(prediction.placeId, placeFields).build()
        placesClient.fetchPlace(request).addOnSuccessListener { response ->
            val latLng = response.place.latLng
            if (latLng != null) {
                scope.launch {
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                }
                predictions = emptyList()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Map
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
            uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
        )

        // 2. Custom Center Marker (The Design)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset(y = (-22).dp) // Offset to make pin tip point to center
            ) {
                // Tooltip "your Location Here"
                Surface(
                    color = Color(0xFF1A1A1A),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.shadow(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.map_your_location_here),
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                // Small triangle below tooltip
                Canvas(modifier = Modifier.size(10.dp).offset(y = (-2).dp)) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width / 2f, size.height)
                        close()
                    }
                    drawPath(path, Color(0xFF1A1A1A))
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Blue Pin and Circle
                Box(contentAlignment = Alignment.Center) {
                    // Translucent precision circle
                    Surface(
                        modifier = Modifier.size(60.dp),
                        color = Color(0xFF007AFF).copy(alpha = 0.2f),
                        shape = CircleShape
                    ) {}
                    // Blue Location Pin
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF007AFF),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        // 3. Top Search Bar
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                TextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                        searchPlaces(it)
                    },
                    placeholder = { Text(stringResource(R.string.hint_find_address), color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { searchText = ""; predictions = emptyList() }) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )
            }

            // Predictions List
            if (predictions.isNotEmpty()) {
                Surface(
                    modifier = Modifier.padding(top = 4.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    LazyColumn(modifier = Modifier.heightIn(max = 250.dp)) {
                        items(predictions) { prediction ->
                            ListItem(
                                headlineContent = { Text(prediction.getPrimaryText(null).toString()) },
                                supportingContent = { Text(prediction.getSecondaryText(null).toString()) },
                                modifier = Modifier.clickable { onPredictionSelected(prediction) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Bottom Section (Address + Button)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // My Location Button (Placed just above the white section)
            Box(
                modifier = Modifier
                    .offset(y = (-80).dp)
                    .align(Alignment.End)
                    .padding(end = 16.dp)
            ) {
                FloatingActionButton(
                    onClick = { 
                        if (hasLocationPermission) {
                            getCurrentLocation()
                        } else {
                            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    },
                    containerColor = Color.White,
                    contentColor = Color(0xFF007AFF),
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null)
                }
            }

            // Address Text
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF007AFF),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (searchText.isBlank()) stringResource(R.string.map_locating) else searchText,
                    fontSize = 16.sp,
                    color = Color.DarkGray,
                    maxLines = 1,
                    fontWeight = FontWeight.Medium
                )
            }

            // Confirm Button
            Button(
                onClick = { onLocationSelected(searchText) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
            ) {
                Text(stringResource(R.string.action_confirm_location), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
