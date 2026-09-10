package com.example.tdminsight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.tdminsight.ui.navigation.NavGraph
import com.example.tdminsight.ui.theme.TDMInsightTheme
import com.example.tdminsight.viewmodel.CalculationViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TDMInsightTheme {
                val navController = rememberNavController()
                val vm: CalculationViewModel = viewModel()
                NavGraph(navController = navController, viewModel = vm)
            }
        }
    }
}
