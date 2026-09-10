package com.example.tdminsight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tdminsight.data.model.WorkflowType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationInputScreen(
    workflowType: WorkflowType,
    onWorkflowChange: (WorkflowType) -> Unit,
    dose: Double,
    onDoseChange: (Double) -> Unit,
    interval: Double,
    onIntervalChange: (Double) -> Unit,
    infusionDuration: Double,
    onInfusionDurationChange: (Double) -> Unit,
    preDoseConc: Double?,
    onPreDoseConcChange: (Double?) -> Unit,
    postDoseConc: Double?,
    onPostDoseConcChange: (Double?) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var doseText by remember { mutableStateOf(if (dose > 0) dose.toString() else "") }
    var intervalText by remember { mutableStateOf(if (interval > 0) interval.toString() else "12") }
    var infusionText by remember { mutableStateOf(if (infusionDuration > 0) infusionDuration.toString() else "1") }
    var preConcText by remember { mutableStateOf(preDoseConc?.toString() ?: "") }
    var postConcText by remember { mutableStateOf(postDoseConc?.toString() ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculation Inputs") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Select workflow and enter dosing information",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Workflow Type", style = MaterialTheme.typography.titleSmall)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkflowType.entries.forEach { type ->
                    FilterChip(
                        selected = workflowType == type,
                        onClick = { onWorkflowChange(type) },
                        label = { Text(type.displayName, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = "Target Info",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Column {
                        Text(
                            "Target AUC₂₄: 400–600 mg·h/L",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "Vancomycin AUC/MIC ≥ 400 for efficacy",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            HorizontalDivider()

            OutlinedTextField(
                value = doseText,
                onValueChange = { doseText = it },
                label = { Text("Dose (mg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = intervalText,
                onValueChange = { intervalText = it },
                label = { Text("Dosing Interval (hours)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = infusionText,
                onValueChange = { infusionText = it },
                label = { Text("Infusion Duration (hours)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (workflowType == WorkflowType.PRE || workflowType == WorkflowType.PRE_POST) {
                OutlinedTextField(
                    value = preConcText,
                    onValueChange = { preConcText = it },
                    label = { Text("Pre-dose (Trough) Concentration (mg/L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            if (workflowType == WorkflowType.POST || workflowType == WorkflowType.PRE_POST) {
                OutlinedTextField(
                    value = postConcText,
                    onValueChange = { postConcText = it },
                    label = { Text("Post-dose Concentration (mg/L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onDoseChange(doseText.toDoubleOrNull() ?: 0.0)
                    onIntervalChange(intervalText.toDoubleOrNull() ?: 12.0)
                    onInfusionDurationChange(infusionText.toDoubleOrNull() ?: 1.0)
                    when (workflowType) {
                        WorkflowType.PRE -> onPreDoseConcChange(preConcText.toDoubleOrNull())
                        WorkflowType.POST -> onPostDoseConcChange(postConcText.toDoubleOrNull())
                        WorkflowType.PRE_POST -> {
                            onPreDoseConcChange(preConcText.toDoubleOrNull())
                            onPostDoseConcChange(postConcText.toDoubleOrNull())
                        }
                    }
                    onNext()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = doseText.isNotBlank() && intervalText.isNotBlank() && infusionText.isNotBlank()
            ) {
                Text("Review Inputs")
            }
        }
    }
}
