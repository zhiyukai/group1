package com.ai.group1.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.result.contract.ActivityResultContracts
import com.ai.group1.R
import com.ai.group1.base.ViewBindingActivity
import com.ai.group1.common.Constants
import com.ai.group1.databinding.ActivityUploadPicBinding
import com.ai.group1.net.ImgBbApiService
import com.ai.group1.net.ImgBbClient
import com.ai.group1.net.ImgBbResponse
import com.ai.group1.utils.AIUtils
import com.ai.group1.utils.AppUtil
import com.ai.group1.utils.LogUtils
import com.ai.group1.utils.doIOLaunch
import com.ai.group1.utils.loadUrl
import com.ai.group1.utils.setOnDebouncedClickListener
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UploadPicActivity : ViewBindingActivity<ActivityUploadPicBinding>() {
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri == null) {
                AppUtil.showToast(getString(R.string.pic_upload_no_select))
                return@registerForActivityResult
            }
            uploadImage(uri)
        }

    override fun onCreateBinding(savedInstanceState: Bundle?): ActivityUploadPicBinding {
        return ActivityUploadPicBinding.inflate(layoutInflater)
    }

    override fun ActivityUploadPicBinding.onViewCreated() {
        binding.vBack.setOnDebouncedClickListener {
            finish()
        }
        binding.ivUploadPic.setOnDebouncedClickListener {
            pickImageLauncher.launch("image/*")
        }
        binding.tvStartTransform.setOnDebouncedClickListener {
            AIUtils.requestVideoUrl(
                Constants.selectPrompt,
                Constants.experience,
                Constants.imageUrl,
                Constants.selectOptional,
                onSuccess = { videoUrl ->
                    LogUtils.d(Constants.TAG, "videoUrl=$videoUrl")
                    startActivity(
                        Intent(this@UploadPicActivity, ResultActivity::class.java).apply {
                            putExtra(ResultActivity.EXTRA_VIDEO_URL, videoUrl)
                        }
                    )
                },
                onError = { msg ->
                    AppUtil.showToast(msg)
                }
            )
        }
    }

    private fun uploadImage(uri: Uri) {
        if (!checkApiKey()) return
        setUploadEnabled(false)
        doIOLaunch {
            val part = buildImagePart(uri)
            if (part == null) {
                runOnUiThread {
                    AppUtil.showToast(getString(R.string.pic_upload_read_failed))
                    setUploadEnabled(true)
                }
                return@doIOLaunch
            }
            val api = ImgBbClient.create<ImgBbApiService>()
            api.uploadImage(Constants.API_KEY_IMGBB, part)
                .enqueue(object : Callback<ImgBbResponse> {
                    override fun onResponse(
                        call: Call<ImgBbResponse>,
                        response: Response<ImgBbResponse>
                    ) {
                        if (response.isSuccessful) {
                            val imageUrl = extractImageUrl(response.body())
                            runOnUiThread {
                                if (!imageUrl.isNullOrBlank()) {
                                    Constants.imageUrl = imageUrl
                                    LogUtils.d(Constants.TAG, "上传图片的地址=$imageUrl")
                                    binding.ivUploadPic.loadUrl(imageUrl)
                                    AppUtil.showToast(getString(R.string.pic_upload_success))
                                } else {
                                    AppUtil.showToast(getString(R.string.pic_upload_failed))
                                }
                                setUploadEnabled(true)
                            }
                        } else {
                            val errorBody = response.errorBody()?.string().orEmpty()
                            LogUtils.d(
                                Constants.TAG,
                                "imgbb upload error code=${response.code()} msg=${response.message()} body=$errorBody"
                            )
                            runOnUiThread {
                                AppUtil.showToast(getString(R.string.pic_upload_failed))
                                setUploadEnabled(true)
                            }
                        }
                    }

                    override fun onFailure(call: Call<ImgBbResponse>, t: Throwable) {
                        LogUtils.d(Constants.TAG, "imgbb upload failed: ${t.message}")
                        runOnUiThread {
                            AppUtil.showToast(getString(R.string.pic_upload_failed))
                            setUploadEnabled(true)
                        }
                    }
                })
        }
    }

    private fun checkApiKey(): Boolean {
        val key = Constants.API_KEY_IMGBB.trim()
        return if (key.isBlank() || key == "YOUR_IMGBB_API_KEY") {
            AppUtil.showToast(getString(R.string.pic_upload_config_key))
            false
        } else {
            true
        }
    }

    private fun buildImagePart(uri: Uri): MultipartBody.Part? {
        val mimeType = contentResolver.getType(uri) ?: "image/*"
        val fileName = queryFileName(uri) ?: "upload_image"
        val inputStream = contentResolver.openInputStream(uri) ?: return null
        val bytes = inputStream.use { it.readBytes() }
        if (bytes.isEmpty()) return null
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("image", fileName, requestBody)
    }

    private fun queryFileName(uri: Uri): String? {
        if (uri.scheme == "content") {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    return cursor.getString(nameIndex)
                }
            }
        }
        return uri.lastPathSegment
    }

    private fun extractImageUrl(body: ImgBbResponse?): String? {
        val data = body?.data ?: return null
        val displayUrl = data.displayUrl?.trim().orEmpty()
        if (displayUrl.isNotEmpty()) return displayUrl
        val url = data.url?.trim().orEmpty()
        return url.ifEmpty { null }
    }

    private fun setUploadEnabled(enabled: Boolean) {
        binding.tvStartTransform.isEnabled = enabled
        binding.tvStartTransform.isClickable = enabled
        binding.tvStartTransform.alpha = if (enabled) 1f else 0.6f
        binding.tvStartTransform.text = if (enabled) {
            getString(R.string.pic_upload)
        } else {
            getString(R.string.pic_uploading)
        }
    }
}