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