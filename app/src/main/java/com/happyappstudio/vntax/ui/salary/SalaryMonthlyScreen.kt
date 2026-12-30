package com.happyappstudio.vntax.ui.salary

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.monetization.NativeAdSmall
import com.happyappstudio.vntax.core.salary.SalaryTaxCalculator
import com.happyappstudio.vntax.core.salary.SalaryTaxResult
import com.happyappstudio.vntax.core.salary.SalaryTaxRules
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.core.utils.MoneyFormatter.dong
import com.happyappstudio.vntax.ui.components.*
import java.time.LocalDate

@Composable
fun SalaryMonthlyScreen(
    onBack: () -> Unit = {},
    onOpenSettlement: () -> Unit = {}
) {

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val activity = LocalActivity.current as Activity

    val viewModel: SalaryMonthlyViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentYear = LocalDate.now().year

    AppScreenScaffold(title = "Thuế lương hằng tháng", onBack = onBack) { padding ->

        if (!state.isInitialized) {
            LoadingBox(Modifier.padding(padding))
            return@AppScreenScaffold
        }

        ScreenColumn(padding, scrollState) {

            SectionCard("Thông tin lương") {

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                    AppDropdown(
                        label = "Tháng",
                        value = state.selectedMonth,
                        options = (1..12).map { it.toString() },
                        onSelected = {
                            viewModel.update { s -> s.copy(selectedMonth = it) }
                            viewModel.loadData()
                        },
                        modifier = Modifier.weight(1f)
                    )

                    AppDropdown(
                        label = "Năm",
                        value = state.selectedYear,
                        options = (currentYear - 1..currentYear + 1).map { it.toString() },
                        onSelected = {
                            viewModel.update { s -> s.copy(selectedYear = it) }
                            viewModel.loadData()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                SalaryInputFields(
                    year = state.selectedYear.toInt(),
                    gross = state.grossIncome,
                    onGrossChange = {
                        viewModel.update { s -> s.copy(grossIncome = it, grossError = null) }
                    },
                    grossError = state.grossError,
                    allowance = state.nonTaxableAllowance,
                    onAllowanceChange = {
                        viewModel.update { s -> s.copy(nonTaxableAllowance = it) }
                    },
                    insuranceMode = state.insuranceMode,
                    onInsuranceModeChange = {
                        viewModel.update { s -> s.copy(insuranceMode = it, insuranceError = null) }
                    },
                    insuranceBase = state.customInsuranceBase,
                    onInsuranceBaseChange = {
                        viewModel.update { s -> s.copy(customInsuranceBase = it, insuranceError = null) }
                    },
                    insuranceError = state.insuranceError,
                    dependents = state.dependents,
                    onDependentsChange = { viewModel.update { s -> s.copy(dependents = it) } },
                    region = state.region,
                    onRegionChange = viewModel::selectRegion
                )
            }

            AppButton(
                text = "Tính thuế",
                onClick = {
                    focusManager.clearFocus()
                    viewModel.calculate()
                    AdsManager.onCalculateClicked(activity)
                }
            )

            state.taxResult?.let { result ->
                ResultAnchor(scrollState, result) {
                    SalaryResult(state, result)
                    NoticeCard(
                        "Đã lưu lương tháng ${state.selectedMonth}/${state.selectedYear} để dùng khi quyết toán năm."
                    )
                    AppOutlinedButton(text = "Xem quyết toán năm", onClick = onOpenSettlement)
                }
            }

            NativeAdSmall()
        }
    }
}

@Composable
private fun ColumnScope.SalaryResult(state: SalaryMonthlyUiState, result: SalaryTaxResult) {

    val year = state.selectedYear.toInt()
    val gross = state.grossIncome.toLongOrNull() ?: 0
    val allowance = state.nonTaxableAllowance.toLongOrNull() ?: 0

    ResultHero(
        "Bạn thực nhận",
        result.netIncome,
        if (result.tax == 0L) "Tháng này bạn không phải nộp thuế TNCN"
        else "Đã trừ ${dong(result.tax)} thuế TNCN và ${dong(result.insurance)} bảo hiểm"
    )

    SectionCard("Cách tính") {

        BreakdownRow("Lương tháng", dong(gross))

        MinusRow(
            "Bảo hiểm bắt buộc",
            result.insurance,
            "BHXH 8%, BHYT 1,5% (tính trên tối đa " +
                    "${MoneyFormatter.readable(SalaryTaxRules.socialInsuranceCap(year, state.selectedMonth.toInt()))}); " +
                    "BHTN 1% (tính trên tối đa " +
                    "${MoneyFormatter.readable(SalaryTaxRules.unemploymentInsuranceCap(year, state.region))})"
        )

        MinusRow("Giảm trừ cho bản thân", result.personalDeduction, "Ai cũng được trừ mỗi tháng")

        if (state.dependents > 0) {
            MinusRow(
                "Giảm trừ người phụ thuộc",
                result.dependentDeduction,
                "${state.dependents} người × ${dong(SalaryTaxRules.dependentDeduction(year))}"
            )
        }

        HorizontalDivider()

        BreakdownRow(
            "Thu nhập tính thuế",
            dong(result.taxableIncome),
            if (result.taxableIncome == 0L) "Các khoản được trừ đã bằng hoặc lớn hơn lương" else null,
            strong = true
        )

        BracketRows(SalaryTaxCalculator.monthlyBreakdown(year, result.taxableIncome))

        HorizontalDivider()

        BreakdownRow(
            "Thuế TNCN tháng này",
            dong(result.tax),
            strong = true,
            valueColor = MaterialTheme.colorScheme.primary
        )

        BreakdownRow(
            "Thực nhận",
            dong(result.netIncome),
            if (allowance > 0) "Lương + phụ cấp ${dong(allowance)} − bảo hiểm − thuế"
            else "Lương − bảo hiểm − thuế",
            strong = true
        )
    }
}
