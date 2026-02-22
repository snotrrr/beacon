package com.snotradev.msunclasses.preferences

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.InvalidProtocolBufferException
import com.snotradev.msunclasses.Configuration
import java.io.InputStream
import java.io.OutputStream

object ConfigurationSerializer : Serializer<Configuration> {
    override val defaultValue: Configuration = Configuration.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): Configuration {
        try {
            return Configuration.parseFrom(input)
        } catch (e: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot read proto", e)
        }
    }

    override suspend fun writeTo(t: Configuration, output: OutputStream) {
        return t.writeTo(output)
    }
}