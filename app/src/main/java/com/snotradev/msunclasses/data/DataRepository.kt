package com.snotradev.msunclasses.data

import android.util.Log
import com.snotradev.msunclasses.preferences.DataStoreManager
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.time.LocalTime

class DataRepository(val dataStoreManager: DataStoreManager) {
    private val api = MSUNApi(
        HttpClient(OkHttp) {
            install(HttpTimeout){
                requestTimeoutMillis = 30000L
            }
        }
    )

    private suspend fun <T> safeRequest(block: suspend () -> T): DataState<T>{
        return try {
            DataState.Success(block())
        }catch (e: Exception){
            Log.d("DEBUG", e.message.toString())
            DataState.Failure(e)
        }
    }

    suspend fun loadIsWeekOdd(): DataState<Boolean> {
        val cachedIsWeekOdd = dataStoreManager.isWeekOddFlow().first()

        val currentTime = System.currentTimeMillis()
        val currentWeek = currentTime / (1000 * 60 * 60 * 24 * 7)
        val lastUpdateWeek = cachedIsWeekOdd.lastUpdated / (1000 * 60 * 60 * 24 * 7)

        if (lastUpdateWeek >= currentWeek) return DataState.Success(cachedIsWeekOdd.value)

        val newIsWeekOdd = safeRequest { api.isWeekOdd() }
        if (newIsWeekOdd is DataState.Success)
            dataStoreManager.saveIsWeekOdd(IsWeekOdd(
                value = newIsWeekOdd.data,
                lastUpdated = currentTime
            ))
        return newIsWeekOdd
    }

    suspend fun loadClasses(SPO: Boolean = false, selector: String): DataState<ClassWeek>{
        //TODO добавить СПО
        return safeRequest {
            //if (!SPO)
                api.getRasp2(selector) //TODO кеширование
        }
    }

    suspend fun loadCurrentClass(classesDataState: DataState.Success<ClassWeek>, longBreak: Boolean): StudyClass?{
        val classes = classesDataState.data

        val now = LocalDateTime.now()

        if (now.dayOfWeek.value > classes.days.size) return null

        classes.days[now.dayOfWeek.value - 1].classes.forEach { studyClass ->
            val totalMinutes =
                90 * studyClass.num + 10 * (studyClass.num - 1) + if (studyClass.num > 3 && longBreak) 60 else 0
            val classEndsTime = LocalTime.of(9, 0).plusMinutes(totalMinutes.toLong())

            if (now.toLocalTime().isBefore(classEndsTime))
                return studyClass
        }

        return null
    }

    suspend fun loadGroupSelectorData(SPO: Boolean = false, selector: String = ""): DataState<SelectorData>{
        //TODO добавить СПО
        return safeRequest {
            //if (!SPO)
                api.getSelectorRasp2(selector)
        }
    }

    suspend fun loadEduCadetLinks(): DataState<Map<String, String>> {
        return safeRequest {
            api.getEduCadetLinks()
        }
    }

    suspend fun loadTitledLinksFromPage(pageURL: String): DataState<Map<String, Map<String, String>>> {
        return safeRequest {
            api.getTitledLinksFromPage(pageURL)
        }
    }
}