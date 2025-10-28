package com.example.homepage

data class User(
    val firstName: String,
    val lastName: String,
    val userId: String,
    val email: String,
    val phone: String,
    val password: String,
    val securityQuestion: String,
    val securityAnswer: String,
    val zipCode: String = "",
    val dlExpirationDate: String = ""
)