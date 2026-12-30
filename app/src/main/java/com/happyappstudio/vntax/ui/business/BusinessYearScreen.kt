package com.happyappstudio.vntax.ui.business

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.business.BusinessTaxEstimator
import com.happyappstudio.vntax.core.business.BusinessTaxMethod
import com.happyappstudio.vntax.core.business.BusinessTaxRules
import com.happyappstudio.vntax.core.business.BusinessType
import com.happyappstudio.vntax.core.monetization.NativeAdMedium
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.data.local.entity.BusinessMonthlyEntity
import com.happyappstudio.vntax.data.local.entity.BusinessQuarterEntity
import com.happyappstudio.vntax.data.store.BusinessSettingsRepository
import com.happyappstudio.vntax.ui.business.utils.buildBusinessMonthUi
import com.happyappstudio.vntax.ui.business.utils.buildBusinessQuarterUi
import com.happyappstudio.vntax.ui.business.utils.businessTaxNote
import com.happyappstudio.vntax.ui.business.utils.personalTaxExplanation
import com.happyappstudio.vntax.ui.business.utils.vatExplanation
import com.happyappstudio.vntax.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.collections.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessYearScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val settingsRepo = remember { BusinessSettingsRepository(context) }

    val currentYear = LocalDate.now().year
    var selectedYear by remember { mutableStateOf(currentYear) }

    var mode by remember { mutableStateOf("MONTH") }

    var months by remember { mutableStateOf<List<BusinessMonthUiModel>>(emptyList()) }
    var quarters by remember { mutableStateOf<List<BusinessQuarterUiModel>>(emptyList()) }

    var selectedTaxMethod by remember {
        mutableStateOf(BusinessTaxMethod.REVENUE)
    }

    var selectedBusinessType by remember {
        mutableStateOf(BusinessType.TRADE)
    }

    var vatReduced by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {

        val (savedMode, savedMethod, savedType) =
            settingsRepo.load()

        mode = savedMode

        selectedTaxMethod =
            if (savedMethod == "PROFIT")
                BusinessTaxMethod.PROFIT
            else
                BusinessTaxMethod.REVENUE

        selectedBusinessType = BusinessType.fromName(savedType)
        vatReduced = settingsRepo.loadVatReduced()
    }

    var showMonthSheet by remember { mutableStateOf(false) }
    var editMonth by remember {
        mutableStateOf<BusinessMonthUiModel?>(null)
    }

    var showQuarterSheet by remember { mutableStateOf(false) }
    var editQuarter by remember {
        mutableStateOf<BusinessQuarterUiModel?>(null)
    }


    suspend fun reloadMonths() {

        val data = withContext(Dispatchers.IO) {
            db.businessMonthlyDao().getByYear(selectedYear.toInt())
        }

        months =
            buildBusinessMonthUi(
                data = data,
                method = selectedTaxMethod,
                vatReduced = vatReduced
            )
    }

    suspend fun reloadQuarters() {

        val data = withContext(Dispatchers.IO) {
            db.businessQuarterDao().getByYear(selectedYear.toInt())
        }

        quarters =
            buildBusinessQuarterUi(
                data = data,
                method = selectedTaxMethod,
                vatReduced = vatReduced
            )
    }

    LaunchedEffect(selectedYear, mode, selectedTaxMethod) {

        if (mode == "MONTH") {

            months = emptyList()   // ⭐ reset

            reloadMonths()

        } else {

            quarters = emptyList() // ⭐ reset

            reloadQuarters()
        }
    }

    val totalRevenue by remember(months, quarters, mode) {
        derivedStateOf {
            if (mode == "MONTH")
                months.sumOf { it.revenue }
            else
                quarters.sumOf { it.revenue }
        }
    }

    val totalExpense by remember(months, quarters, mode) {
        derivedStateOf {
            if (mode == "MONTH")
                months.sumOf { it.expense ?: 0 }
            else
                quarters.sumOf { it.expense ?: 0 }
        }
    }

    val allowedMethods = remember(selectedYear, totalRevenue, selectedBusinessType) {
        BusinessTaxRules.allowedMethods(
            selectedYear,
            totalRevenue,
            selectedBusinessType
        )
    }

    // Không ghi đè lựa chọn đã lưu khi luật không cho phép dùng ở mức doanh thu này.
    val appliedMethod =
        if (selectedTaxMethod in allowedMethods) selectedTaxMethod
        else allowedMethods.first()

    val taxResult = remember(
        selectedYear,
        totalRevenue,
        totalExpense,
        selectedBusinessType,
        appliedMethod,
        vatReduced
    ) {
        if (totalRevenue == 0L) null
        else BusinessTaxEstimator.fromYear(
            year = selectedYear,
            annualRevenue = totalRevenue,
            annualExpense = totalExpense,
            businessType = selectedBusinessType,
            method = appliedMethod,
            vatReduced = vatReduced
        )
    }

    val scrollState = rememberScrollState()

    AppScreenScaffold(
        title = "Thuế Hộ Kinh Doanh Theo Năm",
        onBack = onBack
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .imePadding()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            AppDropdown(
                label = "Năm",
                value = selectedYear.toString(),
                options = (maxOf(currentYear - 1, BusinessTaxRules.FIRST_SUPPORTED_YEAR)..currentYear + 1)
                    .map { it.toString() },
                onSelected = { selectedYear = it.toInt() }
            )

            BusinessTypeDropdown(

                selected = selectedBusinessType,

                onSelected = { type ->

                    selectedBusinessType = type

                    scope.launch {
                        settingsRepo.saveBusinessType(type.name)
                    }
                }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                AppDropdown(
                    label = "Khai thuế",
                    value = if (mode == "MONTH") "Theo tháng" else "Theo quý",
                    options = listOf("Theo tháng", "Theo quý"),

                    onSelected = {

                        mode =
                            if (it == "Theo tháng")
                                "MONTH"
                            else
                                "QUARTER"

                        scope.launch {
                            settingsRepo.saveMode(mode)
                        }
                    },

                    modifier = Modifier.weight(1f)
                )

                AppDropdown(
                    label = "Tính thuế",

                    value = appliedMethod.shortLabel,

                    options = allowedMethods.map { it.shortLabel },

                    enabled = allowedMethods.size > 1,

                    onSelected = {

                        selectedTaxMethod =
                            BusinessTaxMethod.entries.first { m ->
                                m.shortLabel == it
                            }

                        scope.launch {
                            settingsRepo.saveTaxMethod(selectedTaxMethod.name)
                        }
                    },

                    modifier = Modifier.weight(1f)
                )
            }

            if (BusinessTaxRules.canReduceVat(selectedYear, selectedBusinessType)) {
                VatReductionSwitch(
                    checked = vatReduced,
                    onCheckedChange = {
                        vatReduced = it
                        scope.launch { settingsRepo.saveVatReduced(it) }
                    }
                )
            }

            businessTaxNote(
                selectedYear,
                totalRevenue,
                selectedBusinessType,
                appliedMethod
            )?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            taxResult?.let {

                val profit = totalRevenue - totalExpense

                AppCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // ===== DATA SUMMARY =====

                    ResultRow(
                        "Tổng doanh thu",
                        MoneyFormatter.format(totalRevenue),
                        info = "Tổng doanh thu theo năm"
                    )

                    if (appliedMethod == BusinessTaxMethod.PROFIT) {

                        ResultRow(
                            "Tổng chi phí",
                            MoneyFormatter.format(totalExpense),
                            info = "Tổng chi phí theo năm"
                        )

                        ResultRow(
                            "Lợi nhuận tính thuế",
                            MoneyFormatter.format(profit),
                            info = "Lợi nhuận tính thuế = Tổng doanh thu - Tổng chi phí"
                        )
                    }

                    HorizontalDivider(
                        Modifier.padding(vertical = 8.dp)
                    )

                    // ===== TAX RESULT =====

                    ResultRow(
                        "Thuế GTGT",
                        MoneyFormatter.format(it.vatTax),
                        info = it.vatExplanation()
                    )

                    ResultRow(
                        "Thuế TNCN",
                        MoneyFormatter.format(it.personalTax),
                        info = it.personalTaxExplanation(periodsPerYear = 1)
                    )

                    HorizontalDivider(
                        Modifier.padding(vertical = 6.dp)
                    )

                    ResultRow(
                        "TỔNG THUẾ NĂM",
                        MoneyFormatter.format(it.totalTax),
                        bold = true,
                        highlight = true,
                        info = "Tổng thuế phải nộp = Thuế GTGT + Thuế TNCN"
                    )
                    ResultRow(
                        "Tổng lợi nhuận sau thuế",
                        MoneyFormatter.format(totalRevenue - totalExpense - it.totalTax),
                        bold = true,
                        highlight = true,
                        info = "Tổng lợi nhuận sau thuế = Tổng doanh thu - Tổng chi phí - Tổng thuế phải nộp"
                    )
                }
            }
            // ===== LEGEND =====

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                LegendItem("Doanh thu", Color(0xFF2E7D32))

                LegendItem("Chi phí", Color(0xFFC62828))
            }

            if (mode == "MONTH") {

                BusinessMonthGrid(
                    items = months,
                    showExpense = appliedMethod == BusinessTaxMethod.PROFIT,
                    onClick = {
                        editMonth = it
                        showMonthSheet = true
                    }
                )
            }

            else {

                BusinessQuarterGrid(
                    items = quarters,
                    showExpense = appliedMethod == BusinessTaxMethod.PROFIT,
                    onClick = {

                        editQuarter = it
                        showQuarterSheet = true
                    }
                )
            }

            //====== NATIVE ADS ===
            Spacer(Modifier.height(16.dp))
            NativeAdMedium()
            Spacer(Modifier.height(16.dp))

            //===== LINK THAM KHẢO ======
            LegalLinks(LegalSources.BUSINESS)
        }
    }

    if (showMonthSheet && editMonth != null) {

        val month = editMonth

        if (month != null) {

            ModalBottomSheet(
                onDismissRequest = { showMonthSheet = false }
            ) {

                BusinessMonthlyQuickEditSheet(
                    month = month.month,
                    revenueInit = month.revenue,
                    expenseInit = month.expense,
                    onSave = { revenue, expense ->
                        scope.launch {
                            val entity = BusinessMonthlyEntity(
                                year = selectedYear.toInt(),
                                month = month.month,
                                revenue = revenue,
                                expense = expense,
                                businessType = selectedBusinessType,
                                taxMethod = appliedMethod
                            )
                            db.businessMonthlyDao().insert(entity)
                            reloadMonths()
                            showMonthSheet = false
                        }
                    },

                    onDelete = {
                        scope.launch {
                            db.businessMonthlyDao().delete(
                                selectedYear.toInt(),
                                month.month
                            )
                            reloadMonths()
                            showMonthSheet = false
                        }
                    }
                )
            }
        }
    }

    if (showQuarterSheet) {

        editQuarter?.let { quarter ->

            ModalBottomSheet(
                onDismissRequest = { showQuarterSheet = false }
            ) {

                BusinessQuarterQuickEditSheet(

                    quarter = quarter.quarter,
                    revenueInit = quarter.revenue,
                    expenseInit = quarter.expense,

                    onSave = { revenue, expense ->

                        scope.launch {

                            val entity = BusinessQuarterEntity(
                                year = selectedYear.toInt(),
                                quarter = quarter.quarter,
                                revenue = revenue,
                                expense = expense,
                                businessType = selectedBusinessType,
                                method = appliedMethod,
                                vatTax = 0,
                                personalTax = 0
                            )

                            db.businessQuarterDao().insert(entity)

                            reloadQuarters()

                            showQuarterSheet = false
                        }
                    },

                    onDelete = {

                        scope.launch {

                            db.businessQuarterDao().delete(
                                selectedYear.toInt(),
                                quarter.quarter
                            )

                            reloadQuarters()

                            showQuarterSheet = false
                        }
                    }
                )
            }
        }
    }
}