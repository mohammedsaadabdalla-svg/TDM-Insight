package com.example.tdminsight.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.tdminsight.ui.screens.*
import com.example.tdminsight.viewmodel.CalculationViewModel

@Composable
fun NavGraph(navController: NavHostController, viewModel: CalculationViewModel) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNext = { navController.navigate(Screen.PatientInput.route) }
            )
        }
        composable(Screen.PatientInput.route) {
            PatientInputScreen(
                patientData = viewModel.patientData,
                onUpdate = { viewModel.updatePatient(it) },
                onNext = { navController.navigate(Screen.CalculationInput.route) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.CalculationInput.route) {
            CalculationInputScreen(
                workflowType = viewModel.calculationInput.workflowType,
                onWorkflowChange = { viewModel.updateWorkflow(it) },
                dose = viewModel.calculationInput.dose,
                onDoseChange = { viewModel.updateDose(it) },
                interval = viewModel.calculationInput.interval,
                onIntervalChange = { viewModel.updateInterval(it) },
                infusionDuration = viewModel.calculationInput.infusionDuration,
                onInfusionDurationChange = { viewModel.updateInfusionDuration(it) },
                preDoseConc = viewModel.calculationInput.preDoseConcentration,
                onPreDoseConcChange = { viewModel.updatePreDoseConcentration(it) },
                postDoseConc = viewModel.calculationInput.postDoseConcentration,
                onPostDoseConcChange = { viewModel.updatePostDoseConcentration(it) },
                onNext = {
                    viewModel.validate()
                    navController.navigate(Screen.Review.route)
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Review.route) {
            ReviewScreen(
                input = viewModel.calculationInput,
                validationResult = viewModel.validationResult,
                onCalculate = { viewModel.calculate() },
                onNext = { navController.navigate(Screen.Result.route) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Result.route) {
            ResultScreen(
                result = viewModel.calculationResult,
                onExplanation = { navController.navigate(Screen.Explanation.route) },
                onBack = { navController.popBackStack() },
                onHome = {
                    viewModel.reset()
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                }
            )
        }
        composable(Screen.Explanation.route) {
            ExplanationScreen(
                result = viewModel.calculationResult,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
