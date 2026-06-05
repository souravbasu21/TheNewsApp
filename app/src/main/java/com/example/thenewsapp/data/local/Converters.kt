package com.example.thenewsapp.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromSource(source: SourceEntity?): String? {
        return source?.let(gson::toJson)
    }

    @TypeConverter
    fun toSource(sourceJson: String?): SourceEntity? {
        if (sourceJson.isNullOrBlank()) return null

        return try {
            gson.fromJson(sourceJson, SourceEntity::class.java)
        } catch (exception: JsonSyntaxException) {
            SourceEntity(id = null, name = sourceJson)
        }
    }
}
