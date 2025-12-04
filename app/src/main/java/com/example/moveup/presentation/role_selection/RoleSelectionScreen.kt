package com.example.moveup.presentation.role_selection

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.moveup.R

// 1. Define the Role Enum
enum class UserRole {
    PLAYER,
    MANAGER
}

@Composable
fun RoleSelectionScreen(
    onNavigateToHome: (String) -> Unit,
    viewModel: RoleSelectionViewModel = hiltViewModel()
) {
    // 2. State for Selection - observe from ViewModel
    val selectedRole by viewModel.selectedRole.collectAsState()

    val backgroundColor = Color(0xFFF9F9F9) // Off-white background

    Scaffold(
        containerColor = backgroundColor,
        bottomBar = {
            // 3. The Sticky Bottom Button
            GetStartedButton(
                isEnabled = selectedRole != null,
                onClick = {
                    selectedRole?.let { role ->
                        // The role is already saved in ViewModel when selected
                        onNavigateToHome(role.name)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "Choose your role\nbelow",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    lineHeight = 40.sp
                )
                // Decorative Star
                Image(
                    painter = painterResource(R.drawable.group_5),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // 4. Player Card
            PlayerCard(
                isSelected = selectedRole == UserRole.PLAYER,
                onClick = { viewModel.selectRole(UserRole.PLAYER) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // "OR" Divider
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "OR",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                // Decorative Star to the left
                Image(
                    painter = painterResource(R.drawable.group_6__1_),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = (-140).dp)
                        .size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. Manager Card
            ManagerCard(
                isSelected = selectedRole == UserRole.MANAGER,
                onClick = { viewModel.selectRole(UserRole.MANAGER) }
            )
        }
    }
}

// --- COMPONENT: Player Card (Blue) ---
@Composable
fun PlayerCard(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val cardColor = Color(0xFF007AFF) // Bright Blue

    // Animation for selection border
    val borderWidth by animateDpAsState(targetValue = if (isSelected) 3.dp else 0.dp, label = "border")
    val borderColor = if(isSelected) Color.Black else Color.Transparent

    // The container Box allows the image to overlap the text area if needed
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp) // Increased height for better pop-out
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
    ) {

        // The Colored Background Card
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter) // Align to bottom so head can pop out top
                .fillMaxWidth()
                .height(170.dp) // Card height
                .border(borderWidth, borderColor, RoundedCornerShape(32.dp)) // Rounder corners
                .clip(RoundedCornerShape(32.dp))
                .background(cardColor)
        )
        {

            // --- NEW DESIGN: Inner White Stroke ---
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp) // Inset from edge
                    .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
            )
            // --------------------------------------

            // Text Content
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.6f) // Text takes right 60%
                    .padding(end = 20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.End
            )
            {
                Text(
                    text = "I'm a Player",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Meet players & compete",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            // Decorative star inside card
            Icon(
                painter = painterResource(R.drawable.group_5),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(bottom = 75.dp, end = 20.dp)
                    .size(24.dp)
            )
        }

        // The Image (Placed last to sit ON TOP of the card)
        Image(
            painter = painterResource(id = R.drawable.player),
            contentDescription = "Player",
            contentScale = ContentScale.Fit,
            modifier = Modifier                    .graphicsLayer {
            }
                    .align(Alignment.BottomStart)
                .padding(start = 12.dp)
                .fillMaxHeight()
                .width(160.dp)
        )
        if (isSelected) {
            Image(
                painter = painterResource(R.drawable.bluecorrect),
                contentDescription = "Selected",
                modifier = Modifier
                    .padding(top = 25.dp, end = 10.dp)
                    .align(Alignment.TopEnd)
            )
        }
    }
}

// --- COMPONENT: Manager Card (Yellow) ---
@Composable
fun ManagerCard(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val cardColor = Color(0xFFFFC107) // Yellow

    val borderWidth by animateDpAsState(targetValue = if (isSelected) 3.dp else 0.dp, label = "border")
    val borderColor = if(isSelected) Color.Black else Color.Transparent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp) // Increased height
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
    ) {
        // Colored Background
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(170.dp)
                .border(borderWidth, borderColor, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp))
                .background(cardColor)
        ) {
            // --- NEW DESIGN: Inner White Stroke ---
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
            )
            // --------------------------------------

            // Text Content (Left Side)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.6f)
                    .padding(start = 24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "I'm a Playground\nMaster",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Schedule & manage games",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // The Image (Right Side)
        Image(
            painter = painterResource(id = R.drawable.playground),
            contentDescription = "Manager",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp)
                .fillMaxHeight()
                .width(150.dp)
        )
        // Checkmark (Top Right - visible only if selected)
        if (isSelected) {
            Image(
                painter = painterResource(R.drawable.yellowcorrect),
                contentDescription = "Selected",
                modifier = Modifier
                    .padding(top = 25.dp, end = 10.dp)
                    .align(Alignment.TopEnd)
            )
        }
    }
}

// --- COMPONENT: Bottom Button ---
@Composable
fun GetStartedButton(
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isEnabled) Color.Black else Color.Gray

    Button(
        onClick = onClick,
        enabled = isEnabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            disabledContainerColor = Color(0xFF9E9E9E)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .height(56.dp)
    ) {
        Text(
            text = "Get Started",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Default.ArrowForward,
            contentDescription = null,
            tint = Color.White
        )
    }
}

@Preview
@Composable
fun RoleSelectionPreview() {
    RoleSelectionScreen(onNavigateToHome = { _ -> })
}