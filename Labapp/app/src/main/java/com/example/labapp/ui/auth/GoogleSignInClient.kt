package com.example.labapp.ui.auth

import android.app.Activity
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.labapp.BuildConfig
import com.example.labapp.domain.model.RemoteError
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.security.MessageDigest
import java.util.UUID

class GoogleSignInClient(private val activity: Activity) {

    private val credentialManager = CredentialManager.create(activity)

    suspend fun requestIdToken(): GoogleSignInResult {
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) {
            return GoogleSignInResult.Failure(RemoteError.GOOGLE_NOT_CONFIGURED)
        }

        val rawNonce = UUID.randomUUID().toString()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(
                GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    .setNonce(rawNonce.sha256())
                    .build()
            )
            .build()

        return try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                GoogleSignInResult.Success(idToken, rawNonce)
            } else {
                GoogleSignInResult.Failure(RemoteError.GOOGLE_SIGN_IN_FAILED)
            }
        } catch (e: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (e: NoCredentialException) {
            GoogleSignInResult.Failure(RemoteError.NO_GOOGLE_ACCOUNT)
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Google sign in failed", e)
            GoogleSignInResult.Failure(RemoteError.GOOGLE_SIGN_IN_FAILED)
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Google ID token parsing failed", e)
            GoogleSignInResult.Failure(RemoteError.GOOGLE_SIGN_IN_FAILED)
        }
    }

    private fun String.sha256(): String =
        MessageDigest.getInstance("SHA-256").digest(toByteArray()).joinToString("") { "%02x".format(it) }

    private companion object {
        const val TAG = "GoogleSignInClient"
    }
}
