package com.example.fution.network

import com.example.fution.network.models.Subject
import retrofit2.http.GET
import retrofit2.http.Path

interface FutionApiService {
    @GET("subjects")
    suspend fun getSubjects(): List<Subject>

    @GET("subjects/{slug}/topics")
    suspend fun getSubjectTopics(@Path("slug") slug: String): com.example.fution.network.models.SubjectWithTopics
}
