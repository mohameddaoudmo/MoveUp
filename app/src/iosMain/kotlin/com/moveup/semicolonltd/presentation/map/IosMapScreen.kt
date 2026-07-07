package com.moveup.semicolonltd.presentation.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.interop.UIKitView
import platform.MapKit.MKMapView
import platform.MapKit.MKPointAnnotation
import platform.CoreLocation.CLLocationCoordinate2DMake
import org.jetbrains.compose.resources.stringResource
import com.moveup.semicolonltd.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class, kotlinx.cinterop.ExperimentalForeignApi::class)
@Composable
actual fun MapScreen(
    onBackClick: () -> Unit,
    onLocationSelected: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("Cairo, Egypt") }
    val cairo = CLLocationCoordinate2DMake(30.0444, 31.2357)

    Box(modifier = Modifier.fillMaxSize()) {
        UIKitView(
            factory = {
                MKMapView().apply {
                    val annotation = MKPointAnnotation().apply {
                        setCoordinate(cairo)
                        setTitle("Cairo")
                    }
                    addAnnotation(annotation)
                    val region = platform.MapKit.MKCoordinateRegionMakeWithDistance(cairo, 15000.0, 15000.0)
                    setRegion(region, animated = false)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top Search Bar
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
                    onValueChange = { searchText = it },
                    placeholder = { Text(stringResource(Res.string.hint_find_address), color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { searchText = "" }) {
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
        }

        // Bottom Section
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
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
                    text = searchText,
                    fontSize = 16.sp,
                    color = Color.DarkGray,
                    maxLines = 1,
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = { onLocationSelected(searchText) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
            ) {
                Text(stringResource(Res.string.action_confirm_location), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
