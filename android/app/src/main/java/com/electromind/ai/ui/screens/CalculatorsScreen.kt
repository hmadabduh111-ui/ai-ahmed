package com.electromind.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.electromind.ai.R
import com.electromind.ai.domain.CalcResult
import com.electromind.ai.domain.ElectricalCalculator
import com.electromind.ai.domain.ElectricalUnit
import com.electromind.ai.domain.UnitCategory
import com.electromind.ai.ui.ElectroMindViewModel
import com.electromind.ai.ui.theme.ElectroColors
import java.util.Locale

@Composable
fun CalculatorsScreen(vm: ElectroMindViewModel) {
    val settings by vm.settings.collectAsState()
    val isArabic = settings.languageCode == "ar"

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.calc_tab_ohms),
        stringResource(R.string.calc_tab_power),
        stringResource(R.string.calc_tab_resistors),
        stringResource(R.string.calc_tab_divider),
        stringResource(R.string.calc_tab_units)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.calc_title),
            style = MaterialTheme.typography.headlineSmall,
            color = ElectroColors.TextPrimary
        )
        Text(
            text = stringResource(R.string.calc_subtitle),
            style = MaterialTheme.typography.labelMedium,
            color = ElectroColors.ElectricBlue
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(label) }
                )
            }
        }

        when (selectedTab) {
            0 -> OhmsLawCard(isArabic)
            1 -> PowerCard(isArabic)
            2 -> ResistorsCard(isArabic)
            3 -> DividerAndLedCard(isArabic)
            else -> UnitsCard(isArabic)
        }
    }
}

@Composable
private fun OhmsLawCard(isArabic: Boolean) {
    var vText by rememberSaveable { mutableStateOf("") }
    var iText by rememberSaveable { mutableStateOf("") }
    var rText by rememberSaveable { mutableStateOf("") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    CalcContainer {
        NumericField(vText, { vText = it }, stringResource(R.string.calc_voltage_v))
        NumericField(iText, { iText = it }, stringResource(R.string.calc_current_a))
        NumericField(rText, { rText = it }, stringResource(R.string.calc_resistance_ohm))

        CalcActions(
            onCalculate = {
                val v = parseOpt(vText)
                val i = parseOpt(iText)
                val r = parseOpt(rText)
                if ((vText.isNotBlank() && v == null) || (iText.isNotBlank() && i == null) || (rText.isNotBlank() && r == null)) {
                    errorText = if (isArabic) "أدخل أرقاماً صالحة فقط." else "Enter valid numbers only."
                    resultText = null
                    return@CalcActions
                }
                when (val res = ElectricalCalculator.solveOhmsLaw(v, i, r)) {
                    is CalcResult.Error -> {
                        errorText = if (isArabic) res.messageAr else res.messageEn
                        resultText = null
                    }
                    is CalcResult.Success -> {
                        errorText = null
                        val d = res.data
                        resultText = "V = ${fmt(d.voltageV)} V\nI = ${fmt(d.currentA)} A\nR = ${fmt(d.resistanceOhm)} Ω\nP = ${fmt(d.powerW)} W"
                    }
                }
            },
            onClear = {
                vText = ""; iText = ""; rText = ""; resultText = null; errorText = null
            }
        )
        ResultOrErrorBox(resultText, errorText)
    }
}

@Composable
private fun PowerCard(isArabic: Boolean) {
    var vText by rememberSaveable { mutableStateOf("") }
    var iText by rememberSaveable { mutableStateOf("") }
    var rText by rememberSaveable { mutableStateOf("") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    CalcContainer {
        NumericField(vText, { vText = it }, stringResource(R.string.calc_voltage_v))
        NumericField(iText, { iText = it }, stringResource(R.string.calc_current_a))
        NumericField(rText, { rText = it }, stringResource(R.string.calc_resistance_ohm))

        CalcActions(
            onCalculate = {
                when (val res = ElectricalCalculator.calculatePower(parseOpt(vText), parseOpt(iText), parseOpt(rText))) {
                    is CalcResult.Error -> {
                        errorText = if (isArabic) res.messageAr else res.messageEn
                        resultText = null
                    }
                    is CalcResult.Success -> {
                        errorText = null
                        val d = res.data
                        resultText = buildString {
                            append("P = ${fmt(d.powerW)} W\n")
                            d.voltageV?.let { append("V = ${fmt(it)} V\n") }
                            d.currentA?.let { append("I = ${fmt(it)} A\n") }
                            d.resistanceOhm?.let { append("R = ${fmt(it)} Ω") }
                        }.trim()
                    }
                }
            },
            onClear = { vText = ""; iText = ""; rText = ""; resultText = null; errorText = null }
        )
        ResultOrErrorBox(resultText, errorText)
    }
}

@Composable
private fun ResistorsCard(isArabic: Boolean) {
    val resistors = remember { mutableStateListOf("1000", "1000") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val seriesLbl = stringResource(R.string.calc_series_total)
    val parallelLbl = stringResource(R.string.calc_parallel_total)

    CalcContainer {
        resistors.forEachIndexed { idx, value ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { resistors[idx] = it },
                    label = { Text("R${idx + 1} (Ω)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                if (resistors.size > 2) {
                    IconButton(onClick = { resistors.removeAt(idx) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = ElectroColors.Danger)
                    }
                }
            }
        }

        OutlinedButton(onClick = { if (resistors.size < 10) resistors.add("") }) {
            Icon(Icons.Rounded.Add, null)
            Text(stringResource(R.string.calc_add_resistor))
        }

        CalcActions(
            onCalculate = {
                val parsed = resistors.mapNotNull { parseOpt(it) }
                if (parsed.size != resistors.size) {
                    errorText = if (isArabic) "أدخل قيم جميع المقاومات." else "Enter valid values for all resistors."
                    resultText = null
                    return@CalcActions
                }
                when (val res = ElectricalCalculator.calculateResistors(parsed)) {
                    is CalcResult.Error -> {
                        errorText = if (isArabic) res.messageAr else res.messageEn
                        resultText = null
                    }
                    is CalcResult.Success -> {
                        errorText = null
                        resultText = "$seriesLbl: ${fmt(res.data.seriesOhm)} Ω\n$parallelLbl: ${fmt(res.data.parallelOhm)} Ω"
                    }
                }
            },
            onClear = {
                resistors.clear(); resistors.addAll(listOf("", "")); resultText = null; errorText = null
            }
        )
        ResultOrErrorBox(resultText, errorText)
    }
}

@Composable
private fun DividerAndLedCard(isArabic: Boolean) {
    var vinText by rememberSaveable { mutableStateOf("5") }
    var r1Text by rememberSaveable { mutableStateOf("1000") }
    var r2Text by rememberSaveable { mutableStateOf("2000") }
    var divRes by remember { mutableStateOf<String?>(null) }
    var divErr by remember { mutableStateOf<String?>(null) }

    var ledVin by rememberSaveable { mutableStateOf("5") }
    var ledVf by rememberSaveable { mutableStateOf("2.0") }
    var ledIf by rememberSaveable { mutableStateOf("15") }
    var ledRes by remember { mutableStateOf<String?>(null) }
    var ledErr by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        CalcContainer {
            Text(
                text = if (isArabic) "مجزئ الجهد (Voltage Divider)" else "Voltage Divider",
                style = MaterialTheme.typography.titleMedium,
                color = ElectroColors.ElectricBlue
            )
            NumericField(vinText, { vinText = it }, stringResource(R.string.calc_vin))
            NumericField(r1Text, { r1Text = it }, stringResource(R.string.calc_r1))
            NumericField(r2Text, { r2Text = it }, stringResource(R.string.calc_r2))
            CalcActions(
                onCalculate = {
                    val vin = parseOpt(vinText); val r1 = parseOpt(r1Text); val r2 = parseOpt(r2Text)
                    if (vin == null || r1 == null || r2 == null) {
                        divErr = if (isArabic) "أدخل قيماً رقمية صالحة." else "Enter valid numeric values."
                        divRes = null
                        return@CalcActions
                    }
                    when (val out = ElectricalCalculator.calculateVoltageDivider(vin, r1, r2)) {
                        is CalcResult.Error -> {
                            divErr = if (isArabic) out.messageAr else out.messageEn
                            divRes = null
                        }
                        is CalcResult.Success -> {
                            divErr = null
                            divRes = "Vout = ${fmt(out.data.vOutV)} V\nI = ${fmt(out.data.totalCurrentA * 1000.0)} mA"
                        }
                    }
                },
                onClear = { vinText = ""; r1Text = ""; r2Text = ""; divRes = null; divErr = null }
            )
            ResultOrErrorBox(divRes, divErr)
        }

        CalcContainer {
            Text(
                text = if (isArabic) "مقاومة حماية LED" else "LED Series Resistor",
                style = MaterialTheme.typography.titleMedium,
                color = ElectroColors.TechViolet
            )
            NumericField(ledVin, { ledVin = it }, stringResource(R.string.calc_vin))
            NumericField(ledVf, { ledVf = it }, stringResource(R.string.calc_led_vf))
            NumericField(ledIf, { ledIf = it }, stringResource(R.string.calc_led_if_ma))
            CalcActions(
                onCalculate = {
                    val vin = parseOpt(ledVin); val vf = parseOpt(ledVf); val iMa = parseOpt(ledIf)
                    if (vin == null || vf == null || iMa == null) {
                        ledErr = if (isArabic) "أدخل قيماً رقمية صالحة." else "Enter valid numeric values."
                        ledRes = null
                        return@CalcActions
                    }
                    when (val out = ElectricalCalculator.calculateLedResistor(vin, vf, iMa)) {
                        is CalcResult.Error -> {
                            ledErr = if (isArabic) out.messageAr else out.messageEn
                            ledRes = null
                        }
                        is CalcResult.Success -> {
                            ledErr = null
                            ledRes = "R = ${fmt(out.data.resistorOhm)} Ω\nP = ${fmt(out.data.resistorPowerW)} W\n" +
                                (if (isArabic) "القدرة الموصى بها للمقاومة: ${out.data.recommendedWattageRatingW} W"
                                else "Recommended resistor rating: ${out.data.recommendedWattageRatingW} W")
                        }
                    }
                },
                onClear = { ledVin = ""; ledVf = ""; ledIf = ""; ledRes = null; ledErr = null }
            )
            ResultOrErrorBox(ledRes, ledErr)
        }
    }
}

@Composable
private fun UnitsCard(isArabic: Boolean) {
    var selectedCategory by remember { mutableStateOf(UnitCategory.RESISTANCE) }
    val unitsInCat = ElectricalUnit.entries.filter { it.category == selectedCategory }
    var fromUnit by remember(selectedCategory) { mutableStateOf(unitsInCat.first()) }
    var toUnit by remember(selectedCategory) { mutableStateOf(unitsInCat.last()) }
    var inputVal by rememberSaveable { mutableStateOf("1000") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    CalcContainer {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat; resultText = null; errorText = null },
                    label = { Text(cat.name) }
                )
            }
        }

        NumericField(inputVal, { inputVal = it }, stringResource(R.string.calc_unit_value))

        Text(stringResource(R.string.calc_unit_from), style = MaterialTheme.typography.labelMedium, color = ElectroColors.TextSecondary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            unitsInCat.forEach { u ->
                FilterChip(selected = fromUnit == u, onClick = { fromUnit = u }, label = { Text(u.symbol) })
            }
        }

        Text(stringResource(R.string.calc_unit_to), style = MaterialTheme.typography.labelMedium, color = ElectroColors.TextSecondary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            unitsInCat.forEach { u ->
                FilterChip(selected = toUnit == u, onClick = { toUnit = u }, label = { Text(u.symbol) })
            }
        }

        CalcActions(
            onCalculate = {
                val num = parseOpt(inputVal)
                if (num == null) {
                    errorText = if (isArabic) "أدخل قيمة رقمية صالحة." else "Enter a valid number."
                    resultText = null
                    return@CalcActions
                }
                when (val res = ElectricalCalculator.convertUnit(num, fromUnit, toUnit)) {
                    is CalcResult.Error -> {
                        errorText = if (isArabic) res.messageAr else res.messageEn
                        resultText = null
                    }
                    is CalcResult.Success -> {
                        errorText = null
                        resultText = "${fmt(num)} ${fromUnit.symbol} = ${fmt(res.data)} ${toUnit.symbol}"
                    }
                }
            },
            onClear = { inputVal = ""; resultText = null; errorText = null }
        )
        ResultOrErrorBox(resultText, errorText)
    }
}

@Composable
private fun CalcContainer(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
        border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun NumericField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun CalcActions(onCalculate: () -> Unit, onClear: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onCalculate,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = ElectroColors.DeepBlue)
        ) {
            Text(stringResource(R.string.calc_calculate), color = Color.White)
        }
        OutlinedButton(onClick = onClear) {
            Text(stringResource(R.string.calc_clear))
        }
    }
}

@Composable
private fun ResultOrErrorBox(resultText: String?, errorText: String?) {
    if (errorText != null) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ElectroColors.Danger.copy(alpha = 0.12f)),
            border = BorderStroke(1.dp, ElectroColors.Danger.copy(alpha = 0.5f))
        ) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodyMedium,
                color = ElectroColors.Danger,
                modifier = Modifier.padding(12.dp)
            )
        }
    } else if (resultText != null) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ElectroColors.Success.copy(alpha = 0.10f)),
            border = BorderStroke(1.dp, ElectroColors.Success.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = stringResource(R.string.calc_result),
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectroColors.Success
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = resultText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ElectroColors.TextPrimary
                )
            }
        }
    }
}

private fun parseOpt(raw: String): Double? {
    val trimmed = raw.trim().replace(',', '.')
    if (trimmed.isEmpty()) return null
    return trimmed.toDoubleOrNull()?.takeIf { it.isFinite() }
}

private fun fmt(value: Double): String {
    if (value == 0.0) return "0"
    val absVal = kotlin.math.abs(value)
    return when {
        absVal >= 1e6 || absVal < 1e-4 -> String.format(Locale.US, "%.4e", value)
        else -> String.format(Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
    }
}
