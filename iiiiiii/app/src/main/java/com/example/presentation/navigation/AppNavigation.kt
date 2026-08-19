package com.example.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.presentation.components.BottomNavBar
import com.example.presentation.screens.about.AboutScreen
import com.example.presentation.screens.admin.AdminDashboardScreen
import com.example.presentation.screens.age_progression.AgeProgressionScreen
import com.example.presentation.screens.auth.LoginScreen
import com.example.presentation.screens.auth.RegisterScreen
import com.example.presentation.screens.cases.CaseDetailsScreen
import com.example.presentation.screens.cases.MissingPersonsListScreen
import com.example.presentation.screens.home.HomeScreen
import com.example.presentation.screens.matches.MatchDetailsScreen
import com.example.presentation.screens.matches.PotentialMatchesScreen
import com.example.presentation.screens.notifications.NotificationsScreen
import com.example.presentation.screens.profile.ProfileScreen
import com.example.presentation.screens.report_person.ReportMissingPersonScreen
import com.example.presentation.screens.report_sighting.ReportSightingScreen
import com.example.presentation.screens.search.SearchFilterScreen
import com.example.presentation.screens.splash.SplashScreen
import com.example.presentation.viewmodel.AuthViewModel
import com.example.presentation.viewmodel.MatchViewModel
import com.example.presentation.viewmodel.MissingPersonViewModel
import com.example.presentation.viewmodel.NotificationViewModel
import com.example.presentation.viewmodel.SightingViewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    missingPersonViewModel: MissingPersonViewModel = viewModel(),
    sightingViewModel: SightingViewModel = viewModel(),
    matchViewModel: MatchViewModel = viewModel(),
    notificationViewModel: NotificationViewModel = viewModel()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Cases.route,
        Screen.ReportMissing.route,
        Screen.PotentialMatches.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigateToRoute = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onNavigateNext = {
                        val user = authViewModel.currentUser.value
                        if (user != null) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    authViewModel = authViewModel,
                    missingPersonViewModel = missingPersonViewModel,
                    sightingViewModel = sightingViewModel,
                    matchViewModel = matchViewModel,
                    onNavigateToReportPerson = { navController.navigate(Screen.ReportMissing.route) },
                    onNavigateToReportSighting = { navController.navigate(Screen.ReportSighting.route) },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    onNavigateToMatches = { navController.navigate(Screen.PotentialMatches.route) },
                    onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                    onNavigateToAgeProgression = { navController.navigate(Screen.AgeProgression.route) },
                    onCaseClick = { caseId ->
                        navController.navigate(Screen.CaseDetails.createRoute(caseId))
                    }
                )
            }

            composable(Screen.Cases.route) {
                MissingPersonsListScreen(
                    viewModel = missingPersonViewModel,
                    onCaseClick = { caseId ->
                        navController.navigate(Screen.CaseDetails.createRoute(caseId))
                    }
                )
            }

            composable(Screen.ReportMissing.route) {
                ReportMissingPersonScreen(
                    missingPersonViewModel = missingPersonViewModel,
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onSuccess = { caseId ->
                        navController.navigate(Screen.CaseDetails.createRoute(caseId))
                    }
                )
            }

            composable(Screen.PotentialMatches.route) {
                PotentialMatchesScreen(
                    viewModel = matchViewModel,
                    onViewCase = { caseId ->
                        navController.navigate(Screen.CaseDetails.createRoute(caseId))
                    },
                    onMatchDetails = { matchId ->
                        navController.navigate(Screen.MatchDetails.createRoute(matchId))
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    missingPersonViewModel = missingPersonViewModel,
                    onNavigateToAdmin = { navController.navigate(Screen.AdminDashboard.route) },
                    onNavigateToAbout = { navController.navigate(Screen.About.route) },
                    onNavigateToAgeProgression = { navController.navigate(Screen.AgeProgression.route) },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.ReportSighting.route) {
                ReportSightingScreen(
                    sightingViewModel = sightingViewModel,
                    missingPersonViewModel = missingPersonViewModel,
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onViewMatches = {
                        navController.navigate(Screen.PotentialMatches.route)
                    }
                )
            }

            composable(
                route = Screen.CaseDetails.route,
                arguments = listOf(navArgument("caseId") { type = NavType.StringType })
            ) { backStackEntry ->
                val caseId = backStackEntry.arguments?.getString("caseId") ?: ""
                CaseDetailsScreen(
                    caseId = caseId,
                    viewModel = missingPersonViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToTracking = { id ->
                        navController.navigate(Screen.CaseTracking.createRoute(id))
                    },
                    onNavigateToAgeProgression = {
                        navController.navigate(Screen.AgeProgression.route)
                    }
                )
            }

            composable(
                route = Screen.CaseTracking.route,
                arguments = listOf(navArgument("caseId") { type = NavType.StringType })
            ) { backStackEntry ->
                val caseId = backStackEntry.arguments?.getString("caseId") ?: ""
                com.example.presentation.screens.tracking.CaseTrackingScreen(
                    caseId = caseId,
                    viewModel = missingPersonViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.MatchDetails.route,
                arguments = listOf(navArgument("matchId") { type = NavType.StringType })
            ) { backStackEntry ->
                val matchId = backStackEntry.arguments?.getString("matchId") ?: ""
                MatchDetailsScreen(
                    matchId = matchId,
                    viewModel = matchViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onViewCase = { caseId ->
                        navController.navigate(Screen.CaseDetails.createRoute(caseId))
                    }
                )
            }

            composable(Screen.Search.route) {
                SearchFilterScreen(
                    viewModel = missingPersonViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onCaseClick = { caseId ->
                        navController.navigate(Screen.CaseDetails.createRoute(caseId))
                    }
                )
            }

            composable(Screen.AgeProgression.route) {
                AgeProgressionScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Notifications.route) {
                NotificationsScreen(
                    viewModel = notificationViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onCaseClick = { caseId ->
                        navController.navigate(Screen.CaseDetails.createRoute(caseId))
                    }
                )
            }

            composable(Screen.AdminDashboard.route) {
                AdminDashboardScreen(
                    missingPersonViewModel = missingPersonViewModel,
                    sightingViewModel = sightingViewModel,
                    matchViewModel = matchViewModel,
                    notificationViewModel = notificationViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.About.route) {
                AboutScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
