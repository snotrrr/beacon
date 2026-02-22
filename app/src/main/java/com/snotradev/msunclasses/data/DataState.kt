package com.snotradev.msunclasses.data

import kotlinx.coroutines.flow.MutableStateFlow

sealed interface DataState<T> {
    class Success<T>(val data: T): DataState<T>
    class Failure<T>(val e: Exception): DataState<T>
    class Processing<T>(): DataState<T>
    class Nothing<T>(): DataState<T>

    fun onSuccess(block: (T) -> Unit): DataState<T>{
        if (this is DataState.Success) block(data)
        return this
    }

    fun onFailure(block: (Exception) -> Unit): DataState<T>{
        if (this is DataState.Failure) block(e)
        return this
    }
}

fun <T> MutableDataStateFlow(dataState: DataState<T>): MutableStateFlow<DataState<T>>
    = MutableStateFlow(dataState)