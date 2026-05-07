package com.lewis.hazardalert.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lewis.hazardalert.ui.screens.auth.LoginScreen
import com.lewis.hazardalert.ui.screens.auth.RegisterScreen
import com.lewis.hazardalert.ui.screens.home.HomeScaffold
import com.lewis.hazardalert.ui.screens.onboarding.OnboardingScreen1
import com.lewis.hazardalert.ui.screens.onboarding.OnboardingScreen2
import com.lewis.hazardalert.ui.screens.onboarding.OnboardingScreen3
import com.lewis.hazardalert.ui.screens.splash.SplashScreen
import com.lewis.hazardalert.utils.PreferencesManager

@Composable
fun HazardAlertNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val prefs = PreferencesManager(context)

    // Decide start destination based on onboarding/auth state
    val startDest = when {
        !prefs.onboardingDone -> ROUT_SPLASH
        else                  -> ROUT_SCAFFOLD
    }

    NavHost(navController = navController, startDestination = startDest) {
        composable(ROUT_SPLASH)      { SplashScreen(navController) }
        composable(ROUT_ONBOARDING1) { OnboardingScreen1(navController) }
        composable(ROUT_ONBOARDING2) { OnboardingScreen2(navController) }
        composable(ROUT_ONBOARDING3) { OnboardingScreen3(navController) }
        composable(ROUT_LOGIN)       { LoginScreen(navController) }
        composable(ROUT_REGISTER)    { RegisterScreen(navController) }
        composable(ROUT_SCAFFOLD)    { HomeScaffold(navController) }
    }
}
