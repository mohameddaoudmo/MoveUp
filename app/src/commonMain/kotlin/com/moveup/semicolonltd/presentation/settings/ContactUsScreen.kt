package com.moveup.semicolonltd.presentation.settings

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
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
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.moveup.semicolonltd.presentation.home.TextBlack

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
    viewModel: ContactUsViewModel = org.koin.compose.viewmodel.koinViewModel()
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(stringResource(Res.string.tab_contact_us), stringResource(Res.string.tab_social_media))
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
                        text = stringResource(Res.string.title_contact_social),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.settings_back_desc),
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
            label = stringResource(Res.string.label_name),
            value = name,
            onValueChange = { name = it },
            placeholder = stringResource(Res.string.hint_your_name)
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomLabeledTextField(
            label = stringResource(Res.string.label_email_address),
            value = email,
            onValueChange = { email = it },
            placeholder = stringResource(Res.string.hint_your_email),
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomLabeledTextField(
            label = stringResource(Res.string.label_message),
            value = message,
            onValueChange = { message = it },
            placeholder = stringResource(Res.string.hint_your_message),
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
                text = if (isLoading) stringResource(Res.string.btn_sending) else stringResource(Res.string.btn_send_message),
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
    val errorUnableOpen = stringResource(Res.string.error_unable_open)
    val errorUnableDialer = stringResource(Res.string.error_unable_dialer)
    val errorUnableEmail = stringResource(Res.string.error_unable_email)
    val errorUnableMaps = stringResource(Res.string.error_unable_maps)
    
    // Convert API list to a map for easy lookup
    val socialLinksMap = socialLinks.associate { it.key.lowercase() to it.value }
    
    // Define fixed list of social media platforms in the desired order
    val fixedSocialMedia = listOf(
        Triple("facebook", com.moveup.semicolonltd.generated.resources.Res.drawable.facebook, "Move-Up"),
        Triple("whatsapp", com.moveup.semicolonltd.generated.resources.Res.drawable.whatsapp, "+43 664 1275566"),
        Triple("youtube", com.moveup.semicolonltd.generated.resources.Res.drawable.youtube, "Move-Up"),
        Triple("tiktok", com.moveup.semicolonltd.generated.resources.Res.drawable.tiktok, "@Move-Up")
    )
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Section 1: Follow us Online
        Text(
            text = stringResource(Res.string.section_follow_online),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Display fixed list of social media with data from API
        fixedSocialMedia.forEach { (key, iconRes, defaultSubtitle) ->
            // Get the value from API, or use default if not available
            val value = socialLinksMap[key] ?: defaultSubtitle
            
            SocialItemWithDrawable(
                iconRes = iconRes,
                title = key.replaceFirstChar { it.uppercase() },
                subtitle = if (value != "null" && value.isNotBlank()) value else defaultSubtitle,
                onClick = {
                    // Create platform-specific intent to open native app or web fallback
                    val uri = when (key.lowercase()) {
                        "facebook" -> {
                            // Try to open Facebook app, fallback to web
                            val pageUrl = if (value.startsWith("http")) value else "https://facebook.com/$value"
                            android.net.Uri.parse(pageUrl)
                        }
                        "whatsapp" -> {
                            // Open WhatsApp with phone number
                            val phone = value.replace("+", "").replace(" ", "").replace("-", "")
                            android.net.Uri.parse("https://wa.me/$phone")
                        }
                        "youtube" -> {
                            // Open YouTube
                            val youtubeUrl = if (value.startsWith("http")) value else "https://youtube.com/@$value"
                            android.net.Uri.parse(youtubeUrl)
                        }
                        "tiktok" -> {
                            // Open TikTok
                            val tiktokUrl = if (value.startsWith("http")) value else "https://tiktok.com/@${value.removePrefix("@")}"
                            android.net.Uri.parse(tiktokUrl)
                        }
                        else -> android.net.Uri.parse(value)
                    }
                    
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, errorUnableOpen.replace("%s", key), android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 2: Get in touch
        Text(
            text = stringResource(Res.string.section_get_in_touch),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (contactInfo.phone.isNotBlank() && contactInfo.phone != "null") {
            SocialItem(
                icon = Icons.Default.Phone, 
                iconTint = BluePrimary, 
                title = stringResource(Res.string.label_mobile_number), 
                subtitle = contactInfo.phone,
                onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                        data = android.net.Uri.parse("tel:${contactInfo.phone}")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, errorUnableDialer, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
        if (contactInfo.email.isNotBlank() && contactInfo.email != "null") {
            SocialItem(
                icon = Icons.Default.Email, 
                iconTint = BluePrimary, 
                title = stringResource(Res.string.label_email_short), 
                subtitle = contactInfo.email,
                onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                        data = android.net.Uri.parse("mailto:${contactInfo.email}")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, errorUnableEmail, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
        if (contactInfo.address.isNotBlank()) {
            SocialItem(
                icon = Icons.Default.LocationOn, 
                iconTint = BluePrimary, 
                title = stringResource(Res.string.label_location_short), 
                subtitle = contactInfo.address,
                onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                         data = android.net.Uri.parse("geo:0,0?q=${android.net.Uri.encode(contactInfo.address)}")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, errorUnableMaps, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            )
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

@Composable
fun SocialItemWithDrawable(
    iconRes: org.jetbrains.compose.resources.DrawableResource,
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
                painter = painterResource( iconRes),
                contentDescription = title,
                tint = Color.Unspecified,  // Use original colors from drawable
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






