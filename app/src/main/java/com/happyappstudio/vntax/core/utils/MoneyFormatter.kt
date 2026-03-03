package com.happyappstudio.vntax.core.utils

import java.text.NumberFormat
import java.util.*

object MoneyFormatter {

    fun format(amount: Long?): String {
        if (amount == null) return "---"

        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return formatter.format(amount) + " đ"
    }
}