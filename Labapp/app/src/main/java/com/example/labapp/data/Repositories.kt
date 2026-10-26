package com.example.labapp.data

import android.content.Context
import com.example.labapp.data.local.AppDatabase
import com.example.labapp.data.repository.AuthRepositoryImpl
import com.example.labapp.data.repository.BookingRepositoryImpl
import com.example.labapp.data.repository.FavoritesRepositoryImpl
import com.example.labapp.data.repository.OwnerCarRepositoryImpl
import com.example.labapp.data.repository.CarRepositoryImpl
import com.example.labapp.data.repository.UserRepositoryImpl
import com.example.labapp.data.source.AuthRemoteDataSource
import com.example.labapp.data.source.CarRemoteDataSource
import com.example.labapp.data.source.DocumentsRemoteDataSource
import com.example.labapp.data.source.OwnerCarRemoteDataSource
import com.example.labapp.data.source.ProfileRemoteDataSource
import com.example.labapp.data.source.SupabaseClientProvider

object Repositories {

    private val supabase get() = SupabaseClientProvider.client

    fun auth() = AuthRepositoryImpl(AuthRemoteDataSource(supabase))

    fun user(context: Context) = UserRepositoryImpl(
        ProfileRemoteDataSource(supabase),
        DocumentsRemoteDataSource(context, supabase)
    )

    fun cars() = CarRepositoryImpl(CarRemoteDataSource(supabase))

    fun ownerCars(context: Context) = OwnerCarRepositoryImpl(OwnerCarRemoteDataSource(context, supabase))

    fun favorites(context: Context) = FavoritesRepositoryImpl(AppDatabase.getInstance(context).favoriteDao())

    fun bookings(context: Context) = BookingRepositoryImpl(AppDatabase.getInstance(context).bookingDao())
}
