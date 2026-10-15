package com.example.labapp.data.source

import com.example.labapp.domain.model.AuthUser
import com.example.labapp.domain.model.RemoteError
import com.example.labapp.domain.model.RemoteException
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.time.Instant
import java.time.ZoneId

class AuthRemoteDataSource(client: SupabaseClient) {

    private val auth = client.auth

    suspend fun signIn(email: String, password: String) = remoteCall {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signInWithGoogle(idToken: String, rawNonce: String) = remoteCall {
        auth.signInWith(IDToken) {
            this.idToken = idToken
            provider = Google
            nonce = rawNonce
        }
    }

    suspend fun signUp(email: String, password: String): String = remoteCall {
        auth.currentUserOrNull()?.takeIf { it.email == email }?.let { return@remoteCall it.id }

        auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        auth.currentUserOrNull()?.id ?: throw RemoteException(RemoteError.EMAIL_CONFIRMATION_REQUIRED)
    }

    suspend fun isSignedIn(): Boolean {
        auth.awaitInitialization()
        return auth.currentSessionOrNull() != null
    }

    fun currentUser(): AuthUser? = auth.currentUserOrNull()?.let { user ->
        AuthUser(
            id = user.id,
            email = user.email.orEmpty(),
            name = user.userMetadata?.get(METADATA_FULL_NAME)?.jsonPrimitive?.contentOrNull,
            joinedAt = user.createdAt?.let { createdAt ->
                Instant.ofEpochMilli(createdAt.toEpochMilliseconds()).atZone(ZoneId.systemDefault()).toLocalDate()
            },
            googleEmail = user.identities
                ?.firstOrNull { it.provider == PROVIDER_GOOGLE }
                ?.identityData?.get(METADATA_EMAIL)?.jsonPrimitive?.contentOrNull
        )
    }

    suspend fun signOut() = remoteCall {
        auth.signOut()
    }

    private companion object {
        const val METADATA_FULL_NAME = "full_name"
        const val METADATA_EMAIL = "email"
        const val PROVIDER_GOOGLE = "google"
    }
}
