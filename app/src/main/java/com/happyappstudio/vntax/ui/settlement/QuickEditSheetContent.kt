package com.happyappstudio.vntax.ui.settlement

import com.happyappstudio.vntax.ui.theme.TextSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyappstudio.vntax.core.salary.WageRegion
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.data.store.SalaryProfileRepository
import com.happyappstudio.vntax.ui.components.*
import com.happyappstudio.vntax.ui.salary.SalaryInputFields
import kotlinx.coroutines.launch

@Composable
fun QuickEditSheetContent(
    year: Int,
    month: Int,
    db: AppDatabase,
    profileRepo: SalaryProfileRepository,
    onSaved: () -> Unit
) {

    val scope = rememberCoroutineScope()

    var gross by remember { mutableStateOf("") }
    var allowance by remember { mutableStateOf("") }
    var insuranceMode by remember { mutableStateOf("GROSS") }
    var insuranceBase by remember { mutableStateOf("") }
    var dependents by remember { mutableIntStateOf(0) }
    var region by remember { mutableStateOf(WageRegion.I) }

    var exists by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var grossError by remember { mutableStateOf<String?>(null) }
    var insuranceError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(year, month) {

        val entity = db.salaryDao().getByYearMonth(year, month)
        val profile = if (entity == null) profileRepo.load() else null

        if (entity != null) {
            exists = true
            gross = entity.grossIncome.toString()
            allowance = entity.nonTaxableAllowance.toString()
            insuranceMode = entity.insuranceMode
            insuranceBase = entity.insuranceBase?.toString() ?: ""
            dependents = entity.dependents
        } else if (profile != null) {
            gross = profile.lastGrossIncome.toString()
            allowance = profile.lastNonTaxableAllowance.toString()
            insuranceMode = profile.insuranceMode
            insuranceBase = profile.insuranceBase?.toString() ?: ""
            dependents = profile.dependents
        }

        region = profileRepo.loadRegion()
        isLoading = false
    }

    if (isLoading) {
        LoadingBox()
        return
    }

    fun save() {

        val grossValue = gross.toLongOrNull()
        val base = if (insuranceMode == "CUSTOM") insuranceBase.toLongOrNull() else null

        if (grossValue == null) {
            grossError = "Vui lòng nhập lương tháng, nhập 0 nếu không có"
            return
        }
        if (insuranceMode == "CUSTOM" && base == null) {
            insuranceError = "Vui lòng nhập mức lương đóng bảo hiểm"
            return
        }

        val entity = salaryEntity(
            year = year,
            month = month,
            gross = grossValue,
            allowance = allowance.toLongOrNull() ?: 0,
            insuranceMode = insuranceMode,
            insuranceBase = base,
            dependents = dependents,
            region = region
        )

        scope.launch {
            db.salaryDao().insert(entity)
            profileRepo.saveRegion(region)
            profileRepo.save(
                gross = entity.grossIncome,
                allowances = entity.nonTaxableAllowance,
                mode = entity.insuranceMode,
                base = entity.insuranceBase,
                dependents = entity.dependents
            )
            onSaved()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text("Lương tháng $month/$year", fontSize = TextSize.Title, fontWeight = FontWeight.SemiBold)

        SalaryInputFields(
            year = year,
            gross = gross,
            onGrossChange = {
                gross = it
                grossError = null
            },
            grossError = grossError,
            allowance = allowance,
            onAllowanceChange = { allowance = it },
            insuranceMode = insuranceMode,
            onInsuranceModeChange = {
                insuranceMode = it
                insuranceError = null
            },
            insuranceBase = insuranceBase,
            onInsuranceBaseChange = {
                insuranceBase = it
                insuranceError = null
            },
            insuranceError = insuranceError,
            dependents = dependents,
            onDependentsChange = { dependents = it },
            region = region,
            onRegionChange = { region = it }
        )

        AppButton(text = "Lưu", onClick = ::save)

        if (exists) {
            AppOutlinedButton(
                text = "Xóa số liệu tháng này",
                onClick = {
                    scope.launch {
                        db.salaryDao().delete(year, month)
                        onSaved()
                    }
                }
            )
        }
    }
}
