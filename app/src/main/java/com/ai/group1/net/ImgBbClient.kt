package com.ai.group1.net

import com.ai.group1.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ImgBbClient {
    private const val BASE_URL = "https://api.imgbb.com/1/"
    private val lock = Any()

    @Volatile
    private var retrofit: Retrofit? = null

    fun <T> create(service: Class<T>): T = getRetrofit().create(service)

    inline fun <reified T> create(): T = create(T::class.java)

    private fun getRetrofit(): Retrofit {
        retrofit?.let { return it }
        return synchronized(lock) {
            retrofit ?: buildRetrofit().also { retrofit = it }
        }
    }

    private fun buildRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(buildOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private fun buildOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BODY
            builder.addInterceptor(logging)
        }
        return builder.build()
    }
}
