package com.example.tdminsight.data.model

data class CalculationInput(
    val workflowType: WorkflowType = WorkflowType.PRE,
    val patient: PatientData = PatientData(),
    val dose: Double = 0.0,
    val interval: Double = 12.0,
    val infusionDuration: Double = 1.0,
    val preDoseConcentration: Double? = null,
    val postDoseConcentration: Double? = null,
    val doseStartTime: String = "",
    val preDoseSamplingTime: String = "",
    val postDoseSamplingTime: String = ""
)
