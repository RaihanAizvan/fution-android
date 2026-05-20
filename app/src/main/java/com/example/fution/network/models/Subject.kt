package com.example.fution.network.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Subject(
    val id: String,
    val slug: String,
    val title: String,
    val description: String?,
    val orderIndex: Int,
    val isActive: Boolean
)
