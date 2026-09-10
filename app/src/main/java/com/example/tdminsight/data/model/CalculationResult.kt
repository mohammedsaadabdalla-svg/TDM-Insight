package com.example.tdminsight.data.model

data class CalculationResult(
    val ke: Double,
    val halfLife: Double,
    val vd: Double,
    val clearance: Double,
    val auc24: Double,
    val aucMic: Double,
    val cmax: Double,
    val cmin: Double,
    val crcl: Double,
    val steps: List<CalculationStep>,
    val explanation: String
)

data class CalculationStep(
    val label: String,
    val formula: String,
    val inputValues: Map<String, String>,
    val outputValue: String,
    val unit: String
)
