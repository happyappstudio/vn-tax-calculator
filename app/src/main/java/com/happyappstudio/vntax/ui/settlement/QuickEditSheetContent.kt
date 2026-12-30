package com.happyappstudio.vntax.ui.settlement

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.salary.SalaryTaxCalculator
import com.happyappstudio.vntax.core.salary.WageRegion
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity
import com.happyappstudio.vntax.data.store.SalaryProfileRepository
import com.happyappstudio.vntax.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

@Composable
fun QuickEditSheetContent(
    year: Int,
    month: Int,
    db: AppDatabase,
    onSaved: () -> Unit
) {

    val coroutineScope = rememberCoroutineScope()
    val profileRepo = SalaryProfileRepository(LocalContext.current)

    var grossIncome by remember { mutableStateOf("") }
    var nonTaxableAllowance by remember { mutableStateOf("") }

    var insuranceMode by remember { mutableStateOf("GROSS") }
    var customInsuranceBase by remember { mutableStateOf("") }
    var dependents by remember { mutableStateOf(0) }

    var region by remember { mutableStateOf(WageRegion.I) }

    var isExistingMonth by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    var grossError by remember { mutableStateOf<String?>(null) }

    // ================= LOAD DATA =================
    LaunchedEffect(Unit) {

        val entity = withContext(Dispatchers.IO) {
            db.salaryDao().getByYearMonth(year, month)
        }

        if (entity != null) {

            isExistingMonth = true

            grossIncome = entity.grossIncome.toString()
            nonTaxableAllowance = entity.nonTaxableAllowance.toString()
            insuranceMode = entity.insuranceMode
            customInsuranceBase = entity.insuranceBase?.toString() ?: ""
            dependents = entity.dependents

        } else {

            isExistingMonth = false

            val profile = profileRepo.load()

            if (profile != null) {
                grossIncome = profile.lastGrossIncome.toString()
                nonTaxableAllowance = profile.lastNonTaxableAllowance.toString()
                insuranceMode = profile.insuranceMode
                customInsuranceBase = profile.insuranceBase?.toString() ?: ""
                dependents = profile.dependents
            }
        }

        region = profileRepo.loadRegion()

        isLoading = false
    }

    // ================= LOADING =================
    if (isLoading) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // ================= UI =================
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Tháng $month/$year",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // ===== GROSS =====
        AppTextField(
            value = grossIncome,
            onValueChange = {
                grossIncome = it
                grossError = null
            },
            label = "Lương tháng",
            isCurrency = true,
            error = grossError
        )

        // ===== PHỤ CẤP =====
        AppTextField(
            value = nonTaxableAllowance,
            onValueChange = { nonTaxableAllowance = it },
            label = "Phụ cấp không tính thuế",
            isCurrency = true
        )

        // ===== INSURANCE =====
        Text("Mức đóng bảo hiểm", fontWeight = FontWeight.Medium)

        Row(verticalAlignment = Alignment.CenterVertically) {

            RadioButton(
                selected = insuranceMode == "GROSS",
                onClick = { insuranceMode = "GROSS" }
            )
            Text("Theo lương tháng")

            Spacer(Modifier.width(20.dp))

            RadioButton(
                selected = insuranceMode == "CUSTOM",
                onClick = { insuranceMode = "CUSTOM" }
            )
            Text("Mức khác")
        }

        if (insuranceMode == "CUSTOM") {
            AppTextField(
                value = customInsuranceBase,
                onValueChange = { customInsuranceBase = it },
                label = "Mức lương đóng BH",
                isCurrency = true
            )
        }

        // ===== DEPENDENTS =====
        Text("Số người phụ thuộc", fontWeight = FontWeight.Medium)

        AppNumberPicker(
            value = dependents,
            onDecrease = { if (dependents > 0) dependents-- },
            onIncrease = { dependents++ }
        )

        Spacer(Modifier.height(8.dp))

        // ================= BUTTON ROW =================
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // DELETE BUTTON
            if (isExistingMonth) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        coroutineScope.launch {
                            withContext(Dispatchers.IO) {
                                db.salaryDao().delete(year, month)
                            }
                            onSaved()
                        }
                    }
                ) {
                    Text("XÓA")
                }
            }

            // SAVE BUTTON
            AppButton(
                modifier = Modifier.weight(1f),
                text = "LƯU",
                onClick = {

                    val gross = grossIncome.toLongOrNull()

                    if (gross == null || gross < 0) {
                        grossError = "Vui lòng nhập thu nhập hợp lệ"
                        return@AppButton
                    }

                    val allowance =
                        nonTaxableAllowance.toLongOrNull() ?: 0L

                    val customBase =
                        if (insuranceMode == "CUSTOM")
                            customInsuranceBase.toLongOrNull()
                        else null

                    val result =
                        SalaryTaxCalculator.calculate(
                            year = year,
                            month = month,
                            grossIncome = gross,
                            nonTaxableAllowance = allowance,
                            insuranceMode = insuranceMode,
                            customInsuranceBase = customBase,
                            dependents = dependents,
                            region = region
                        )

                    coroutineScope.launch {

                        withContext(Dispatchers.IO) {

                            db.salaryDao().insert(
                                SalaryMonthlyEntity(
                                    year = year,
                                    month = month,
                                    grossIncome = gross,
                                    nonTaxableAllowance = allowance,
                                    insuranceMode = insuranceMode,
                                    insuranceBase = customBase,
                                    dependents = dependents,
                                    insuranceAmount = result.insurance,
                                    taxableIncome = result.taxableIncome,
                                    taxAmount = result.tax,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )

                            profileRepo.save(
                                gross = gross,
                                allowances = allowance,
                                mode = insuranceMode,
                                base = customBase,
                                dependents = dependents
                            )
                        }

                        onSaved()
                    }
                }
            )
        }
    }
}