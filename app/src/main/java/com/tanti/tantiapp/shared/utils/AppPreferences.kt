package com.tanti.tantiapp.shared.utils

import android.content.SharedPreferences
import javax.inject.Inject

class AppPreferences @Inject constructor (val sp: SharedPreferences )  {
    private val ONBOARDING = "onboarding"
    private val LAST_SOURCE = "last_source"

    fun setOnBoarding(step: Int) {
        sp.edit().putInt(ONBOARDING, step).apply()
    }

    fun getOnBoarding(): Int {
        return sp.getInt(ONBOARDING, 0)
    }

    fun setLastSource(source: Int) {
        sp.edit().putInt(LAST_SOURCE, source).apply()
    }

    fun getLastSource(): Int {
        return sp.getInt(LAST_SOURCE, 0)
    }
}