package com.happyappstudio.vntax.core.business

import com.happyappstudio.vntax.core.business.BusinessTaxMethod.PROFIT
import com.happyappstudio.vntax.core.business.BusinessTaxMethod.REVENUE
import com.happyappstudio.vntax.core.business.BusinessType.*
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BusinessFilingTest {

    private val million = 1_000_000L

    private fun filing(
        year: Int,
        vararg revenues: Long,
        expense: Long? = null,
        type: BusinessType = TRADE,
        method: BusinessTaxMethod = REVENUE,
        fromStart: Boolean = true,
        vatReduced: Boolean = false
    ) = BusinessFilingCalculator.calculate(
        year, revenues.toList(), expense, type, method, vatReduced, fromStart
    )

    @Test
    fun `khop vi du to khai 01-CNKD quy 3-2026`() {
        // Cộng dồn 6 tháng 786.360.772, quý 3 là 900 triệu, phân phối hàng hóa.
        val q3 = filing(2026, 400 * million, 386_360_772, 900 * million, 0).periods[2]
        assertEquals(9 * million, q3.vatTax)
        assertEquals(213_639_228, q3.deductedRevenue)
        // Trước giảm: 3.431.804; giảm 30%.
        assertEquals(3_431_804, 686_360_772L.applyRate(50))
        assertEquals(3_431_804 - 1_029_541, q3.personalTax)
    }

    @Test
    fun `noi dung so 200 trieu moi thang`() {
        val f = filing(
            2026, 600 * million, 600 * million, 600 * million, 600 * million,
            type = DIGITAL_CONTENT
        )
        assertEquals(List(4) { 30 * million }, f.periods.map { it.vatTax })
        assertEquals(listOf(0, 7 * million, 21 * million, 21 * million), f.periods.map { it.personalTax })
        assertEquals(120 * million, f.annual.vatTax)
        assertEquals(49 * million, f.annual.personalTax)
        assertEquals(0, f.settlement)
    }

    @Test
    fun `giua nam moi vuot 1 ty thi khai tu quy vuot`() {
        val f = filing(2027, 400 * million, 400 * million, 400 * million, 400 * million, fromStart = false)
        assertEquals(listOf(false, false, true, true), f.periods.map { it.mustFile })
        assertEquals(listOf(0L, 0L, 12 * million, 4 * million), f.periods.map { it.vatTax })
        // Lần khai đầu gồm cả doanh thu quý 1, 2: 1,2 tỷ, trừ đủ 1 tỷ khi tính TNCN.
        assertEquals(1_200 * million, f.periods[2].declaredRevenue)
        assertEquals(1_000 * million, f.periods[2].deductedRevenue)
        assertEquals(listOf(0L, 0L, 700_000L, 1_400_000L), f.periods.map { it.personalTax })
        assertEquals(400 * million, f.periods[3].declaredRevenue)
        assertEquals(16 * million, f.annual.vatTax)
        assertEquals(0, f.settlement)
    }

    @Test
    fun `ca nam den 1 ty thi so da nop la nop thua`() {
        val f = filing(2027, 500 * million, 500 * million, 0, 0)
        assertEquals(BusinessCase.EXEMPT, f.annual.caseType)
        assertEquals(-10 * million, f.settlement)
    }

    @Test
    fun `vuot 10 ty thi thu lai phan da giam trong ky vuot`() {
        val f = filing(2027, 6_000 * million, 6_000 * million, 0, 0)
        assertEquals(17_500_000, f.periods[0].personalTax)      // 5 tỷ × 0,5% × 70%
        assertEquals(37_500_000, f.periods[1].personalTax)      // 11 tỷ × 0,5% − 17,5 triệu
    }

    @Test
    fun `tinh theo loi nhuan thi tam nop theo doanh thu roi quyet toan`() {
        val f = filing(
            2027, 500 * million, 500 * million, 500 * million, 500 * million,
            expense = 1_800 * million, method = PROFIT
        )
        assertEquals(3_500_000, f.periods.sumOf { it.personalTax })
        assertEquals(21 * million, f.annual.personalTax)        // 200 triệu × 15% × 70%
        assertEquals(17_500_000, f.settlement)
    }

    @Test
    fun `han nop`() {
        assertEquals(LocalDate.of(2027, 4, 30), BusinessFilingCalculator.dueDate(2027, 1, 4))
        assertEquals(LocalDate.of(2027, 1, 31), BusinessFilingCalculator.dueDate(2026, 4, 4))
        assertEquals(LocalDate.of(2027, 1, 20), BusinessFilingCalculator.dueDate(2026, 12, 12))
        assertTrue(BusinessFilingCalculator.isDayOff(LocalDate.of(2027, 1, 31)))
        assertFalse(BusinessFilingCalculator.isDayOff(LocalDate.of(2027, 1, 20)))
    }

    @Test
    fun `doc so tien`() {
        assertEquals("200 triệu đồng", MoneyFormatter.readable(200 * million))
        assertEquals("1,5 tỷ đồng", MoneyFormatter.readable(1_500 * million))
        assertEquals("2 nghìn đồng", MoneyFormatter.readable(2_000))
    }
}
