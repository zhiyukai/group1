package com.ai.group1.net

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkClient {
    private val lock = Any()

    @Volatile
    private var retrofit: Retrofit? = null

    @Volatile
    private var okHttpClient: OkHttpClient? = null

    fun <T> create(service: Class<T>): T = getRetrofit().create(service)

    inline fun <reified T> create(): T = create(T::class.java)

    fun reset() {
        synchronized(lock) {
            retrofit = null
            okHttpClient = null
        }
    }

    private fun getRetrofit(): Retrofit {
        retrofit?.let { return it }
        return synchronized(lock) {
            retrofit ?: buildRetrofit().also { retrofit = it }
        }
    }

    private fun buildRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(NetworkConfig.baseUrl)
            .client(getOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private fun getOkHttpClient(): OkHttpClient {
        okHttpClient?.let { return it }
        return synchronized(lock) {
            okHttpClient ?: buildOkHttpClient().also { okHttpClient = it }
        }
    }

    private fun buildOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(NetworkConfig.connectTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(NetworkConfig.readTimeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(NetworkConfig.writeTimeoutSeconds, TimeUnit.SECONDS)
            .addInterceptor(HeaderInterceptor())
            .addInterceptor(ErrorLoggingInterceptor())

        if (NetworkConfig.callTimeoutSeconds > 0) {
            builder.callTimeout(NetworkConfig.callTimeoutSeconds, TimeUnit.SECONDS)
        }

        if (NetworkConfig.enableLogging) {
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BODY
            builder.addInterceptor(logging)
        }

        return builder.build()
    }
}
