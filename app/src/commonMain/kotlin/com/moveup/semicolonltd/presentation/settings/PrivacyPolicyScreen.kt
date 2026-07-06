package com.moveup.semicolonltd.presentation.settings

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import org.jetbrains.compose.resources.stringResource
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
            text = " ",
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
                    Text(stringResource(Res.string.title_privacy_policy), fontWeight = FontWeight.Bold, fontSize = 18.sp) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.settings_back_desc)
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
            PolicySectionTitle(stringResource(Res.string.privacy_sec1_title))
            BulletPoint(stringResource(Res.string.privacy_sec1_bullet1))
            BulletPoint(stringResource(Res.string.privacy_sec1_bullet2))

            // --- Section 2 ---
            PolicySectionTitle(stringResource(Res.string.privacy_sec2_title))
            BulletPoint(stringResource(Res.string.privacy_sec2_bullet1))

            // --- Section 3 ---
            PolicySectionTitle(stringResource(Res.string.privacy_sec3_title))
            BulletPoint(stringResource(Res.string.privacy_sec3_bullet1))

            // --- Section 4 ---
            PolicySectionTitle(stringResource(Res.string.privacy_sec4_title))
            BulletPoint(stringResource(Res.string.privacy_sec4_bullet1))
            
            // Add extra space at the bottom for better scrolling feel
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

