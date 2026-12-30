package com.happyappstudio.vntax.ui.salary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.salary.SalaryTaxCalculator
import com.happyappstudio.vntax.core.salary.SalaryTaxRules
import com.happyappstudio.vntax.core.salary.TaxBracketResult
import com.happyappstudio.vntax.core.salary.WageRegion
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.ui.components.*

/** Các ô nhập lương dùng chung cho màn hình lương tháng và quyết toán năm. */
@Composable
fun SalaryInputFields(
    year: Int,
    gross: String,
    onGrossChange: (String) -> Unit,
    grossError: String?,
    allowance: String,
    onAllowanceChange: (String) -> Unit,
    insuranceMode: String,
    onInsuranceModeChange: (String) -> Unit,
    insuranceBase: String,
    onInsuranceBaseChange: (String) -> Unit,
    insuranceError: String?,
    dependents: Int,
    onDependentsChange: (Int) -> Unit,
    region: WageRegion,
    onRegionChange: (WageRegion) -> Unit
) {
    MoneyField(
        label = "Lương tháng (gross)",
        value = gross,
        onValueChange = onGrossChange,
        error = grossError,
        hint = "Trước khi trừ bảo hiểm và thuế, gồm cả thưởng, phụ cấp chịu thuế"
    )

    MoneyField(
        label = "Phụ cấp không tính thuế (nếu có)",
        value = allowance,
        onValueChange = onAllowanceChange,
        hint = "Ví dụ tiền ăn ca, công tác phí theo quy định. Bỏ trống nếu không rõ."
    )

    ChoiceGroup(
        label = "Mức lương đóng bảo hiểm",
        choices = listOf(
            Choice("GROSS", "Bằng lương tháng"),
            Choice("CUSTOM", "Mức khác", "Khi công ty đóng bảo hiểm theo mức thấp hơn lương")
        ),
        selected = insuranceMode,
        onSelect = onInsuranceModeChange
    )

    if (insuranceMode == "CUSTOM") {
        MoneyField(
            label = "Lương đóng bảo hiểm",
            value = insuranceBase,
            onValueChange = onInsuranceBaseChange,
            error = insuranceError,
            hint = "Xem trên hợp đồng lao động hoặc ứng dụng VssID"
        )
    }

    // Vùng chỉ ảnh hưởng khi lương đóng BH vượt trần BHTN thấp nhất (vùng IV).
    val base = SalaryTaxCalculator.insuranceBase(
        gross.toLongOrNull() ?: 0, insuranceMode, insuranceBase.toLongOrNull()
    )
    if (base > SalaryTaxRules.unemploymentInsuranceCap(year, WageRegion.IV)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppDropdown(
                label = "Nơi làm việc thuộc vùng",
                value = region.label,
                options = WageRegion.entries.map { it.label },
                onSelected = { label ->
                    onRegionChange(WageRegion.entries.first { it.label == label })
                }
            )
            Hint("Theo vùng lương tối thiểu. Chỉ ảnh hưởng mức đóng bảo hiểm thất nghiệp tối đa.")
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            FieldLabel("Số người phụ thuộc")
            Hint("Con nhỏ, cha mẹ... đã đăng ký giảm trừ")
        }
        AppNumberPicker(
            value = dependents,
            onDecrease = { if (dependents > 0) onDependentsChange(dependents - 1) },
            onIncrease = { onDependentsChange(dependents + 1) }
        )
    }
}

/** Thuế của từng bậc trong biểu lũy tiến. */
@Composable
fun BracketRows(brackets: List<TaxBracketResult>) {
    brackets.forEachIndexed { i, bracket ->

        val from = MoneyFormatter.readable(bracket.lowerBound).removeSuffix(" đồng")
        val upTo = bracket.upperBound?.let { MoneyFormatter.readable(it).removeSuffix(" đồng") }

        BreakdownRow(
            label = "Bậc ${i + 1} (${bracket.rate}%)",
            value = MoneyFormatter.dong(bracket.taxAmount),
            note = when {
                i == 0 -> "Đến $upTo"
                upTo == null -> "Trên $from"
                else -> "$from đến $upTo"
            } + ": ${MoneyFormatter.dong(bracket.taxablePortion)} × ${bracket.rate}%"
        )
    }
}
