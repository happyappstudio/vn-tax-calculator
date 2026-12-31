package com.happyappstudio.vntax.ui.business

import com.happyappstudio.vntax.ui.theme.TextSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyappstudio.vntax.core.business.*
import com.happyappstudio.vntax.core.utils.MoneyFormatter.dong
import com.happyappstudio.vntax.ui.business.utils.formatRate
import com.happyappstudio.vntax.ui.components.*
import java.time.LocalDate

fun quarterName(quarter: Int): String = "Quý " + listOf("I", "II", "III", "IV")[quarter - 1]

fun formatDate(date: LocalDate): String =
    "%02d/%02d/%d".format(date.dayOfMonth, date.monthValue, date.year)

/** Từng bước tính thuế của cả năm. */
@Composable
fun AnnualTaxSteps(result: BusinessTaxResult) {

    SectionCard("Cách tính") {

        BreakdownRow("Tổng doanh thu", dong(result.revenue))

        HorizontalDivider()

        BreakdownRow(
            "1. Thuế GTGT",
            dong(result.vatTax),
            "Toàn bộ doanh thu × ${formatRate(result.vatRateBps)}",
            strong = true
        )

        HorizontalDivider()

        BreakdownRow(
            if (result.personalTaxReduction > 0) "2. Thuế TNCN trước khi giảm" else "2. Thuế TNCN",
            dong(result.personalTaxBeforeReduction),
            when (result.method) {
                BusinessTaxMethod.REVENUE ->
                    "Chỉ tính phần vượt 1 tỷ: " +
                            "${dong((result.revenue - BusinessTaxRules.EXEMPT_REVENUE).coerceAtLeast(0))} × " +
                            formatRate(result.personalRateBps)

                BusinessTaxMethod.PROFIT ->
                    "Lợi nhuận ${dong(result.profit.coerceAtLeast(0))} × ${formatRate(result.personalRateBps)}"
            },
            strong = result.personalTaxReduction == 0L
        )

        if (result.personalTaxReduction > 0) {
            MinusRow(
                "Được giảm ${result.personalTaxReductionPercent}% thuế TNCN",
                result.personalTaxReduction,
                "Áp dụng năm 2026 và 2027 cho doanh thu đến 10 tỷ đồng/năm (Nghị quyết 43/2026/QH16). " +
                        "Không giảm thuế GTGT."
            )
            BreakdownRow("Thuế TNCN phải nộp", dong(result.personalTax), strong = true)
        }

        HorizontalDivider()

        BreakdownRow(
            "Tổng thuế cả năm",
            dong(result.totalTax),
            strong = true,
            valueColor = MaterialTheme.colorScheme.primary
        )
    }
}

/** So sánh hai cách tính khi hộ được quyền chọn. */
@Composable
fun MethodComparison(byRevenue: BusinessTaxResult, byProfit: BusinessTaxResult) {

    val difference = byProfit.totalTax - byRevenue.totalTax

    SectionCard("So sánh hai cách tính") {
        BreakdownRow("Theo doanh thu", dong(byRevenue.totalTax), strong = difference >= 0)
        BreakdownRow("Theo lợi nhuận", dong(byProfit.totalTax), strong = difference <= 0)
        Hint(
            when {
                difference > 0 -> "Tính theo doanh thu ít hơn ${dong(difference)}/năm."
                difference < 0 -> "Tính theo lợi nhuận ít hơn ${dong(-difference)}/năm, " +
                        "nếu mọi chi phí đều có hóa đơn, chứng từ hợp lệ."
                else -> "Hai cách ra số thuế bằng nhau."
            }
        )
    }
}

/** Số thuế và hạn nộp của từng kỳ khai. */
@Composable
fun FilingSchedule(
    filing: YearFiling,
    title: String,
    subtitle: String
) {
    val monthly = filing.periods.size == 12

    SectionCard(title, subtitle) {

        filing.periods.filter { it.revenue > 0 }.forEachIndexed { i, period ->

            if (i > 0) HorizontalDivider()

            val name = if (monthly) "Tháng ${period.index}" else quarterName(period.index)

            if (!period.mustFile) {
                BreakdownRow(
                    name, "Chưa phải nộp",
                    "Cộng dồn từ đầu năm ${dong(period.cumulativeRevenue)}, chưa vượt 1 tỷ"
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BreakdownRow(name, dong(period.totalTax), strong = true)
                    if (period.declaredRevenue != period.revenue) {
                        Hint("Khai doanh thu từ đầu năm đến hết kỳ này: ${dong(period.declaredRevenue)}")
                    }
                    Hint("GTGT ${dong(period.vatTax)} + TNCN ${dong(period.personalTax)}")
                    if (period.deductedRevenue > 0) {
                        Hint("Đã trừ ${dong(period.deductedRevenue)} trong mức 1 tỷ không tính thuế TNCN")
                    }
                    Text(
                        "Hạn nộp: ${formatDate(period.dueDate)}" +
                                if (BusinessFilingCalculator.isDayOff(period.dueDate))
                                    " (ngày nghỉ, lùi sang ngày làm việc kế tiếp)" else "",
                        fontSize = TextSize.Hint,
                        lineHeight = TextSize.HintLine,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun ExemptNotice(year: Int) {
    NoticeCard(
        "Doanh thu từ 1 tỷ đồng/năm trở xuống không phải nộp thuế GTGT và TNCN. " +
                "Bạn vẫn phải thông báo doanh thu với cơ quan thuế, chậm nhất 31/01/${year + 1}."
    )
}

@Composable
fun RentalFilingNotice(year: Int) {
    NoticeCard(
        "Cho thuê nhà khai theo mẫu 01/BĐS: một lần, chậm nhất 31/01/${year + 1}; " +
                "hoặc hai lần, chậm nhất 31/7/$year và 31/01/${year + 1}. Không phải quyết toán cuối năm."
    )
}

/** Chênh lệch khi quyết toán của hộ tính theo lợi nhuận. */
@Composable
fun SettlementNotice(filing: YearFiling, year: Int) {
    val amount = filing.settlement
    NoticeCard(
        "Trong năm bạn tạm nộp thuế TNCN theo tỷ lệ trên doanh thu, rồi quyết toán chậm nhất 31/3/${year + 1}: " +
                when {
                    amount > 0 -> "dự kiến nộp thêm ${dong(amount)}."
                    amount < 0 -> "dự kiến nộp thừa ${dong(-amount)}, được bù trừ hoặc hoàn."
                    else -> "dự kiến không phải nộp thêm."
                }
    )
}

@Composable
fun MissingExpenseNotice() {
    NoticeCard(
        "Bạn chưa nhập chi phí, nên app đang coi toàn bộ doanh thu là lợi nhuận. Thuế thật thường thấp hơn nhiều.",
        warning = true
    )
}
