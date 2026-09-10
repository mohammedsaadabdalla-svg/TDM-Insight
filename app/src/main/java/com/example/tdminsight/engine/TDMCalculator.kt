package com.example.tdminsight.engine

import com.example.tdminsight.data.model.*
import kotlin.math.*

class TDMCalculator {

    fun calculate(input: CalculationInput): CalculationResult {
        val crcl = calculateCrCl(input.patient)
        val ke = calculateKe(crcl)
        val halfLife = calculateHalfLife(ke)
        val vd = calculateVd(input.patient.weight)
        val clearance = calculateClearance(ke, vd)

        val steps = mutableListOf<CalculationStep>()
        steps.add(crClStep(input.patient, crcl))
        steps.add(keStep(crcl, ke))
        steps.add(halfLifeStep(ke, halfLife))
        steps.add(vdStep(input.patient.weight, vd))
        steps.add(clearanceStep(ke, vd, clearance))

        val cmax: Double
        val cmin: Double

        when (input.workflowType) {
            WorkflowType.PRE -> {
                val result = calculatePreWorkflow(input, ke, vd, clearance, crcl, halfLife, steps)
                cmax = result.first
                cmin = result.second
            }
            WorkflowType.POST -> {
                val result = calculatePostWorkflow(input, ke, vd, clearance, crcl, halfLife, steps)
                cmax = result.first
                cmin = result.second
            }
            WorkflowType.PRE_POST -> {
                val result = calculatePrePostWorkflow(input, ke, vd, clearance, crcl, halfLife, steps)
                cmax = result.first
                cmin = result.second
            }
        }

        val dailyDose = if (input.interval > 0) (input.dose * 24.0) / input.interval else 0.0
        val auc24 = if (clearance > 0) dailyDose / clearance else 0.0
        val aucMic = auc24

        steps.add(aucStep(dailyDose, clearance, auc24))

        val explanation = buildExplanation(input, steps)

        return CalculationResult(
            ke = ke,
            halfLife = halfLife,
            vd = vd,
            clearance = clearance,
            auc24 = auc24,
            aucMic = aucMic,
            cmax = cmax,
            cmin = cmin,
            crcl = crcl,
            steps = steps,
            explanation = explanation
        )
    }

    fun calculateCrCl(patient: PatientData): Double {
        if (patient.serumCreatinine <= 0) return 0.0
        val weight = patient.weight
        val crCl = ((140.0 - patient.age) * weight) / (patient.serumCreatinine * 72.0)
        return if (patient.gender == Gender.FEMALE) crCl * 0.85 else crCl
    }

    fun calculateKe(crCl: Double): Double {
        val cappedCrCl = minOf(crCl, 120.0)
        return (0.00083 * cappedCrCl) + 0.0044
    }

    fun calculateHalfLife(ke: Double): Double {
        return if (ke > 0) 0.693 / ke else 0.0
    }

    fun calculateVd(weight: Double): Double {
        return weight * 0.7
    }

    fun calculateClearance(ke: Double, vd: Double): Double {
        return ke * vd
    }

    fun calculateCmax(dose: Double, tInf: Double, vd: Double, ke: Double): Double {
        if (ke <= 0 || vd <= 0 || tInf <= 0) return 0.0
        return (dose / (tInf * vd * ke)) * (1.0 - exp(-ke * tInf))
    }

    fun calculateCmin(cmax: Double, ke: Double, tau: Double, tInf: Double): Double {
        if (ke <= 0) return 0.0
        return cmax * exp(-ke * (tau - tInf))
    }

    private fun calculatePreWorkflow(
        input: CalculationInput, ke: Double, vd: Double,
        clearance: Double, crCl: Double, halfLife: Double,
        steps: MutableList<CalculationStep>
    ): Pair<Double, Double> {
        val trough = input.preDoseConcentration ?: 0.0
        val cmax = calculateCmax(input.dose, input.infusionDuration, vd, ke)
        val cmin = trough

        steps.add(concentrationStep("Pre-dose (Trough)", trough, "mg/L"))
        steps.add(concentrationStep("Estimated Peak", cmax, "mg/L"))

        return Pair(cmax, cmin)
    }

    private fun calculatePostWorkflow(
        input: CalculationInput, ke: Double, vd: Double,
        clearance: Double, crCl: Double, halfLife: Double,
        steps: MutableList<CalculationStep>
    ): Pair<Double, Double> {
        val postConc = input.postDoseConcentration ?: 0.0
        val cmax = calculateCmax(input.dose, input.infusionDuration, vd, ke)
        val cmin = postConc

        steps.add(concentrationStep("Post-dose Concentration", postConc, "mg/L"))
        steps.add(concentrationStep("Estimated Peak", cmax, "mg/L"))

        return Pair(cmax, cmin)
    }

    private fun calculatePrePostWorkflow(
        input: CalculationInput, ke: Double, vd: Double,
        clearance: Double, crCl: Double, halfLife: Double,
        steps: MutableList<CalculationStep>
    ): Pair<Double, Double> {
        val preConc = input.preDoseConcentration ?: 0.0
        val postConc = input.postDoseConcentration ?: 0.0

        val cmax = calculateCmax(input.dose, input.infusionDuration, vd, ke)
        val cmin = preConc

        steps.add(concentrationStep("Pre-dose (Trough)", preConc, "mg/L"))
        steps.add(concentrationStep("Post-dose Concentration", postConc, "mg/L"))
        steps.add(concentrationStep("Calculated Peak", cmax, "mg/L"))

        return Pair(cmax, cmin)
    }

    private fun crClStep(patient: PatientData, crCl: Double): CalculationStep {
        val genderFactor = if (patient.gender == Gender.FEMALE) " × 0.85" else ""
        return CalculationStep(
            label = "Creatinine Clearance (CrCl)",
            formula = "[(140 - age) × weight] / (SCr × 72)$genderFactor",
            inputValues = mapOf(
                "Age" to "${patient.age} years",
                "Weight" to "${patient.weight} kg",
                "Serum Creatinine" to "${patient.serumCreatinine} mg/dL",
                "Gender" to patient.gender.displayName
            ),
            outputValue = String.format("%.2f", crCl),
            unit = "mL/min"
        )
    }

    private fun keStep(crCl: Double, ke: Double): CalculationStep {
        val cappedCrCl = minOf(crCl, 120.0)
        return CalculationStep(
            label = "Elimination Rate Constant (Ke)",
            formula = "(0.00083 × CrCl) + 0.0044",
            inputValues = mapOf(
                "CrCl" to "${String.format("%.2f", cappedCrCl)} mL/min" +
                        if (crCl > 120) " (capped at 120)" else ""
            ),
            outputValue = String.format("%.6f", ke),
            unit = "hr⁻¹"
        )
    }

    private fun halfLifeStep(ke: Double, halfLife: Double): CalculationStep {
        return CalculationStep(
            label = "Half-Life (t½)",
            formula = "0.693 / Ke",
            inputValues = mapOf("Ke" to "${String.format("%.6f", ke)} hr⁻¹"),
            outputValue = String.format("%.2f", halfLife),
            unit = "hours"
        )
    }

    private fun vdStep(weight: Double, vd: Double): CalculationStep {
        return CalculationStep(
            label = "Volume of Distribution (Vd)",
            formula = "weight × 0.7 L/kg",
            inputValues = mapOf("Weight" to "$weight kg"),
            outputValue = String.format("%.2f", vd),
            unit = "L"
        )
    }

    private fun clearanceStep(ke: Double, vd: Double, clearance: Double): CalculationStep {
        return CalculationStep(
            label = "Clearance (Cl)",
            formula = "Ke × Vd",
            inputValues = mapOf(
                "Ke" to "${String.format("%.6f", ke)} hr⁻¹",
                "Vd" to "${String.format("%.2f", vd)} L"
            ),
            outputValue = String.format("%.2f", clearance),
            unit = "L/hr"
        )
    }

    private fun aucStep(dailyDose: Double, clearance: Double, auc24: Double): CalculationStep {
        return CalculationStep(
            label = "AUC₂₄",
            formula = "Total daily dose / Cl",
            inputValues = mapOf(
                "Daily Dose" to "${String.format("%.0f", dailyDose)} mg",
                "Cl" to "${String.format("%.2f", clearance)} L/hr"
            ),
            outputValue = String.format("%.2f", auc24),
            unit = "mg·h/L"
        )
    }

    private fun concentrationStep(label: String, value: Double, unit: String): CalculationStep {
        return CalculationStep(
            label = label,
            formula = "Measured / Estimated",
            inputValues = emptyMap(),
            outputValue = String.format("%.2f", value),
            unit = unit
        )
    }

    private fun buildExplanation(input: CalculationInput, steps: List<CalculationStep>): String {
        val sb = StringBuilder()
        sb.appendLine("=== TDM Insight Calculation Explanation ===")
        sb.appendLine()
        sb.appendLine("Workflow: ${input.workflowType.displayName}")
        sb.appendLine("Dose: ${input.dose} mg over ${input.infusionDuration} hours")
        sb.appendLine("Interval: every ${input.interval} hours")
        sb.appendLine()
        sb.appendLine("--- Step-by-Step Calculation ---")
        sb.appendLine()
        for ((index, step) in steps.withIndex()) {
            sb.appendLine("${index + 1}. ${step.label}")
            sb.appendLine("   Formula: ${step.formula}")
            if (step.inputValues.isNotEmpty()) {
                sb.appendLine("   Inputs:")
                for ((key, value) in step.inputValues) {
                    sb.appendLine("     - $key: $value")
                }
            }
            sb.appendLine("   Result: ${step.outputValue} ${step.unit}")
            sb.appendLine()
        }
        sb.appendLine("--- Therapeutic Target ---")
        sb.appendLine("AUC₂₄ Target: 400–600 mg·h/L")
        sb.appendLine("Trough Target: 15–20 mg/L")
        return sb.toString()
    }
}
