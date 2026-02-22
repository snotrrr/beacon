package com.snotradev.msunclasses.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStore
import com.snotradev.msunclasses.Configuration

val Context.dataStore: DataStore<Configuration> by dataStore(
    fileName = "preferences.proto",
    serializer = ConfigurationSerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { Configuration.getDefaultInstance() }
)