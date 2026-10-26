package com.example.labapp.data.source

import android.content.Context
import androidx.core.net.toUri
import com.example.labapp.data.model.NewCarDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OwnerCarRemoteDataSource(
    private val context: Context,
    private val client: SupabaseClient
) {

    suspend fun uploadPhoto(path: String, uri: String): String = remoteCall {
        val bytes = withContext(Dispatchers.IO) {
            checkNotNull(context.contentResolver.openInputStream(uri.toUri())).use { it.readBytes() }
        }
        val bucket = client.storage.from(BUCKET)
        bucket.upload(path, bytes) {
            contentType = ContentType.Image.JPEG
        }
        bucket.publicUrl(path)
    }

    suspend fun insertCar(car: NewCarDto) = remoteCall {
        client.from(TABLE).insert(car)
    }

    private companion object {
        const val TABLE = "cars"
        const val BUCKET = "cars"
    }
}
