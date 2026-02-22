package com.snotradev.msunclasses.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.data.MutableDataStateFlow
import com.snotradev.msunclasses.utilities.RetryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeScreenViewModel(
    private val dataRepository: DataRepository,
    private val retryManager: RetryManager
) : ViewModel() {
    private val LinksMutableStateFlow = MutableDataStateFlow<Map<String, String>>(DataState.Nothing())
    val LinksFlow = LinksMutableStateFlow
        .mapLatest { dataState ->
            if (dataState is DataState.Failure) retryManager.addBlock("links") { loadLinks() }
            dataState
        }

    private val isWeekOddMutableStateFlow = MutableDataStateFlow<Boolean>(DataState.Nothing())
    val isWeekOddFlow = isWeekOddMutableStateFlow
        .onStart { loadIsWeekOdd() }
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            isWeekOddMutableStateFlow.value
        )
        .mapLatest { dataState ->
            if (dataState is DataState.Failure) retryManager.addBlock("isWeekOdd") { loadIsWeekOdd() }
            dataState
        }

    fun loadLinks() {
        LinksMutableStateFlow.value = DataState.Processing()
        viewModelScope.launch(Dispatchers.IO) {
            LinksMutableStateFlow.value = dataRepository.loadEduCadetLinks()
        }
    }

    fun loadIsWeekOdd(){
        isWeekOddMutableStateFlow.value = DataState.Processing()
        viewModelScope.launch(Dispatchers.IO) {
            isWeekOddMutableStateFlow.value = dataRepository.loadIsWeekOdd()
        }
    }
}

class HomeScreenViewModelFactory(
    private val dataRepository: DataRepository,
    private val retryManager: RetryManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HomeScreenViewModel(dataRepository, retryManager) as T
    }
}