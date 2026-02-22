package com.snotradev.msunclasses.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.snotradev.msunclasses.data.ClassWeek
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.data.MutableDataStateFlow
import com.snotradev.msunclasses.data.Preferences
import com.snotradev.msunclasses.data.Selector
import com.snotradev.msunclasses.data.StudyClass
import com.snotradev.msunclasses.data.UIThemes
import com.snotradev.msunclasses.utilities.RetryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val dataRepository: DataRepository,
    val retryManager: RetryManager
): ViewModel() {

    private val preferencesMutableStateFlow = MutableDataStateFlow<Preferences>(DataState.Nothing())
    val preferencesStateFlow = preferencesMutableStateFlow
        .onStart {
            loadPreferences()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            preferencesMutableStateFlow.value
        )

    private var classesSelectorMutableStateFlow = MutableStateFlow<Selector?>(null)
    var classesSelectorStateFlow = classesSelectorMutableStateFlow
        .onStart { loadSelector() }
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            classesSelectorMutableStateFlow.value
        )

    private val classesMutableStateFlow = MutableDataStateFlow<ClassWeek>(DataState.Nothing())
    val classesFlow = classesSelectorStateFlow
        .flatMapLatest { selector ->
            if (!selector?.value.isNullOrEmpty()) {
                loadClasses()
            }
            classesMutableStateFlow
        }
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            classesMutableStateFlow.value
        )
        .mapLatest { dataState ->
            if (dataState is DataState.Failure){
                retryManager.addBlock("classes") { loadClasses() }
            }
            dataState
        }

    val currentClassFlow = combine(
        classesFlow, preferencesStateFlow
    ) { dataState, preferences ->
        if (dataState is DataState.Success) {
            if (preferences is DataState.Success) {
                DataState.Success(
                    dataRepository.loadCurrentClass(dataState, preferences.data.longBreak)
                )
            }else
                DataState.Processing()
        }else
            dataState as DataState<StudyClass?>
    }

    fun loadPreferences(){
        viewModelScope.launch(Dispatchers.IO) {
            val theme = dataRepository.dataStoreManager.themesFlow().first()
            val longBreak = dataRepository.dataStoreManager.longBreakFlow().first()
            val dynamicColors = dataRepository.dataStoreManager.dynamicColorFlow().first()

            preferencesMutableStateFlow.value = DataState.Success(Preferences(
                theme = theme,
                dynamicColors = dynamicColors,
                longBreak = longBreak
            ))
        }
    }

    fun loadClasses(){
        classesMutableStateFlow.value = DataState.Processing()
        viewModelScope.launch(Dispatchers.IO) {
            classesMutableStateFlow.value = dataRepository.loadClasses(
                selector = classesSelectorMutableStateFlow.value?.value ?: ""
            )
        }
    }

    fun setSelector(selector: Selector){
        classesSelectorMutableStateFlow.value = selector
        viewModelScope.launch(Dispatchers.IO) {
            dataRepository.dataStoreManager.saveSelector(selector)
        }
    }

    private fun loadSelector(){
        viewModelScope.launch(Dispatchers.IO) {
            classesSelectorMutableStateFlow.value = dataRepository.dataStoreManager.selectorFlow().first()
        }
    }

    fun setUITheme(theme: UIThemes){
        viewModelScope.launch(Dispatchers.IO) {
            dataRepository.dataStoreManager.saveTheme(theme)
            loadPreferences()
        }
    }

    fun setDynamicColor(value: Boolean){
        viewModelScope.launch(Dispatchers.IO) {
            dataRepository.dataStoreManager.saveDynamicColor(value)
            loadPreferences()
        }
    }

    fun setLongBreak(value: Boolean){
        viewModelScope.launch(Dispatchers.IO) {
            dataRepository.dataStoreManager.saveLongBreak(value)
            loadPreferences()
        }
    }
}

class MainViewModelFactory(
    private val repository: DataRepository,
    private val retryManager: RetryManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(repository, retryManager) as T
    }
}