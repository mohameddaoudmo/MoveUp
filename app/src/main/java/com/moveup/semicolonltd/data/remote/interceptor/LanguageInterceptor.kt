package com.moveup.semicolonltd.data.remote.interceptor

import com.moveup.semicolonltd.data.local.UserPreferencesManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class LanguageInterceptor @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Read the saved language from DataStore (blocking since OkHttp is not coroutine-based)
        val language = runBlocking {
            userPreferencesManager.language.first()
        }

        val newRequest = originalRequest.newBuilder()
            .header("lang", language)
            .build()

        return chain.proceed(newRequest)
    }
}
