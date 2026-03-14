package com.ai.group1.net

import com.ai.group1.common.Constants
import com.ai.group1.utils.LogUtils
import okhttp3.Interceptor
import okhttp3.Response

class ErrorLoggingInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (!response.isSuccessful) {
            val peek = response.peekBody(1024 * 1024)
            LogUtils.e(Constants.TAG,
                "code=${response.code} msg=${response.message} url=${response.request.url} body=${peek.string()}"
            )
        }
        return response
    }
}
