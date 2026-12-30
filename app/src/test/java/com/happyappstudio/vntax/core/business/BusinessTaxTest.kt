package com.happyappstudio.vntax.core.business

import com.happyappstudio.vntax.core.business.BusinessTaxMethod.PROFIT
import com.happyappstudio.vntax.core.business.BusinessTaxMethod.REVENUE
import com.happyappstudio.vntax.core.business.BusinessType.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class BusinessTaxTest {

    private val million = 1_000_000L
    private val billion = 1_000_000_000L

    private fun year(
        year: Int,
        revenue: Long,
        expense: Long? = null,
        type: BusinessType = TRADE,
        method: BusinessTaxMethod = REVENUE,
        vatReduced: Boolean = false
    ) = BusinessTaxEstimator.fromYear(year, revenue, expense, type, method, vatReduced)

    private fun assertTax(vat: Long, personal: Long, actual: BusinessTaxResult) {
        assertEquals("GTGT", vat, actual.vatTax)
        assertEquals("TNCN", personal, actual.personalTax)
        assertEquals("Tổng", vat + personal, actual.totalTax)
    }

    @Test
    fun `den 1 ty khong phai nop thue, tren 1 ty phai nop`() {
        assertTax(0, 0, year(2026, billion))
        assertEquals(BusinessCase.EXEMPT, year(2026, billion).caseType)
        // GTGT tính trên toàn bộ doanh thu; TNCN chỉ trên phần vượt.
        assertTax(12 * million, 700_000, year(2026, 1_200 * million))
    }

    @Test
    fun `cua hang 1,8 ty, hai cach tinh, giam 30 phan tram`() {
        assertTax(18 * million, 2_800_000, year(2026, 1_800 * million))
        val profit = year(2026, 1_800 * million, 1_500 * million, method = PROFIT)
        assertTax(18 * million, 31_500_000, profit)
        assertEquals(45 * million, profit.personalTaxBeforeReduction)
        assertEquals(13_500_000, profit.personalTaxReduction)
        assertEquals(1_500, profit.personalRateBps)
    }

    @Test
    fun `dich vu 2,5 ty`() {
        assertTax(125 * million, 21 * million, year(2027, 2_500 * million, type = SERVICE))
        assertTax(
            125 * million, 10_500_000,
            year(2027, 2_500 * million, 2_400 * million, SERVICE, PROFIT)
        )
    }

    @Test
    fun `nam 2027 duoc chon tinh theo doanh thu den 10 ty`() {
        assertTax(50 * million, 14 * million, year(2027, 5 * billion))
        assertTax(
            50 * million, 35_700_000,
            year(2027, 5 * billion, 4_700 * million, method = PROFIT)
        )
        assertEquals(
            listOf(REVENUE, PROFIT),
            BusinessTaxRules.allowedMethods(2027, 10 * billion, TRADE)
        )
        assertEquals(
            listOf(PROFIT),
            BusinessTaxRules.allowedMethods(2027, 10 * billion + 1, TRADE)
        )
    }

    @Test
    fun `nam 2026 tren 3 ty van giu duoc cach tinh theo doanh thu da chon tu dau nam`() {
        assertEquals(
            listOf(PROFIT, REVENUE),
            BusinessTaxRules.allowedMethods(2026, 3 * billion + 1, TRADE)
        )
        assertTax(40 * million, 10_500_000, year(2026, 4 * billion))
        assertEquals(1_700, year(2026, 4 * billion, method = PROFIT).personalRateBps)
    }

    @Test
    fun `phuong phap khong hop le duoc chuyen ve phuong phap bat buoc`() {
        val big = year(2027, 60 * billion, 57 * billion, method = REVENUE)
        assertEquals(PROFIT, big.method)
        assertTax(600 * million, 600 * million, big)

        val rental = year(2026, 1_500 * million, billion, REAL_ESTATE_RENTAL, PROFIT)
        assertEquals(REVENUE, rental.method)
        assertTax(75 * million, 17_500_000, rental)
    }

    @Test
    fun `giam 30 phan tram chi den 10 ty va chi nam 2026, 2027`() {
        assertEquals(30, year(2027, 10 * billion).personalTaxReductionPercent)
        assertEquals(0, year(2027, 10 * billion + 1).personalTaxReductionPercent)
        assertEquals(0, year(2028, 2 * billion).personalTaxReductionPercent)
        assertTax(20 * million, 5 * million, year(2028, 2 * billion))
    }

    @Test
    fun `giam GTGT 20 phan tram het hieu luc tu 2027`() {
        assertEquals(16 * million, year(2026, 2 * billion, vatReduced = true).vatTax)
        assertEquals(20 * million, year(2027, 2 * billion, vatReduced = true).vatTax)
        assertFalse(BusinessTaxRules.canReduceVat(2026, REAL_ESTATE_RENTAL))
    }

    @Test
    fun `thue suat loi nhuan theo moc va lo khong am`() {
        assertEquals(1_700, BusinessTaxRules.profitRateBps(3 * billion + 1))
        assertEquals(1_700, BusinessTaxRules.profitRateBps(50 * billion))
        assertEquals(2_000, BusinessTaxRules.profitRateBps(50 * billion + 1))
        assertEquals(0, year(2027, 2 * billion, 3 * billion, method = PROFIT).personalTax)
    }

    @Test
    fun `thang va quy quy doi ca nam`() {
        assertTax(
            2 * million, 408_333,
            BusinessTaxEstimator.fromMonth(2027, 200 * million, null, TRADE, REVENUE)
        )
        assertTax(
            5 * million, 875_000,
            BusinessTaxEstimator.fromQuarter(2027, 500 * million, null, TRADE, REVENUE)
        )
        assertTax(
            0, 0,
            BusinessTaxEstimator.fromQuarter(2027, 250 * million, null, TRADE, REVENUE)
        )
    }

    @Test
    fun `ten nganh khong hop le ve mac dinh`() {
        assertEquals(CONSTRUCTION, BusinessType.fromName("CONSTRUCTION"))
        assertEquals(TRADE, BusinessType.fromName("???"))
    }
}
