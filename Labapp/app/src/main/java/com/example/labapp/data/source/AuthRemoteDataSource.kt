package com.example.labapp.data.source

import com.example.labapp.domain.model.RemoteError
import com.example.labapp.domain.model.RemoteException
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

class AuthRemoteDataSource(client: SupabaseClient) {

    private val auth = client.auth

    suspend fun signIn(email: String, password: String) = remoteCall {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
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
}
