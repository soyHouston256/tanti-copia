package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.domain.GetSourcesUseCase
import com.tanti.tantiapp.utils.print
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SourceViewModel @Inject constructor(
    private val getSourcesUseCase: GetSourcesUseCase
): ViewModel() {
    val sourcesModel: MutableLiveData<List<SourceModel>> = MutableLiveData<List<SourceModel>>()

    fun all () {
        viewModelScope.launch {
            val result = getSourcesUseCase()
            sourcesModel.postValue(result!!)
        }
    }
}