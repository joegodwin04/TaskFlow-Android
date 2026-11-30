package com.joegodwin.taskflow.core.common

/**
 * A generic wrapper for results that can succeed, fail, or be in a loading state.
 * Used as the return type for all repository and use-case operations so that
 * error handling is explicit and consistent across every feature.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}
