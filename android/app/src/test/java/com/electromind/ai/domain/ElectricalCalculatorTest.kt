package com.electromind.ai.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ElectricalCalculatorTest {

    @Test
    fun ohmsLaw_computesCurrentAndPowerFromVoltageAndResistance() {
        val result = ElectricalCalculator.solveOhmsLaw(voltageV = 12.0, currentA = null, resistanceOhm = 4.0)
        assertTrue(result is CalcResult.Success)
        val data = (result as CalcResult.Success).data
        assertEquals(3.0, data.currentA, 1e-6)
        assertEquals(36.0, data.powerW, 1e-6)
    }

    @Test
    fun ohmsLaw_rejectsZeroCurrentWhenSolvingResistance() {
        val result = ElectricalCalculator.solveOhmsLaw(voltageV = 5.0, currentA = 0.0, resistanceOhm = null)
        assertTrue(result is CalcResult.Error)
    }

    @Test
    fun ohmsLaw_rejectsNegativeOrZeroResistance() {
        val result = ElectricalCalculator.solveOhmsLaw(voltageV = 5.0, currentA = null, resistanceOhm = 0.0)
        assertTrue(result is CalcResult.Error)
    }

    @Test
    fun resistors_seriesAndParallelAreAccurate() {
        val result = ElectricalCalculator.calculateResistors(listOf(100.0, 100.0))
        assertTrue(result is CalcResult.Success)
        val data = (result as CalcResult.Success).data
        assertEquals(200.0, data.seriesOhm, 1e-6)
        assertEquals(50.0, data.parallelOhm, 1e-6)
    }

    @Test
    fun ledResistor_computesExpectedOhmAndWattage() {
        val result = ElectricalCalculator.calculateLedResistor(vin = 5.0, ledVf = 2.0, ledCurrentMa = 20.0)
        assertTrue(result is CalcResult.Success)
        val data = (result as CalcResult.Success).data
        assertEquals(150.0, data.resistorOhm, 1e-6)
        assertEquals(0.06, data.resistorPowerW, 1e-6)
        assertEquals(0.25, data.recommendedWattageRatingW, 1e-6)
    }

    @Test
    fun unitConversion_kiloOhmToOhm() {
        val result = ElectricalCalculator.convertUnit(4.7, ElectricalUnit.KILOOHM, ElectricalUnit.OHM)
        assertTrue(result is CalcResult.Success)
        assertEquals(4700.0, (result as CalcResult.Success).data, 1e-6)
    }

    @Test
    fun unitConversion_rejectsCrossCategoryConversion() {
        val result = ElectricalCalculator.convertUnit(10.0, ElectricalUnit.VOLT, ElectricalUnit.OHM)
        assertTrue(result is CalcResult.Error)
    }
}
