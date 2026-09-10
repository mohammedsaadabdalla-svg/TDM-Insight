package com.example.tdminsight.validation

import com.example.tdminsight.data.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class InputValidatorTest {

    private lateinit var validator: InputValidator

    @Before
    fun setUp() {
        validator = InputValidator()
    }

    private fun validPatient() = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2)

    private fun validInput() = CalculationInput(
        workflowType = WorkflowType.PRE,
        patient = validPatient(),
        dose = 1000.0,
        interval = 12.0,
        infusionDuration = 1.0,
        preDoseConcentration = 15.0
    )

    // ===== Valid input tests =====

    @Test
    fun `Valid input returns Valid`() {
        val result = validator.validate(validInput())
        assertTrue("Should be Valid", result is ValidationResult.Valid)
    }

    @Test
    fun `Valid POST input returns Valid`() {
        val input = CalculationInput(
            workflowType = WorkflowType.POST,
            patient = validPatient(),
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            postDoseConcentration = 25.0
        )
        assertTrue(validator.validate(input) is ValidationResult.Valid)
    }

    @Test
    fun `Valid PRE_POST input returns Valid`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE_POST,
            patient = validPatient(),
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 15.0,
            postDoseConcentration = 25.0
        )
        assertTrue(validator.validate(input) is ValidationResult.Valid)
    }

    // ===== Weight validation =====

    @Test
    fun `Zero weight is an error`() {
        val patient = validPatient().copy(weight = 0.0)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Weight" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `Negative weight is an error`() {
        val patient = validPatient().copy(weight = -10.0)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Weight" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `Weight above 300 is a warning`() {
        val patient = validPatient().copy(weight = 350.0)
        val result = validator.validate(validInput().copy(patient = patient))
        // Warnings only -> should be Valid (since we filter errors by severity)
        assertTrue("Weight > 300 should be warning only, got: $result", result is ValidationResult.Valid)
    }

    // ===== Height validation =====

    @Test
    fun `Zero height is an error`() {
        val patient = validPatient().copy(height = 0.0)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Height" && it.severity == ErrorSeverity.ERROR })
    }

    // ===== Age validation =====

    @Test
    fun `Zero age is an error`() {
        val patient = validPatient().copy(age = 0)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Age" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `Negative age is an error`() {
        val patient = validPatient().copy(age = -5)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `Age above 120 is a warning`() {
        val patient = validPatient().copy(age = 130)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue("Age > 120 should be warning only, got: $result", result is ValidationResult.Valid)
    }

    // ===== Serum Creatinine validation =====

    @Test
    fun `Zero SCR is an error`() {
        val patient = validPatient().copy(serumCreatinine = 0.0)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Serum Creatinine" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `Negative SCR is an error`() {
        val patient = validPatient().copy(serumCreatinine = -1.0)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `SCR above 20 is a warning`() {
        val patient = validPatient().copy(serumCreatinine = 25.0)
        val result = validator.validate(validInput().copy(patient = patient))
        assertTrue("SCR > 20 should be warning only, got: $result", result is ValidationResult.Valid)
    }

    // ===== Dose validation =====

    @Test
    fun `Zero dose is an error`() {
        val result = validator.validate(validInput().copy(dose = 0.0))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Dose" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `Negative dose is an error`() {
        val result = validator.validate(validInput().copy(dose = -500.0))
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `Dose above 5000 is a warning`() {
        val result = validator.validate(validInput().copy(dose = 6000.0))
        assertTrue("Dose > 5000 should be warning only, got: $result", result is ValidationResult.Valid)
    }

    // ===== Interval validation =====

    @Test
    fun `Zero interval is an error`() {
        val result = validator.validate(validInput().copy(interval = 0.0))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Interval" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `Negative interval is an error`() {
        val result = validator.validate(validInput().copy(interval = -12.0))
        assertTrue(result is ValidationResult.Invalid)
    }

    // ===== Infusion Duration validation =====

    @Test
    fun `Zero infusion duration is an error`() {
        val result = validator.validate(validInput().copy(infusionDuration = 0.0))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Infusion Duration" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `Infusion duration equal to interval is an error`() {
        val result = validator.validate(validInput().copy(infusionDuration = 12.0, interval = 12.0))
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any {
            it.field == "Infusion Duration" && it.message.contains("less than")
        })
    }

    @Test
    fun `Infusion duration greater than interval is an error`() {
        val result = validator.validate(validInput().copy(infusionDuration = 13.0, interval = 12.0))
        assertTrue(result is ValidationResult.Invalid)
    }

    // ===== Concentration validation by workflow =====

    @Test
    fun `PRE workflow missing preDoseConc is an error`() {
        val input = validInput().copy(
            workflowType = WorkflowType.PRE,
            preDoseConcentration = null
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Pre-dose Concentration" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `PRE workflow zero preDoseConc is an error`() {
        val input = validInput().copy(
            workflowType = WorkflowType.PRE,
            preDoseConcentration = 0.0
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `PRE workflow high preDoseConc is a warning`() {
        val input = validInput().copy(
            workflowType = WorkflowType.PRE,
            preDoseConcentration = 150.0
        )
        val result = validator.validate(input)
        assertTrue("High concentration should be warning only, got: $result", result is ValidationResult.Valid)
    }

    @Test
    fun `POST workflow missing postDoseConc is an error`() {
        val input = validInput().copy(
            workflowType = WorkflowType.POST,
            postDoseConcentration = null
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Post-dose Concentration" && it.severity == ErrorSeverity.ERROR })
    }

    @Test
    fun `POST workflow zero postDoseConc is an error`() {
        val input = validInput().copy(
            workflowType = WorkflowType.POST,
            postDoseConcentration = 0.0
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `PRE_POST workflow requires both concentrations`() {
        val input = validInput().copy(
            workflowType = WorkflowType.PRE_POST,
            preDoseConcentration = null,
            postDoseConcentration = null
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Pre-dose Concentration" })
        assertTrue(errors.any { it.field == "Post-dose Concentration" })
    }

    @Test
    fun `PRE_POST workflow missing only postDoseConc is an error`() {
        val input = validInput().copy(
            workflowType = WorkflowType.PRE_POST,
            preDoseConcentration = 15.0,
            postDoseConcentration = null
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.field == "Post-dose Concentration" })
    }

    // ===== Dose start time (warning only) =====

    @Test
    fun `Missing dose start time is a warning not an error`() {
        val input = validInput().copy(doseStartTime = "")
        val result = validator.validate(input)
        // Should be Valid because warnings don't block
        assertTrue("Missing dose time should be warning, got: $result", result is ValidationResult.Valid)
    }

    @Test
    fun `Provided dose start time has no validation issue`() {
        val input = validInput().copy(doseStartTime = "08:00")
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Valid)
    }

    // ===== Multiple errors =====

    @Test
    fun `Multiple invalid fields all reported`() {
        val patient = PatientData(weight = 0.0, height = 0.0, age = 0, serumCreatinine = 0.0)
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = patient,
            dose = 0.0,
            interval = 0.0,
            infusionDuration = 0.0,
            preDoseConcentration = null
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Invalid)
        val errors = (result as ValidationResult.Invalid).errors
        assertTrue("Should have many errors, found ${errors.size}", errors.size >= 6)
    }

    // ===== Edge: infusion exactly equals interval =====

    @Test
    fun `Infusion exactly equal to interval is an error`() {
        val result = validator.validate(validInput().copy(infusionDuration = 24.0, interval = 24.0))
        assertTrue(result is ValidationResult.Invalid)
    }

    // ===== Edge: infusion one less than interval is OK =====

    @Test
    fun `Infusion one hour less than interval is valid`() {
        val result = validator.validate(validInput().copy(infusionDuration = 11.0, interval = 12.0))
        assertTrue(result is ValidationResult.Valid)
    }
}
