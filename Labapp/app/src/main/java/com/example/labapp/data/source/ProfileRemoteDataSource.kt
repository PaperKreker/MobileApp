package com.example.labapp.data.source

import com.example.labapp.data.model.ProfileDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from

class ProfileRemoteDataSource(private val client: SupabaseClient) {

    suspend fun insertProfile(profile: ProfileDto) = remoteCall {
        client.from(TABLE).insert(profile)
    }

    suspend fun getProfile(userId: String): ProfileDto? = remoteCall {
        client.from(TABLE)
            .select { filter { eq(COLUMN_ID, userId) } }
            .decodeSingleOrNull<ProfileDto>()
    }

    suspend fun updateAvatarPath(userId: String, path: String) = remoteCall {
        client.from(TABLE).update({ set("avatar_path", path) }) {
            filter { eq(COLUMN_ID, userId) }
        }
    }

    private companion object {
        const val TABLE = "profiles"
        const val COLUMN_ID = "id"
    }
}
