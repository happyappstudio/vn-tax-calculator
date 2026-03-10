package com.happyappstudio.vntax.ui.business

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.business.BusinessTaxEstimator
import com.happyappstudio.vntax.core.business.BusinessTaxMethod
import com.happyappstudio.vntax.core.business.BusinessTaxResult
import com.happyappstudio.vntax.core.business.BusinessType
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.monetization.NativeAdSmall
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.data.local.entity.BusinessQuarterEntity
import com.happyappstudio.vntax.data.remote.FirestoreSync
import com.happyappstudio.vntax.data.store.BusinessSettingsRepository
import com.happyappstudio.vntax.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessQuarterScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val settingsRepo = remember { BusinessSettingsRepository(context) }
    val activity = LocalActivity.current as Activity

    val currentYear = LocalDate.now().year
    var selectedYear by remember { mutableIntStateOf(currentYear) }
    val currentMonth = LocalDate.now().monthValue
    val currentQuarter = ((currentMonth - 1) / 3) + 1

    var quarter by remember { mutableIntStateOf(currentQuarter) }

    var initialized by remember { mutableStateOf(false) }

    // ===== FLOW LOAD DB =====

    var entity by remember { mutableStateOf<BusinessQuarterEntity?>(null) }

    LaunchedEffect(selectedYear, quarter) {
        initialized = false
        entity = withContext(Dispatchers.IO) {
            db.businessQuarterDao().get(selectedYear, quarter)
        }
    }

    // ===== UI STATE =====

    var revenueDigits by remember { mutableStateOf("") }
    var expenseDigits by remember { mutableStateOf("") }

    var businessType by remember { mutableStateOf(BusinessType.TRADE) }
    var taxMethod by remember { mutableStateOf(BusinessTaxMethod.REVENUE) }

    var taxResult by remember { mutableStateOf<BusinessTaxResult?>(null) }

    LaunchedEffect(Unit) {

        val (_, savedMethod, savedType) =
            settingsRepo.load()

        taxMethod =
            if (savedMethod == "PROFIT")
                BusinessTaxMethod.PROFIT
            else
                BusinessTaxMethod.REVENUE

        businessType =
            try {
                BusinessType.valueOf(savedType)
            } catch (e: Exception) {
                BusinessType.TRADE
            }
    }

    // ===== LOAD DB -> UI =====

    LaunchedEffect(entity) {

        if (entity != null && !initialized) {

            val it = entity!!

            revenueDigits = it.revenue.toString()
            expenseDigits = it.expense?.toString() ?: ""

            businessType = it.businessType
            taxMethod = it.method

            initialized = true
        }
    }
    // reset when change quarter

    LaunchedEffect(selectedYear, quarter) {
        initialized = false

        revenueDigits = ""
        expenseDigits = ""
        taxResult = null
    }

    val scrollState = rememberScrollState()
    AppScreenScaffold(
        title = "Thuế Hộ Kinh Doanh Theo Quý",
        onBack = onBack
    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .imePadding()
                .padding(20.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {

            // ===== YEAR + QUARTER =====

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                Box(Modifier.weight(1f)) {

                    AppDropdown(
                        label = "Năm",
                        value = selectedYear.toString(),
                        options = (currentYear - 1..currentYear + 1)
                            .map { it.toString() },
                        onSelected = {
                            selectedYear = it.toInt()
                        }
                    )
                }

                Box(Modifier.weight(1f)) {

                    AppDropdown(
                        label = "Quý",
                        value = quarter.toString(),
                        options = listOf("1", "2", "3", "4"),
                        onSelected = {
                            quarter = it.toInt()
                        }
                    )
                }
            }

            // ===== REVENUE =====

            OutlinedTextField(

                value = MoneyFormatter.format(
                    revenueDigits.toLongOrNull()
                ),

                onValueChange = {

                    val digits = it.filter { c -> c.isDigit() }

                    revenueDigits = digits
                    taxResult = null
                },

                label = { Text("Doanh thu quý") },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                modifier = Modifier.fillMaxWidth()
            )

            // ===== EXPENSE =====

            OutlinedTextField(

                value = MoneyFormatter.format(
                    expenseDigits.toLongOrNull()
                ),

                onValueChange = {

                    val digits = it.filter { c -> c.isDigit() }

                    expenseDigits = digits
                    taxResult = null
                },

                label = { Text("Chi phí quý") },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                modifier = Modifier.fillMaxWidth()
            )

            // ===== BUSINESS TYPE =====

            BusinessTypeDropdown(
                selected = businessType,
                onSelected = {

                    businessType = it
                    taxResult = null

                    scope.launch {
                        settingsRepo.saveBusinessType(it.name)
                    }
                }
            )

            // ===== TAX METHOD =====
            val quarterRevenue =
                (revenueDigits.toLongOrNull() ?: 0) * 4
            AppDropdown(
                label = "Phương pháp tính thuế",
                value = taxMethod.label,
                options = BusinessTaxMethod.entries.map { it.label },
                onSelected = { selected ->

                    if (quarterRevenue > 3_000_000_000L) {
                        Toast.makeText(
                            context,
                            "Doanh thu > 3 tỷ theo luật chỉ được tính theo doanh thu",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@AppDropdown
                    }

                    taxMethod =
                        BusinessTaxMethod.entries.first { e ->
                            e.label == selected
                        }

                    taxResult = null

                    scope.launch {
                        settingsRepo.saveTaxMethod(
                            if (taxMethod == BusinessTaxMethod.PROFIT)
                                "PROFIT"
                            else
                                "REVENUE"
                        )
                    }
                }
            )

            // ===== BUTTON =====

            Button(

                onClick = {

                    val revenue =
                        revenueDigits.toLongOrNull() ?: 0

                    val expense =
                        expenseDigits.toLongOrNull()

                    val result =
                        BusinessTaxEstimator.fromQuarter(

                            quarterRevenue = revenue,
                            quarterExpense = expense,

                            businessType = businessType,
                            method = taxMethod
                        )

                    AdsManager.onCalculateClicked(activity)

                    taxResult = result

                    val entitySave = BusinessQuarterEntity(

                        year = selectedYear,
                        quarter = quarter,

                        revenue = revenue,
                        expense = expense,

                        vatTax = result.vatTax,
                        personalTax = result.personalTax,

                        businessType = businessType,
                        method = taxMethod
                    )

                    scope.launch(Dispatchers.IO) {

                        db.businessQuarterDao().insert(entitySave)

                        FirestoreSync.syncBusinessQuarter(
                            context,
                            entitySave
                        )
                    }
                },

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("TÍNH THUẾ")
            }

            //====== NATIVE ADS ===
            Spacer(Modifier.height(16.dp))
            NativeAdSmall()

            // ===== RESULT =====

            taxResult?.let { result ->

                val revenue = revenueDigits.toLongOrNull() ?: 0
                val expense = expenseDigits.toLongOrNull() ?: 0

                val vatRate = result.vatRate * 100
                val pitRate = result.personalRate * 100

                val profit = revenue - expense

                AppCard(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    ResultRow(
                        "Doanh thu quý",
                        MoneyFormatter.format(revenue),
                        info = "Tổng doanh thu theo quý"
                    )

                    ResultRow(
                        "Chi phí",
                        MoneyFormatter.format(expense),
                        info = "Tổng chi phí kê khai hợp lệ theo quý"
                    )

                    HorizontalDivider(
                        Modifier.padding(vertical = 8.dp)
                    )

                    if (taxMethod == BusinessTaxMethod.PROFIT) {

                        ResultRow(
                            "Lợi nhuận tính thuế",
                            MoneyFormatter.format(profit),
                            bold = true,
                            info = "Tổng lợi nhuận trước thuế = Doanh thu - Chi phí"
                        )

                        HorizontalDivider(
                            Modifier.padding(vertical = 8.dp)
                        )
                    }

                    val pitFormula =
                        if (taxMethod == BusinessTaxMethod.PROFIT)
                            "(Doanh thu - Chi phí) × $pitRate%"
                        else
                            "(Doanh thu năm ước tính - 500tr) × $pitRate%/4 . Doanh thu năm ước tính = Doanh thu quý *4"

                    ResultRow(
                        "Thuế GTGT",
                        MoneyFormatter.format(result.vatTax),
                        bold = true,
                        info = "Thuế GTGT = Doanh thu × $vatRate"
                    )

                    ResultRow(
                        "Thuế TNCN",
                        MoneyFormatter.format(result.personalTax),
                        bold = true,
                        info = "Thuế TNCN = $pitFormula"
                    )

                    HorizontalDivider(
                        Modifier.padding(vertical = 8.dp)
                    )

                    ResultRow(
                        "TỔNG THUẾ PHẢI NỘP",
                        MoneyFormatter.format(result.totalTax),
                        bold = true,
                        highlight = true,
                        info = "Tổng thuế phải nộp = Thuế GTGT + Thuế TNCN"
                    )
                    ResultRow(
                        "Lợi nhuận sau thuế",
                        MoneyFormatter.format( revenue - expense -  result.totalTax),
                        bold = true,
                        highlight = true,
                        info = "Lợi nhuận sau thuế = Doanh thu - Chi phí - Tổng thuế phải nộp"
                    )
                }
            }
        }
    }
}