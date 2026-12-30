package com.eventura.app.di

import com.eventura.app.BuildConfig
import com.eventura.app.network.*
import com.eventura.app.utils.TokenManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import com.eventura.app.data.network.OrganizerStatsApiService
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import com.eventura.app.network.SubscriptionApiService
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    @Provides
    @Singleton
    fun provideSubscriptionApiService(retrofit: Retrofit): SubscriptionApiService {
        return retrofit.create(SubscriptionApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(tokenManager: TokenManager): AuthInterceptor {
        return AuthInterceptor(tokenManager)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides

    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("${RetrofitClient.BASE_URL}api/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // ==================== EXISTING SERVICES (KEEP THESE) ====================

    @Provides
    @Singleton
    fun provideAuthService(retrofit: Retrofit): AuthService {
        return retrofit.create(AuthService::class.java)
    }

    @Provides
    @Singleton
    fun provideClientApiService(retrofit: Retrofit): ClientApiService {
        return retrofit.create(ClientApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideBookingApi(retrofit: Retrofit): BookingApi {
        return retrofit.create(BookingApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOrganizerStatsApiService(retrofit: Retrofit): OrganizerStatsApiService {
        return retrofit.create(OrganizerStatsApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideOrganizerApiService(retrofit: Retrofit): OrganizerApiService {
        return retrofit.create(OrganizerApiService::class.java)
    }

    // ==================== NEW APPROVAL WORKFLOW SERVICES ====================

    @Provides
    @Singleton
    fun provideBookingApprovalApiService(retrofit: Retrofit): BookingApprovalApiService {
        return retrofit.create(BookingApprovalApiService::class.java)
    }

    // Note: NotificationApiService_OLD is a plain Kotlin `object`, not a Retrofit
    // interface, so it can never be created through retrofit.create() — that
    // provider would throw the moment anything injected it. Callers use the
    // object directly instead, so it is gone; this slot now provides the
    // admin's catalog client.

    @Provides
    @Singleton
    fun provideAdminApiService(retrofit: Retrofit): AdminApiService {
        return retrofit.create(AdminApiService::class.java)
    }

    @Provides
    @Singleton
    fun providePackageBookingApi(retrofit: Retrofit): PackageBookingApi {
        return retrofit.create(PackageBookingApi::class.java)
    }

    @Provides
    @Singleton
    fun provideReviewApi(retrofit: Retrofit): ReviewApi {
        return retrofit.create(ReviewApi::class.java)
    }
}