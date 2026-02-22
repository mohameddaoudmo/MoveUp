package com.moveup.semicolonltd.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.util.Locale
import javax.inject.Inject

class LanguageInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        val language = if (Locale.getDefault().language == "ar") "ar" else "en"
        
        val newRequest = originalRequest.newBuilder()
            .header("lang", language)
            .build()
            
        return chain.proceed(newRequest)
    }
}
