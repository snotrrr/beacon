package com.snotradev.msunclasses.data.models

data class SelectorData(
    val selectorName: String,
    val options: List<SelectorOption>
)

data class SelectorOption(
    val name: String,
    val value: String,
)