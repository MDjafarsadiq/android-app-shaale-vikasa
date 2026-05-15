package com.mindmatrix.shaalevikas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.shaalevikas.data.SchoolRepository
import com.mindmatrix.shaalevikas.ui.screens.*

sealed class Screen(val route: String, val title: String) {
    object NeedsDashboard : Screen("needs_dashboard", "Needs Dashboard")
    object DonorHall : Screen("donor_hall", "Donor Hall of Fame")
    object ImpactPhotos : Screen("impact_photos", "Impact Photos")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShaaleVikasApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val repository = remember { SchoolRepository(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
                    val title = when (currentRoute) {
                        Screen.NeedsDashboard.route -> Screen.NeedsDashboard.title
                        Screen.DonorHall.route -> Screen.DonorHall.title
                        Screen.ImpactPhotos.route -> Screen.ImpactPhotos.title
                        else -> "Shaale-Vikas"
                    }
                    Text(title)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Needs Dashboard") },
                    label = { Text("Needs") },
                    selected = currentRoute == Screen.NeedsDashboard.route,
                    onClick = {
                        navController.navigate(Screen.NeedsDashboard.route) {
                            popUpTo(Screen.NeedsDashboard.route) { inclusive = true }
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Star, contentDescription = "Donors") },
                    label = { Text("Donors") },
                    selected = currentRoute == Screen.DonorHall.route,
                    onClick = {
                        navController.navigate(Screen.DonorHall.route) {
                            popUpTo(Screen.NeedsDashboard.route)
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Impact") },
                    label = { Text("Impact") },
                    selected = currentRoute == Screen.ImpactPhotos.route,
                    onClick = {
                        navController.navigate(Screen.ImpactPhotos.route) {
                            popUpTo(Screen.NeedsDashboard.route)
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.NeedsDashboard.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.NeedsDashboard.route) {
                NeedsDashboardScreen(repository = repository)
            }
            composable(Screen.DonorHall.route) {
                DonorHallScreen(repository = repository)
            }
            composable(Screen.ImpactPhotos.route) {
                ImpactPhotosScreen(repository = repository)
            }
        }
    }
}
