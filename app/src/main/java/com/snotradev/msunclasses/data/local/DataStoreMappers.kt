package com.snotradev.msunclasses.data.local

import com.snotradev.msunclasses.AppConfigurationProto
import com.snotradev.msunclasses.DailyScheduleProto
import com.snotradev.msunclasses.DomainDataProto
import com.snotradev.msunclasses.IsWeekOddProto
import com.snotradev.msunclasses.LessonProto
import com.snotradev.msunclasses.UserPreferencesProto
import com.snotradev.msunclasses.WeeklyScheduleProto
import com.snotradev.msunclasses.data.models.AppConfiguration
import com.snotradev.msunclasses.data.models.IsWeekOdd
import com.snotradev.msunclasses.data.models.UIThemes
import com.snotradev.msunclasses.data.models.UserPreferences
import com.snotradev.msunclasses.data.models.DailySchedule
import com.snotradev.msunclasses.data.models.DomainData
import com.snotradev.msunclasses.data.models.Lesson
import com.snotradev.msunclasses.data.models.WeeklySchedule

fun AppConfigurationProto.toDomain() = AppConfiguration(
        domainData = domainData.toDomain(),
        userPreferences = userPreferences.toDomain()
)

fun DomainDataProto.toDomain() = DomainData(
    weeklySchedule = weeklySchedule.toDomain(),
    isWeekOdd = isWeekOdd.toDomain()
)

fun IsWeekOddProto.toDomain() = IsWeekOdd(
        value = this.value,
        lastUpdated = this.lastUpdated
)

fun UserPreferencesProto.toDomain() = UserPreferences(
        theme = UIThemes.entries[this.themeValue],
        dynamicColors = this.dynamicColors,
        longBreak = this.longBreak,
        cachedPdfScheduleUri = this.cachedPdfScheduleUri,
        cachedPdfExamUri = this.cachedPdfExamUri
)

fun WeeklyScheduleProto.toDomain() = WeeklySchedule(
        groupName = this.groupName,
        dailyShedules = this.dailySchedulesList.map { it.toDomain() }
)

fun LessonProto.toDomain() = Lesson(
        num = this.num,
        oddData = this.oddData,
        evenData = this.evenData
)

fun DailyScheduleProto.toDomain() = DailySchedule(
        scheduleItems = this.scheduleItemsList.map { it.toDomain() }
)