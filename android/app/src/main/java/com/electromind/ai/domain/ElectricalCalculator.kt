package com.electromind.ai.domain

import kotlin.math.abs

sealed class CalcResult<out T> {
    data class Success<T>(val data: T) : CalcResult<T>()
    data class Error(val messageEn: String, val messageAr: String) : CalcResult<Nothing>()
}

data class OhmsLawOutput(
    val voltageV: Double,
    val currentA: Double,
    val resistanceOhm: Double,
    val powerW: Double
)

data class PowerOutput(
    val powerW: Double,
    val voltageV: Double?,
    val currentA: Double?,
    val resistanceOhm: Double?
)

data class ResistorNetworkOutput(
    val seriesOhm: Double,
    val parallelOhm: Double
)

data class VoltageDividerOutput(
    val vOutV: Double,
    val totalCurrentA: Double,
    val attenuationRatio: Double
)

data class LedResistorOutput(
    val resistorOhm: Double,
    val resistorPowerW: Double,
    val recommendedWattageRatingW: Double
)

enum class UnitCategory {
    RESISTANCE,
    VOLTAGE,
    CURRENT,
    POWER,
    CAPACITANCE,
    INDUCTANCE
}

enum class ElectricalUnit(
    val symbol: String,
    val category: UnitCategory,
    val factorToBase: Double
) {
    // Resistance (base: Ohm)
    MILLIOHM("mΩ", UnitCategory.RESISTANCE, 1e-3),
    OHM("Ω", UnitCategory.RESISTANCE, 1.0),
    KILOOHM("kΩ", UnitCategory.RESISTANCE, 1e3),
    MEGAOHM("MΩ", UnitCategory.RESISTANCE, 1e6),

    // Voltage (base: Volt)
    MICROVOLT("µV", UnitCategory.VOLTAGE, 1e-6),
    MILLIVOLT("mV", UnitCategory.VOLTAGE, 1e-3),
    VOLT("V", UnitCategory.VOLTAGE, 1.0),
    KILOVOLT("kV", UnitCategory.VOLTAGE, 1e3),

    // Current (base: Ampere)
    MICROAMP("µA", UnitCategory.CURRENT, 1e-6),
    MILLIAMP("mA", UnitCategory.CURRENT, 1e-3),
    AMP("A", UnitCategory.CURRENT, 1.0),

    // Power (base: Watt)
    MILLIWATT("mW", UnitCategory.POWER, 1e-3),
    WATT("W", UnitCategory.POWER, 1.0),
    KILOWATT("kW", UnitCategory.POWER, 1e3),

    // Capacitance (base: Farad)
    PICOFARAD("pF", UnitCategory.CAPACITANCE, 1e-12),
    NANOFARAD("nF", UnitCategory.CAPACITANCE, 1e-9),
    MICROFARAD("µF", UnitCategory.CAPACITANCE, 1e-6),
    MILLIFARAD("mF", UnitCategory.CAPACITANCE, 1e-3),
    FARAD("F", UnitCategory.CAPACITANCE, 1.0),

    // Inductance (base: Henry)
    MICROHENRY("µH", UnitCategory.INDUCTANCE, 1e-6),
    MILLIHENRY("mH", UnitCategory.INDUCTANCE, 1e-3),
    HENRY("H", UnitCategory.INDUCTANCE, 1.0)
}

object ElectricalCalculator {

    private fun isValidFinite(v: Double?): Boolean = v != null && v.isFinite()

    fun solveOhmsLaw(
        voltageV: Double?,
        currentA: Double?,
        resistanceOhm: Double?
    ): CalcResult<OhmsLawOutput> {
        val provided = listOf(voltageV, currentA, resistanceOhm).count { it != null }
        if (provided != 2) {
            return CalcResult.Error(
                "Enter exactly 2 known values (V, I, or R) to compute the missing one.",
                "أدخل قيمتين معروفتين فقط (الجهد أو التيار أو المقاومة) لحساب القيمة الثالثة."
            )
        }

        if (voltageV != null && !isValidFinite(voltageV)) {
            return CalcResult.Error("Invalid voltage value.", "قيمة الجهد غير صالحة.")
        }
        if (currentA != null && !isValidFinite(currentA)) {
            return CalcResult.Error("Invalid current value.", "قيمة التيار غير صالحة.")
        }
        if (resistanceOhm != null && (!isValidFinite(resistanceOhm) || resistanceOhm <= 0.0)) {
            return CalcResult.Error(
                "Resistance must be greater than 0 Ω.",
                "يجب أن تكون المقاومة أكبر من 0 أوم."
            )
        }

        return when {
            voltageV != null && currentA != null -> {
                if (abs(currentA) < 1e-15) {
                    CalcResult.Error(
                        "Current cannot be zero when solving for resistance (division by zero).",
                        "لا يمكن أن يكون التيار صفراً عند حساب المقاومة (قسمة على صفر)."
                    )
                } else {
                    val r = abs(voltageV / currentA)
                    val p = abs(voltageV * currentA)
                    CalcResult.Success(OhmsLawOutput(voltageV, currentA, r, p))
                }
            }
            voltageV != null && resistanceOhm != null -> {
                val i = voltageV / resistanceOhm
                val p = (voltageV * voltageV) / resistanceOhm
                CalcResult.Success(OhmsLawOutput(voltageV, i, resistanceOhm, p))
            }
            currentA != null && resistanceOhm != null -> {
                val v = currentA * resistanceOhm
                val p = currentA * currentA * resistanceOhm
                CalcResult.Success(OhmsLawOutput(v, currentA, resistanceOhm, p))
            }
            else -> CalcResult.Error("Invalid inputs.", "مدخلات غير صالحة.")
        }
    }

    fun calculatePower(
        voltageV: Double?,
        currentA: Double?,
        resistanceOhm: Double?
    ): CalcResult<PowerOutput> {
        if (resistanceOhm != null && (!isValidFinite(resistanceOhm) || resistanceOhm <= 0.0)) {
            return CalcResult.Error("Resistance must be > 0 Ω.", "يجب أن تكون المقاومة أكبر من 0 أوم.")
        }
        if (voltageV != null && !isValidFinite(voltageV)) {
            return CalcResult.Error("Invalid voltage.", "قيمة الجهد غير صالحة.")
        }
        if (currentA != null && !isValidFinite(currentA)) {
            return CalcResult.Error("Invalid current.", "قيمة التيار غير صالحة.")
        }

        return when {
            voltageV != null && currentA != null -> {
                val p = abs(voltageV * currentA)
                val r = if (abs(currentA) > 1e-15) abs(voltageV / currentA) else null
                CalcResult.Success(PowerOutput(p, voltageV, currentA, r))
            }
            voltageV != null && resistanceOhm != null -> {
                val p = (voltageV * voltageV) / resistanceOhm
                val i = voltageV / resistanceOhm
                CalcResult.Success(PowerOutput(p, voltageV, i, resistanceOhm))
            }
            currentA != null && resistanceOhm != null -> {
                val p = currentA * currentA * resistanceOhm
                val v = currentA * resistanceOhm
                CalcResult.Success(PowerOutput(p, v, currentA, resistanceOhm))
            }
            else -> CalcResult.Error(
                "Provide at least 2 of (V, I, R) to compute electrical power.",
                "أدخل قيمتين على الأقل من (الجهد، التيار، المقاومة) لحساب القدرة الكهربائية."
            )
        }
    }

    fun calculateResistors(resistorsOhm: List<Double>): CalcResult<ResistorNetworkOutput> {
        if (resistorsOhm.size < 2) {
            return CalcResult.Error(
                "Add at least 2 resistors.",
                "أضف مقاومتين على الأقل."
            )
        }
        if (resistorsOhm.any { !it.isFinite() || it <= 0.0 }) {
            return CalcResult.Error(
                "All resistor values must be positive (> 0 Ω).",
                "يجب أن تكون جميع قيم المقاومات موجبة وأكبر من 0 أوم."
            )
        }
        val series = resistorsOhm.sum()
        val reciprocalSum = resistorsOhm.sumOf { 1.0 / it }
        val parallel = 1.0 / reciprocalSum
        return CalcResult.Success(ResistorNetworkOutput(series, parallel))
    }

    fun calculateVoltageDivider(
        vin: Double,
        r1Ohm: Double,
        r2Ohm: Double
    ): CalcResult<VoltageDividerOutput> {
        if (!vin.isFinite() || !r1Ohm.isFinite() || !r2Ohm.isFinite()) {
            return CalcResult.Error("Inputs must be finite numbers.", "يجب إدخال أرقام صالحة.")
        }
        if (r1Ohm < 0.0 || r2Ohm <= 0.0) {
            return CalcResult.Error(
                "R1 must be >= 0 Ω and R2 must be > 0 Ω.",
                "يجب أن تكون R1 >= 0 و R2 أكبر من 0 أوم."
            )
        }
        val totalR = r1Ohm + r2Ohm
        val ratio = r2Ohm / totalR
        val vOut = vin * ratio
        val current = vin / totalR
        return CalcResult.Success(VoltageDividerOutput(vOut, current, ratio))
    }

    fun calculateLedResistor(
        vin: Double,
        ledVf: Double,
        ledCurrentMa: Double
    ): CalcResult<LedResistorOutput> {
        if (!vin.isFinite() || !ledVf.isFinite() || !ledCurrentMa.isFinite()) {
            return CalcResult.Error("Invalid numeric inputs.", "مدخلات رقمية غير صالحة.")
        }
        if (ledVf <= 0.0 || ledCurrentMa <= 0.0) {
            return CalcResult.Error(
                "Forward voltage Vf and current If must be > 0.",
                "يجب أن يكون جهد التشغيل Vf والتيار If أكبر من الصفر."
            )
        }
        if (vin <= ledVf) {
            return CalcResult.Error(
                "Supply voltage Vin must exceed LED forward voltage Vf.",
                "يجب أن يكون جهد المصدر Vin أكبر من جهد تشغيل LED."
            )
        }
        val currentA = ledCurrentMa / 1000.0
        val dropV = vin - ledVf
        val r = dropV / currentA
        val p = dropV * currentA
        val safeRating = when {
            p <= 0.125 -> 0.25
            p <= 0.25 -> 0.5
            p <= 0.5 -> 1.0
            p <= 1.0 -> 2.0
            else -> 5.0
        }
        return CalcResult.Success(LedResistorOutput(r, p, safeRating))
    }

    fun convertUnit(
        value: Double,
        from: ElectricalUnit,
        to: ElectricalUnit
    ): CalcResult<Double> {
        if (!value.isFinite()) {
            return CalcResult.Error("Value must be a finite number.", "القيمة المدخلة غير صالحة.")
        }
        if (from.category != to.category) {
            return CalcResult.Error(
                "Cannot convert between different physical quantities.",
                "لا يمكن التحويل بين وحدات فيزيائية مختلفة."
            )
        }
        val baseValue = value * from.factorToBase
        return CalcResult.Success(baseValue / to.factorToBase)
    }
}
