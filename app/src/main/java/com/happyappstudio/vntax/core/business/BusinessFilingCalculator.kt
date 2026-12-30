package com.happyappstudio.vntax.core.business

import java.time.DayOfWeek
import java.time.LocalDate

/** Số thuế phải khai của một tháng hoặc một quý. */
data class FilingPeriod(
    /** 1..4 với quý, 1..12 với tháng. */
    val index: Int,
    val revenue: Long,
    val cumulativeRevenue: Long,
    /** False khi doanh thu cộng dồn chưa vượt 1 tỷ và hộ không thuộc diện khai từ đầu năm. */
    val mustFile: Boolean,
    /** Doanh thu ghi vào tờ khai: của kỳ này, hoặc cả từ đầu năm nếu là lần khai đầu do vượt 1 tỷ. */
    val declaredRevenue: Long,
    val vatTax: Long,
    /** Phần doanh thu khai kỳ này được trừ trong mức 1 tỷ đồng của cả năm. */
    val deductedRevenue: Long,
    /** Thuế TNCN kỳ này sau khi giảm. Là số tạm nộp nếu hộ tính theo lợi nhuận. */
    val personalTax: Long,
    val dueDate: LocalDate
) {
    val totalTax: Long get() = vatTax + personalTax
}

data class YearFiling(
    val periods: List<FilingPeriod>,
    /** Nghĩa vụ của cả năm. */
    val annual: BusinessTaxResult,
    val paidDuringYear: Long
) {
    /** Dương: nộp thêm khi quyết toán. Âm: nộp thừa, được bù trừ hoặc hoàn. */
    val settlement: Long get() = annual.totalTax - paidDuringYear
}

/**
 * Tính số thuế theo từng kỳ khai của tờ khai 01/CNKD.
 *
 * - GTGT: toàn bộ doanh thu của kỳ, không trừ 1 tỷ đồng.
 * - TNCN: mức 1 tỷ đồng được trừ dần theo doanh thu cộng dồn từ đầu năm.
 * - Hộ có doanh thu năm trước đến 1 tỷ đồng chỉ khai từ kỳ có doanh thu cộng dồn vượt mức này;
 *   lần khai đầu gồm toàn bộ doanh thu từ đầu năm.
 */
object BusinessFilingCalculator {

    fun calculate(
        year: Int,
        /** 12 phần tử nếu khai theo tháng, 4 nếu khai theo quý. */
        revenues: List<Long>,
        annualExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod,
        vatReduced: Boolean,
        filesFromStart: Boolean
    ): YearFiling {

        require(revenues.size == 4 || revenues.size == 12)

        val vatRateBps = BusinessTaxRules.vatRateBps(year, businessType, vatReduced)
        var cumulative = 0L
        var declaredBefore = 0L

        val periods = revenues.mapIndexed { i, revenue ->

            cumulative += revenue

            val mustFile = filesFromStart || cumulative > BusinessTaxRules.EXEMPT_REVENUE
            val before = declaredBefore
            if (mustFile) declaredBefore = cumulative

            FilingPeriod(
                index = i + 1,
                revenue = revenue,
                cumulativeRevenue = cumulative,
                mustFile = mustFile,
                declaredRevenue = declaredBefore - before,
                // Lấy hiệu số cộng dồn để tổng các kỳ khớp số cả năm, không lệch do làm tròn.
                vatTax = declaredBefore.applyRate(vatRateBps) - before.applyRate(vatRateBps),
                deductedRevenue = minOf(
                    declaredBefore - before,
                    (BusinessTaxRules.EXEMPT_REVENUE - before).coerceAtLeast(0)
                ),
                // Lấy hiệu số cộng dồn nên nếu vượt 10 tỷ, phần đã giảm 30% được thu lại đúng kỳ.
                personalTax = provisionalTax(year, declaredBefore, businessType) -
                        provisionalTax(year, before, businessType),
                dueDate = dueDate(year, i + 1, revenues.size)
            )
        }

        val annual = BusinessTaxYearlyRule.calculate(
            year = year,
            annualRevenue = cumulative,
            annualExpense = annualExpense,
            businessType = businessType,
            method = method,
            vatReduced = vatReduced
        )

        return YearFiling(
            periods = periods,
            annual = annual,
            paidDuringYear = periods.sumOf { it.totalTax }
        )
    }

    /** Thuế TNCN theo doanh thu, tính trên doanh thu cộng dồn từ đầu năm. */
    private fun provisionalTax(year: Int, revenue: Long, type: BusinessType): Long {
        val tax = (revenue - BusinessTaxRules.EXEMPT_REVENUE)
            .coerceAtLeast(0)
            .applyRate(type.personalRateBps)
        return tax - tax.percent(BusinessTaxRules.personalTaxReductionPercent(year, revenue))
    }

    /** Quý: ngày cuối tháng đầu quý sau. Tháng: ngày 20 tháng sau. */
    fun dueDate(year: Int, index: Int, periodsPerYear: Int): LocalDate {
        val periodEndMonth = index * 12 / periodsPerYear
        val nextMonth = LocalDate.of(year, periodEndMonth, 1).plusMonths(1)
        return if (periodsPerYear == 4) nextMonth.withDayOfMonth(nextMonth.lengthOfMonth())
        else nextMonth.withDayOfMonth(20)
    }

    /** Hạn trùng ngày nghỉ được chuyển sang ngày làm việc kế tiếp. */
    fun isDayOff(date: LocalDate): Boolean =
        date.dayOfWeek == DayOfWeek.SATURDAY ||
                date.dayOfWeek == DayOfWeek.SUNDAY ||
                (date.monthValue == 4 && date.dayOfMonth == 30)
}
