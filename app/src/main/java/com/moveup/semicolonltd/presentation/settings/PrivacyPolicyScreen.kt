package com.moveup.semicolonltd.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PolicySectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
    )
}

@Composable
fun BulletPoint(text: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        // The bullet dot
        Text(
            text = "• ",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
        // The bullet text
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 24.sp,
            color = Color.Black.copy(alpha = 0.8f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("Privacy Policy", fontWeight = FontWeight.Bold, fontSize = 18.sp) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBackIosNew,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            
            // --- Section 1 ---
            PolicySectionTitle("1. Introduction")
            BulletPoint("Commitment to user privacy and data protection.")
            BulletPoint("All user data is handled securely and is never shared with third parties without consent, except where required by law.")

            // --- Section 2 ---
            PolicySectionTitle("2. Football App Privacy Policy")
            BulletPoint("The app is designed to deliver football-related content such as match updates, team news, statistics, and personalized experiences in a safe digital environment.")

            // --- Section 3 ---
            PolicySectionTitle("3. Privacy & Data Protection")
            BulletPoint("This Privacy Policy explains how the football application collects, uses, and protects user information.")

            // --- Section 4 ---
            PolicySectionTitle("4. User Privacy in Our Football App")
            BulletPoint("We are committed to ensuring user privacy and handling all personal data securely and responsibly.")
            
            // Add extra space at the bottom for better scrolling feel
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
