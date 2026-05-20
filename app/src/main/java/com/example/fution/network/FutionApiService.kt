package com.example.fution.network

import com.example.fution.network.models.Subject
import retrofit2.http.GET

interface FutionApiService {
    @GET("admin/subjects")
    suspend fun getSubjects(): List<Subject>
}
