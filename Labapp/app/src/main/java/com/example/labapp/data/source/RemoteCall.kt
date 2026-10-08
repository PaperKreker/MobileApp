package com.example.labapp.data.source

import android.util.Log
import com.example.labapp.domain.model.RemoteError
import com.example.labapp.domain.model.RemoteException
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.exception.AuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import java.io.IOException

private const val TAG = "RemoteCall"

internal suspend fun <T> remoteCall(block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: RemoteException) {
    throw e
} catch (e: Exception) {
    Log.e(TAG, "Supabase request failed", e)
    throw RemoteException(e.toRemoteError(), e)
}

private fun Exception.toRemoteError(): RemoteError = when (this) {
    is AuthWeakPasswordException -> RemoteError.WEAK_PASSWORD
    is AuthRestException -> when (errorCode) {
        AuthErrorCode.InvalidCredentials -> RemoteError.INVALID_CREDENTIALS
        AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists -> RemoteError.USER_ALREADY_EXISTS
        AuthErrorCode.WeakPassword -> RemoteError.WEAK_PASSWORD
        AuthErrorCode.EmailNotConfirmed -> RemoteError.EMAIL_CONFIRMATION_REQUIRED
        else -> RemoteError.UNKNOWN
    }
    is IOException -> RemoteError.NETWORK
    else -> RemoteError.UNKNOWN
}
