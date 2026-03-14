package com.ai.group1.net

import okhttp3.Interceptor
import okhttp3.Response

class HeaderInterceptor(
    private val headerProvider: () -> Map<String, String> = { NetworkConfig.commonHeaders }
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val builder = request.newBuilder()
        val headers = headerProvider()
        for ((key, value) in headers) {
            if (key.isNotBlank() && value.isNotBlank()) {
                builder.header(key, value)
            }
        }
        if (NetworkConfig.responseMode.isNotBlank()) {
            builder.header("response_mode", NetworkConfig.responseMode)
        }
        val authorization = NetworkConfig.authorization
        if (!authorization.isNullOrBlank()) {
            builder.header("Authorization", authorization)
        }
        return chain.proceed(builder.build())
    }
}
