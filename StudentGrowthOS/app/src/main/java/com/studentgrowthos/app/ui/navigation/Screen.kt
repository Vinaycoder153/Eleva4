package com.studentgrowthos.app.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object SignUp : Screen("signup")
    data object Dashboard : Screen("dashboard")
    data object Tasks : Screen("tasks")
    data object Attendance : Screen("attendance")
    data object Habits : Screen("habits")
    data object Dsa : Screen("dsa")
    data object StudyPlanner : Screen("study_planner")
    data object AiAssistant : Screen("ai_assistant")
    data object Analytics : Screen("analytics")
}
