package com.moveup.semicolonltd.presentation.settings

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
actual fun HtmlWebView(htmlContent: String) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = false
                settings.defaultTextEncodingName = "utf-8"
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
            }
        },
        update = { webView ->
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
