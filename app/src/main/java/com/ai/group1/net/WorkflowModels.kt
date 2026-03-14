package com.ai.group1.net

import com.google.gson.annotations.SerializedName

data class WorkflowRunRequest(
    @SerializedName("inputs")
    val inputs: Map<String, Any> = emptyMap(),
    @SerializedName("response_mode")
    val responseMode: String = "streaming",
    @SerializedName("user")
    val user: String
)

data class WorkflowRunResponse(
    @SerializedName("video_url")
    val videoUrl: String
)
