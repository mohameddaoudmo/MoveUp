package com.example.moveup.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

// --- Colors from your design ---
private val BluePrimary = Color(0xFF007AFF)
// TextBlack is already defined in SettingsScreen.kt in the same package
private val TextContactGray = Color(0xFF888888)
private val BorderGray = Color(0xFFE5E5E5)
private val ItemBackground = Color(0xFFF8F9FA) // Light gray background for list items

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(
    onBackClick: () -> Unit,
    viewModel: ContactUsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Contact us", "Social Media")
    val state = viewModel.state.value
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(state.successMessage, state.error) {
        if (state.successMessage != null) {
            android.widget.Toast.makeText(context, state.successMessage, android.widget.Toast.LENGTH_LONG).show()
            viewModel.onEvent(ContactUsEvent.DismissSuccess)
        }
        if (state.error != null) {
            android.widget.Toast.makeText(context, state.error, android.widget.Toast.LENGTH_LONG).show()
            viewModel.onEvent(ContactUsEvent.DismissError)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Contact Us & Social Media",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextBlack
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BluePrimary)
            }
        }
        
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Tabs
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = BluePrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = BluePrimary,
                        height = 3.dp
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 16.sp,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTabIndex == index) BluePrimary else TextContactGray
                            )
                        }
                    )
                }
            }

            // Content
            when (selectedTabIndex) {
                0 -> ContactTabContent(
                    viewModel = viewModel,
                    isLoading = state.isLoading
                )
                1 -> SocialMediaTabContent(
                    socialLinks = state.socialLinks,
                    contactInfo = state.contactInfo
                )
            }
        }
    }
}

// ----------------------------------------------------------------
// TAB 1: Contact Us Form
// ----------------------------------------------------------------
@Composable
fun ContactTabContent(
    viewModel: ContactUsViewModel,
    isLoading: Boolean
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        CustomLabeledTextField(
            label = "Name",
            value = name,
            onValueChange = { name = it },
            placeholder = "Your Name"
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomLabeledTextField(
            label = "E-mail Address",
            value = email,
            onValueChange = { email = it },
            placeholder = "Your E-mail",
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomLabeledTextField(
            label = "Message",
            value = message,
            onValueChange = { message = it },
            placeholder = "Your Message",
            isSingleLine = false,
            minHeight = 150.dp
        )

        Spacer(modifier = Modifier.weight(1f)) // Push button to bottom if space allows
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { 
                viewModel.onEvent(ContactUsEvent.Submit(name, email, message))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (name.isNotEmpty() && email.isNotEmpty()) BluePrimary else TextContactGray
            ),
            shape = RoundedCornerShape(8.dp),
            enabled = !isLoading
        ) {
            Text(
                text = if (isLoading) "Sending..." else "Send Message",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ----------------------------------------------------------------
// TAB 2: Social Media List
// ----------------------------------------------------------------
@Composable
fun SocialMediaTabContent(
    socialLinks: List<SocialMediaLink>,
    contactInfo: ContactInfo
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Section 1: Follow us Online
        Text(
            text = "Follow us Online",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        socialLinks.forEach { link ->
             // Determine icon and color based on key
             val (icon, color) = when (link.key.lowercase()) {
                 "facebook" -> Icons.Default.Share to Color(0xFF1877F2)
                 "whatsapp" -> Icons.Default.Phone to Color(0xFF25D366)
                 "youtube" -> Icons.Default.PlayArrow to Color(0xFFFF0000)
                 "tiktok" -> Icons.Default.Share to Color.Black
                 "twitter" -> Icons.Default.Share to Color(0xFF1DA1F2)
                 else -> Icons.Default.Share to Color.Gray
             }
             
             if (link.value != "null" && link.value.isNotBlank()) {
                 SocialItem(
                     icon = icon,
                     iconTint = color,
                     title = link.key.replaceFirstChar { it.uppercase() },
                     subtitle = link.value,
                     onClick = {
                         // Open link
                         val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(link.value))
                         try {
                             context.startActivity(intent)
                         } catch (e: Exception) {
                             // Handle error
                         }
                     }
                 )
             }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 2: Get in touch
        Text(
            text = "Get in touch",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (contactInfo.phone.isNotBlank() && contactInfo.phone != "null") {
            SocialItem(icon = Icons.Default.Phone, iconTint = BluePrimary, title = "Mobile Number", subtitle = contactInfo.phone)
        }
        if (contactInfo.email.isNotBlank() && contactInfo.email != "null") {
            SocialItem(icon = Icons.Default.Email, iconTint = BluePrimary, title = "E-mail", subtitle = contactInfo.email)
        }
        if (contactInfo.address.isNotBlank()) {
            SocialItem(icon = Icons.Default.LocationOn, iconTint = BluePrimary, title = "Location", subtitle = contactInfo.address)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ----------------------------------------------------------------
// Helper Components
// ----------------------------------------------------------------

@Composable
fun CustomLabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isSingleLine: Boolean = true,
    minHeight: androidx.compose.ui.unit.Dp = 56.dp,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight),
            placeholder = { Text(text = placeholder, color = TextContactGray) },
            shape = RoundedCornerShape(8.dp),
            singleLine = isSingleLine,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BluePrimary,
                unfocusedBorderColor = BorderGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}

@Composable
fun SocialItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(color = ItemBackground, shape = RoundedCornerShape(12.dp))
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Icon Container (White circle background)
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color.White, shape = RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Text Info
        Column {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextBlack
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = TextContactGray
            )
        }
    }
}
