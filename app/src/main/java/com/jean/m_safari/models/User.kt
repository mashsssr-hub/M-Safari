package com.jean.m_safari.models

data class User(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val phone: String = "",
    val dob: String = "",
    val uid: String = "",
    val role: String = "user",
    val status: String = "active"
)
