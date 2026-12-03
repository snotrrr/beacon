package com.snotradev.msunclasses

import android.app.Application
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.LoaderManager
import com.snotradev.msunclasses.utilities.ViewModelFactoryBuilder

class BeaconApplication: Application(){
    private val dataRepository by lazy { DataRepository(applicationContext) }
    val viewModelFactoryBuilder by lazy { ViewModelFactoryBuilder(dataRepository) }
}