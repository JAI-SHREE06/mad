package com.example.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String = "", val icon: ImageVector? = null) {
    object Splash : Screen("splash", "Splash")
    object Login : Screen("login", "Login")
    object Register : Screen("register", "Register")
    
    // Bottom Navigation Screens
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Cases : Screen("cases", "Cases", Icons.Default.ListAlt)
    object ReportMissing : Screen("report_missing", "Report", Icons.Default.Warning)
    object PotentialMatches : Screen("matches", "Matches", Icons.Default.Face)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)

    // Feature Screens
    object ReportSighting : Screen("report_sighting", "Report Sighting")
    object CaseDetails : Screen("case_details/{caseId}", "Case Details") {
        fun createRoute(caseId: String) = "case_details/$caseId"
    }
    object CaseTracking : Screen("case_tracking/{caseId}", "Case Tracking") {
        fun createRoute(caseId: String) = "case_tracking/$caseId"
    }
    object MatchDetails : Screen("match_details/{matchId}", "Match Details") {
        fun createRoute(matchId: String) = "match_details/$matchId"
    }
    object Search : Screen("search", "Search & Filter")
    object AgeProgression : Screen("age_progression", "AI Age Progression")
    object Notifications : Screen("notifications", "Notifications")
    object AdminDashboard : Screen("admin_dashboard", "Admin Dashboard")
    object About : Screen("about", "About ReConnect AI")
}

val BottomNavItems = listOf(
    Screen.Home,
    Screen.Cases,
    Screen.ReportMissing,
    Screen.PotentialMatches,
    Screen.Profile
)
