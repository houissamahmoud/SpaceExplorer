package com.example.spaceexplorer.di

import com.example.spaceexplorer.BuildConfig
import com.example.spaceexplorer.common.Constants
import com.example.spaceexplorer.data.remote.NasaApiService
import com.example.spaceexplorer.data.repository.NasaRepositoryImpl
import com.example.spaceexplorer.domain.repository.NasaRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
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
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideNasaApiService(okHttpClient: OkHttpClient, gson: Gson): NasaApiService {
        return Retrofit.Builder()
            .baseUrl(Constants.NASA_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(NasaApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideNasaRepository(apiService: NasaApiService): NasaRepository {
        return NasaRepositoryImpl(apiService)
    }
}
