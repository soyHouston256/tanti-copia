package com.tanti.tantiapp.shared.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat

fun numberFormat(amount: Double?): String =
    run {
        val format = NumberFormat.getCurrencyInstance()
        val dfs = DecimalFormatSymbols()
        dfs.currencySymbol = ""
        dfs.groupingSeparator = ','
        dfs.monetaryDecimalSeparator = '.'
        (format as DecimalFormat).decimalFormatSymbols = dfs
        format.setMaximumFractionDigits(2)
        format.format(amount)
    }