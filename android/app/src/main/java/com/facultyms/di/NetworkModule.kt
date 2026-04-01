package com.facultyms.di

import com.facultyms.data.remote.ApiService
import com.facultyms.data.remote.RetryInterceptor
import com.facultyms.data.repository.AuthRepository
import com.facultyms.data.repository.SessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
  @Provides
  @Singleton
  fun provideOkHttp(sessionManager: SessionManager, authRepository: AuthRepository): OkHttpClient {
    val authInterceptor = Interceptor { chain ->
      val expired = runBlocking { sessionManager.isSessionExpired() }
      if (expired) runBlocking { sessionManager.clear() }
      val token = runBlocking { sessionManager.tokenFlow.first() }
      val request = chain.request().newBuilder().apply {
        if (!token.isNullOrBlank()) addHeader("Authorization", "Bearer $token")
      }.build()
      val response = chain.proceed(request)
      if (response.code != 401) runBlocking { sessionManager.touchSession() }
      response
    }

    return OkHttpClient.Builder()
      .addInterceptor(authInterceptor)
      .addInterceptor(RetryInterceptor(maxRetries = 2))
      .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
      .authenticator { _, response ->
        if (responseCount(response) >= 2) return@authenticator null
        val refreshed = runBlocking { authRepository.refreshSession() }
        if (!refreshed) return@authenticator null
        val newToken = runBlocking { sessionManager.tokenFlow.first() }
        response.request.newBuilder().apply {
          header("Authorization", "Bearer $newToken")
        }.build()
      }
      .build()
  }

  private fun responseCount(response: okhttp3.Response): Int {
    var res: okhttp3.Response? = response
    var count = 1
    while (res?.priorResponse != null) {
      count++
      res = res.priorResponse
    }
    return count
  }

  @Provides
  @Singleton
  fun provideRetrofit(client: OkHttpClient): Retrofit =
    Retrofit.Builder()
      .baseUrl("https://facultyms-be-3.onrender.com/")
      .client(client)
      .addConverterFactory(GsonConverterFactory.create())
      .build()

  @Provides
  @Singleton
  fun provideApi(retrofit: Retrofit): ApiService = retrofit.create(ApiService::class.java)
}
