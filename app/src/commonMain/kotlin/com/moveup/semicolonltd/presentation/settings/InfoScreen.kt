package com.moveup.semicolonltd.presentation.settings

import android.webkit.WebView
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.koin.compose.viewmodel.koinViewModel
import com.moveup.semicolonltd.presentation.common.ErrorScreen
import com.moveup.semicolonltd.presentation.common.LoadingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(
    pageType: String,
    onBackClick: () -> Unit,
    viewModel: InfoViewModel = koinViewModel()
) {
    val state by viewModel.contentState.collectAsState()

    LaunchedEffect(pageType) {
        viewModel.loadContent(pageType)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val titleText = when(state) {
                        is InfoContentState.Success -> (state as InfoContentState.Success).title
                        else -> when(pageType.lowercase()) {
                            "policy" -> stringResource(Res.string.title_privacy_policy)
                            "terms" -> stringResource(Res.string.title_terms)
                            "about" -> stringResource(Res.string.title_about)
                            else -> stringResource(Res.string.title_info)
                        }
                    }
                    Text(titleText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
        ) {
            when (state) {
                is InfoContentState.Loading -> {
                    LoadingScreen()
                }
                is InfoContentState.Success -> {
                    val content = (state as InfoContentState.Success).content
                    HtmlWebView(htmlContent = content)
                }
                is InfoContentState.Error -> {
                    val message = (state as InfoContentState.Error).message
                    ErrorScreen(
                        message = message,
                        onRetry = { viewModel.loadContent(pageType) }
                    )
                }
            }
        }
    }
}

@Composable
fun HtmlWebView(htmlContent: String) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = false
                settings.defaultTextEncodingName = "utf-8"
                // Transparent background to match Compose background
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
            }
        },
        update = { webView ->
            // Wrap content in basic HTML structure to ensure proper encoding and styling
             val styledContent = """
                <html>
                <head>
                <style>
                    body { 
                        font-family: -apple-system, system-ui, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
                        font-size: 14px;
                        line-height: 1.5;
                        color: #333;
                        padding: 16px;
                        margin: 0;
                    }
                    img { max-width: 100%; height: auto; }
                </style>
                </head>
                <body>
                    $htmlContent
                </body>
                </html>
            """.trimIndent()
            
            webView.loadDataWithBaseURL(null, styledContent, "text/html", "utf-8", null)
        },
        modifier = Modifier.fillMaxSize()
    )
}

