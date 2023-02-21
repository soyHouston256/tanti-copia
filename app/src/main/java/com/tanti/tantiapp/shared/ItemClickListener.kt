package com.tanti.tantiapp.shared

import android.view.View

interface ItemClickListener {
    fun onItemClick(view: View, position: Int, name: String = "default")
}