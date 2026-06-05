package com.example.thenewsapp.data.remote.dto

import com.example.thenewsapp.domain.model.Source

data class SourceDto(
    val id: String?,
    val name: String?
) {
    fun toDomain(): Source {
        return Source(id = id, name = name)
    }
}
