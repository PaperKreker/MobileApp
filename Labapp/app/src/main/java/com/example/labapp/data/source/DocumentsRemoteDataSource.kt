package com.example.labapp.data.source

import android.content.Context
import android.net.Uri
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.net.toUri

class DocumentsRemoteDataSource(
    private val context: Context,
    private val client: SupabaseClient
) {

    suspend fun uploadPhoto(userId: String, name: String, uri: String): String = remoteCall {
        val bytes = withContext(Dispatchers.IO) {
            checkNotNull(context.contentResolver.openInputStream(uri.toUri())).use { it.readBytes() }
        }
        val path = "$userId/$name.jpg"
        client.storage.from(BUCKET).upload(path, bytes) {
            upsert = true
            contentType = ContentType.Image.JPEG
        }
        path
    }

    suspend fun downloadPhoto(path: String): ByteArray = remoteCall {
        client.storage.from(BUCKET).downloadAuthenticated(path)
    }

    private companion object {
        const val BUCKET = "documents"
    }
}
