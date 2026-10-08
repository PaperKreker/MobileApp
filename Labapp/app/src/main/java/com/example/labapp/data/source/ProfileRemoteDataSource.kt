package com.example.labapp.data.source

import com.example.labapp.data.model.ProfileDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from

class ProfileRemoteDataSource(private val client: SupabaseClient) {

    suspend fun insertProfile(profile: ProfileDto) = remoteCall {
        client.from(TABLE).insert(profile)
    }

    private companion object {
        const val TABLE = "profiles"
    }
}
