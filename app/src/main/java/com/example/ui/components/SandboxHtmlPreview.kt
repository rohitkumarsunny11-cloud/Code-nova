package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.LocalCodeNovaColors

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SandboxHtmlPreview(
  htmlContent: String,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current
  Column(
    modifier =
      modifier
        .clip(MaterialTheme.shapes.small)
        .border(1.dp, ext.border, MaterialTheme.shapes.small)
        .background(ext.editorBg)
  ) {
    Text(
      text = "SANDBOXED HTML/CSS PREVIEW (file & network access disabled)",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
    )
    Box(modifier = Modifier.fillMaxSize()) {
      AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
          WebView(ctx).apply {
            settings.apply {
              javaScriptEnabled = true
              allowFileAccess = false
              allowContentAccess = false
              @Suppress("DEPRECATION")
              allowFileAccessFromFileURLs = false
              @Suppress("DEPRECATION")
              allowUniversalAccessFromFileURLs = false
              domStorageEnabled = false
              cacheMode = WebSettings.LOAD_NO_CACHE
              blockNetworkLoads = true
            }
            webViewClient =
              object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                  view: WebView?,
                  request: WebResourceRequest?,
                ): Boolean = true
              }
            loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
          }
        },
        update = { webView ->
          webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        },
      )
    }
  }
}
