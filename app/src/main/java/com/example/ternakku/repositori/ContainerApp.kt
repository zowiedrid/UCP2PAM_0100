package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.network.AuthInterceptor
import com.example.ternakku.network.ServiceApiTernak
import com.example.ternakku.network.TokenManager
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

class DefaultContainerApp(private val context: Context) : ContainerApp {

    private val baseUrl = "http://10.0.2.2:3000/api/v1/"

    val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    private val authInterceptor: AuthInterceptor by lazy {
        AuthInterceptor(tokenManager)
    }

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val serviceApi: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApi, tokenManager)
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(serviceApi, tokenManager)
    }
}

class AplikasiTernakKU : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
