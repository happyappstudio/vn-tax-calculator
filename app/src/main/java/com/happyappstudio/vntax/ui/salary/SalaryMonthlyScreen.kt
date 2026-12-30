package com.happyappstudio.vntax.ui.salary

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.salary.SalaryTaxCalculator
import com.happyappstudio.vntax.core.salary.SalaryTaxRules
import com.happyappstudio.vntax.core.salary.WageRegion
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.ui.components.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.monetization.NativeAdSmall
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SalaryMonthlyScreen(
    onBack: () -> Unit = {}
) {

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val resultRequester = remember { BringIntoViewRequester() }
    val activity = LocalActivity.current as Activity

    val viewModel: SalaryMonthlyViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentYear = LocalDate.now().year

    LaunchedEffect(uiState.taxResult) {

        if (uiState.taxResult != null) {

            scrollState.animateScrollTo(scrollState.maxValue)

        }
    }

    AppScreenScaffold(
        title = "TNCN Theo Tháng",
        onBack = onBack
    ) { padding ->

        if (!uiState.isInitialized) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            return@AppScreenScaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(scrollState)
                .pointerInput(Unit) {
                    detectTapGestures { focusManager.clearFocus() }
                },
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ===== YEAR / MONTH =====

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                Box(Modifier.weight(1f)) {

                    AppDropdown(
                        label = "Năm",
                        value = uiState.selectedYear,
                        options = (currentYear - 1..currentYear + 1)
                            .map { it.toString() },
                        onSelected = {

                            viewModel.update { s ->
                                s.copy(selectedYear = it)
                            }

                            viewModel.loadData()
                        }
                    )
                }

                Box(Modifier.weight(1f)) {

                    AppDropdown(
                        label = "Tháng",
                        value = uiState.selectedMonth,
                        options = (1..12).map { it.toString() },
                        onSelected = {

                            viewModel.update { s ->
                                s.copy(selectedMonth = it)
                            }

                            viewModel.loadData()
                        }
                    )
                }
            }

            // ===== INCOME =====

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Box(Modifier.weight(1f)) {

                    AppTextField(
                        value = uiState.grossIncome,
                        onValueChange = {
                            viewModel.update { s ->
                                s.copy(grossIncome = it, grossError = null)
                            }
                        },
                        label = "Lương tháng",
                        isCurrency = true,
                        error = uiState.grossError
                    )
                }

                Box(Modifier.weight(1f)) {

                    AppTextField(
                        value = uiState.nonTaxableAllowance,
                        onValueChange = {
                            viewModel.update { s ->
                                s.copy(nonTaxableAllowance = it)
                            }
                        },
                        label = "Phụ cấp",
                        isCurrency = true
                    )
                }
            }

            // ===== INSURANCE =====
            val insuranceLabel =
                if (uiState.insuranceMode == "GROSS")
                    "Theo lương tháng"
                else
                    "Mức khác"

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Box(
                    modifier =
                        if (uiState.insuranceMode == "CUSTOM")
                            Modifier.weight(1f)
                        else
                            Modifier.fillMaxWidth()
                ) {

                    val insuranceLabel =
                        if (uiState.insuranceMode == "GROSS")
                            "Theo lương"
                        else
                            "Mức khác"

                    AppDropdown(
                        label = "Mức đóng BH",
                        value = insuranceLabel,
                        options = listOf(
                            "Theo lương",
                            "Mức khác"
                        ),
                        onSelected = {

                            viewModel.update { s ->

                                s.copy(
                                    insuranceMode =
                                        if (it == "Theo lương")
                                            "GROSS"
                                        else
                                            "CUSTOM"
                                )
                            }
                        }
                    )
                }

                if (uiState.insuranceMode == "CUSTOM") {

                    Box(Modifier.weight(1f)) {

                        AppTextField(
                            value = uiState.customInsuranceBase,
                            onValueChange = {
                                viewModel.update { s ->
                                    s.copy(customInsuranceBase = it)
                                }
                            },
                            label = "Lương đóng BH",
                            isCurrency = true,
                            error = uiState.insuranceError
                        )
                    }
                }
            }

            // ===== REGION =====
            // Vùng chỉ ảnh hưởng khi lương đóng BH vượt trần BHTN thấp nhất (vùng IV).
            val insuranceBase = SalaryTaxCalculator.insuranceBase(
                uiState.grossIncome.toLongOrNull() ?: 0,
                uiState.insuranceMode,
                uiState.customInsuranceBase.toLongOrNull()
            )

            if (insuranceBase > SalaryTaxRules.unemploymentInsuranceCap(
                    uiState.selectedYear.toInt(), WageRegion.IV
                )
            ) {
                AppDropdown(
                    label = "Vùng lương tối thiểu (trần BHTN)",
                    value = uiState.region.label,
                    options = WageRegion.entries.map { it.label },
                    onSelected = { label ->
                        viewModel.selectRegion(
                            WageRegion.entries.first { it.label == label }
                        )
                    }
                )
            }

            // ===== DEPENDENTS =====

            Text("Số người phụ thuộc", fontWeight = FontWeight.Normal, fontSize = 10.sp)

            AppNumberPicker(
                value = uiState.dependents,
                onDecrease = {
                    if (uiState.dependents > 0)
                        viewModel.update { it.copy(dependents = it.dependents - 1) }
                },
                onIncrease = {
                    viewModel.update { it.copy(dependents = it.dependents + 1) }
                }
            )

            // ===== BUTTON =====

            AppButton(
                text = "TÍNH THUẾ",
                onClick = {
                    viewModel.calculate()
                    AdsManager.onCalculateClicked(activity)
                }
            )

            //====== NATIVE ADS ===
            Spacer(Modifier.height(16.dp))
            NativeAdSmall()

            // ===== RESULT (chỉ hiển thị sau khi tính) =====

            uiState.taxResult?.let { result ->

                val gross = uiState.grossIncome.toLongOrNull() ?: 0
                val allowance = uiState.nonTaxableAllowance.toLongOrNull() ?: 0

                val year = uiState.selectedYear.toInt()

                AppCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(resultRequester)
                ) {

                    ResultRow(
                        "Lương tháng",
                        MoneyFormatter.format(gross),
                        info="Lương tháng bạn nhận được"
                    )

                    ResultRow(
                        "Phụ cấp không tính thuế",
                        MoneyFormatter.format(allowance),
                        info="Các khoản phụ cấp không tính thuế, bảo hiểm được ghi rõ trong HĐLD: ăn trưa, xăng xe..."
                    )

                    ResultRow(
                        "Tổng thu nhập trước thuế",
                        MoneyFormatter.format(gross + allowance),
                        info="Tổng thu nhập trước thuế = Lương tháng + Phụ cấp không tính thuế"
                    )

                    HorizontalDivider(
                        Modifier.padding(vertical = 8.dp)
                    )

                    ResultRow(
                        "Bảo hiểm",
                        MoneyFormatter.format(result.insurance),
                        info = "Gồm BHXH 8% và BHYT 1,5% trên mức lương đóng BH, tối đa " +
                                MoneyFormatter.format(
                                    SalaryTaxRules.socialInsuranceCap(
                                        year, uiState.selectedMonth.toInt()
                                    )
                                ) +
                                "đ; BHTN 1%, tối đa " +
                                MoneyFormatter.format(
                                    SalaryTaxRules.unemploymentInsuranceCap(year, uiState.region)
                                ) +
                                "đ (${uiState.region.label})"
                    )

                    ResultRow(
                        "Giảm trừ bản thân",
                        MoneyFormatter.format(result.personalDeduction),
                        info="Khoản giảm trừ gia cảnh cho bản thân người nộp thuế - cố định do nhà nước quy định"
                    )

                    ResultRow(
                        "Giảm trừ phụ thuộc",
                        MoneyFormatter.format(result.dependentDeduction),
                        info="Khoản giảm trừ gia cảnh cho những người phụ thuộc. Mỗi người phụ thuộc được giảm "+ MoneyFormatter.format(SalaryTaxRules.dependentDeduction(year)) + "đ"
                    )

                    HorizontalDivider(
                        Modifier.padding(vertical = 8.dp)
                    )

                    ResultRow(
                        "Thu nhập tính thuế",
                        MoneyFormatter.format(result.taxableIncome),
                        bold = true,
                        info="Thu nhập tính thuế = Lương tháng - Bảo hiểm - Giảm trừ bản thân - Giảm trừ phụ thuộc"
                    )

                    ResultRow(
                        "Thuế phải nộp",
                        MoneyFormatter.format(result.tax),
                        bold = true,
                        info="Thuế phải nộp là thuế lũy tiến tính trên khoản Thu nhập tính thuế"
                    )

                    HorizontalDivider(
                        Modifier.padding(vertical = 8.dp)
                    )

                    ResultRow(
                        "LƯƠNG NET THỰC NHẬN",
                        MoneyFormatter.format(result.netIncome),
                        bold = true,
                        highlight = true,
                        info="Lương NET = Tổng thu nhập trước thuế - Bảo hiểm - Thuế phải nộp"
                    )
                }
            }
        }
    }
}