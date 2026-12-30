package com.eventura.app.di

import com.eventura.app.data.remote.RagApiService
import com.eventura.app.data.repository.RagRepository
import com.eventura.app.network.RetrofitClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

/**
 * Qualifier for RAG Retrofit instance
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RagRetrofit

/**
 * Hilt module for RAG dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object RagModule {

    /**
     * Provide RAG-specific Retrofit instance
     * Reuses the existing OkHttpClient from NetworkModule
     *
     * The host is detected by RetrofitClient (10.0.2.2 on an emulator, the PC's
     * LAN IP on a physical device) so both services always target the same machine.
     */
    @Provides
    @Singleton
    @RagRetrofit
    fun provideRagRetrofit(
        okHttpClient: OkHttpClient // Reuse from NetworkModule
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(RetrofitClient.RAG_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Provide RAG API Service
     */
    @Provides
    @Singleton
    fun provideRagApiService(
        @RagRetrofit retrofit: Retrofit
    ): RagApiService {
        return retrofit.create(RagApiService::class.java)
    }

    /**
     * Provide RAG Repository
     */
    @Provides
    @Singleton
    fun provideRagRepository(
        apiService: RagApiService
    ): RagRepository {
        return RagRepository(apiService)
    }
}
