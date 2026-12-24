package com.vagus.connectx.data.model

import com.google.gson.annotations.SerializedName

data class AuthRequest(
    val name: String? = null,
    val email: String,
    val password: String
)

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null,
    val bio: String? = null,
    val createdAt: String? = null
)

data class UpdateProfileRequest(
    val name: String,
    val bio: String
)

data class AuthResponse(
    val success: Boolean,
    val message: String? = null,
    val token: String? = null,
    val user: User? = null
)
