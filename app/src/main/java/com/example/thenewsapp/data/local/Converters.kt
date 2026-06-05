package com.example.thenewsapp.data.local

import androidx.room.TypeConverter
import com.example.thenewsapp.domain.model.Source
import com.google.gson.Gson

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromSource(source: Source?): String? {
        return source?.let(gson::toJson)
    }

    @TypeConverter
    fun toSource(sourceJson: String?): Source? {
        return sourceJson?.let { gson.fromJson(it, Source::class.java) }
    }
}
