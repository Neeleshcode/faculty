package com.facultyms.data.remote

import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response

class RetryInterceptor(private val maxRetries: Int = 2) : Interceptor {
  override fun intercept(chain: Interceptor.Chain): Response {
    var lastException: IOException? = null
    repeat(maxRetries + 1) { attempt ->
      try {
        return chain.proceed(chain.request())
      } catch (e: IOException) {
        lastException = e
        if (attempt == maxRetries) throw e
      }
    }
    throw lastException ?: IOException("Network call failed")
  }
}
