package com.example.tdminsight.engine

import com.example.tdminsight.data.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

class TDMCalculatorTest {

    private lateinit var calculator: TDMCalculator

    @Before
    fun setUp() {
        calculator = TDMCalculator()
    }

    private fun assertDoublesEqual(expected: Double, actual: Double, tolerance: Double = 0.01, message: String = "") {
        assertTrue("$message: expected $expected but was $actual (tolerance=$tolerance)",
            abs(expected - actual) < tolerance)
    }

    // ===== CrCl (Cockcroft-Gault) Tests =====

    @Test
    fun `CrCl - standard male patient`() {
        val patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2)
        val crcl = calculator.calculateCrCl(patient)
        // [(140-65)*70] / (1.2*72) = [75*70] / 86.4 = 5250 / 86.4 = 60.76
        assertDoublesEqual(60.76, crcl, 0.1, "CrCl standard male")
    }

    @Test
    fun `CrCl - female patient gets female multiplier`() {
        val patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.FEMALE, serumCreatinine = 1.2)
        val crcl = calculator.calculateCrCl(patient)
        // Same as male but * 0.85 = 60.76 * 0.85 = 51.65
        assertDoublesEqual(51.65, crcl, 0.1, "CrCl female")
    }

    @Test
    fun `CrCl - young patient (age 20)`() {
        val patient = PatientData(weight = 70.0, height = 175.0, age = 20, gender = Gender.MALE, serumCreatinine = 1.0)
        val crcl = calculator.calculateCrCl(patient)
        // [(140-20)*70] / (1.0*72) = [120*70] / 72 = 8400/72 = 116.67
        assertDoublesEqual(116.67, crcl, 0.1, "CrCl young patient")
    }

    @Test
    fun `CrCl - elderly patient (age 90)`() {
        val patient = PatientData(weight = 60.0, height = 160.0, age = 90, gender = Gender.MALE, serumCreatinine = 1.5)
        val crcl = calculator.calculateCrCl(patient)
        // [(140-90)*60] / (1.5*72) = [50*60] / 108 = 3000/108 = 27.78
        assertDoublesEqual(27.78, crcl, 0.1, "CrCl elderly")
    }

    @Test
    fun `CrCl - zero serum creatinine returns 0`() {
        val patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 0.0)
        val crcl = calculator.calculateCrCl(patient)
        assertEquals(0.0, crcl, 0.001)
    }

    @Test
    fun `CrCl - very low weight (20kg child-like)`() {
        val patient = PatientData(weight = 20.0, height = 100.0, age = 8, gender = Gender.MALE, serumCreatinine = 0.5)
        val crcl = calculator.calculateCrCl(patient)
        // [(140-8)*20] / (0.5*72) = [132*20] / 36 = 2640/36 = 73.33
        assertDoublesEqual(73.33, crcl, 0.1, "CrCl low weight")
    }

    @Test
    fun `CrCl - very high weight (200kg obese)`() {
        val patient = PatientData(weight = 200.0, height = 180.0, age = 50, gender = Gender.MALE, serumCreatinine = 1.0)
        val crcl = calculator.calculateCrCl(patient)
        // [(140-50)*200] / (1.0*72) = [90*200] / 72 = 18000/72 = 250.0
        assertDoublesEqual(250.0, crcl, 0.1, "CrCl high weight")
    }

    @Test
    fun `CrCl - age 140 edge case returns 0`() {
        val patient = PatientData(weight = 70.0, height = 170.0, age = 140, gender = Gender.MALE, serumCreatinine = 1.0)
        val crcl = calculator.calculateCrCl(patient)
        // [(140-140)*70] / (1*72) = 0
        assertEquals(0.0, crcl, 0.001)
    }

    @Test
    fun `CrCl - age above 140 returns negative`() {
        val patient = PatientData(weight = 70.0, height = 170.0, age = 150, gender = Gender.MALE, serumCreatinine = 1.0)
        val crcl = calculator.calculateCrCl(patient)
        // [(140-150)*70] / (1*72) = -700/72 = -9.72 (negative - no guard)
        assertTrue("CrCl should be negative for age>140", crcl < 0)
    }

    // ===== Ke (Elimination Rate) Tests =====

    @Test
    fun `Ke - normal CrCl`() {
        val ke = calculator.calculateKe(60.0)
        // 0.00083*60 + 0.0044 = 0.0498 + 0.0044 = 0.0542
        assertDoublesEqual(0.0542, ke, 0.0001, "Ke normal")
    }

    @Test
    fun `Ke - CrCl capped at 120`() {
        val ke = calculator.calculateKe(200.0)
        // Capped at 120: 0.00083*120 + 0.0044 = 0.0996 + 0.0044 = 0.104
        assertDoublesEqual(0.104, ke, 0.0001, "Ke capped at 120")
    }

    @Test
    fun `Ke - CrCl of 120 exactly`() {
        val ke = calculator.calculateKe(120.0)
        assertDoublesEqual(0.104, ke, 0.0001, "Ke CrCl=120")
    }

    @Test
    fun `Ke - zero CrCl`() {
        val ke = calculator.calculateKe(0.0)
        // 0.00083*0 + 0.0044 = 0.0044
        assertDoublesEqual(0.0044, ke, 0.0001, "Ke CrCl=0")
    }

    @Test
    fun `Ke - very low CrCl (renal failure)`() {
        val ke = calculator.calculateKe(5.0)
        // 0.00083*5 + 0.0044 = 0.00415 + 0.0044 = 0.00855
        assertDoublesEqual(0.00855, ke, 0.0001, "Ke very low CrCl")
    }

    // ===== Half-Life Tests =====

    @Test
    fun `HalfLife - normal Ke`() {
        val halfLife = calculator.calculateHalfLife(0.0542)
        // 0.693 / 0.0542 = 12.79
        assertDoublesEqual(12.79, halfLife, 0.1, "HalfLife normal")
    }

    @Test
    fun `HalfLife - zero Ke returns 0`() {
        val halfLife = calculator.calculateHalfLife(0.0)
        assertEquals(0.0, halfLife, 0.001)
    }

    @Test
    fun `HalfLife - very high Ke (fast elimination)`() {
        val halfLife = calculator.calculateHalfLife(0.5)
        // 0.693 / 0.5 = 1.386
        assertDoublesEqual(1.386, halfLife, 0.01, "HalfLife high Ke")
    }

    @Test
    fun `HalfLife - very low Ke (slow elimination)`() {
        val halfLife = calculator.calculateHalfLife(0.005)
        // 0.693 / 0.005 = 138.6
        assertDoublesEqual(138.6, halfLife, 0.1, "HalfLife low Ke")
    }

    // ===== Vd (Volume of Distribution) Tests =====

    @Test
    fun `Vd - standard weight`() {
        val vd = calculator.calculateVd(70.0)
        assertDoublesEqual(49.0, vd, 0.01, "Vd standard")
    }

    @Test
    fun `Vd - very light patient`() {
        val vd = calculator.calculateVd(30.0)
        assertDoublesEqual(21.0, vd, 0.01, "Vd light")
    }

    @Test
    fun `Vd - very heavy patient`() {
        val vd = calculator.calculateVd(200.0)
        assertDoublesEqual(140.0, vd, 0.01, "Vd heavy")
    }

    // ===== Clearance Tests =====

    @Test
    fun `Clearance - normal values`() {
        val cl = calculator.calculateClearance(0.0542, 49.0)
        // 0.0542 * 49 = 2.6558
        assertDoublesEqual(2.656, cl, 0.01, "Clearance normal")
    }

    @Test
    fun `Clearance - zero Ke`() {
        val cl = calculator.calculateClearance(0.0, 49.0)
        assertEquals(0.0, cl, 0.001)
    }

    // ===== Cmax Tests =====

    @Test
    fun `Cmax - standard inputs`() {
        val cmax = calculator.calculateCmax(1000.0, 1.0, 49.0, 0.0542)
        // (1000 / (1.0 * 49.0 * 0.0542)) * (1 - exp(-0.0542*1.0))
        // = (1000 / 2.6558) * (1 - 0.9472)
        // = 376.53 * 0.0528 = 19.88
        assertDoublesEqual(19.88, cmax, 0.5, "Cmax standard")
    }

    @Test
    fun `Cmax - zero Ke returns 0`() {
        val cmax = calculator.calculateCmax(1000.0, 1.0, 49.0, 0.0)
        assertEquals(0.0, cmax, 0.001)
    }

    @Test
    fun `Cmax - zero Vd returns 0`() {
        val cmax = calculator.calculateCmax(1000.0, 1.0, 0.0, 0.0542)
        assertEquals(0.0, cmax, 0.001)
    }

    @Test
    fun `Cmax - zero infusion duration returns 0`() {
        val cmax = calculator.calculateCmax(1000.0, 0.0, 49.0, 0.0542)
        assertEquals(0.0, cmax, 0.001)
    }

    @Test
    fun `Cmax - very small dose`() {
        val cmax = calculator.calculateCmax(100.0, 1.0, 49.0, 0.0542)
        // (100 / 2.6558) * 0.0528 = 1.988
        assertDoublesEqual(1.988, cmax, 0.1, "Cmax small dose")
    }

    @Test
    fun `Cmax - very large dose`() {
        val cmax = calculator.calculateCmax(3000.0, 1.0, 49.0, 0.0542)
        // 3x standard = 59.64
        assertDoublesEqual(59.64, cmax, 0.5, "Cmax large dose")
    }

    @Test
    fun `Cmax - prolonged infusion (2h)`() {
        val cmax = calculator.calculateCmax(1000.0, 2.0, 49.0, 0.0542)
        // (1000 / (2.0 * 49.0 * 0.0542)) * (1 - exp(-0.0542*2.0))
        // = (1000 / 5.3116) * (1 - 0.8973)
        // = 188.27 * 0.1027 = 19.33
        assertDoublesEqual(19.33, cmax, 0.5, "Cmax 2h infusion")
    }

    // ===== Cmin Tests =====

    @Test
    fun `Cmin - standard inputs`() {
        val cmin = calculator.calculateCmin(19.88, 0.0542, 12.0, 1.0)
        // 19.88 * exp(-0.0542 * (12.0 - 1.0))
        // = 19.88 * exp(-0.0542 * 11.0)
        // = 19.88 * exp(-0.5962)
        // = 19.88 * 0.551 = 10.95
        assertDoublesEqual(10.95, cmin, 0.5, "Cmin standard")
    }

    @Test
    fun `Cmin - zero Ke returns 0`() {
        val cmin = calculator.calculateCmin(19.88, 0.0, 12.0, 1.0)
        assertEquals(0.0, cmin, 0.001)
    }

    @Test
    fun `Cmin - short interval`() {
        val cmin = calculator.calculateCmin(19.88, 0.0542, 6.0, 1.0)
        // 19.88 * exp(-0.0542 * 5.0) = 19.88 * exp(-0.271) = 19.88 * 0.762 = 15.15
        assertDoublesEqual(15.15, cmin, 0.5, "Cmin short interval")
    }

    @Test
    fun `Cmin - long interval`() {
        val cmin = calculator.calculateCmin(19.88, 0.0542, 24.0, 1.0)
        // 19.88 * exp(-0.0542 * 23.0) = 19.88 * exp(-1.2466) = 19.88 * 0.287 = 5.71
        assertDoublesEqual(5.71, cmin, 0.5, "Cmin long interval")
    }

    // ===== Full Calculation (PRE workflow) =====

    @Test
    fun `Full calculation - standard male PRE workflow`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2),
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 15.0
        )
        val result = calculator.calculate(input)

        assertDoublesEqual(60.76, result.crcl, 0.1, "CrCl")
        assertDoublesEqual(0.0548, result.ke, 0.001, "Ke")
        assertDoublesEqual(12.64, result.halfLife, 0.1, "HalfLife")
        assertDoublesEqual(49.0, result.vd, 0.01, "Vd")
        assertDoublesEqual(2.69, result.clearance, 0.1, "Clearance")
        assertEquals(15.0, result.cmin, 0.01) // Pre-dose trough = measured
        assertTrue("Cmax should be > 0", result.cmax > 0)
        assertTrue("AUC should be > 0", result.auc24 > 0)
        assertEquals(8, result.steps.size)
    }

    @Test
    fun `Full calculation - POST workflow uses postDoseConc for cmin`() {
        val input = CalculationInput(
            workflowType = WorkflowType.POST,
            patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2),
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            postDoseConcentration = 25.0
        )
        val result = calculator.calculate(input)
        assertEquals(25.0, result.cmin, 0.01)
        assertTrue("Cmax should be > 0", result.cmax > 0)
    }

    @Test
    fun `Full calculation - PRE_POST workflow`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE_POST,
            patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2),
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 15.0,
            postDoseConcentration = 25.0
        )
        val result = calculator.calculate(input)
        assertEquals(15.0, result.cmin, 0.01) // pre-dose used as cmin
        assertTrue("Cmax should be > 0", result.cmax > 0)
    }

    // ===== AUC Tests =====

    @Test
    fun `AUC - within therapeutic target`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2),
            dose = 750.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 10.0
        )
        val result = calculator.calculate(input)
        // dailyDose = 750*24/12 = 1500
        // auc = 1500 / clearance
        assertTrue("AUC should be in range 400-600", result.auc24 in 350.0..650.0)
    }

    @Test
    fun `AUC - high dose exceeds target`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2),
            dose = 2000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 20.0
        )
        val result = calculator.calculate(input)
        assertTrue("AUC should be > 600 for high dose", result.auc24 > 600)
    }

    // ===== Edge case: renal impairment =====

    @Test
    fun `Full calculation - severe renal impairment`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 60.0, height = 165.0, age = 80, gender = Gender.MALE, serumCreatinine = 4.0),
            dose = 500.0,
            interval = 24.0,
            infusionDuration = 1.0,
            preDoseConcentration = 8.0
        )
        val result = calculator.calculate(input)
        // Very low CrCl, very long half-life
        assertTrue("CrCl should be low", result.crcl < 20)
        assertTrue("Half-life should be very long", result.halfLife > 20)
        assertTrue("Clearance should be very low", result.clearance < 1.0)
    }

    @Test
    fun `Full calculation - young healthy patient`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 80.0, height = 180.0, age = 25, gender = Gender.MALE, serumCreatinine = 0.9),
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 5.0
        )
        val result = calculator.calculate(input)
        assertTrue("CrCl should be high (>100)", result.crcl > 100)
        assertTrue("Half-life should be short (<10h)", result.halfLife < 10)
        assertTrue("Clearance should be high", result.clearance > 3.0)
    }

    // ===== AUC:MIC ratio test =====

    @Test
    fun `AUC MIC ratio equals AUC when MIC is 1`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2),
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 15.0
        )
        val result = calculator.calculate(input)
        assertDoublesEqual(result.auc24, result.aucMic, 0.01, "AUC:MIC should equal AUC when MIC=1")
    }

    // ===== Negative/zero dose edge cases =====

    @Test
    fun `Full calculation - zero dose`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2),
            dose = 0.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 15.0
        )
        val result = calculator.calculate(input)
        assertEquals(0.0, result.cmax, 0.01)
        assertEquals(0.0, result.auc24, 0.01)
    }

    // ===== Female elderly patient =====

    @Test
    fun `Full calculation - elderly female`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 55.0, height = 155.0, age = 78, gender = Gender.FEMALE, serumCreatinine = 1.8),
            dose = 750.0,
            interval = 24.0,
            infusionDuration = 1.0,
            preDoseConcentration = 10.0
        )
        val result = calculator.calculate(input)
        // Female: CrCl = [(140-78)*55]/(1.8*72) * 0.85 = [62*55]/129.6 * 0.85 = 3410/129.6 * 0.85 = 26.31 * 0.85 = 22.36
        assertDoublesEqual(22.36, result.crcl, 0.5, "CrCl elderly female")
        assertTrue("Half-life should be long for elderly", result.halfLife > 15)
    }

    // ===== Infusion duration edge cases =====

    @Test
    fun `Cmax - very short infusion 15min`() {
        val cmax = calculator.calculateCmax(1000.0, 0.25, 49.0, 0.0542)
        // (1000 / (0.25 * 49.0 * 0.0542)) * (1 - exp(-0.0542*0.25))
        // = (1000 / 0.664) * (1 - 0.9865)
        // = 1506.0 * 0.0135 = 20.33
        assertDoublesEqual(20.33, cmax, 0.5, "Cmax 15min infusion")
    }

    @Test
    fun `Cmax - very long infusion (4h)`() {
        val cmax = calculator.calculateCmax(1000.0, 4.0, 49.0, 0.0542)
        // (1000 / (4.0 * 49.0 * 0.0542)) * (1 - exp(-0.0542*4.0))
        // = (1000 / 10.623) * (1 - 0.806)
        // = 94.14 * 0.194 = 18.26
        assertDoublesEqual(18.26, cmax, 0.5, "Cmax 4h infusion")
    }

    // ===== Explanation string test =====

    @Test
    fun `Explanation contains required sections`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = PatientData(weight = 70.0, height = 170.0, age = 65, gender = Gender.MALE, serumCreatinine = 1.2),
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 15.0
        )
        val result = calculator.calculate(input)
        assertTrue("Explanation should contain workflow", result.explanation.contains("Pre-Dose"))
        assertTrue("Explanation should contain dose info", result.explanation.contains("1000"))
        assertTrue("Explanation should contain target range", result.explanation.contains("400"))
        assertTrue("Explanation should contain trough target", result.explanation.contains("15"))
    }
}
