package com.happyappstudio.vntax.ui.settlement

import com.happyappstudio.vntax.core.salary.AnnualTaxCalculator
import com.happyappstudio.vntax.core.salary.WageRegion
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SettlementTest {

    private val fullYear = (1..12).map {
        salaryEntity(2026, it, 100_000_000, 0, "GROSS", null, 0, WageRegion.I)
    }

    @Test
    fun opensLastYearDuringSettlementSeason() {
        assertEquals(2026, defaultSettlementYear(LocalDate.of(2027, 1, 1)))
        assertEquals(2026, defaultSettlementYear(LocalDate.of(2027, 4, 30)))
        assertEquals(2027, defaultSettlementYear(LocalDate.of(2027, 5, 1)))
    }

    @Test
    fun evenSalaryNeedsNoExtraPayment() {
        val result = AnnualTaxCalculator.calculateAnnual(2026, fullYear)

        assertEquals(169_944_600, result.annualTax)
        assertEquals(0, result.taxDue)
    }

    @Test
    fun withholdingCertificateReplacesEstimate() {
        val refund = AnnualTaxCalculator.calculateAnnual(
            2026, fullYear, actualTaxPaid = 170_000_000
        )
        val nothingWithheld = AnnualTaxCalculator.calculateAnnual(
            2026, fullYear, actualTaxPaid = 0
        )

        assertEquals(-55_400, refund.taxDue)
        assertEquals(169_944_600, nothingWithheld.taxDue)
    }
}
