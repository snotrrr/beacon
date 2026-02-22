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

class LinksListScreenViewModel(
    private val pageURL: String,
    private val dataRepository: DataRepository,
    private val retryManager: RetryManager
) : ViewModel() {
    private val linksMutableStateFlow = MutableDataStateFlow<Map<String, Map<String, String>>>(DataState.Nothing())
    val linksStateFlow = linksMutableStateFlow
        .onStart {
            loadLinks()
        }
        .mapLatest { dataState ->
            if (dataState is DataState.Failure) retryManager.addBlock("pdf") { loadLinks() }
            dataState
        }
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            linksMutableStateFlow.value
        )

    fun loadLinks(){
        linksMutableStateFlow.value = DataState.Processing()
        viewModelScope.launch(Dispatchers.IO) {
            linksMutableStateFlow.value = dataRepository.loadTitledLinksFromPage(pageURL)
        }
    }
}

class LinksListScreenVMFactory(
    private val pageURL: String,
    private val dataRepository: DataRepository,
    private val retryManager: RetryManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LinksListScreenViewModel(pageURL, dataRepository, retryManager) as T
    }
}