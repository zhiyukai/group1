package com.ai.group1.net

import com.ai.group1.BuildConfig

object NetworkConfig {
    const val DEFAULT_BASE_URL = "http://ai-lab.lespark.cn/v1/"

    @Volatile
    var baseUrl: String = DEFAULT_BASE_URL
        private set

    @Volatile
    var enableLogging: Boolean = BuildConfig.DEBUG
        private set

    @Volatile
    var commonHeaders: Map<String, String> = emptyMap()
        private set

    @Volatile
    var authorization: String? = null
        private set

    @Volatile
    var responseMode: String = "streaming"
        private set

    var connectTimeoutSeconds: Long = 15
    var readTimeoutSeconds: Long = 20
    var writeTimeoutSeconds: Long = 20
    var callTimeoutSeconds: Long = 0

    fun setTimeouts(
        connectSeconds: Long? = null,
        readSeconds: Long? = null,
        writeSeconds: Long? = null,
        callSeconds: Long? = null
    ) {
        connectSeconds?.let {
            require(it >= 0) { "connectTimeoutSeconds < 0" }
            connectTimeoutSeconds = it
        }
        readSeconds?.let {
            require(it >= 0) { "readTimeoutSeconds < 0" }
            readTimeoutSeconds = it
        }
        writeSeconds?.let {
            require(it >= 0) { "writeTimeoutSeconds < 0" }
            writeTimeoutSeconds = it
        }
        callSeconds?.let {
            require(it >= 0) { "callTimeoutSeconds < 0" }
            callTimeoutSeconds = it
        }
    }

    fun updateBaseUrl(url: String) {
        val trimmed = url.trim()
        require(trimmed.isNotEmpty()) { "BaseUrl is empty." }
        baseUrl = if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    fun setLogging(enabled: Boolean) {
        enableLogging = enabled
    }

    fun setCommonHeaders(headers: Map<String, String>) {
        commonHeaders = headers.toMap()
    }

    fun setAuthorization(tokenOrHeader: String?) {
        val trimmed = tokenOrHeader?.trim().orEmpty()
        authorization = if (trimmed.isEmpty()) {
            null
        } else if (trimmed.startsWith("Bearer ")) {
            trimmed
        } else {
            "Bearer $trimmed"
        }
    }

    fun setResponseMode(mode: String) {
        val trimmed = mode.trim()
        require(trimmed.isNotEmpty()) { "responseMode is empty." }
        responseMode = trimmed
    }

    fun reset() {
        baseUrl = DEFAULT_BASE_URL
        enableLogging = BuildConfig.DEBUG
        commonHeaders = emptyMap()
        authorization = null
        responseMode = "streaming"
        connectTimeoutSeconds = 15
        readTimeoutSeconds = 20
        writeTimeoutSeconds = 20
        callTimeoutSeconds = 0
    }
}
