package com.moveup.semicolonltd.presentation.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import platform.WebKit.WKWebView

@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
@Composable
actual fun HtmlWebView(htmlContent: String) {
    UIKitView(
        factory = {
            WKWebView()
        },
        update = { webView ->
            val styledContent = """
                <html>
                <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body { 
                        font-family: -apple-system, system-ui;
                        font-size: 14px;
                        line-height: 1.5;
                        color: #333;
                        padding: 16px;
                        margin: 0;
                    }
                </style>
                </head>
                <body>
                    $htmlContent
                </body>
                </html>
            """.trimIndent()
            webView.loadHTMLString(styledContent, null)
        },
        modifier = Modifier.fillMaxSize()
    )
}
