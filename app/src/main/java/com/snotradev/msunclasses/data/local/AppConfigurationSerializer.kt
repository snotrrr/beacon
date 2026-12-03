package com.snotradev.msunclasses.data.local

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.InvalidProtocolBufferException
import com.snotradev.msunclasses.AppConfigurationProto
import java.io.InputStream
import java.io.OutputStream

object AppConfigurationSerializer : Serializer<AppConfigurationProto> {
    override val defaultValue: AppConfigurationProto = AppConfigurationProto.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): AppConfigurationProto {
        try {
            return AppConfigurationProto.parseFrom(input)
        } catch (e: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot read proto", e)
        }
    }

    override suspend fun writeTo(t: AppConfigurationProto, output: OutputStream) {
        return t.writeTo(output)
    }
}