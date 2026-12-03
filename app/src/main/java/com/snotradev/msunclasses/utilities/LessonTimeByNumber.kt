package com.snotradev.msunclasses.utilities

import java.time.LocalTime

fun getLessonTimeByNumber(num: Int, longBreak: Boolean): ClosedRange<LocalTime>{
    val minutesToLessonStart = 100 * (num - 1) + if (num > 3 && longBreak) 60 else 0
    val lessonStartTime = LocalTime.of(9, 0).plusMinutes(minutesToLessonStart.toLong())
    val lessonEndTime = lessonStartTime.plusMinutes(90)
    return lessonStartTime..lessonEndTime
}