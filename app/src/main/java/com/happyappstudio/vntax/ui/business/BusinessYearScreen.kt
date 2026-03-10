package com.happyappstudio.vntax.ui.business

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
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
import com.happyappstudio.vntax.core.business.BusinessTaxMethodResolver
import com.happyappstudio.vntax.core.business.BusinessType
import com.happyappstudio.vntax.core.monetization.NativeAdMedium
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.data.local.entity.BusinessMonthlyEntity
import com.happyappstudio.vntax.data.local.entity.BusinessQuarterEntity
import com.happyappstudio.vntax.data.store.BusinessSettingsRepository
import com.happyappstudio.vntax.ui.business.utils.buildBusinessMonthUi
import com.happyappstudio.vntax.ui.business.utils.buildBusinessQuarterUi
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

    LaunchedEffect(Unit) {

        val (savedMode, savedMethod, savedType) =
            settingsRepo.load()

        mode = savedMode

        selectedTaxMethod =
            if (savedMethod == "PROFIT")
                BusinessTaxMethod.PROFIT
            else
                BusinessTaxMethod.REVENUE

        selectedBusinessType =
            try {
                BusinessType.valueOf(savedType)
            } catch (e: Exception) {
                BusinessType.TRADE
            }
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
                method = selectedTaxMethod
            )
    }

    suspend fun reloadQuarters() {

        val data = withContext(Dispatchers.IO) {
            db.businessQuarterDao().getByYear(selectedYear.toInt())
        }

        quarters =
            buildBusinessQuarterUi(
                data = data,
                method = selectedTaxMethod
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

    val allowedMethods = remember(totalRevenue) {
        BusinessTaxMethodResolver.allowedMethods(totalRevenue)
    }

    val taxMethodEnabled by remember(allowedMethods) {
        derivedStateOf { allowedMethods.size > 1 }
    }

    val taxResult by remember(
        totalRevenue,
        totalExpense,
        selectedTaxMethod
    ) {
        derivedStateOf {

            if (totalRevenue == 0L) return@derivedStateOf null

            BusinessTaxEstimator.fromYear(

                annualRevenue = totalRevenue,

                annualExpense =
                    if (selectedTaxMethod == BusinessTaxMethod.PROFIT)
                        totalExpense
                    else
                        null,

                businessType = selectedBusinessType,

                method = selectedTaxMethod
            )
        }
    }

    LaunchedEffect(allowedMethods) {

        if (selectedTaxMethod !in allowedMethods) {
            selectedTaxMethod = allowedMethods.first()
        }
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
                options = (currentYear ..currentYear + 1)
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

                    value =
                        if (selectedTaxMethod == BusinessTaxMethod.REVENUE)
                            "Doanh thu"
                        else
                            "Lợi nhuận",

                    options =
                        allowedMethods.map {

                            if (it == BusinessTaxMethod.REVENUE)
                                "Doanh thu"
                            else
                                "Lợi nhuận"
                        },

                    enabled = taxMethodEnabled,

                    onSelected = {

                        selectedTaxMethod =
                            if (it == "Doanh thu")
                                BusinessTaxMethod.REVENUE
                            else
                                BusinessTaxMethod.PROFIT

                        scope.launch {
                            settingsRepo.saveTaxMethod(
                                if (selectedTaxMethod == BusinessTaxMethod.PROFIT)
                                    "PROFIT"
                                else
                                    "REVENUE"
                            )
                        }
                    },

                    modifier = Modifier.weight(1f)
                )
            }

            if (!taxMethodEnabled) {

                Text(
                    text =
                        when {

                            totalRevenue <= 500_000_000 ->
                                "Doanh thu ≤ 500 triệu: không phát sinh thuế"

                            totalRevenue > 3_000_000_000 ->
                                "Doanh thu > 3 tỷ: bắt buộc tính theo lợi nhuận"

                            else -> ""
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            taxResult?.let {

                val profit = totalRevenue - totalExpense
                val vatRate = it.vatRate * 100
                val pitRate = it.personalRate * 100

                AppCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // ===== DATA SUMMARY =====

                    ResultRow(
                        "Tổng doanh thu",
                        MoneyFormatter.format(totalRevenue),
                        info = "Tổng doanh thu theo năm"
                    )

                    if (selectedTaxMethod == BusinessTaxMethod.PROFIT) {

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
                        info = "Thuế GTGT = Tổng doanh thu * $vatRate%"
                    )

                    ResultRow(
                        "Thuế TNCN",
                        MoneyFormatter.format(it.personalTax),
                        info= if (selectedTaxMethod == BusinessTaxMethod.PROFIT)
                            "Thuế TNCN = Tổng lợi nhuận * $pitRate%"
                        else "Thuế TNCN = (Tổng doanh thu năm - 500tr) * $pitRate%"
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
                    showExpense = selectedTaxMethod == BusinessTaxMethod.PROFIT,
                    onClick = {
                        editMonth = it
                        showMonthSheet = true
                    }
                )
            }

            else {

                BusinessQuarterGrid(
                    items = quarters,
                    showExpense = selectedTaxMethod == BusinessTaxMethod.PROFIT,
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
            Text(
                text = "Xem luật thuế 2026 - Thuế TNCN",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {

                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://datafiles.chinhphu.vn/cpp/files/vbpq/2026/01/luat109-2025.pdf")
                    )

                    context.startActivity(intent)

                }
            )
            Text(
                text = "Xem luật thuế 2026 - Thuế với hoạt động kinh doanh trên nền tảng TMKĐ, nền tảng số của hộ, cá nhân",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {

                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://datafiles.chinhphu.vn/cpp/files/vbpq/2025/6/117-ndcp.signed.pdf")
                    )

                    context.startActivity(intent)

                }
            )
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
                                taxMethod = selectedTaxMethod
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
                                method = selectedTaxMethod,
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