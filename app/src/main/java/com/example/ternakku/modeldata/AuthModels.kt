package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class UserData(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)

@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: UserData? = null
)

@Serializable
data class RegisterResponse(
    val message: String = "",
    val data: UserData? = null
)

@Serializable
data class ValidationErrorItem(
    val msg: String = "",
    val path: String = ""
)

@Serializable
data class ApiErrorResponse(
    val success: Boolean = false,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)
