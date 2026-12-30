package com.snotradev.msunclasses.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.data.network.VariableLoader
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class GroupSelectorViewModel( private val dataRepository: DataRepository ) : ViewModel() {
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectorData = VariableLoader(
        initialParam = ""
    ) { triggerFlow ->
        triggerFlow
            .flatMapLatest { selector ->
                selectedOptionsMutableStateFlow.update { it + selector }
                dataRepository.selectorDataFlow(selector)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                DataState.Processing
            )
    }

    private val selectedOptionsMutableStateFlow = MutableStateFlow(listOf<String>())
    val stepsDoneState = selectedOptionsMutableStateFlow
        .map { it.size - 1 }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

    fun loadPreviousStep(){
        val selector = selectedOptionsMutableStateFlow.value
            .getOrNull(selectedOptionsMutableStateFlow.value.lastIndex - 1) ?: ""
        selectedOptionsMutableStateFlow.update { it.dropLast(2) }
        selectorData.load(selector)
    }
}

class GroupSelectorViewModelFactory(
    private val dataRepository: DataRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GroupSelectorViewModel(dataRepository) as T
    }
}