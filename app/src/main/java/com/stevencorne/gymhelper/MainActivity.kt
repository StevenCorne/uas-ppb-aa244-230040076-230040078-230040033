package com.stevencorne.gymhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.stevencorne.gymhelper.components.BottomNavigationBar
import com.stevencorne.gymhelper.components.NavRoutes
import com.stevencorne.gymhelper.screens.EditProfileScreen
import com.stevencorne.gymhelper.screens.HomeScreen
import com.stevencorne.gymhelper.screens.ProfileScreen
import com.stevencorne.gymhelper.screens.RecommendationScreen
import com.stevencorne.gymhelper.screens.SignInScreen
import com.stevencorne.gymhelper.screens.SignUpScreen
import com.stevencorne.gymhelper.ui.theme.GymHelperTheme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymHelperTheme {
                RootNavigation()
            }
        }
    }
}

@Composable
fun RootNavigation() {
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = "signin"
    ) {


        composable("signin") {
            SignInScreen(
                onNavigateToHome = {

                    rootNavController.navigate("main") {
                        popUpTo("signin") { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    rootNavController.navigate("signup")
                }
            )
        }

        composable("signup") {
            SignUpScreen(
                onNavigateToSignIn = { rootNavController.popBackStack() },
                onNavigateToHome = {
                    rootNavController.navigate("main") {
                        popUpTo("signup") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            MainScreen(onLogout = {
                rootNavController.navigate("signin") {
                    popUpTo("main") { inclusive = true }
                }
            })
        }
    }
}


@Composable
fun MainScreen(onLogout: () -> Unit) {
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoutes.HOME) {
                HomeScreen()
            }
            composable(NavRoutes.RECOMMENDATION) {
                RecommendationScreen()
            }
            composable(NavRoutes.PROFILE) {
                ProfileScreen(
                    onNavigateToSignIn = onLogout,
                    onNavigateToEditProfile = {
                        navController.navigate("edit_profile")
                    }
                )
            }
            composable("edit_profile") {
                EditProfileScreen(
                    initialProfile = null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}