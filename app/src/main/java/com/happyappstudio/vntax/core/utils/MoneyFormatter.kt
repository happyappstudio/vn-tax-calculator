package com.happyappstudio.vntax.core.utils

import java.text.NumberFormat
import java.text.ParseException
import java.util.*

object MoneyFormatter {

    private val locale = Locale.forLanguageTag("vi-VN")

    fun format(value: Long?): String {
        if (value == null) return "-"

        val formatter = NumberFormat.getInstance(locale)
        return formatter.format(value)
    }

    /** 1500000 -> "1.500.000 đ". */
    fun dong(value: Long): String = format(value) + " đ"

    /** Đọc gọn để người dùng phát hiện nhập thừa, thiếu số 0: 200000000 -> "200 triệu đồng". */
    fun readable(value: Long): String {
        val (unit, name) = when {
            value >= 1_000_000_000 -> 1_000_000_000L to "tỷ"
            value >= 1_000_000 -> 1_000_000L to "triệu"
            value >= 1_000 -> 1_000L to "nghìn"
            else -> return "${format(value)} đồng"
        }
        val formatter = NumberFormat.getInstance(locale).apply { maximumFractionDigits = 3 }
        return "${formatter.format(value.toDouble() / unit)} $name đồng"
    }

    fun parse(value: String): Long? {
        if (value.isBlank()) return null

        return try {
            val formatter = NumberFormat.getInstance(locale)
            formatter.parse(value.trim())?.toLong()
        } catch (e: ParseException) {
            null
        }
    }
}