package com.snotradev.msunclasses.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.data.LoaderManager
import com.snotradev.msunclasses.data.StatefulLoader
import com.snotradev.msunclasses.data.models.SelectorOption
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class GroupSelectorViewModel(
    private val dataRepository: DataRepository,
    private val loaderManager: LoaderManager
) : ViewModel() {
    private val selectorDataTrigger = Channel<String>(Channel.CONFLATED)
    private val selectorDataState = selectorDataTrigger.receiveAsFlow()
        .onStart { emit("") }
        .onCompletion { Log.d("DEBUG", "пенисы") }
        .flatMapLatest { selector ->
            selectedOptionsMutableStateFlow.update { it + selector }
            dataRepository.selectorDataFlow(selector)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DataState.Processing
        )

    val selectorDataLoader = StatefulLoader(
        stateFlow = selectorDataState,
        triggerChannel = selectorDataTrigger,
        onObserve = { loaderManager.observe(it) },
        onUnObserve = { loaderManager.unObserve(it) }
    )

    private val selectedOptionsMutableStateFlow = MutableStateFlow(listOf<String>())
    val stepsDoneState = selectedOptionsMutableStateFlow
        .map { it.size - 1 }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

    fun selectOption(option: SelectorOption){
        selectorDataTrigger.trySend(option.value)
    }

    fun loadPreviousStep(){
        val selector = selectedOptionsMutableStateFlow.value
            .getOrNull(selectedOptionsMutableStateFlow.value.lastIndex - 1) ?: ""
        selectedOptionsMutableStateFlow.update { it.dropLast(2) }
        selectorDataTrigger.trySend(selector)
    }
}

class GroupSelectorViewModelFactory(
    private val dataRepository: DataRepository,
    private val loaderManager: LoaderManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GroupSelectorViewModel(dataRepository, loaderManager) as T
    }
}