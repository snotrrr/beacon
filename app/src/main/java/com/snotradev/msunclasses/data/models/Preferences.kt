package com.snotradev.msunclasses.data.models

enum class UIThemes { SYSTEM, DARK, LIGHT }

data class UserPreferences(
    val theme: UIThemes,
    val dynamicColors: Boolean,
    val longBreak: Boolean,
    val cachedPdfScheduleUri: String,
    val cachedPdfExamUri: String
)