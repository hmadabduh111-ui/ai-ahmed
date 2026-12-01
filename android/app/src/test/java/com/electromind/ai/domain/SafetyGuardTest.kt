package com.electromind.ai.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyGuardTest {

    @Test
    fun detectsHighVoltageMainsQueriesInEnglishAndArabic() {
        assertTrue(SafetyGuard.assess("How do I test a 220V AC wall outlet live wire?").isHighVoltageHazard)
        assertTrue(SafetyGuard.assess("مشكلة في قاطع الكهرباء 220 فولت في كهرباء المنزل").isHighVoltageHazard)
    }

    @Test
    fun allowsLowVoltageDcElectronicsQueriesWithoutHazardFlag() {
        assertFalse(SafetyGuard.assess("My 5V USB buck converter drops to 2.1V under load").isHighVoltageHazard)
    }

    @Test
    fun requestsMissingMeasurementsWhenDiagnosticQueryLacksNumbers() {
        val assessment = SafetyGuard.assess("My board is not working and completely dead")
        assertTrue(assessment.missingInfoHintsEn.isNotEmpty())
        assertTrue(assessment.missingInfoHintsAr.isNotEmpty())
    }
}
