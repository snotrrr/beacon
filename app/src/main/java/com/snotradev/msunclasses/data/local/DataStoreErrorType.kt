package com.snotradev.msunclasses.data.local

sealed interface DataStoreErrorType{
    object ReadError: DataStoreErrorType
    object WriteError: DataStoreErrorType
}