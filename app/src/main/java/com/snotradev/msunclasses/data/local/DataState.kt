package com.snotradev.msunclasses.data.local

import com.snotradev.msunclasses.data.local.DataState

sealed interface DataState<out T> {
    data class Success<out T>(val data: T): DataState<T>
    data class Failure(val e: Exception): DataState<Nothing>
    data object Processing: DataState<Nothing>
    data object Empty: DataState<Nothing>
}

fun <T, R> DataState<T>.mapSuccess(transform: (T) -> R): DataState<R> {
    return when (this){
        is DataState.Success -> DataState.Success(transform(this.data))
        is DataState.Failure -> this
        is DataState.Processing -> this
        is DataState.Empty -> this
    }
}