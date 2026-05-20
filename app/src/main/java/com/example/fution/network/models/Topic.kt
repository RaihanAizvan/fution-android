package com.example.fution.network.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Topic(
    val id: String,
    val slug: String,
    val title: String,
    val level: String,
    val orderIndex: Int
)

@JsonClass(generateAdapter = true)
data class SubjectWithTopics(
    val id: String,
    val slug: String,
    val title: String,
    val description: String?,
    val topics: List<Topic>
)
