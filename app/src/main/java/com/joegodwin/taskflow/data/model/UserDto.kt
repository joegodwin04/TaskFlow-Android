package com.joegodwin.taskflow.data.model

/**
 * Data Transfer Object for User as returned by the TaskFlow API.
 *
 * JSON serialisation annotations (Gson / Moshi / kotlinx.serialization) will be
 * added in the Network phase when Retrofit is introduced.
 *
 * The repository implementation is responsible for mapping UserDto → domain User.
 */
data class UserDto(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val avatar_url: String? = null,
    val created_at: Long = 0L
)
