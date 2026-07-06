package com.moveup.semicolonltd.presentation.settings

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import org.jetbrains.compose.resources.stringResource
import com.moveup.semicolonltd.presentation.common.HomeBottomNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagesScreen(
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSportsClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    viewModel: LanguageViewModel = koinViewModel()
) {
    val context = LocalContext.current
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.settings_language), fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
        },
        bottomBar = {
            HomeBottomNavigation(
                currentRoute = "profile",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onMatchesClick = onSportsClick,
                onWalletClick = onWalletClick,
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Section Header
            Text(
                text = stringResource(Res.string.title_change_language),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Language Options
            LanguageItem(
                name = stringResource(Res.string.language_english),
                isSelected = viewModel.selectedLanguage == "English (US)",
                onClick = { viewModel.selectLanguage("English (US)", context) }
            )

            LanguageItem(
                name = stringResource(Res.string.language_arabic),
                isSelected = viewModel.selectedLanguage == "Arabic",
                onClick = { viewModel.selectLanguage("Arabic", context) }
            )
        }
    }
}

@Composable
fun LanguageItem(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
            color = Color.Black
        )
        RadioButton(
            selected = isSelected,
            onClick = null, // Click is handled by the Row
            colors = RadioButtonDefaults.colors(
                selectedColor = Color(0xFF007AFF), // The blue color
                unselectedColor = Color.LightGray
            )
        )
    }
}

