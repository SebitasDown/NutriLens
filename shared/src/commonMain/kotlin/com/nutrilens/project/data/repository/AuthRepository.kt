package com.nutrilens.project.data.repository

import com.nutrilens.project.data.api.AuthApi
import com.nutrilens.project.data.model.AuthResponse

class AuthRepository {

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return AuthApi.login(email, password)
    }

    suspend fun register(
        displayName: String,
        email: String,
        password: String,
        weight: Float,
        height: Float,
        age: Int,
        preference: String,
        meals: Int,
        goal: String,
        activityLevel: String
    ): Result<AuthResponse> {
        return AuthApi.register(
            displayName = displayName,
            email = email,
            password = password,
            weight = weight,
            height = height,
            age = age,
            preference = preference,
            meals = meals,
            goal = goal,
            activityLevel = activityLevel
        )
    }
}
