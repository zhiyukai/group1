package com.ai.group1.utils

import com.ai.group1.common.Constants
import com.ai.group1.net.ApiService
import com.ai.group1.net.NetworkClient
import com.ai.group1.net.NetworkConfig
import com.ai.group1.net.WorkflowRunRequest
import com.google.gson.JsonParser
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object AIUtils {

    fun requestCreateText(
        emotion_type: String,
        experience: String,
        optional: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        onComplete: (() -> Unit)? = null
    ) {

    // 1) 初始化全局配置（建议在 Application 启动时设置）
        NetworkConfig.setAuthorization(Constants.API_KEY_word) // 自动拼接 Bearer
        NetworkConfig.setResponseMode("blocking")
        NetworkConfig.setTimeouts(
            connectSeconds = 30,
            readSeconds = 120,
            writeSeconds = 120,
            callSeconds = 0
        )
        // 如果你改了 baseUrl 或 headers，调用一次 reset
        NetworkClient.reset()

        // 2) 构造请求体（与 curl 的 inputs/response_mode/user 对齐）
        val request = WorkflowRunRequest(
            inputs = mapOf(
                "prompt" to emotion_type,
                "emotion_type" to emotion_type,
                "experience" to experience,
                "optional" to optional,
                "dur" to 5,
                "ratio" to "9:16",
                "watermark" to 0,
                "resolution" to "720p"
            ),
            responseMode = "blocking",
            user = "abc-123"
        )

        // 3) 发起请求
        val api = NetworkClient.create<ApiService>()
        api.runWorkflow(request).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(
                call: Call<ResponseBody>,
                response: Response<ResponseBody>
            ) {
                if (response.isSuccessful) {
                    val body = response.body()?.string().orEmpty()
                    LogUtils.d(Constants.TAG, "runWorkflow success body=$body")
                    val text = extractText(body)
                    if (!text.isNullOrBlank()) {
                        onSuccess(text)
                    } else {
                        LogUtils.d(Constants.TAG, "text result is empty")
                        onError("empty result")
                    }
                } else {
                    val errorBody = response.errorBody()?.string().orEmpty()
                    LogUtils.d(
                        Constants.TAG,
                        "requestCreateText runWorkflow error code=${response.code()} msg=${response.message()} body=$errorBody"
                    )
                    onError("error ${response.code()}")
                }
                onComplete?.invoke()
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                LogUtils.d(Constants.TAG, "onFailure t.error=${t.message}")
                onError("onFailure")
                onComplete?.invoke()
            }
        })
    }

    fun requestVideoUrl(
        emotion_type: String,
        experience: String,
        picUrl: String,
        optional: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        onComplete: (() -> Unit)? = null
    ) {
        // 1) 初始化全局配置（建议在 Application 启动时设置）
        NetworkConfig.setAuthorization(Constants.API_KEY_word) // 自动拼接 Bearer
        NetworkConfig.setResponseMode("blocking")
        NetworkConfig.setTimeouts(
            connectSeconds = 30,
            readSeconds = 120,
            writeSeconds = 120,
            callSeconds = 0
        )
        // 如果你改了 baseUrl 或 headers，调用一次 reset
        NetworkClient.reset()

        // 2) 构造请求体（与 curl 的 inputs/response_mode/user 对齐）
        val request = WorkflowRunRequest(
            inputs = mapOf(
                "emotion_type" to emotion_type,
                "experience" to experience,
                "image_urls" to picUrl,
                "optional" to optional,
                "dur" to 5,
                "ratio" to "9:16",
                "watermark" to 0,
                "resolution" to "720p"
            ),
            responseMode = "blocking",
            user = "abc-123"
        )

        // 3) 发起请求
        val api = NetworkClient.create<ApiService>()
        api.runWorkflow(request).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(
                call: Call<ResponseBody>,
                response: Response<ResponseBody>
            ) {
                if (response.isSuccessful) {
                    val body = response.body()?.string().orEmpty()
                    LogUtils.d(Constants.TAG, "runWorkflow success body=$body")
                    val videoUrl = extractVideoUrl(body)
                    if (!videoUrl.isNullOrBlank()) {
                        onSuccess(videoUrl)
                    } else {
                        LogUtils.d(Constants.TAG, "videoUrl is empty")
                        onError("empty result")
                    }
                } else {
                    val errorBody = response.errorBody()?.string().orEmpty()
                    LogUtils.d(
                        Constants.TAG,
                        "runWorkflow error code=${response.code()} msg=${response.message()} body=$errorBody"
                    )
                    val errorMsg = parseErrorMessage(errorBody)
                        ?: "error ${response.code()}"
                    onError(errorMsg)
                }
                onComplete?.invoke()
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                LogUtils.d(Constants.TAG, "onFailure t.error=${t.message}")
                onError("onFailure")
                onComplete?.invoke()
            }
        })
    }

    private fun extractVideoUrl(raw: String): String? {
        val sseUrl = extractVideoUrlFromSse(raw)
        if (!sseUrl.isNullOrBlank()) return sseUrl
        return extractVideoUrlFromJson(raw)
    }

    private fun extractText(raw: String): String? {
        val sseText = extractTextFromSse(raw)
        if (!sseText.isNullOrBlank()) return sseText
        return extractTextFromJson(raw)
    }

    private fun extractVideoUrlFromSse(raw: String): String? {
        val lines = raw.split("\n")
        for (line in lines) {
            val trimmed = line.trim()
            if (!trimmed.startsWith("data:")) continue
            val jsonText = trimmed.removePrefix("data:").trim()
            if (jsonText.isEmpty() || jsonText == "[DONE]") continue
            try {
                val root = JsonParser.parseString(jsonText).asJsonObject
                val event = root.get("event")?.asString ?: continue
                if (event != "workflow_finished") continue
                val data = root.getAsJsonObject("data") ?: continue
                val outputs = data.getAsJsonObject("outputs") ?: continue
                val direct = outputs.get("video_url")?.asString
                if (!direct.isNullOrBlank()) return direct
                val result = outputs.get("result")?.asString
                val fromResult = parseVideoUrlFromResult(result)
                if (!fromResult.isNullOrBlank()) return fromResult
            } catch (e: Exception) {
                LogUtils.d(Constants.TAG, "parse error: ${e.message}")
            }
        }
        return null
    }

    private fun extractVideoUrlFromJson(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return try {
            val root = JsonParser.parseString(trimmed).asJsonObject
            val data = root.getAsJsonObject("data")
            val outputs = data?.getAsJsonObject("outputs")
                ?: root.getAsJsonObject("outputs")
            val content = data?.getAsJsonObject("content")
                ?: root.getAsJsonObject("content")
            val fromOutputs = outputs?.get("video_url")?.asString
            if (!fromOutputs.isNullOrBlank()) return fromOutputs
            val fromContent = content?.get("video_url")?.asString
            if (!fromContent.isNullOrBlank()) return fromContent
            val result = outputs?.get("result")?.asString
                ?: content?.get("result")?.asString
            parseVideoUrlFromResult(result)
        } catch (e: Exception) {
            LogUtils.d(Constants.TAG, "json parse error: ${e.message}")
            null
        }
    }

    private fun parseVideoUrlFromResult(result: String?): String? {
        val raw = result?.trim().orEmpty()
        if (raw.isEmpty()) return null
        return try {
            val json = JsonParser.parseString(raw).asJsonObject
            json.get("video_url")?.asString
        } catch (e: Exception) {
            LogUtils.d(Constants.TAG, "result parse error: ${e.message}")
            null
        }
    }

    private fun parseErrorMessage(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return try {
            val root = JsonParser.parseString(trimmed).asJsonObject
            root.get("message")?.asString
        } catch (e: Exception) {
            LogUtils.d(Constants.TAG, "error parse error: ${e.message}")
            null
        }
    }

    private fun extractTextFromSse(raw: String): String? {
        val lines = raw.split("\n")
        for (line in lines) {
            val trimmed = line.trim()
            if (!trimmed.startsWith("data:")) continue
            val jsonText = trimmed.removePrefix("data:").trim()
            if (jsonText.isEmpty() || jsonText == "[DONE]") continue
            try {
                val root = JsonParser.parseString(jsonText).asJsonObject
                val event = root.get("event")?.asString ?: continue
                if (event != "workflow_finished") continue
                val data = root.getAsJsonObject("data") ?: continue
                val outputs = data.getAsJsonObject("outputs") ?: continue
                val text = outputs.get("text")?.asString
                    ?: outputs.get("result")?.asString
                if (!text.isNullOrBlank()) return text
            } catch (e: Exception) {
                LogUtils.d(Constants.TAG, "parse error: ${e.message}")
            }
        }
        return null
    }

    private fun extractTextFromJson(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return try {
            val root = JsonParser.parseString(trimmed).asJsonObject
            val data = root.getAsJsonObject("data")
            val outputs = data?.getAsJsonObject("outputs")
                ?: root.getAsJsonObject("outputs")
            val content = data?.getAsJsonObject("content")
                ?: root.getAsJsonObject("content")
            val fromOutputs = outputs?.get("text")?.asString
                ?: outputs?.get("result")?.asString
            if (!fromOutputs.isNullOrBlank()) return fromOutputs
            content?.get("text")?.asString
                ?: content?.get("result")?.asString
        } catch (e: Exception) {
            LogUtils.d(Constants.TAG, "json parse error: ${e.message}")
            null
        }
    }
}