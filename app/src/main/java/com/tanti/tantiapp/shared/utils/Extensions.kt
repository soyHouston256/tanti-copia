package com.tanti.tantiapp.shared.utils

import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.AutoCompleteTextView
import android.widget.EditText
import androidx.core.content.ContextCompat
import com.tanti.tantiapp.R
import java.util.*

fun String.print() {
    Log.d("TANTI LOG", this!!)
}

fun Editable.toDouble(): Double {
    return if (this.toString().isNotEmpty()) {
        this.toString().trim().toDouble()
    } else 0.0
}

fun EditText.onTextChanged(listener:(String, EditText, TextWatcher) -> Unit) {
    val input = this
    input.addTextChangedListener(object: TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }
        override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
            if (text?.isNotEmpty()!!) listener(text.toString().trim(), input, this)
        }
        override fun afterTextChanged(p0: Editable?) {
        }
    })
}

fun EditText.onTextChangedFormat() {
    this.onTextChanged { text, input, listener ->
        input.removeTextChangedListener(listener)
        val cleanString: String = text.replace("""[,.]""".toRegex(), "")
        val parsed = cleanString.toDouble()
        val formatted = numberFormat(parsed / 100).trim()
        input.setText(formatted)
        input.setSelection(formatted.length)
        input.addTextChangedListener(listener)
    }
}

fun String.toCleanDouble(): Double {
    val cleanString: String = this.replace("""[,]""".toRegex(), "").trim()
    if (cleanString.isNotEmpty()) return cleanString.toDouble()
    return 0.0
}

fun AutoCompleteTextView.cornerRounded() {
    this.setDropDownBackgroundDrawable(ContextCompat.getDrawable(this.context, R.drawable.spinner_bg))
}

fun Double?.toRound(): String {
    return String.format(Locale.US, "%.2f", this).trim()
}