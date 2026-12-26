package com.example.studentfood.feature.auth.common

import android.content.Context
import android.content.ContextWrapper
import androidx.fragment.app.FragmentActivity

/**
 * Unwraps a [Context] to the enclosing [FragmentActivity] (needed for BiometricPrompt & GoogleSignIn).
 */
tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}
