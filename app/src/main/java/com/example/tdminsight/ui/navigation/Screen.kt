package com.example.tdminsight.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object PatientInput : Screen("patient_input")
    object CalculationInput : Screen("calculation_input")
    object Review : Screen("review")
    object Result : Screen("result")
    object Explanation : Screen("explanation")
}
