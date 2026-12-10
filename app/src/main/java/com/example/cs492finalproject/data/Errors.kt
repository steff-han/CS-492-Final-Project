package com.example.cs492finalproject.data

import io.github.jan.supabase.auth.exception.AuthRestException
import kotlinx.coroutines.CancellationException

fun Throwable.userMessage(fallback: String): String {
    if (this is CancellationException) throw this
    return (this as? AuthRestException)?.errorDescription?.takeIf { it.isNotBlank() } ?: fallback
}

suspend inline fun <T> attempt(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
