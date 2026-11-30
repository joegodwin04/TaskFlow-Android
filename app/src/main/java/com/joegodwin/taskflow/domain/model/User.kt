package com.joegodwin.taskflow.domain.model

/**
 * Core domain representation of an authenticated user.
 * Pure Kotlin — no Android or serialisation dependencies.
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null,
    val createdAt: Long = 0L
)
