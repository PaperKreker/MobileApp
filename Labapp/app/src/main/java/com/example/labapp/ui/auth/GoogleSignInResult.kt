package com.example.labapp.ui.auth

import com.example.labapp.domain.model.RemoteError

sealed interface GoogleSignInResult {
    data class Success(val idToken: String, val rawNonce: String) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data class Failure(val error: RemoteError) : GoogleSignInResult
}
