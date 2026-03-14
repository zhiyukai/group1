package com.ai.group1.net

import com.google.gson.annotations.SerializedName

data class ImgBbResponse(
    @SerializedName("data")
    val data: ImgBbData? = null,
    @SerializedName("success")
    val success: Boolean? = null,
    @SerializedName("status")
    val status: Int? = null,
    @SerializedName("error")
    val error: ImgBbError? = null
)

data class ImgBbData(
    @SerializedName("url")
    val url: String? = null,
    @SerializedName("display_url")
    val displayUrl: String? = null
)

data class ImgBbError(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("code")
    val code: Int? = null
)
