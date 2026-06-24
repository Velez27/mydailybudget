package com.mydailybudget.util

import java.text.NumberFormat
import java.util.Locale

private val mxnLocale: Locale = Locale.Builder().setLanguage("es").setRegion("MX").build()

fun Double.toCurrency(): String {
    val format = NumberFormat.getCurrencyInstance(mxnLocale)
    return format.format(this)
}
