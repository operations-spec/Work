package com.pathways.android.model

import java.io.Serializable

data class LoginRequest(
    val identifier: String,
    val password: String
)

data class UserPayload(
    val id: String? = null,
    val email: String? = null,
    val username: String? = null
)

data class LoginResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val error: String? = null,
    val redirectTo: String? = null,
    val user: UserPayload? = null
)

data class Company(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    val address: String? = null,
    val gstin: String? = null
) : Serializable

data class SessionUpdateRequest(
    val selected_company: Company? = null,
    val company_id: String? = null,
    val company_name: String? = null,
    val company_email: String? = null
)

data class SimpleResponse(
    val success: Boolean? = null,
    val status: String? = null,
    val message: String? = null,
    val error: String? = null
)

data class ProfileResponse(
    val username: String? = null,
    val email: String? = null,
    val created_at: String? = null,
    val company_id: String? = null,
    val role: String? = null
)

data class LauncherItem(
    val title: String,
    val subtitle: String,
    val route: String
)
