package com.moveup.semicolonltd.presentation.playground_details.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.domain.model.Playground
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.moveup.semicolonltd.presentation.common.ShimmerBox
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.ui.draw.clip

val PrimaryBlue = Color(0xFF007AFF)

@Composable
fun InfoTabContent(
    playground: Playground,
    onMapFullScreenClick: (lat: Double, lng: Double, title: String) -> Unit = { _, _, _ -> }
) {
    var expandedSection by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ExpandableSection(
            title = stringResource(R.string.title_basic_info),
            isExpanded = expandedSection == "basic",
            onToggle = { expandedSection = if (expandedSection == "basic") null else "basic" }
        ) {
            BasicInfoGrid(playground)
        }

        ExpandableSection(
            title = stringResource(R.string.title_contact_info_full),
            isExpanded = expandedSection == "contact",
            onToggle = { expandedSection = if (expandedSection == "contact") null else "contact" }
        ) {
            ContactInfoList(playground)
        }

        ExpandableSection(
            title = stringResource(R.string.title_accessibility_features),
            isExpanded = expandedSection == "access",
            onToggle = { expandedSection = if (expandedSection == "access") null else "access" }
        ) {
            AccessibilityFeatures(playground)
        }

        if (!playground.about.isNullOrBlank()) {
            ExpandableSection(
                title = stringResource(R.string.title_about_playground),
                isExpanded = expandedSection == "about",
                onToggle = { expandedSection = if (expandedSection == "about") null else "about" }
            ) {
                Text(
                    text = playground.about,
                    color = Color.Gray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        if (playground.slots.isNotEmpty()) {
            ExpandableSection(
                title = stringResource(R.string.title_available_slots),
                isExpanded = expandedSection == "slots",
                onToggle = { expandedSection = if (expandedSection == "slots") null else "slots" }
            ) {
                 FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    playground.slots.forEach { slot ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryBlue.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = stringResource(R.string.format_players, slot),
                                color = PrimaryBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        ExpandableSection(
            title = stringResource(R.string.title_location),
            isExpanded = expandedSection == "loc",
            onToggle = { expandedSection = if (expandedSection == "loc") null else "loc" }
        ) {
            val lat = playground.latitude.toDoubleOrNull() ?: 0.0
            val lng = playground.longitude.toDoubleOrNull() ?: 0.0
            val location = LatLng(lat, lng)
            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(location, 15f)
            }
            var isMapLoaded by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray)
            ) {
                if (lat != 0.0 || lng != 0.0) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        onMapLoaded = { isMapLoaded = true },
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            myLocationButtonEnabled = false,
                            scrollGesturesEnabled = false, // Disable scroll on small map to avoid interference
                            zoomGesturesEnabled = false
                        )
                    ) {
                        Marker(
                            state = MarkerState(position = location),
                            title = playground.name,
                            snippet = playground.address
                        )
                    }

                    if (!isMapLoaded) {
                        ShimmerBox(
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Full Screen Button Overlay
                        IconButton(
                            onClick = { onMapFullScreenClick(lat, lng, playground.name) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(Color.White.copy(alpha = 0.7f), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = "Full Screen",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.label_map_placeholder),
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Gray
                    )
                }
            }
        }

        // Notes Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFF1F1F1))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.title_notes),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.msg_refund_notes),
                    color = Color.Gray,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}

@Composable
fun ExpandableSection(title: String, isExpanded: Boolean, onToggle: () -> Unit, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F1F1))
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggle() }.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                Icon(if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = PrimaryBlue)
            }
            AnimatedVisibility(visible = isExpanded) {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
fun BasicInfoGrid(playground: Playground) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            InfoItem(stringResource(R.string.label_owner), playground.owner.ifEmpty { "N/A" }, Modifier.weight(1f))
            InfoItem(stringResource(R.string.label_grass_type), playground.grassType.ifEmpty { "N/A" }, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            val accessText = if (playground.accessibility == 1) stringResource(R.string.label_public) else stringResource(R.string.label_private)
            InfoItem(stringResource(R.string.label_accessibility), accessText, Modifier.weight(1f))
            InfoItem(stringResource(R.string.label_address), playground.address.ifEmpty { "N/A" }, Modifier.weight(1f))
        }
    }
}

@Composable
fun InfoItem(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(value, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun ContactInfoList(playground: Playground) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (playground.telephone.isNotEmpty()) {
            ContactRow(Icons.Default.Phone, stringResource(R.string.label_phone), playground.telephone)
        }
        if (playground.email.isNotEmpty()) {
            ContactRow(Icons.Default.Email, stringResource(R.string.label_email), playground.email)
        }
    }
}

@Composable
fun ContactRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(36.dp).background(PrimaryBlue.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, modifier = Modifier.size(18.dp), tint = PrimaryBlue)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontSize = 13.sp, color = PrimaryBlue)
        }
    }
}

@Composable

fun AccessibilityFeatures(playground: Playground) {
    val features = listOf(
        stringResource(R.string.accessibility_parking) to playground.disabilityParking, 
        stringResource(R.string.accessibility_toilets) to playground.disabilityToilets,
        stringResource(R.string.accessibility_changing) to playground.disabilityChangingFacilities, 
        stringResource(R.string.accessibility_doorways) to playground.disabilityDoorways,
        stringResource(R.string.accessibility_spectator) to playground.disabilitySpectatorAreas, 
        stringResource(R.string.accessibility_reception) to playground.disabilityReceptionArea,
        stringResource(R.string.accessibility_emergency) to playground.disabilityEmergencyExits, 
        stringResource(R.string.accessibility_activity) to playground.disabilityActivityAreas
    ).filter { it.second } // Filter to keep only existing features

    if (features.isEmpty()) {
        Text(stringResource(R.string.msg_no_accessibility), color = Color.Gray, fontSize = 13.sp)
    } else {
        // Simple Grid Layout manually
        val columns = 2
        val rows = (features.size + columns - 1) / columns
        
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    val firstIndex = i * columns
                    val secondIndex = firstIndex + 1
                    
                    Box(modifier = Modifier.weight(1f)) {
                        if (firstIndex < features.size) {
                            FeatureRow(features[firstIndex].first)
                        }
                    }
                    
                    Box(modifier = Modifier.weight(1f)) {
                        if (secondIndex < features.size) {
                            FeatureRow(features[secondIndex].first)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureRow(name: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp), 
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.moveup.semicolonltd.R.drawable.checked),
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = name, 
            fontSize = 12.sp, 
            fontWeight = FontWeight.SemiBold, 
            color = PrimaryBlue
        )
    }
}
