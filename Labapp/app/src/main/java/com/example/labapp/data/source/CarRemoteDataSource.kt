package com.example.labapp.data.source

import com.example.labapp.data.model.CarDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from

class CarRemoteDataSource(private val client: SupabaseClient) {

    suspend fun getCars(): List<CarDto> = remoteCall {
        client.from(TABLE).select().decodeList<CarDto>()
    }

    suspend fun getCar(id: Long): CarDto = remoteCall {
        client.from(TABLE).select { filter { eq("id", id) } }.decodeSingle<CarDto>()
    }

    suspend fun searchCars(query: String): List<CarDto> = remoteCall {
        client.from(TABLE).select {
            filter {
                or {
                    ilike("brand", "%$query%")
                    ilike("model", "%$query%")
                }
            }
        }.decodeList<CarDto>()
    }

    private companion object {
        const val TABLE = "cars"
    }
}
