package com.happyappstudio.vntax.ui.settlement

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.monetization.NativeAdMedium
import com.happyappstudio.vntax.core.salary.*
import com.happyappstudio.vntax.core.utils.MoneyFormatter.dong
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity
import com.happyappstudio.vntax.data.store.SalaryProfileRepository
import com.happyappstudio.vntax.data.store.SettlementDeductionsRepository
import com.happyappstudio.vntax.ui.components.*
import com.happyappstudio.vntax.ui.salary.BracketRows
import com.happyappstudio.vntax.ui.theme.SuccessGreen
import com.happyappstudio.vntax.ui.theme.WarningAmber
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Mùa quyết toán (tháng 1 đến 4) mở sẵn năm vừa qua. */
internal fun defaultSettlementYear(today: LocalDate): Int =
    if (today.monthValue <= 4) today.year - 1 else today.year

internal fun salaryEntity(
    year: Int,
    month: Int,
    gross: Long,
    allowance: Long,
    insuranceMode: String,
    insuranceBase: Long?,
    dependents: Int,
    region: WageRegion
): SalaryMonthlyEntity {

    val result = SalaryTaxCalculator.calculate(
        year = year,
        month = month,
        grossIncome = gross,
        nonTaxableAllowance = allowance,
        insuranceMode = insuranceMode,
        customInsuranceBase = insuranceBase,
        dependents = dependents,
        region = region
    )

    return SalaryMonthlyEntity(
        year = year,
        month = month,
        grossIncome = gross,
        nonTaxableAllowance = allowance,
        insuranceMode = insuranceMode,
        insuranceBase = insuranceBase,
        dependents = dependents,
        insuranceAmount = result.insurance,
        taxableIncome = result.taxableIncome,
        taxAmount = result.tax,
        updatedAt = System.currentTimeMillis()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettlementScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val profileRepo = remember { SalaryProfileRepository(context) }
    val deductionsRepo = remember { SettlementDeductionsRepository(context) }
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }

    var year by rememberSaveable { mutableIntStateOf(defaultSettlementYear(today)) }
    var months by remember { mutableStateOf<List<SalaryMonthlyEntity>?>(null) }
    var region by remember { mutableStateOf(WageRegion.I) }
    var deductions by remember { mutableStateOf(SettlementDeductions()) }
    var taxPaid by remember { mutableStateOf<Long?>(null) }
    var editingMonth by remember { mutableStateOf<Int?>(null) }
    var confirmFill by remember { mutableStateOf(false) }

    suspend fun reloadMonths() {
        region = profileRepo.loadRegion()
        months = db.salaryDao().getByYear(year)
    }

    LaunchedEffect(year) {
        months = null
        deductions = deductionsRepo.load(year)
        taxPaid = deductionsRepo.loadTaxPaid(year)
        reloadMonths()
    }

    fun updateDeductions(value: SettlementDeductions) {
        deductions = value
        scope.launch { deductionsRepo.save(year, value) }
    }

    AppScreenScaffold(title = "Quyết toán thuế năm", onBack = onBack) { padding ->

        val data = months

        if (data == null) {
            LoadingBox(Modifier.padding(padding))
            return@AppScreenScaffold
        }

        val missing = (1..12).filter { month -> data.none { it.month == month } }
        val template = data.maxByOrNull { it.month }

        val result = remember(year, data, region, deductions, taxPaid) {
            AnnualTaxCalculator.calculateAnnual(year, data, region, deductions, taxPaid)
        }

        ScreenColumn(padding) {

            SectionCard("1. Lương các tháng trong năm", "Bấm vào từng tháng để nhập hoặc sửa") {

                AppDropdown(
                    label = "Năm quyết toán",
                    value = year.toString(),
                    options = (today.year - 1..today.year + 1).map { it.toString() },
                    onSelected = { year = it.toInt() }
                )

                PeriodGrid(
                    amounts = (1..12).map { month -> data.firstOrNull { it.month == month }?.grossIncome },
                    columns = 3,
                    title = { "Tháng $it" },
                    onClick = { editingMonth = it }
                )

                if (template != null && missing.isNotEmpty()) {
                    AppOutlinedButton(
                        text = "Dùng lương tháng ${template.month} cho ${missing.size} tháng còn trống",
                        onClick = { confirmFill = true }
                    )
                }
            }

            if (data.isEmpty()) {
                NoticeCard("Nhập lương ít nhất một tháng để xem bạn được hoàn hay phải nộp thêm thuế.")
            } else {

                if (missing.isNotEmpty()) {
                    NoticeCard(
                        "Bạn mới nhập ${data.size}/12 tháng. Tháng trống được tính là không có lương, " +
                                "nên kết quả chưa đúng nếu bạn vẫn đi làm các tháng đó.",
                        warning = true
                    )
                }

                SettlementHero(result, year)

                SettlementSteps(result, year, fromCertificate = taxPaid != null)
            }

            NativeAdMedium()

            SectionCard(
                "2. Điều chỉnh cho đúng thực tế",
                "Không bắt buộc. Kết quả tự cập nhật khi bạn nhập."
            ) {

                AmountField(
                    key = year,
                    label = "Thuế công ty đã khấu trừ",
                    initial = taxPaid,
                    hint = "Lấy từ chứng từ khấu trừ thuế TNCN. Bỏ trống thì app tự tính theo từng tháng.",
                    onChange = {
                        taxPaid = it
                        scope.launch { deductionsRepo.saveTaxPaid(year, it) }
                    }
                )

                if (SalaryTaxRules.medicalDeductionCap(year) > 0) {

                    AmountField(
                        key = year,
                        label = "Chi phí y tế",
                        initial = deductions.medical.takeIf { it > 0 },
                        hint = "Được trừ tối đa 23 triệu đồng/năm",
                        onChange = { updateDeductions(deductions.copy(medical = it ?: 0)) }
                    )

                    AmountField(
                        key = year,
                        label = "Chi phí giáo dục",
                        initial = deductions.education.takeIf { it > 0 },
                        hint = "Được trừ tối đa 24 triệu đồng/năm",
                        onChange = { updateDeductions(deductions.copy(education = it ?: 0)) }
                    )
                }

                AmountField(
                    key = year,
                    label = "Đóng góp từ thiện, nhân đạo",
                    initial = deductions.charity.takeIf { it > 0 },
                    hint = "Qua tổ chức được phép nhận đóng góp",
                    onChange = { updateDeductions(deductions.copy(charity = it ?: 0)) }
                )

                Hint("Các khoản trên cần có hóa đơn, chứng từ hợp lệ.")
            }

            NoticeCard(
                "Hạn nộp hồ sơ: chậm nhất 30/4/${year + 1} nếu bạn tự quyết toán, " +
                        "31/3/${year + 1} nếu ủy quyền cho công ty. Trùng ngày nghỉ thì lùi sang ngày làm việc kế tiếp."
            )

            SectionCard("Căn cứ pháp luật") { LegalLinks(LegalSources.SALARY) }
        }

        if (confirmFill && template != null) {
            AlertDialog(
                onDismissRequest = { confirmFill = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Điền ${missing.size} tháng còn trống?") },
                text = {
                    Text(
                        "Các tháng ${missing.joinToString(", ")} sẽ có lương ${dong(template.grossIncome)} " +
                                "như tháng ${template.month}. Tháng đã nhập giữ nguyên, bạn vẫn sửa được từng tháng."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        confirmFill = false
                        scope.launch {
                            missing.forEach { month ->
                                db.salaryDao().insert(
                                    salaryEntity(
                                        year = year,
                                        month = month,
                                        gross = template.grossIncome,
                                        allowance = template.nonTaxableAllowance,
                                        insuranceMode = template.insuranceMode,
                                        insuranceBase = template.insuranceBase,
                                        dependents = template.dependents,
                                        region = region
                                    )
                                )
                            }
                            reloadMonths()
                        }
                    }) { Text("Điền") }
                },
                dismissButton = {
                    TextButton(onClick = { confirmFill = false }) { Text("Hủy") }
                }
            )
        }

        editingMonth?.let { month ->
            ModalBottomSheet(
                onDismissRequest = { editingMonth = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                QuickEditSheetContent(
                    year = year,
                    month = month,
                    db = db,
                    profileRepo = profileRepo,
                    onSaved = {
                        editingMonth = null
                        AdsManager.onTaskFinished()
                        scope.launch { reloadMonths() }
                    }
                )
            }
        }
    }
}

@Composable
private fun SettlementHero(result: AnnualResult, year: Int) {

    val due = result.taxDue

    when {
        due < 0 -> ResultHero(
            "Bạn được hoàn thuế",
            -due,
            "Số thuế đã khấu trừ năm $year nhiều hơn số phải nộp",
            color = SuccessGreen
        )

        due == 0L -> ResultHero(
            "Bạn không phải nộp thêm", 0,
            "Số thuế đã khấu trừ năm $year bằng số phải nộp",
            color = SuccessGreen
        )

        due <= AnnualTaxCalculator.EXEMPT_ADDITIONAL_TAX -> ResultHero(
            "Bạn không phải nộp thêm", 0,
            "Còn thiếu ${dong(due)}, nhưng từ 50.000 đ trở xuống được miễn",
            color = SuccessGreen
        )

        else -> ResultHero(
            "Bạn phải nộp thêm",
            due,
            "Số thuế đã khấu trừ năm $year ít hơn số phải nộp",
            color = WarningAmber
        )
    }
}

@Composable
private fun SettlementSteps(result: AnnualResult, year: Int, fromCertificate: Boolean) {

    SectionCard("Cách tính") {

        BreakdownRow("Tổng lương cả năm", dong(result.totalGross))

        MinusRow("Bảo hiểm bắt buộc", result.totalInsurance)

        MinusRow(
            "Giảm trừ cho bản thân",
            result.personalDeductionTotal,
            "${dong(SalaryTaxRules.personalDeduction(year))} × 12 tháng, kể cả khi không làm đủ năm"
        )

        if (result.dependentDeductionTotal > 0) {
            MinusRow(
                "Giảm trừ người phụ thuộc",
                result.dependentDeductionTotal,
                "${dong(SalaryTaxRules.dependentDeduction(year))}/người/tháng, theo các tháng đã nhập"
            )
        }

        if (result.otherDeductionTotal > 0) {
            MinusRow("Y tế, giáo dục, từ thiện", result.otherDeductionTotal)
        }

        HorizontalDivider()

        BreakdownRow("Thu nhập tính thuế cả năm", dong(result.taxableIncome), strong = true)

        BracketRows(SalaryTaxCalculator.annualBreakdown(year, result.taxableIncome))

        HorizontalDivider()

        BreakdownRow("Thuế phải nộp cả năm", dong(result.annualTax), strong = true)

        MinusRow(
            "Thuế đã khấu trừ",
            result.totalTaxPaid,
            if (fromCertificate) "Theo số bạn nhập từ chứng từ"
            else "App tự tính theo từng tháng, hãy đối chiếu với chứng từ của công ty"
        )

        HorizontalDivider()

        BreakdownRow(
            if (result.taxDue < 0) "Được hoàn" else "Còn phải nộp",
            dong(kotlin.math.abs(result.taxDue)),
            strong = true,
            valueColor = MaterialTheme.colorScheme.primary
        )
    }
}

/** Ô nhập số tiền tùy chọn; để trống trả về null. */
@Composable
private fun AmountField(
    key: Any,
    label: String,
    initial: Long?,
    hint: String,
    onChange: (Long?) -> Unit
) {
    var text by rememberSaveable(key) {
        mutableStateOf(initial?.toString() ?: "")
    }

    MoneyField(
        label = label,
        value = text,
        onValueChange = {
            text = it
            onChange(it.toLongOrNull())
        },
        hint = hint
    )
}
