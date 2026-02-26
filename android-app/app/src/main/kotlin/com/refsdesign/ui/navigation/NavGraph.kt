package com.refsdesign.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.refsdesign.ui.screen.GalleryScreen
import com.refsdesign.ui.screen.MockupViewerScreen

sealed class Screen(val route: String) {
    object Gallery        : Screen("gallery")
    object Categories     : Screen("categories")
    object Detail         : Screen("detail/{imageId}") {
        fun createRoute(imageId: Long) = "detail/$imageId"
    }
    object Pinterest      : Screen("pinterest")
    object Portfolio      : Screen("portfolio")
    object BeforeAfter    : Screen("before_after/{portfolioId}") {
        fun createRoute(portfolioId: Long) = "before_after/$portfolioId"
    }
    object Search         : Screen("search")
    object Classifier     : Screen("classifier/{imageId}") {
        fun createRoute(imageId: Long) = "classifier/$imageId"
    }
    object Settings       : Screen("settings")

    // Mockup viewer — used at Phase 0 before Compose screens are built
    object MockupViewer   : Screen("mockup/{page}") {
        fun createRoute(page: String) = "mockup/$page"
    }
}

@Composable
fun RefsNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Gallery.route
    ) {
        composable(Screen.Gallery.route) {
            GalleryScreen(navController = navController)
        }

        // Individual feature screens — implemented in later phases.
        // Until then each navigates to the matching HTML mockup via WebView.
        composable(Screen.Categories.route) {
            MockupViewerScreen(page = "screen-categories.html", navController = navController)
        }
        composable(Screen.Detail.route) {
            MockupViewerScreen(page = "screen-detail.html", navController = navController)
        }
        composable(Screen.Pinterest.route) {
            MockupViewerScreen(page = "screen-pinterest.html", navController = navController)
        }
        composable(Screen.Portfolio.route) {
            MockupViewerScreen(page = "screen-portfolio.html", navController = navController)
        }
        composable(Screen.BeforeAfter.route) {
            MockupViewerScreen(page = "screen-before-after.html", navController = navController)
        }
        composable(Screen.Search.route) {
            MockupViewerScreen(page = "screen-search.html", navController = navController)
        }
        composable(Screen.Classifier.route) {
            MockupViewerScreen(page = "screen-classifier.html", navController = navController)
        }
        composable(Screen.Settings.route) {
            MockupViewerScreen(page = "screen-settings.html", navController = navController)
        }
        composable(Screen.MockupViewer.route) { backStack ->
            val page = backStack.arguments?.getString("page") ?: "index.html"
            MockupViewerScreen(page = page, navController = navController)
        }
    }
}
