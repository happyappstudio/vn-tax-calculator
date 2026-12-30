package com.happyappstudio.vntax.ui.salary

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.salary.SalaryTaxCalculator
import com.happyappstudio.vntax.core.salary.WageRegion
import com.happyappstudio.vntax.core.salary.SalaryTaxResult
import com.happyappstudio.vntax.data.local.AppDatabase
import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity
import com.happyappstudio.vntax.data.remote.FirestoreSync
import com.happyappstudio.vntax.data.store.SalaryProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

class SalaryMonthlyViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val profileRepo = SalaryProfileRepository(application)
    private val db = AppDatabase.getInstance(application)

    private val _uiState = MutableStateFlow(SalaryMonthlyUiState())
    val uiState: StateFlow<SalaryMonthlyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            yield()      // giúp navigation animation không bị block
            loadData()
        }
    }

    // ================= LOAD =================

    fun loadData() {

        viewModelScope.launch {

            val year = _uiState.value.selectedYear.toInt()
            val month = _uiState.value.selectedMonth.toInt()

            val entity = withContext(Dispatchers.IO) {
                db.salaryDao().getByYearMonth(year, month)
            }

            val newState = if (entity != null) {

                SalaryMonthlyUiState(
                    selectedYear = year.toString(),
                    selectedMonth = month.toString(),
                    grossIncome = entity.grossIncome.toString(),
                    nonTaxableAllowance = entity.nonTaxableAllowance.toString(),
                    insuranceMode = entity.insuranceMode,
                    customInsuranceBase = entity.insuranceBase?.toString() ?: "",
                    dependents = entity.dependents,
                    isInitialized = true
                )

            } else {

                val profile = profileRepo.load()

                if (profile != null) {

                    SalaryMonthlyUiState(
                        selectedYear = year.toString(),
                        selectedMonth = month.toString(),
                        grossIncome = profile.lastGrossIncome.toString(),
                        nonTaxableAllowance = profile.lastNonTaxableAllowance.toString(),
                        insuranceMode = profile.insuranceMode,
                        customInsuranceBase = profile.insuranceBase?.toString() ?: "",
                        dependents = profile.dependents,
                        isInitialized = true
                    )

                } else {

                    SalaryMonthlyUiState(
                        selectedYear = year.toString(),
                        selectedMonth = month.toString(),
                        isInitialized = true
                    )
                }
            }

            _uiState.value = newState.copy(region = profileRepo.loadRegion())
        }
    }

    // ================= UPDATE =================

    fun update(block: (SalaryMonthlyUiState) -> SalaryMonthlyUiState) {
        // Ẩn kết quả cũ khi dữ liệu nhập thay đổi.
        _uiState.value = block(_uiState.value).copy(taxResult = null)
    }

    fun selectRegion(region: WageRegion) {
        update { it.copy(region = region) }
        viewModelScope.launch { profileRepo.saveRegion(region) }
    }

    // ================= CALCULATE =================

    fun calculate() {

        val state = _uiState.value

        val gross = state.grossIncome.toLongOrNull()
        if (gross == null || gross <= 0) {
            _uiState.value = state.copy(grossError = "Vui lòng nhập lương tháng")
            return
        }

        val allowance = state.nonTaxableAllowance.toLongOrNull() ?: 0L
        val customBase =
            if (state.insuranceMode == "CUSTOM")
                state.customInsuranceBase.toLongOrNull()
            else null

        if (state.insuranceMode == "CUSTOM" && customBase == null) {
            _uiState.value = state.copy(insuranceError = "Vui lòng nhập mức lương đóng bảo hiểm")
            return
        }

        val result = SalaryTaxCalculator.calculate(
            year = state.selectedYear.toInt(),
            month = state.selectedMonth.toInt(),
            grossIncome = gross,
            nonTaxableAllowance = allowance,
            insuranceMode = state.insuranceMode,
            customInsuranceBase = customBase,
            dependents = state.dependents,
            region = state.region
        )

        _uiState.value = state.copy(taxResult = result)
        AdsManager.onTaskFinished()

        viewModelScope.launch(Dispatchers.IO) {

            val entity = SalaryMonthlyEntity(
                year = state.selectedYear.toInt(),
                month = state.selectedMonth.toInt(),
                grossIncome = gross,
                nonTaxableAllowance = allowance,
                insuranceMode = state.insuranceMode,
                insuranceBase = customBase,
                dependents = state.dependents,
                insuranceAmount = result.insurance,
                taxableIncome = result.taxableIncome,
                taxAmount = result.tax,
                updatedAt = System.currentTimeMillis()
            )

            db.salaryDao().insert(entity)

            profileRepo.save(
                gross = gross,
                allowances = allowance,
                mode = state.insuranceMode,
                base = customBase,
                dependents = state.dependents
            )

            try {
                FirestoreSync.syncSalary(getApplication(), entity)
            } catch (_: Exception) {}
        }
    }
}