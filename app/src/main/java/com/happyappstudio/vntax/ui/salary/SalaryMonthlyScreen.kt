package com.happyappstudio.vntax.ui.salary

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.salary.SalaryTaxCalculator
import com.happyappstudio.vntax.core.salary.SalaryTaxResult
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.ui.components.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester

@Composable
fun SalaryMonthlyScreen(
    onBack: () -> Unit = {}
) {

    var selectedYear by remember { mutableStateOf("2025") }
    var selectedMonth by remember { mutableStateOf("1") }

    var grossIncome by remember { mutableStateOf("") }
    var insuranceMode by remember { mutableStateOf("GROSS") }
    var customInsuranceBase by remember { mutableStateOf("") }
    var dependents by remember { mutableStateOf(0) }

    var taxResult by remember { mutableStateOf<SalaryTaxResult?>(null) }
    var grossError by remember { mutableStateOf<String?>(null) }
    var insuranceError by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val resultRequester = remember { BringIntoViewRequester() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "TNCN Theo Tháng",
                onBack = onBack
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .pointerInput(Unit) {
                    detectTapGestures {
                        focusManager.clearFocus()
                    }
                }
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(scrollState)
            ) {

                // ===== NĂM & THÁNG =====
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        AppDropdown(
                            label = "Năm",
                            value = selectedYear,
                            options = listOf("2025", "2026"),
                            onSelected = { selectedYear = it }
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AppDropdown(
                            label = "Tháng",
                            value = selectedMonth,
                            options = (1..12).map { it.toString() },
                            onSelected = { selectedMonth = it }
                        )
                    }
                }

                SpacerL()

                // ===== THU NHẬP =====
                AppTextField(
                    value = grossIncome,
                    onValueChange = {
                        grossIncome = it
                        grossError = null
                    },
                    label = "Thu nhập Gross",
                    isCurrency = true,
                    error = grossError
                )

                if (grossError != null) {
                    SpacerS()
                    Text(
                        text = grossError!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                SpacerL()

                // ===== BẢO HIỂM =====
                Text(
                    text = "Mức đóng bảo hiểm",
                    fontWeight = FontWeight.Medium
                )

                SpacerS()

                Row(verticalAlignment = Alignment.CenterVertically) {

                    RadioButton(
                        selected = insuranceMode == "GROSS",
                        onClick = { insuranceMode = "GROSS" }
                    )
                    Text("Theo Gross")

                    SpacerM()

                    RadioButton(
                        selected = insuranceMode == "CUSTOM",
                        onClick = { insuranceMode = "CUSTOM" }
                    )
                    Text("Nhập riêng")
                }

                if (insuranceMode == "CUSTOM") {
                    SpacerS()

                    AppTextField(
                        value = customInsuranceBase,
                        onValueChange = {
                            customInsuranceBase = it
                            insuranceError = null
                        },
                        label = "Mức lương đóng BH",
                        keyboardType = KeyboardType.Number,
                        isCurrency = true
                    )

                    if (insuranceError != null) {
                        SpacerS()
                        Text(
                            text = insuranceError!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                SpacerL()

                // ===== NGƯỜI PHỤ THUỘC =====
                Text(
                    text = "Số người phụ thuộc",
                    fontWeight = FontWeight.Medium
                )

                SpacerS()

                AppNumberPicker(
                    value = dependents,
                    onDecrease = { if (dependents > 0) dependents-- },
                    onIncrease = { dependents++ }
                )

                SpacerXL()

                // ===== BUTTON =====
                AppButton(
                    text = "TÍNH",
                    onClick = {

                        val gross = grossIncome.toLongOrNull()

                        if (gross == null || gross <= 0) {
                            grossError = "Vui lòng nhập thu nhập hợp lệ"
                            return@AppButton
                        }

                        val customBase = if (insuranceMode == "CUSTOM") {

                            val value = customInsuranceBase.toLongOrNull()

                            if (value == null || value <= 0) {
                                insuranceError = "Vui lòng nhập mức đóng bảo hiểm hợp lệ"
                                return@AppButton
                            }

                            value
                        } else {
                            null
                        }

                        val result = SalaryTaxCalculator.calculate(
                            year = selectedYear.toInt(),
                            grossIncome = gross,
                            insuranceMode = insuranceMode,
                            customInsuranceBase = customBase,
                            dependents = dependents
                        )

                        taxResult = result

                        coroutineScope.launch {
                            resultRequester.bringIntoView()
                        }
                    }
                )

                SpacerL()

                // ===== RESULT =====
                if (taxResult != null) {

                    val gross = grossIncome.toLongOrNull() ?: 0
                    val netIncome =
                        gross - taxResult!!.insurance - taxResult!!.tax

                    val insuranceLabel =
                        if (insuranceMode == "GROSS")
                            "Bảo hiểm (10.5% Gross)"
                        else
                            "Bảo hiểm (10.5% Mức đóng)"

                    AppCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(resultRequester)
                    ) {

                        ResultRow("Gross", MoneyFormatter.format(gross))

                        ResultRow(
                            insuranceLabel,
                            MoneyFormatter.format(taxResult!!.insurance)
                        )

                        ResultRow(
                            "Thu nhập tính thuế",
                            MoneyFormatter.format(taxResult!!.taxableIncome)
                        )

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        ResultRow(
                            "Thuế phải nộp",
                            MoneyFormatter.format(taxResult!!.tax),
                            bold = true
                        )

                        SpacerM()

                        ResultRow(
                            "LƯƠNG NET THỰC NHẬN",
                            MoneyFormatter.format(netIncome),
                            bold = true,
                            highlight = true
                        )
                    }

                    SpacerL()
                }
            }
        }
    }
}