package com.snotradev.msunclasses.utilities

import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.LoaderManager
import com.snotradev.msunclasses.viewmodels.GroupSelectorViewModelFactory
import com.snotradev.msunclasses.viewmodels.LinksListScreenVMFactory
import com.snotradev.msunclasses.viewmodels.MainViewModelFactory

class ViewModelFactoryBuilder(
    private val dataRepository: DataRepository
) {
    private val loaderManager = LoaderManager()
    fun getMainViewModelFactory() = MainViewModelFactory(dataRepository, loaderManager)

    fun getGroupSelectorViewModelFactory() =
        GroupSelectorViewModelFactory(dataRepository, loaderManager)

    fun getLinksListScreenVMFactory(pageURL: String) =
        LinksListScreenVMFactory(pageURL, dataRepository, loaderManager)
}