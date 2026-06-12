package com.nutrilens.project.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val displayName: String,
    val email: String,
    val password: String,
    val weight: Float,
    val height: Float,
    val age: Int,
    val preference: String,
    val meals: Int,
    val goal: String,
    val activityLevel: String
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class UserResponseDto(
    val id: Long,
    val displayName: String,
    val email: String,
    val avatarUrl: String? = null,
    val weight: Float? = null,
    val height: Float? = null,
    val age: Int? = null,
    val preference: String? = null,
    val meals: Int? = null,
    val goal: String? = null,
    val activityLevel: String? = null
)

@Serializable
data class UserUpdateRequest(
    val displayName: String,
    val avatarUrl: String? = null,
    val weight: Float,
    val height: Float,
    val age: Int,
    val preference: String,
    val meals: Int,
    val goal: String,
    val activityLevel: String
)

@Serializable
data class AvatarUploadResponse(
    val avatarUrl: String
)
