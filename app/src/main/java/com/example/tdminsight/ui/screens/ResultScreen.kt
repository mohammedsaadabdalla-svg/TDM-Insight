package com.example.tdminsight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tdminsight.data.model.CalculationResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    result: CalculationResult?,
    onExplanation: () -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Results") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        if (result == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No results available")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val inTarget = result.auc24 in 400.0..600.0

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (inTarget) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (inTarget) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (inTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Column {
                        Text(
                            text = if (inTarget) "AUC₂₄ Within Target" else "AUC₂₄ Outside Target",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (inTarget) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Target: 400–600 mg·h/L",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (inTarget) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pharmacokinetic Parameters", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    ResultRow("Creatinine Clearance", "${String.format("%.2f", result.crcl)} mL/min")
                    ResultRow("Elimination Rate (Ke)", "${String.format("%.6f", result.ke)} hr⁻¹")
                    ResultRow("Half-Life (t½)", "${String.format("%.2f", result.halfLife)} hours")
                    ResultRow("Volume of Distribution", "${String.format("%.2f", result.vd)} L")
                    ResultRow("Clearance", "${String.format("%.2f", result.clearance)} L/hr")
                    HorizontalDivider()
                    ResultRow("AUC₂₄", "${String.format("%.2f", result.auc24)} mg·h/L")
                    ResultRow("AUC:MIC", "${String.format("%.2f", result.aucMic)}")
                    ResultRow("Peak (Cmax)", "${String.format("%.2f", result.cmax)} mg/L")
                    ResultRow("Trough (Cmin)", "${String.format("%.2f", result.cmin)} mg/L")
                }
            }

            Button(
                onClick = onExplanation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("View Step-by-Step Explanation")
            }

            OutlinedButton(
                onClick = onHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("New Calculation")
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }
}
