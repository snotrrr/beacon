package com.snotradev.msunclasses.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.data.network.SimpleLoader
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class LinksListScreenViewModel(
    private val pageURL: String,
    private val dataRepository: DataRepository
) : ViewModel() {
    @OptIn(ExperimentalCoroutinesApi::class)
    val links = SimpleLoader(
        autoLoad = true
    ) { triggerFlow ->
        triggerFlow
            .flatMapLatest { dataRepository.pdfLinksFlow(pageURL) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                DataState.Processing
            )
    }
}

class LinksListScreenVMFactory(
    private val pageURL: String,
    private val dataRepository: DataRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LinksListScreenViewModel(pageURL, dataRepository) as T
    }
}