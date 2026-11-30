package com.joegodwin.taskflow.core.common

import android.content.Context
import androidx.annotation.StringRes

/**
 * Abstraction over string values that can come from either a hardcoded string
 * or an Android string resource.
 *
 * ViewModels must never hold a Context, so they produce UiText values which
 * the Composable layer resolves at render time using [asString].
 */
sealed class UiText {
    data class DynamicString(val value: String) : UiText()
    data class StringResource(@StringRes val resId: Int, val args: Array<Any> = emptyArray()) : UiText()

    fun asString(context: Context): String = when (this) {
        is DynamicString -> value
        is StringResource -> context.getString(resId, *args)
    }
}
