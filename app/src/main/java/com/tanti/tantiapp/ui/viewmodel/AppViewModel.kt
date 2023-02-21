package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import org.joda.time.DateTime
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(): ViewModel() {
    val date: MutableLiveData<DateTime> = MutableLiveData<DateTime>(DateTime())
}