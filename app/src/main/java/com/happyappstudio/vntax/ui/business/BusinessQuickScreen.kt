package com.happyappstudio.vntax.ui.business

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.business.*
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.monetization.NativeAdMedium
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.data.store.BusinessSettingsRepository
import com.happyappstudio.vntax.ui.business.utils.methodChoices
import com.happyappstudio.vntax.ui.business.utils.methodLabel
import com.happyappstudio.vntax.ui.business.utils.methodNote
import com.happyappstudio.vntax.ui.components.*
import com.happyappstudio.vntax.ui.theme.SuccessGreen
import kotlinx.coroutines.launch
import java.time.LocalDate

private enum class RevenuePeriod(val label: String, val perYear: Int) {
    MONTH("Mỗi tháng", 12),
    QUARTER("Mỗi quý", 4),
    YEAR("Cả năm", 1)
}

/** Ước tính thuế cả năm từ một con số doanh thu, không lưu dữ liệu. */
@Composable
fun BusinessQuickScreen(
    onBack: () -> Unit,
    onOpenLedger: () -> Unit
) {

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val settings = remember { BusinessSettingsRepository(context) }
    val currentYear = LocalDate.now().year

    var year by rememberSaveable { mutableIntStateOf(currentYear) }
    var period by rememberSaveable { mutableStateOf(RevenuePeriod.MONTH) }
    var revenue by rememberSaveable { mutableStateOf("") }
    var expense by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(BusinessType.TRADE) }
    var method by rememberSaveable { mutableStateOf(BusinessTaxMethod.REVENUE) }
    var vatReduced by rememberSaveable { mutableStateOf(false) }
    var showResult by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var loaded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!loaded) {
            val (_, savedMethod, savedType) = settings.load()
            method = BusinessTaxMethod.entries.firstOrNull { it.name == savedMethod }
                ?: BusinessTaxMethod.REVENUE
            type = BusinessType.fromName(savedType)
            vatReduced = settings.loadVatReduced()
            loaded = true
        }
    }

    val annualRevenue = (revenue.toLongOrNull() ?: 0) * period.perYear
    val annualExpense = (expense.toLongOrNull() ?: 0) * period.perYear
    val allowed = BusinessTaxRules.allowedMethods(year, annualRevenue, type)
    val appliedMethod = if (method in allowed) method else allowed.first()

    fun calculate(by: BusinessTaxMethod) = BusinessTaxYearlyRule.calculate(
        year, annualRevenue, annualExpense, type, by, vatReduced
    )

    val scrollState = rememberScrollState()
    var calculateCount by remember { mutableIntStateOf(0) }

    AppScreenScaffold(title = "Tính nhanh thuế kinh doanh", onBack = onBack) { padding ->

        ScreenColumn(padding, scrollState) {

            SectionCard("Hoạt động kinh doanh") {

                AppDropdown(
                    label = "Năm tính thuế",
                    value = year.toString(),
                    options = BusinessTaxRules.selectableYears(currentYear).map { it.toString() },
                    onSelected = {
                        year = it.toInt()
                        showResult = false
                    }
                )

                BusinessTypeDropdown(
                    selected = type,
                    onSelected = {
                        type = it
                        showResult = false
                        scope.launch { settings.saveBusinessType(it.name) }
                    }
                )
            }

            SectionCard("Doanh thu", "Tổng tiền bán hàng, dịch vụ, chưa trừ chi phí") {

                SegmentedChoice(
                    options = RevenuePeriod.entries.map { it to it.label },
                    selected = period,
                    onSelect = {
                        period = it
                        showResult = false
                    }
                )

                MoneyField(
                    label = "Doanh thu ${period.label.lowercase()}",
                    value = revenue,
                    onValueChange = {
                        revenue = it
                        error = null
                        showResult = false
                    },
                    error = error,
                    hint = if (period != RevenuePeriod.YEAR && annualRevenue > 0)
                        "Cả năm khoảng ${MoneyFormatter.readable(annualRevenue)}" else null
                )

                if (type != BusinessType.REAL_ESTATE_RENTAL) {
                    MoneyField(
                        label = "Chi phí ${period.label.lowercase()} (không bắt buộc)",
                        value = expense,
                        onValueChange = {
                            expense = it
                            showResult = false
                        },
                        hint = "Chỉ tính chi phí có hóa đơn, chứng từ. Dùng khi tính theo lợi nhuận."
                    )
                }

                if (BusinessTaxRules.canReduceVat(year, type)) {
                    VatReductionSwitch(vatReduced) {
                        vatReduced = it
                        showResult = false
                        scope.launch { settings.saveVatReduced(it) }
                    }
                }
            }

            if (annualRevenue > BusinessTaxRules.EXEMPT_REVENUE) {
                SectionCard("Cách tính thuế TNCN") {
                    if (allowed.size > 1) {
                        ChoiceGroup(
                            label = methodLabel(year, annualRevenue),
                            choices = methodChoices(allowed),
                            selected = appliedMethod,
                            onSelect = {
                                method = it
                                showResult = false
                                scope.launch { settings.saveTaxMethod(it.name) }
                            }
                        )
                    }
                    methodNote(year, annualRevenue, type)?.let {
                            NoticeCard(it, warning = allowed.size > 1)
                        }
                }
            }

            AppButton(
                text = "Tính thuế",
                onClick = {
                    if (annualRevenue <= 0) {
                        error = "Vui lòng nhập doanh thu"
                    } else {
                        focusManager.clearFocus()
                        showResult = true
                        AdsManager.onTaskFinished()
                        calculateCount++
                    }
                }
            )

            if (showResult && annualRevenue > 0) {

                val result = calculate(appliedMethod)

                ResultAnchor(scrollState, calculateCount) {

                    if (result.caseType == BusinessCase.EXEMPT) {

                        ResultHero(
                            "Thuế năm $year (ước tính)", 0,
                            "Doanh thu cả năm ${MoneyFormatter.readable(annualRevenue)}, chưa vượt 1 tỷ đồng",
                            color = SuccessGreen
                        )
                        ExemptNotice(year)
                        NativeAdMedium()

                    } else {

                        ResultHero(
                            "Thuế năm $year (ước tính)",
                            result.totalTax,
                            "Bình quân ${MoneyFormatter.dong(result.totalTax / 12)}/tháng"
                        )

                        if (appliedMethod == BusinessTaxMethod.PROFIT && annualExpense == 0L) {
                            MissingExpenseNotice()
                        }

                        AnnualTaxSteps(result)

                        NativeAdMedium()

                        if (annualExpense > 0 && allowed.size > 1) {
                            MethodComparison(
                                calculate(BusinessTaxMethod.REVENUE),
                                calculate(BusinessTaxMethod.PROFIT)
                            )
                        }

                        if (type == BusinessType.REAL_ESTATE_RENTAL) {
                            RentalFilingNotice(year)
                        } else {
                            QuarterlyEstimate(
                                year, annualRevenue, annualExpense, type, appliedMethod, vatReduced
                            )
                        }

                        AppOutlinedButton(
                            text = "Nhập doanh thu thật từng kỳ",
                            onClick = onOpenLedger
                        )
                    }
                }
            } else {
                // Cách xa nút "Tính thuế" để không bị bấm nhầm.
                Spacer(Modifier.height(16.dp))
                NativeAdMedium()
            }
        }
    }
}

@Composable
private fun QuarterlyEstimate(
    year: Int,
    annualRevenue: Long,
    annualExpense: Long,
    type: BusinessType,
    method: BusinessTaxMethod,
    vatReduced: Boolean
) {
    val monthly = BusinessTaxRules.filesMonthly(annualRevenue)
    val count = if (monthly) 12 else 4

    val filing = BusinessFilingCalculator.calculate(
        year = year,
        revenues = List(count) { annualRevenue / count },
        annualExpense = annualExpense,
        businessType = type,
        method = method,
        vatReduced = vatReduced,
        filesFromStart = true
    )

    FilingSchedule(
        filing,
        title = if (monthly) "Dự kiến nộp từng tháng" else "Dự kiến nộp từng quý",
        subtitle = "Giả sử doanh thu các kỳ bằng nhau và bạn khai thuế từ đầu năm. " +
                "Kỳ đầu thường ít hơn vì 1 tỷ không tính thuế TNCN được trừ dần từ đầu năm."
    )

    if (method == BusinessTaxMethod.PROFIT) SettlementNotice(filing, year)
}
