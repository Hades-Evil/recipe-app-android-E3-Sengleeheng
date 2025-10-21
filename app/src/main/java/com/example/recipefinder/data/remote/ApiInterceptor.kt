package com.example.recipefinder.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class ApiInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val requestWithHeaders = originalRequest.newBuilder()
            .header("X-DB-NAME", "d443dd4e-ac1d-4d5e-9885-cf05682f0ab9")
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .build()


        return chain.proceed(requestWithHeaders)
    }
}
