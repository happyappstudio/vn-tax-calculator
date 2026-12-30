package com.happyappstudio.vntax.ui.components

import androidx.compose.ui.text.*
import androidx.compose.ui.text.input.*
import java.text.NumberFormat
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

class CurrencyVisualTransformation(
    private val locale: Locale = Locale.forLanguageTag("vi-VN")
) : VisualTransformation {

    private val numberFormat =
        NumberFormat.getInstance(locale) as DecimalFormat

    private val groupingSeparator: Char =
        DecimalFormatSymbols.getInstance(locale).groupingSeparator

    override fun filter(text: AnnotatedString): TransformedText {

        val cleanText = text.text.filter { it.isDigit() }

        if (cleanText.isEmpty()) {
            return TransformedText(
                AnnotatedString(""),
                OffsetMapping.Identity
            )
        }

        val formatted = try {
            val number = cleanText.toLong()
            numberFormat.format(number)
        } catch (e: Exception) {
            cleanText
        }

        val offsetMapping = object : OffsetMapping {

            override fun originalToTransformed(offset: Int): Int {
                var extra = 0
                for (i in 0 until offset) {
                    val transformedIndex = i + extra
                    if (transformedIndex < formatted.length &&
                        formatted[transformedIndex] == groupingSeparator
                    ) {
                        extra++
                    }
                }
                return offset + extra
            }

            override fun transformedToOriginal(offset: Int): Int {
                val separatorsBefore =
                    formatted.take(offset).count { it == groupingSeparator }
                return offset - separatorsBefore
            }
        }

        return TransformedText(
            AnnotatedString(formatted),
            offsetMapping
        )
    }
}