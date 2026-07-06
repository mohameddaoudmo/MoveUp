package com.moveup.semicolonltd.di

import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.data.remote.api.ApiService
import io.ktor.client.HttpClient
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

val LanguagePlugin = createClientPlugin("LanguagePlugin", ::LanguagePluginConfig) {
    val userPreferencesManager = pluginConfig.userPreferencesManager
    onRequest { request, _ ->
        val lang = userPreferencesManager?.language?.first() ?: "en"
        request.headers.append("lang", lang)
    }
}

class LanguagePluginConfig {
    var userPreferencesManager: UserPreferencesManager? = null
}

@Module
class NetworkModule {

    @Single
    fun provideHttpClient(userPreferencesManager: UserPreferencesManager): HttpClient {
        return HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    prettyPrint = true
                })
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        println("Ktor: $message")
                    }
                }
                level = LogLevel.ALL
            }
            install(LanguagePlugin) {
                this.userPreferencesManager = userPreferencesManager
            }
            defaultRequest {
                url("http://move-up.gostcode.com/public/api/")
                header("Accept", "application/json")
            }
        }
    }

    @Single
    fun provideApiService(httpClient: HttpClient): ApiService {
        return ApiService(httpClient)
    }
}
