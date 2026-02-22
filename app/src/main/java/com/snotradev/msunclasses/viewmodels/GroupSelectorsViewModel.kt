package com.snotradev.msunclasses.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.data.MutableDataStateFlow
import com.snotradev.msunclasses.data.SelectorData
import com.snotradev.msunclasses.utilities.RetryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GroupSelectorsViewModel(
    private val repository: DataRepository,
    private val retryManager: RetryManager
) : ViewModel() {
    private val selectorDataMutableStateFlow = MutableDataStateFlow<SelectorData>(DataState.Processing())
    val selectorDataStateFlow = selectorDataMutableStateFlow
        .onStart { loadSelectorData() }
        .mapLatest { dataState ->
            if (dataState is DataState.Failure) retryManager.addBlock("selector") { loadSelectorData() }
            dataState
        }
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            selectorDataMutableStateFlow.value
        )

    private val stepsDoneMutableStateFlow = MutableStateFlow(0)
    val stepsDoneStateFlow = stepsDoneMutableStateFlow.asStateFlow()

    private var selector = ""

    fun loadSelectorData(){
        selectorDataMutableStateFlow.value = DataState.Processing()
        viewModelScope.launch(Dispatchers.IO) {
            selectorDataMutableStateFlow.value = repository.loadGroupSelectorData(selector = selector)
        }
    }

    fun selectOption(index: Int){
        val selectorData = selectorDataMutableStateFlow.value
        if (selectorData is DataState.Success)
            selector = selectorData.data.optionValuesList[index]
        stepsDoneMutableStateFlow.value++
    }

    fun loadPreviousStep(){
        selector = selector.replaceAfterLast('/', "", "").dropLast(1)
        stepsDoneMutableStateFlow.value--
        loadSelectorData()
    }
}

class GroupSelectorViewModelFactory(
    private val repository: DataRepository,
    private val retryManager: RetryManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GroupSelectorsViewModel(repository, retryManager) as T
    }
}