package com.snotradev.msunclasses.utilities

import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.viewmodels.GroupSelectorViewModelFactory
import com.snotradev.msunclasses.viewmodels.HomeScreenViewModelFactory
import com.snotradev.msunclasses.viewmodels.LinksListScreenVMFactory
import com.snotradev.msunclasses.viewmodels.MainViewModelFactory

class ViewModelFactoryBuilder(
    private val dataRepository: DataRepository,
    private val retryManager: RetryManager
) {
    fun getMainVMFactory() = MainViewModelFactory(dataRepository, retryManager)

    fun getGroupSelectorsVMFactory() = GroupSelectorViewModelFactory(dataRepository, retryManager)

    fun getHomeScreenVMFactory() = HomeScreenViewModelFactory(dataRepository, retryManager)

    fun getLinksListScreenVMFactory(pageURL: String) =
        LinksListScreenVMFactory(pageURL, dataRepository, retryManager)
}