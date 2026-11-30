package com.nisrulz.example.spacexapi.storage.roomdb

import androidx.room.TypeConverter
import com.nisrulz.example.spacexapi.domain.model.LaunchExtraData
import com.nisrulz.example.spacexapi.domain.model.LaunchExtraDataCodec

class LaunchExtraDataTypeConverter {
    @TypeConverter
    fun decode(value: String?): LaunchExtraData = LaunchExtraDataCodec.decode(value)

    @TypeConverter
    fun encode(value: LaunchExtraData): String? = LaunchExtraDataCodec.encode(value)
}
