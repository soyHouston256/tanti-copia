package com.tanti.tantiapp.utils

import android.content.SharedPreferences
import javax.inject.Inject

class AppPreferences @Inject constructor (val sp: SharedPreferences )  {
    private val ONBOARDING = "onboarding"

    fun setOnBoarding(step: Int) {
        sp.edit().putInt(ONBOARDING, step).apply()
    }

    fun getOnBoarding(): Int {
        return sp.getInt(ONBOARDING, 0)
    }
}