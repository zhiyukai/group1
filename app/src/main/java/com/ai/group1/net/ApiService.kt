package com.ai.group1.net

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Streaming

interface ApiService {
    @POST("workflows/run")
    @Streaming
    fun runWorkflow(
        @Body request: WorkflowRunRequest
    ): Call<ResponseBody>
}
