package com.mydailybudget.util

import java.text.NumberFormat
import java.util.Locale

private val mxnFormat: NumberFormat = NumberFormat.getCurrencyInstance(
    Locale.Builder().setLanguage("es").setRegion("MX").build()
)

fun Double.toCurrency(): String = mxnFormat.format(this)
