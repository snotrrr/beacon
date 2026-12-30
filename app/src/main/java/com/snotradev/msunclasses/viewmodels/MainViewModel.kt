package com.snotradev.msunclasses.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.snotradev.msunclasses.AppConfigurationProto
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.data.local.toDomain
import com.snotradev.msunclasses.data.models.UserPreferences
import com.snotradev.msunclasses.data.network.SimpleLoader
import com.snotradev.msunclasses.data.network.VariableLoader
import com.snotradev.msunclasses.utilities.getLessonTimeByNumber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime

class MainViewModel( private val dataRepository: DataRepository ): ViewModel() {
    private val _isDataStoreReady = MutableStateFlow(false)
    val isDataStoreReady = _isDataStoreReady.asStateFlow()

    val userPreferencesState = dataRepository.userPreferencesFlow()
        .onEach { if (!_isDataStoreReady.value) _isDataStoreReady.value = true }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            AppConfigurationProto.getDefaultInstance().toDomain().userPreferences
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val schedule = VariableLoader{ triggerFlow ->
        merge(
            dataRepository.domainDataFlow()
                .mapLatest { DataState.Success(it.weeklySchedule) },
            triggerFlow
                .flatMapLatest { dataRepository.getNewScheduleFlow(it) }
        ).stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DataState.Processing
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentLessonNum = userPreferencesState
        .flatMapLatest { preferences ->
            classesTimer().map {
                getCurrentLessonNum(preferences.longBreak)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    fun classesTimer() = flow {
        while (true){
            emit(Unit)

            val now = LocalTime.now()
            delay(((10 - now.minute % 10) * 60 - now.second) * 1000L)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val isWeekOdd = SimpleLoader(
        autoLoad = true
    ) { triggerFlow ->
        triggerFlow
            .flatMapLatest { dataRepository.isWeekOddFlow() }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                DataState.Processing
            )
    }

    private fun getCurrentLessonNum(longBreak: Boolean): Int? {
        val now = LocalDateTime.now()

        for (num in 1..8) {
            if (now.toLocalTime().isBefore(getLessonTimeByNumber(num, longBreak).endInclusive)) return num
        }
        return null
    }

    fun setUserPreferences(setter: (UserPreferences) -> UserPreferences){
        viewModelScope.launch(Dispatchers.IO) {
            dataRepository.setUserPreferences { setter(it) }
        }
    }
}

class MainViewModelFactory(
    private val dataRepository: DataRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(dataRepository) as T
    }
}