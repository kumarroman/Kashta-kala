package com.kashtakala.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kashtakala.assistant.ui.theme.KashtaKalaTheme
import com.kashtakala.assistant.ui.screens.LoginScreen
import com.kashtakala.assistant.ui.screens.DashboardScreen
import com.kashtakala.assistant.ui.screens.CatalogScreen
import com.kashtakala.assistant.ui.screens.EstimatorScreen
import com.kashtakala.assistant.ui.screens.PortfolioScreen
import com.kashtakala.assistant.ui.screens.SplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KashtaKalaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KashtaKalaApp()
                }
            }
        }
    }
}

@Composable
fun KashtaKalaApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("dashboard") { DashboardScreen(navController) }
        composable("catalog") { CatalogScreen(navController) }
        composable("estimator") { EstimatorScreen(navController) }
        composable("portfolio") { PortfolioScreen(navController) }
    }
}
