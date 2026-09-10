package com.example.tdminsight.validation

import com.example.tdminsight.data.model.*

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val errors: List<ValidationError>) : ValidationResult()
}

data class ValidationError(
    val field: String,
    val message: String,
    val severity: ErrorSeverity = ErrorSeverity.ERROR
)

enum class ErrorSeverity { ERROR, WARNING }

class InputValidator {

    fun validate(input: CalculationInput): ValidationResult {
        val errors = mutableListOf<ValidationError>()

        errors.addAll(validatePatient(input.patient))
        errors.addAll(validateDose(input))
        errors.addAll(validateConcentrations(input))
        errors.addAll(validateTiming(input))

        val fatalErrors = errors.filter { it.severity == ErrorSeverity.ERROR }
        return if (fatalErrors.isEmpty()) ValidationResult.Valid
        else ValidationResult.Invalid(errors)
    }

    private fun validatePatient(patient: PatientData): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (patient.weight <= 0) errors.add(ValidationError("Weight", "Weight must be greater than 0"))
        if (patient.weight > 300) errors.add(ValidationError("Weight", "Weight seems unusually high", ErrorSeverity.WARNING))
        if (patient.height <= 0) errors.add(ValidationError("Height", "Height must be greater than 0"))
        if (patient.age <= 0) errors.add(ValidationError("Age", "Age must be greater than 0"))
        if (patient.age > 120) errors.add(ValidationError("Age", "Age seems unusually high", ErrorSeverity.WARNING))
        if (patient.serumCreatinine <= 0) errors.add(ValidationError("Serum Creatinine", "Serum creatinine must be greater than 0"))
        if (patient.serumCreatinine > 20) errors.add(ValidationError("Serum Creatinine", "Serum creatinine seems unusually high", ErrorSeverity.WARNING))

        return errors
    }

    private fun validateDose(input: CalculationInput): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (input.dose <= 0) errors.add(ValidationError("Dose", "Dose must be greater than 0"))
        if (input.dose > 5000) errors.add(ValidationError("Dose", "Dose seems unusually high (max typical: 3000 mg)", ErrorSeverity.WARNING))
        if (input.interval <= 0) errors.add(ValidationError("Interval", "Dosing interval must be greater than 0"))
        if (input.infusionDuration <= 0) errors.add(ValidationError("Infusion Duration", "Infusion duration must be greater than 0"))
        if (input.infusionDuration >= input.interval) {
            errors.add(ValidationError("Infusion Duration", "Infusion duration must be less than dosing interval"))
        }

        return errors
    }

    private fun validateConcentrations(input: CalculationInput): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        when (input.workflowType) {
            WorkflowType.PRE -> {
                if (input.preDoseConcentration == null || input.preDoseConcentration <= 0) {
                    errors.add(ValidationError("Pre-dose Concentration", "Pre-dose concentration is required for Pre workflow"))
                }
                if ((input.preDoseConcentration ?: 0.0) > 100) {
                    errors.add(ValidationError("Pre-dose Concentration", "Concentration seems unusually high", ErrorSeverity.WARNING))
                }
            }
            WorkflowType.POST -> {
                if (input.postDoseConcentration == null || input.postDoseConcentration <= 0) {
                    errors.add(ValidationError("Post-dose Concentration", "Post-dose concentration is required for Post workflow"))
                }
                if ((input.postDoseConcentration ?: 0.0) > 100) {
                    errors.add(ValidationError("Post-dose Concentration", "Concentration seems unusually high", ErrorSeverity.WARNING))
                }
            }
            WorkflowType.PRE_POST -> {
                if (input.preDoseConcentration == null || input.preDoseConcentration <= 0) {
                    errors.add(ValidationError("Pre-dose Concentration", "Pre-dose concentration is required"))
                }
                if (input.postDoseConcentration == null || input.postDoseConcentration <= 0) {
                    errors.add(ValidationError("Post-dose Concentration", "Post-dose concentration is required"))
                }
            }
        }

        return errors
    }

    private fun validateTiming(input: CalculationInput): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (input.doseStartTime.isBlank()) {
            errors.add(ValidationError("Dose Start Time", "Dose start time is required", ErrorSeverity.WARNING))
        }

        return errors
    }
}
