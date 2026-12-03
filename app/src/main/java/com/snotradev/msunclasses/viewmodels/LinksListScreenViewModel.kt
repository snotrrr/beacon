package com.snotradev.msunclasses.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.snotradev.msunclasses.data.BasicLoader
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.LoaderManager
import com.snotradev.msunclasses.data.local.DataState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn

class LinksListScreenViewModel(
    private val pageURL: String,
    private val dataRepository: DataRepository,
    private val loaderManager: LoaderManager
) : ViewModel() {

    private val linksTrigger = Channel<Unit>(Channel.CONFLATED)
    private val linksState = linksTrigger.receiveAsFlow()
        .onStart { emit(Unit) }
        .flatMapLatest {
            dataRepository.pdfLinksFlow(pageURL)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DataState.Processing
        )
    val linksLoader = BasicLoader(
        stateFlow = linksState,
        triggerChannel = linksTrigger,
        onObserve = { loaderManager.observe(it) },
        onUnObserve = { loaderManager.unObserve(it) }
    )
}

class LinksListScreenVMFactory(
    private val pageURL: String,
    private val dataRepository: DataRepository,
    private val loaderManager: LoaderManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LinksListScreenViewModel(pageURL, dataRepository, loaderManager) as T
    }
}