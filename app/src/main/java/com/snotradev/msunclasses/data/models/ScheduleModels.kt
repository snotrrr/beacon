package com.snotradev.msunclasses.data.models


data class WeeklySchedule(
    val groupName: String,
    val dailyShedules: List<DailySchedule>
)

data class DailySchedule(
    val scheduleItems: List<Lesson>
)

data class Lesson(
    val num: Int,
    val oddData: String,
    val evenData: String
)