package com.happyappstudio.vntax.ui.settlement

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.monetization.NativeAdMedium
import com.happyappstudio.vntax.core.salary.AnnualResult
import com.happyappstudio.vntax.core.salary.AnnualTaxCalculator
import com.happyappstudio.vntax.core.salary.SalaryTaxCalculator
import com.happyappstudio.vntax.core.salary.SalaryTaxRules
import com.happyappstudio.vntax.core.salary.SettlementDeductions
import com.happyappstudio.vntax.core.salary.WageRegion
import com.happyappstudio.vntax.core.salary.SalaryTaxCalculator.rangeText
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity
import com.happyappstudio.vntax.data.store.SalaryProfileRepository
import com.happyappstudio.vntax.data.store.SettlementDeductionsRepository
import com.happyappstudio.vntax.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettlementScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val coroutineScope = rememberCoroutineScope()

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    var selectedYear by remember { mutableStateOf(currentYear.toString()) }
    var monthlyData by remember { mutableStateOf<List<SalaryMonthlyEntity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val profileRepo = remember { SalaryProfileRepository(context) }
    val deductionsRepo = remember { SettlementDeductionsRepository(context) }
    var region by remember { mutableStateOf(WageRegion.I) }
    var deductions by remember { mutableStateOf(SettlementDeductions()) }

    fun updateDeductions(value: SettlementDeductions) {
        val year = selectedYear.toInt()
        deductions = value
        coroutineScope.launch {
            deductionsRepo.save(year, value)
        }
    }

    var showBreakdown by remember { mutableStateOf(false) }
    var selectedMonthForEdit by remember { mutableStateOf<Int?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val yearOptions = remember(currentYear) {
        (currentYear - 1..currentYear + 1)
            .map { it.toString() }
    }

    // ================= LOAD DATA =================
    LaunchedEffect(selectedYear) {

        isLoading = true

        val data = withContext(Dispatchers.IO) {
            db.salaryDao().getByYear(selectedYear.toInt())
        }

        monthlyData = data
        region = profileRepo.loadRegion()
        deductions = deductionsRepo.load(selectedYear.toInt())
        isLoading = false
    }

    // ================= COMPUTE =================

    val annualResult: AnnualResult = remember(
        selectedYear, monthlyData, region, deductions
    ) {
        AnnualTaxCalculator.calculateAnnual(
            year = selectedYear.toInt(),
            monthlyData = monthlyData,
            region = region,
            deductions = deductions
        )
    }

    val monthMap = remember(monthlyData) {
        monthlyData.associateBy { it.month }
    }

    val monthUiList = remember(monthMap) {
        (1..12).map { month ->

            val entity = monthMap[month]

            if (entity != null) {
                MonthUiModel(
                    month = month,
                    isFilled = true,
                    gross = entity.grossIncome,
                    nonTaxableAllowance = entity.nonTaxableAllowance,
                    insuranceBase = entity.insuranceBase,
                    dependents = entity.dependents
                )
            } else {
                MonthUiModel(
                    month = month,
                    isFilled = false
                )
            }
        }
    }

    val filledCount = remember(monthUiList) {
        monthUiList.count { it.isFilled }
    }

    val difference = remember(annualResult) {
        annualResult.totalTaxPaid - annualResult.annualTax
    }

    val breakdown = remember(showBreakdown, selectedYear, annualResult.taxableIncome) {

        if (!showBreakdown) emptyList()
        else SalaryTaxCalculator.annualBreakdown(
            selectedYear.toInt(),
            annualResult.taxableIncome
        )
    }

    // ================= UI =================

    AppScreenScaffold(
        title = "Quyết Toán Năm",
        onBack = onBack
    ) { padding ->

        if (isLoading) {

            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            return@AppScreenScaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ===== YEAR =====

            AppDropdown(
                label = "Chọn năm",
                value = selectedYear,
                options = yearOptions,
                onSelected = { selectedYear = it }
            )

            // ===== SUMMARY =====

            AppCard {

                ResultRow(
                    "Tổng thu nhập chịu thuế",
                    MoneyFormatter.format(annualResult.totalGross),
                    info = "Tổng lương, thưởng chịu thuế cả năm, chưa trừ các khoản giảm trừ"
                )

                ResultRow(
                    "Tổng phụ cấp không tính thuế",
                    MoneyFormatter.format(annualResult.totalNonTaxableAllowance),
                    info = "Tổng các phụ cấp không tính thuế cả năm (tiền ăn, xăng xe...)"
                )

                HorizontalDivider(Modifier.padding(vertical = 8.dp))

                ResultRow(
                    "Tổng bảo hiểm",
                    MoneyFormatter.format(annualResult.totalInsurance),
                    info = "Tổng BHXH 8%, BHYT 1,5% và BHTN 1% của các tháng đã nhập, tính trên mức lương đóng BH và không vượt mức trần"
                )

                ResultRow(
                    "Giảm trừ bản thân",
                    MoneyFormatter.format(annualResult.personalDeductionTotal),
                    info = "${MoneyFormatter.format(SalaryTaxRules.personalDeduction(selectedYear.toInt()))}đ × 12 tháng, được tính đủ kể cả khi không làm việc cả năm"
                )

                ResultRow(
                    "Giảm trừ phụ thuộc",
                    MoneyFormatter.format(annualResult.dependentDeductionTotal),
                    info = "${MoneyFormatter.format(SalaryTaxRules.dependentDeduction(selectedYear.toInt()))}đ/tháng cho mỗi người phụ thuộc"
                )

                if (annualResult.otherDeductionTotal > 0) {
                    ResultRow(
                        "Giảm trừ khác",
                        MoneyFormatter.format(annualResult.otherDeductionTotal),
                        info = "Y tế, giáo dục (đã áp mức tối đa) và từ thiện"
                    )
                }

                HorizontalDivider(Modifier.padding(vertical = 8.dp))

                ResultRow(
                    "Thu nhập tính thuế năm",
                    MoneyFormatter.format(annualResult.taxableIncome),
                    bold = true,
                    info = "Tổng thu nhập tính thuế = Tổng thu nhập - Tổng bảo hiểm - Tổng giảm trừ bản thân - Tổng giảm trừ phụ thuộc - Giảm trừ khác"
                )

                ResultRow(
                    "Thuế TNCN theo năm",
                    MoneyFormatter.format(annualResult.annualTax),
                    bold = true,
                    info = "Thuế lũy tiến theo biểu thuế năm, tính trên khoản Thu nhập tính thuế"
                )

                if (annualResult.annualTax > 0) {
                    TextButton(
                        onClick = { showBreakdown = !showBreakdown }
                    ) {
                        Text(
                            if (showBreakdown)
                                "Ẩn chi tiết biểu thuế ▲"
                            else
                                "Xem chi tiết biểu thuế ▼"
                        )
                    }

                    if (showBreakdown) {

                        AppCard(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {

                            breakdown.forEachIndexed { index, bracket ->

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {

                                    Text(
                                        text = "Bậc ${index + 1} • ${bracket.rate}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = "Khoảng thu nhập: ${bracket.rangeText()}",
                                        style = MaterialTheme.typography.bodySmall
                                    )

                                    Text(
                                        text = "Thu nhập ở bậc này: ${
                                            MoneyFormatter.format(bracket.taxablePortion)
                                        }",
                                        style = MaterialTheme.typography.bodySmall
                                    )

                                    Text(
                                        text = "Thuế bậc này: ${
                                            MoneyFormatter.format(bracket.taxAmount)
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (index != breakdown.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 8.dp))

                ResultRow(
                    "Thuế đã tạm khấu trừ",
                    MoneyFormatter.format(annualResult.totalTaxPaid),
                    info = "Tổng thuế của từng tháng do app tính. Hãy đối chiếu với chứng từ khấu trừ thuế của công ty"
                )

                when {

                    difference > 0 -> ResultRow(
                        "Số tiền được hoàn",
                        MoneyFormatter.format(difference),
                        bold = true,
                        highlight = true,
                        info = "Số tiền được hoàn =  Tổng thuế đã nộp - Tổng thuế cả năm"
                    )

                    difference < 0 -> ResultRow(
                        "Số tiền phải nộp thêm",
                        MoneyFormatter.format(-difference),
                        bold = true,
                        highlight = true,
                        info = "Số tiền phải nộp thêm = Tổng thuế cả năm - Thuế đã tạm khấu trừ" +
                                if (-difference <= AnnualTaxCalculator.EXEMPT_ADDITIONAL_TAX)
                                    ". Từ 50.000đ trở xuống được miễn"
                                else ""
                    )

                    else -> ResultRow(
                        "Số tiền phải nộp thêm:",
                        "0",
                        bold = true,
                        info = "Đã quyết toán đủ: Tổng thuế cả năm = Tổng thuế đã nộp"
                    )
                }
            }

            // ===== OTHER DEDUCTIONS =====

            AppCard {

                Text(
                    "Giảm trừ khác khi tự quyết toán",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                if (SalaryTaxRules.medicalDeductionCap(selectedYear.toInt()) > 0) {

                    DeductionField(
                        label = "Y tế (tối đa 23 triệu/năm)",
                        value = deductions.medical,
                        onChange = { updateDeductions(deductions.copy(medical = it)) }
                    )

                    DeductionField(
                        label = "Giáo dục (tối đa 24 triệu/năm)",
                        value = deductions.education,
                        onChange = { updateDeductions(deductions.copy(education = it)) }
                    )
                }

                DeductionField(
                    label = "Từ thiện, nhân đạo",
                    value = deductions.charity,
                    onChange = { updateDeductions(deductions.copy(charity = it)) }
                )

                Text(
                    "Cần có hóa đơn, chứng từ hợp lệ.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ===== WARNING =====

            if (filledCount < 12) {

                AppHighlightCard {

                    Text(
                        "Bạn mới nhập $filledCount/12 tháng. Kết quả chỉ là tạm tính.",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // ===== LEGEND =====

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                LegendItem("Lương tháng", MaterialTheme.colorScheme.primary)

                LegendItem("Phụ cấp", Color(0xFF3D3542))

                LegendItem("Lương đóng BH", Color(0xFF009688))

                LegendItem("Phụ thuộc", Color(0xFFFF9800))
            }

            // ===== GRID =====

            MonthGrid(
                months = monthUiList,
                onMonthClick = { month ->
                    selectedMonthForEdit = month
                    showBottomSheet = true
                }
            )
            //====== NATIVE ADS ===
            Spacer(Modifier.height(16.dp))
            NativeAdMedium()
            Spacer(Modifier.height(16.dp))

            //===== LINK THAM KHẢO ======
            LegalLinks(LegalSources.SALARY)
        }
    }

    // ================= BOTTOM SHEET =================

    selectedMonthForEdit?.let { month ->

        if (showBottomSheet) {

            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {

                QuickEditSheetContent(
                    year = selectedYear.toInt(),
                    month = month,
                    db = db,
                    onSaved = {

                        showBottomSheet = false

                        coroutineScope.launch {

                            monthlyData = withContext(Dispatchers.IO) {
                                db.salaryDao().getByYear(
                                    selectedYear.toInt()
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DeductionField(
    label: String,
    value: Long,
    onChange: (Long) -> Unit
) {
    AppTextField(
        value = if (value == 0L) "" else value.toString(),
        onValueChange = { onChange(it.toLongOrNull() ?: 0) },
        label = label,
        isCurrency = true
    )
}
