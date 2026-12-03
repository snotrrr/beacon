package com.snotradev.msunclasses.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.snotradev.msunclasses.AppConfigurationProto
import com.snotradev.msunclasses.DailyScheduleProto
import com.snotradev.msunclasses.IsWeekOddProto
import com.snotradev.msunclasses.LessonProto
import com.snotradev.msunclasses.UIThemesProto
import com.snotradev.msunclasses.UserPreferencesProto
import com.snotradev.msunclasses.WeeklyScheduleProto
import com.snotradev.msunclasses.copy
import com.snotradev.msunclasses.data.local.AppConfigurationSerializer
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.data.local.DataStoreErrorType
import com.snotradev.msunclasses.data.local.toDomain
import com.snotradev.msunclasses.data.models.UserPreferences
import com.snotradev.msunclasses.data.models.WeeklySchedule
import com.snotradev.msunclasses.data.network.MSUNApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import okhttp3.ConnectionSpec
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.IsoFields


class DataRepository(private val context: Context) {
    private val dataStore = DataStoreFactory.create(
        serializer = AppConfigurationSerializer,
        produceFile = { context.dataStoreFile("preferences.proto") },
        corruptionHandler = ReplaceFileCorruptionHandler {
            Log.d("DEBUG", "DataStore: File corrupted!")
            AppConfigurationProto.getDefaultInstance()
        }
    )

    private val api = MSUNApi(HttpClient(OkHttp) {
        install(HttpTimeout) {
            requestTimeoutMillis = 30000L
        }
    })

    /* private suspend fun <T> safeRequest(block: suspend () -> T): DataState<T> {
        return try {
            DataState.Success(block())
        }catch (e: Exception){
            if (e is CancellationException) throw e
            Log.d("DEBUG", "Repository: Request failed! ${e.message.toString()}")
            DataState.Failure(e)
        }
    } */

    private fun <T> safeRequestFlow(block: suspend FlowCollector<DataState<T>>.() -> Unit) = flow {
        try {
            block()
        }catch (e: Exception){
            if (e is CancellationException) throw e
            Log.d("DEBUG", "Repository: Flow request failed! ${e.message.toString()}")
            emit(DataState.Failure(e))
        }
    }

    private suspend fun safeDataStoreUpdateData(block: suspend (AppConfigurationProto) -> AppConfigurationProto){
        try { dataStore.updateData { block(it) } }
        catch (e: Exception){
            if (e is CancellationException) throw e
            Log.d("DEBUG", "DataStore: File writing failed! ${e.message}")
            _dataStoreErrorsChannel.send(DataStoreErrorType.WriteError)
        }
    }

    private val _dataStoreErrorsChannel = Channel<DataStoreErrorType>(Channel.BUFFERED)
    val dataStoreErrorsFlow = _dataStoreErrorsChannel.receiveAsFlow() //TODO send Toast

    private val _useDataStoreDefaults = MutableStateFlow(false)
    val useDataStoreDefaults = _useDataStoreDefaults.asStateFlow()

    private fun appConfigurationFlow() = combine(
        dataStore.data
            .catch { e ->
                if (e is CancellationException) throw e
                Log.d("DEBUG", "DataStore: File reading failed! ${e.message}")
                _dataStoreErrorsChannel.send(DataStoreErrorType.ReadError)
                _useDataStoreDefaults.value = true
            },
        useDataStoreDefaults
    ) {prefs, useDefaults ->
        if (useDefaults) AppConfigurationProto.getDefaultInstance() else prefs
    }
        .map { it.toDomain() }

    fun userPreferencesFlow() = appConfigurationFlow().map { it.userPreferences }

    fun domainDataFlow() = appConfigurationFlow().map { it.domainData }

    fun isWeekOddFlow() = safeRequestFlow {
        emit(DataState.Processing)

        val cachedIsWeekOdd = domainDataFlow().first().isWeekOdd

        val currentVdkTime = ZonedDateTime.now(ZoneId.of("Asia/Vladivostok"))
        val weekNum = currentVdkTime.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        val yearNum = currentVdkTime.get(IsoFields.WEEK_BASED_YEAR)
        val currentWeek = (yearNum * 100 + weekNum)

        if (currentWeek > cachedIsWeekOdd.lastUpdated){
            val newIsWeekOddValue = api.isWeekOdd()
            emit(DataState.Success(newIsWeekOddValue))
            safeDataStoreUpdateData { configuration ->
                configuration.copy {
                    domainData = domainData.copy {
                        isWeekOdd = IsWeekOddProto.newBuilder()
                            .setValue(newIsWeekOddValue)
                            .setLastUpdated(currentWeek)
                            .build()
                    }
                }
            }
        }
        else emit(DataState.Success(cachedIsWeekOdd.value))
    }

    fun getNewScheduleFlow(selector: String) = safeRequestFlow {
        emit(DataState.Processing)

        val schedule = api.getRasp2(selector)
        emit(DataState.Success(schedule))
        safeDataStoreUpdateData { configuration ->
            configuration.copy {
                domainData = domainData.copy {
                    weeklySchedule = WeeklyScheduleProto.newBuilder()
                        .setGroupName(schedule.groupName)
                        .clearDailySchedules()
                        .addAllDailySchedules(schedule.dailyShedules.map { day ->
                            DailyScheduleProto.newBuilder()
                                .clearScheduleItems()
                                .addAllScheduleItems(day.scheduleItems.map { studyClass ->
                                    LessonProto.newBuilder()
                                        .setNum(studyClass.num)
                                        .setOddData(studyClass.oddData)
                                        .setEvenData(studyClass.evenData)
                                        .build()
                                })
                                .build()
                        })
                        .build()
                }
            }
        }
    }

    fun selectorDataFlow(selector: String) = safeRequestFlow {
        emit(DataState.Processing)
        emit(DataState.Success(api.getSelectorRasp2(selector)))
    }

    fun pdfLinksFlow(pageURL: String) = safeRequestFlow {
        emit(DataState.Processing)
        emit(DataState.Success(api.getGroupedLinksFromPage(pageURL)))
    }

    suspend fun setUserPreferences(setter: (UserPreferences) -> UserPreferences) {
        safeDataStoreUpdateData { configuration ->
            configuration.copy {
                val newUserPreferences = setter(userPreferences.toDomain())
                userPreferences = UserPreferencesProto.newBuilder()
                    .setTheme(UIThemesProto.entries[newUserPreferences.theme.ordinal])
                    .setLongBreak(newUserPreferences.longBreak)
                    .setDynamicColors(newUserPreferences.dynamicColors)
                    .build()
            }
        }
    }
}