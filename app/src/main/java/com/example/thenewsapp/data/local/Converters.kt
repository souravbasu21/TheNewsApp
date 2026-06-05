package com.example.thenewsapp.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromSource(source: SourceEntity?): String? {
        return source?.let(gson::toJson)
    }

    @TypeConverter
    fun toSource(sourceJson: String?): SourceEntity? {
        return sourceJson?.let { gson.fromJson(it, SourceEntity::class.java) }
    }
}
