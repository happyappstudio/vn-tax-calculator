package com.happyappstudio.vntax.ui.business

import com.happyappstudio.vntax.ui.theme.TextSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyappstudio.vntax.core.business.*
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.monetization.NativeAdMedium
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.data.local.entity.BusinessMonthlyEntity
import com.happyappstudio.vntax.data.local.entity.BusinessQuarterEntity
import com.happyappstudio.vntax.data.remote.FirestoreSync
import com.happyappstudio.vntax.data.store.BusinessSettingsRepository
import com.happyappstudio.vntax.ui.business.utils.methodChoices
import com.happyappstudio.vntax.ui.business.utils.methodLabel
import com.happyappstudio.vntax.ui.business.utils.methodNote
import com.happyappstudio.vntax.ui.components.*
import com.happyappstudio.vntax.ui.theme.SuccessGreen
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Doanh thu, chi phí đã nhập của một tháng hoặc một quý. */
private data class LedgerEntry(val index: Int, val revenue: Long, val expense: Long?)

private const val MODE_MONTH = "MONTH"
private const val MODE_QUARTER = "QUARTER"

/** Ghi doanh thu thật từng kỳ, tính số thuế phải khai và hạn nộp. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessLedgerScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val settings = remember { BusinessSettingsRepository(context) }
    val scope = rememberCoroutineScope()
    val currentYear = LocalDate.now().year

    var year by rememberSaveable { mutableIntStateOf(currentYear) }
    var mode by remember { mutableStateOf<String?>(null) }
    var type by remember { mutableStateOf(BusinessType.TRADE) }
    var method by remember { mutableStateOf(BusinessTaxMethod.REVENUE) }
    var vatReduced by remember { mutableStateOf(false) }
    var filesFromStart by remember { mutableStateOf(false) }
    var entries by remember { mutableStateOf<List<LedgerEntry>?>(null) }
    var editing by remember { mutableStateOf<Int?>(null) }

    suspend fun loadEntries(ofYear: Int, ofMode: String): List<LedgerEntry> =
        if (ofMode == MODE_MONTH)
            db.businessMonthlyDao().getByYear(ofYear)
                .map { LedgerEntry(it.month, it.revenue, it.expense) }
        else
            db.businessQuarterDao().getByYear(ofYear)
                .map { LedgerEntry(it.quarter, it.revenue, it.expense) }

    LaunchedEffect(Unit) {
        val (savedMode, savedMethod, savedType) = settings.load()
        method = BusinessTaxMethod.entries.firstOrNull { it.name == savedMethod }
            ?: BusinessTaxMethod.REVENUE
        type = BusinessType.fromName(savedType)
        vatReduced = settings.loadVatReduced()
        mode = savedMode
    }

    LaunchedEffect(year, mode) {
        val loadedMode = mode ?: return@LaunchedEffect
        entries = null
        filesFromStart = settings.loadFilesFromStart(year)
            ?: (loadEntries(year - 1, loadedMode).sumOf { it.revenue } > BusinessTaxRules.EXEMPT_REVENUE)
        entries = loadEntries(year, loadedMode)
    }

    AppScreenScaffold(title = "Sổ doanh thu & tờ khai", onBack = onBack) { padding ->

        val loaded = entries
        val currentMode = mode

        if (loaded == null || currentMode == null) {
            LoadingBox(Modifier.padding(padding))
            return@AppScreenScaffold
        }

        val monthly = currentMode == MODE_MONTH
        val count = if (monthly) 12 else 4
        val revenues = (1..count).map { i -> loaded.firstOrNull { it.index == i }?.revenue }
        val totalRevenue = loaded.sumOf { it.revenue }
        val totalExpense = loaded.sumOf { it.expense ?: 0 }
        val isRental = type == BusinessType.REAL_ESTATE_RENTAL

        ScreenColumn(padding) {

            SectionCard("1. Thông tin của bạn") {

                AppDropdown(
                    label = "Năm",
                    value = year.toString(),
                    options = BusinessTaxRules.selectableYears(currentYear).map { it.toString() },
                    onSelected = { year = it.toInt() }
                )

                BusinessTypeDropdown(
                    selected = type,
                    onSelected = {
                        type = it
                        scope.launch { settings.saveBusinessType(it.name) }
                    }
                )

                if (!isRental) {
                    ChoiceGroup(
                        label = "Doanh thu cả năm ${year - 1} của bạn",
                        choices = listOf(
                            Choice(
                                false, "Từ 1 tỷ trở xuống, hoặc mới kinh doanh",
                                "Bắt đầu khai từ quý có doanh thu cộng dồn vượt 1 tỷ, tính cho cả doanh thu từ đầu năm"
                            ),
                            Choice(true, "Trên 1 tỷ", "Khai thuế từ quý I")
                        ),
                        selected = filesFromStart,
                        onSelect = {
                            filesFromStart = it
                            scope.launch { settings.saveFilesFromStart(year, it) }
                        }
                    )
                }

                if (BusinessTaxRules.canReduceVat(year, type)) {
                    VatReductionSwitch(vatReduced) {
                        vatReduced = it
                        scope.launch { settings.saveVatReduced(it) }
                    }
                }
            }

            SectionCard("2. Doanh thu từng kỳ", "Bấm vào từng ô để nhập hoặc sửa") {

                SegmentedChoice(
                    options = listOf(MODE_MONTH to "Nhập theo tháng", MODE_QUARTER to "Nhập theo quý"),
                    selected = currentMode,
                    onSelect = {
                        mode = it
                        scope.launch { settings.saveMode(it) }
                    }
                )

                PeriodGrid(
                    amounts = revenues,
                    columns = if (monthly) 3 else 2,
                    title = { if (monthly) "Tháng $it" else quarterName(it) },
                    onClick = { editing = it }
                )

                BreakdownRow("Tổng doanh thu đã nhập", MoneyFormatter.dong(totalRevenue), strong = true)

                if (totalExpense > 0 && !isRental) {
                    BreakdownRow("Tổng chi phí có chứng từ", MoneyFormatter.dong(totalExpense))
                }
            }

            if (totalRevenue > 0) {

                val allowed = BusinessTaxRules.allowedMethods(year, totalRevenue, type)
                val appliedMethod = if (method in allowed) method else allowed.first()

                fun fileBy(by: BusinessTaxMethod) = BusinessFilingCalculator.calculate(
                    year = year,
                    revenues = filingRevenues(revenues, totalRevenue),
                    annualExpense = totalExpense,
                    businessType = type,
                    method = by,
                    vatReduced = vatReduced,
                    filesFromStart = isRental || filesFromStart
                )

                val filing = fileBy(appliedMethod)
                val annual = filing.annual

                if (totalRevenue > BusinessTaxRules.EXEMPT_REVENUE) {
                    SectionCard("3. Cách tính thuế TNCN") {
                        if (allowed.size > 1) {
                            ChoiceGroup(
                                label = methodLabel(year, totalRevenue),
                                choices = methodChoices(allowed),
                                selected = appliedMethod,
                                onSelect = {
                                    method = it
                                    scope.launch { settings.saveTaxMethod(it.name) }
                                }
                            )
                        }
                        methodNote(year, totalRevenue, type)?.let {
                            NoticeCard(it, warning = allowed.size > 1)
                        }
                        if (appliedMethod == BusinessTaxMethod.PROFIT && totalExpense == 0L) {
                            MissingExpenseNotice()
                        }
                    }
                }

                val exempt = annual.caseType == BusinessCase.EXEMPT
                val filled = loaded.size

                ResultHero(
                    label = if (filled < count) "Thuế năm $year, tính theo doanh thu đã nhập"
                    else "Tổng thuế năm $year",
                    amount = annual.totalTax,
                    caption = when {
                        exempt -> "Doanh thu ${MoneyFormatter.readable(totalRevenue)}, chưa vượt 1 tỷ đồng"
                        filled < count -> "Đã nhập $filled/$count ${if (monthly) "tháng" else "quý"}"
                        else -> null
                    },
                    color = if (exempt) SuccessGreen else MaterialTheme.colorScheme.primary
                )

                if (exempt) ExemptNotice(year)

                if (isRental) {

                    if (!exempt) {
                        AnnualTaxSteps(annual)
                        NativeAdMedium()
                        RentalFilingNotice(year)
                    }

                } else {

                    if (!exempt || filesFromStart) {
                        FilingSchedule(
                            filing,
                            title = if (filing.periods.size == 12) "Số thuế từng tháng" else "Số thuế từng quý",
                            subtitle = "Điền vào tờ khai 01/CNKD. Sàn thương mại điện tử đã khấu trừ " +
                                    "thuế thì phần đó không phải nộp lại."
                        )
                    }

                    NativeAdMedium()

                    val firstFiled = filing.periods.firstOrNull { it.mustFile }

                    if (!exempt && firstFiled != null && firstFiled.declaredRevenue != firstFiled.revenue) {
                        NoticeCard(
                            "Kỳ đầu tiên vượt 1 tỷ, bạn khai và nộp thuế cho toàn bộ doanh thu từ đầu năm, " +
                                    "nên số thuế kỳ đó cao hơn. Các kỳ sau chỉ tính doanh thu của kỳ."
                        )
                    }

                    if (!exempt) {

                        AnnualTaxSteps(annual)

                        if (totalExpense > 0 && allowed.size > 1) {
                            MethodComparison(
                                fileBy(BusinessTaxMethod.REVENUE).annual,
                                fileBy(BusinessTaxMethod.PROFIT).annual
                            )
                        }

                        if (appliedMethod == BusinessTaxMethod.PROFIT) SettlementNotice(filing, year)

                    } else if (filing.settlement < 0) {
                        NoticeCard(
                            "Nếu cả năm không vượt 1 tỷ đồng, ${MoneyFormatter.dong(-filing.settlement)} " +
                                    "đã nộp là nộp thừa, bạn được đề nghị bù trừ hoặc hoàn."
                        )
                    }
                }
            } else {
                NoticeCard("Nhập doanh thu ít nhất một kỳ để xem số thuế và hạn nộp.")
                NativeAdMedium()
            }

            SectionCard("Căn cứ pháp luật") { LegalLinks(LegalSources.BUSINESS) }
        }

        editing?.let { index ->

            val entry = loaded.firstOrNull { it.index == index }

            ModalBottomSheet(
                onDismissRequest = { editing = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                LedgerEntrySheet(
                    title = if (monthly) "Tháng $index/$year" else "${quarterName(index)}/$year",
                    entry = entry,
                    showExpense = !isRental,
                    onSave = { revenue, expense ->
                        AdsManager.onTaskFinished()
                        scope.launch {
                            if (monthly) {
                                val entity = BusinessMonthlyEntity(
                                    year = year,
                                    month = index,
                                    revenue = revenue,
                                    expense = expense,
                                    taxMethod = method,
                                    businessType = type
                                )
                                db.businessMonthlyDao().insert(entity)
                                launch { FirestoreSync.syncBusinessMonthly(context, entity) }
                            } else {
                                val entity = BusinessQuarterEntity(
                                    year = year,
                                    quarter = index,
                                    revenue = revenue,
                                    expense = expense,
                                    businessType = type,
                                    method = method,
                                    vatTax = 0,
                                    personalTax = 0
                                )
                                db.businessQuarterDao().insert(entity)
                                launch { FirestoreSync.syncBusinessQuarter(context, entity) }
                            }
                            entries = loadEntries(year, currentMode)
                            editing = null
                        }
                    },
                    onDelete = {
                        scope.launch {
                            if (monthly) db.businessMonthlyDao().delete(year, index)
                            else db.businessQuarterDao().delete(year, index)
                            entries = loadEntries(year, currentMode)
                            editing = null
                        }
                    }
                )
            }
        }
    }
}

/** Nhập theo tháng vẫn khai theo quý, trừ khi doanh thu trên 50 tỷ đồng/năm. */
private fun filingRevenues(revenues: List<Long?>, total: Long): List<Long> {
    val values = revenues.map { it ?: 0 }
    return if (values.size == 12 && !BusinessTaxRules.filesMonthly(total))
        values.chunked(3).map { it.sum() }
    else values
}

@Composable
private fun LedgerEntrySheet(
    title: String,
    entry: LedgerEntry?,
    showExpense: Boolean,
    onSave: (Long, Long?) -> Unit,
    onDelete: () -> Unit
) {
    var revenue by rememberSaveable { mutableStateOf(entry?.revenue?.toString() ?: "") }
    var expense by rememberSaveable { mutableStateOf(entry?.expense?.toString() ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(title, fontSize = TextSize.Title, fontWeight = FontWeight.SemiBold)

        MoneyField(
            label = "Doanh thu",
            value = revenue,
            onValueChange = {
                revenue = it
                error = null
            },
            error = error,
            hint = "Tổng tiền bán hàng, dịch vụ, chưa trừ chi phí"
        )

        if (showExpense) {
            MoneyField(
                label = "Chi phí có chứng từ (không bắt buộc)",
                value = expense,
                onValueChange = { expense = it },
                hint = "Dùng khi tính thuế theo lợi nhuận"
            )
        }

        AppButton(
            text = "Lưu",
            onClick = {
                val amount = revenue.toLongOrNull()
                if (amount == null) error = "Vui lòng nhập doanh thu, nhập 0 nếu không có"
                else onSave(amount, expense.toLongOrNull())
            }
        )

        if (entry != null) AppOutlinedButton(text = "Xóa số liệu kỳ này", onClick = onDelete)
    }
}
