package com.snotradev.msunclasses.data

import com.snotradev.msunclasses.IsWeekOddProto
import com.snotradev.msunclasses.ScheduleClassProto
import com.snotradev.msunclasses.ScheduleDayProto
import com.snotradev.msunclasses.ScheduleWeekProto
import com.snotradev.msunclasses.SelectorProto

data class SelectorData(
    val selectorName: String,
    val optionNamesList: List<String>,
    val optionValuesList: List<String>
)

data class ClassWeek(
    val groupName: String,
    val days: List<ClassDay>
)
fun ScheduleWeekProto.toDomain(): ClassWeek {
    return ClassWeek(
        groupName = this.groupName,
        days = this.daysList.map { it.toDomain() }
    )
}

data class ClassDay(
    val dayName: String,
    val classes: List<StudyClass>
)
fun ScheduleDayProto.toDomain(): ClassDay {
    return ClassDay(
        dayName = this.dayName,
        classes = this.classesList.map { it.toDomain() }
    )
}

data class StudyClass(
    val num: Int,
    val oddData: String,
    val evenData: String,
    val time: String
)
fun ScheduleClassProto.toDomain(): StudyClass {
    return StudyClass(
        num = this.num,
        oddData = this.oddData,
        evenData = this.evenData,
        time = this.time
    )
}

data class Selector(
    val value: String,
    val type: SelectorType,
    val title: String = ""
){
    enum class SelectorType{ PDF, HTML }
}
fun SelectorProto.toDomain(): Selector {
    return Selector(
        value = this.value,
        type = Selector.SelectorType.entries[this.typeValue],
        title = this.title
    )
}

data class IsWeekOdd(
    val value: Boolean,
    val lastUpdated: Long
)
fun IsWeekOddProto.toDomain(): IsWeekOdd {
    return IsWeekOdd(
        value = this.value,
        lastUpdated = this.lastUpdated
    )
}

enum class UIThemes { SYSTEM, DARK, LIGHT }

data class Preferences(
    val theme: UIThemes = UIThemes.SYSTEM,
    val dynamicColors: Boolean = true,
    val longBreak: Boolean = true,
)