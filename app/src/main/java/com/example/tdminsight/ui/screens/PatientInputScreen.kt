package com.example.tdminsight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tdminsight.data.model.Gender
import com.example.tdminsight.data.model.PatientData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientInputScreen(
    patientData: PatientData,
    onUpdate: (PatientData) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var weight by remember { mutableStateOf(if (patientData.weight > 0) patientData.weight.toString() else "") }
    var height by remember { mutableStateOf(if (patientData.height > 0) patientData.height.toString() else "") }
    var age by remember { mutableStateOf(if (patientData.age > 0) patientData.age.toString() else "") }
    var gender by remember { mutableStateOf(patientData.gender) }
    var scr by remember { mutableStateOf(if (patientData.serumCreatinine > 0) patientData.serumCreatinine.toString() else "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patient Information") },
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
                text = "Enter patient demographics",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = height,
                onValueChange = { height = it },
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age (years)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = scr,
                onValueChange = { scr = it },
                label = { Text("Serum Creatinine (mg/dL)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Gender", style = MaterialTheme.typography.titleSmall)

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    selected = gender == Gender.MALE,
                    onClick = { gender = Gender.MALE },
                    label = { Text("Male") }
                )
                FilterChip(
                    selected = gender == Gender.FEMALE,
                    onClick = { gender = Gender.FEMALE },
                    label = { Text("Female") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val w = weight.toDoubleOrNull() ?: 0.0
                    val h = height.toDoubleOrNull() ?: 0.0
                    val a = age.toIntOrNull() ?: 0
                    val s = scr.toDoubleOrNull() ?: 0.0
                    onUpdate(PatientData(w, h, a, gender, s))
                    onNext()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = weight.isNotBlank() && height.isNotBlank() && age.isNotBlank() && scr.isNotBlank()
            ) {
                Text("Next")
            }
        }
    }
}
