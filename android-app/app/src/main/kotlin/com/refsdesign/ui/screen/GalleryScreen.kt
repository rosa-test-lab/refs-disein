package com.refsdesign.ui.screen

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.refsdesign.ui.navigation.Screen

// ─────────────────────────────────────────────────────────────────────────────
// GalleryScreen — Phase 0: renders the HTML mockup gallery in a full-screen
// WebView. Taps on the screen-* links navigate to matching Compose routes so
// the nav graph is exercised even before the real Compose screens are built.
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GalleryScreen(navController: NavController) {

    // Intercept mockup link clicks → forward to Compose nav
    val routeMap = mapOf(
        "screen-gallery.html"      to Screen.Gallery.route,
        "screen-categories.html"   to Screen.Categories.route,
        "screen-detail.html"       to "detail/0",
        "screen-pinterest.html"    to Screen.Pinterest.route,
        "screen-portfolio.html"    to Screen.Portfolio.route,
        "screen-before-after.html" to "before_after/0",
        "screen-search.html"       to Screen.Search.route,
        "screen-classifier.html"   to "classifier/0",
        "screen-settings.html"     to Screen.Settings.route,
    )

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled  = true
                    settings.allowFileAccessFromFileURLs = true
                    settings.allowUniversalAccessFromFileURLs = true
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean {
                            val url  = request.url.toString()
                            val file = url.substringAfterLast("/")
                            val route = routeMap[file]
                            return if (route != null) {
                                navController.navigate(route) { launchSingleTop = true }
                                true
                            } else false
                        }
                    }
                    loadUrl("file:///android_asset/mockups/screen-gallery.html")
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// MockupViewerScreen — generic full-screen WebView for any HTML mockup page.
// Used for all screens not yet replaced by real Compose implementations.
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MockupViewerScreen(page: String, navController: NavController) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled  = true
                    settings.allowFileAccessFromFileURLs = true
                    settings.allowUniversalAccessFromFileURLs = true
                    webChromeClient = WebChromeClient()
                    webViewClient   = WebViewClient()
                    loadUrl("file:///android_asset/mockups/$page")
                }
            }
        )
    }
}
