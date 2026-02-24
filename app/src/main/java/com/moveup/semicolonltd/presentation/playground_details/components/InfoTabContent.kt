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
import com.moveup.semicolonltd.domain.model.Playground

val PrimaryBlue = Color(0xFF007AFF)

@Composable
fun InfoTabContent(playground: Playground) {
    var expandedSection by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ExpandableSection(
            title = "Basic Information",
            isExpanded = expandedSection == "basic",
            onToggle = { expandedSection = if (expandedSection == "basic") null else "basic" }
        ) {
            BasicInfoGrid(playground)
        }

        ExpandableSection(
            title = "Contact Information",
            isExpanded = expandedSection == "contact",
            onToggle = { expandedSection = if (expandedSection == "contact") null else "contact" }
        ) {
            ContactInfoList(playground)
        }

        ExpandableSection(
            title = "Accessibility Features",
            isExpanded = expandedSection == "access",
            onToggle = { expandedSection = if (expandedSection == "access") null else "access" }
        ) {
            AccessibilityFeatures(playground)
        }

        if (!playground.about.isNullOrBlank()) {
            ExpandableSection(
                title = "About",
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
                title = "Available Slots",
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
                                text = "$slot Players",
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
            title = "Location",
            isExpanded = expandedSection == "loc",
            onToggle = { expandedSection = if (expandedSection == "loc") null else "loc" }
        ) {
             // Placeholder for map integration or static map image
            Box(modifier = Modifier.fillMaxWidth().height(150.dp).background(Color.LightGray, RoundedCornerShape(8.dp))) {
                Text("Map Placeholder", modifier = Modifier.align(Alignment.Center))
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
                    text = "Notes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Full refund available up to 24 hours before the match. 50% refund between 24-12 hours before kickoff.",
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
            InfoItem("Owner", playground.owner.ifEmpty { "N/A" }, Modifier.weight(1f))
            InfoItem("Grass Type", playground.grassType.ifEmpty { "N/A" }, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            InfoItem("Accessibility", if(playground.accessibility == 1) "Public" else "Private", Modifier.weight(1f))
            InfoItem("Address", playground.address.ifEmpty { "N/A" }, Modifier.weight(1f))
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
            ContactRow(Icons.Default.Phone, "Phone", playground.telephone)
        }
        if (playground.email.isNotEmpty()) {
            ContactRow(Icons.Default.Email, "E-mail", playground.email)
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
        "Disability Parking" to playground.disabilityParking, 
        "Toilets" to playground.disabilityToilets,
        "Changing Facilities" to playground.disabilityChangingFacilities, 
        "Doorways" to playground.disabilityDoorways,
        "Spectator Areas" to playground.disabilitySpectatorAreas, 
        "Reception" to playground.disabilityReceptionArea,
        "Emergency Exits" to playground.disabilityEmergencyExits, 
        "Activity" to playground.disabilityActivityAreas
    ).filter { it.second } // Filter to keep only existing features

    if (features.isEmpty()) {
        Text("No specific accessibility features listed.", color = Color.Gray, fontSize = 13.sp)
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
