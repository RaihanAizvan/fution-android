package com.example.fution.network.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TopicContentResponse(
    val topic: TopicDetail,
    val markdown: String,
    val html: String
)

@JsonClass(generateAdapter = true)
data class TopicDetail(
    val slug: String,
    val title: String,
    val isActive: Boolean
)
