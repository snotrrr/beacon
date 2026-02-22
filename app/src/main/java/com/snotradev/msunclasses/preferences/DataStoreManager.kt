package com.snotradev.msunclasses.preferences

import android.content.Context
import com.snotradev.msunclasses.IsWeekOddProto
import com.snotradev.msunclasses.ScheduleClassProto
import com.snotradev.msunclasses.ScheduleDayProto
import com.snotradev.msunclasses.ScheduleWeekProto
import com.snotradev.msunclasses.SelectorProto
import com.snotradev.msunclasses.SelectorTypeProto
import com.snotradev.msunclasses.Themes
import com.snotradev.msunclasses.copy
import com.snotradev.msunclasses.data.ClassWeek
import com.snotradev.msunclasses.data.IsWeekOdd
import com.snotradev.msunclasses.data.Selector
import com.snotradev.msunclasses.data.UIThemes
import com.snotradev.msunclasses.data.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreManager(private val appContext: Context) {

    fun isWeekOddFlow(): Flow<IsWeekOdd> = appContext.dataStore.data.map { settings ->
        settings.isWeekOdd.toDomain()
    }
    suspend fun saveIsWeekOdd(_value: IsWeekOdd) {
        appContext.dataStore.updateData { settings ->
            settings.copy {
                isWeekOdd = IsWeekOddProto.newBuilder()
                    .setValue(_value.value)
                    .setLastUpdated(_value.lastUpdated)
                    .build()
            }
        }
    }

    fun selectorFlow(): Flow<Selector> = appContext.dataStore.data.map { settings ->
        settings.selector.toDomain()
    }
    suspend fun saveSelector(_value: Selector) {
        appContext.dataStore.updateData { settings ->
            settings.copy {
                selector = SelectorProto.newBuilder()
                    .setValue(_value.value)
                    .setType(SelectorTypeProto.entries[_value.type.ordinal])
                    .setTitle(_value.title)
                    .build()
            }
        }
    }

    fun scheduleFlow(): Flow<ClassWeek> = appContext.dataStore.data.map { settings ->
        settings.schedule.toDomain()
    }
    suspend fun saveSchedule(_value: ClassWeek) {
        appContext.dataStore.updateData { settings ->
            settings.copy {
                schedule = ScheduleWeekProto.newBuilder()
                    .setGroupName(_value.groupName)
                    .clearDays()
                    .addAllDays(_value.days.map { day ->
                        ScheduleDayProto.newBuilder()
                            .setDayName(day.dayName)
                            .clearClasses()
                            .addAllClasses(day.classes.map { studyClass ->
                                ScheduleClassProto.newBuilder()
                                    .setNum(studyClass.num)
                                    .setOddData(studyClass.oddData)
                                    .setEvenData(studyClass.evenData)
                                    .setTime(studyClass.time)
                                    .build()
                            })
                            .build()
                    })
                    .build()
            }
        }
    }

    fun themesFlow(): Flow<UIThemes> = appContext.dataStore.data.map { settings ->
        UIThemes.entries[settings.themeValue]
    }
    suspend fun saveTheme(_value: UIThemes) {
        appContext.dataStore.updateData { settings ->
            settings.copy {
                theme = Themes.entries[_value.ordinal]
            }
        }
    }

    fun dynamicColorFlow(): Flow<Boolean> = appContext.dataStore.data.map { settings ->
        settings.dynamicColor
    }
    suspend fun saveDynamicColor(_value: Boolean) {
        appContext.dataStore.updateData { settings ->
            settings.copy {
                dynamicColor = _value
            }
        }
    }

    fun longBreakFlow(): Flow<Boolean> = appContext.dataStore.data.map { settings ->
        settings.longBreak
    }
    suspend fun saveLongBreak(_value: Boolean) {
        appContext.dataStore.updateData { settings ->
            settings.copy {
                longBreak = _value
            }
        }
    }
}