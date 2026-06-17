package com.pathways.android.network

import com.pathways.android.model.Company
import com.pathways.android.model.LoginRequest
import com.pathways.android.model.LoginResponse
import com.pathways.android.model.ProfileResponse
import com.pathways.android.model.SessionUpdateRequest
import com.pathways.android.model.SimpleResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/auth/logout")
    suspend fun logout(): Response<SimpleResponse>

    @GET("api/profile/account")
    suspend fun getProfile(): Response<ProfileResponse>

    @GET("api/companies")
    suspend fun getCompanies(): Response<List<Company>>

    @POST("api/session/update")
    suspend fun updateSession(@Body request: SessionUpdateRequest): Response<SimpleResponse>
}
