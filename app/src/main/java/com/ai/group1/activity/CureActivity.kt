package com.ai.group1.activity

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognitionService
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.ai.group1.R
import com.ai.group1.base.ViewBindingActivity
import com.ai.group1.common.Constants
import com.ai.group1.databinding.ActivityCureBinding
import com.ai.group1.utils.AIUtils
import com.ai.group1.utils.AppUtil
import com.ai.group1.utils.LogUtils
import com.ai.group1.utils.setOnDebouncedClickListener

class CureActivity : ViewBindingActivity<ActivityCureBinding>() {
    private var launchDialog: Dialog? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false

    private val requestAudioPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startVoiceInput()
            } else {
                AppUtil.showToast("请先开启麦克风权限")
            }
        }

    private val speechResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult
            val texts = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.filterNotNull()
                .orEmpty()
            handleRecognizedTexts(texts)
        }

    override fun onCreateBinding(savedInstanceState: Bundle?): ActivityCureBinding {
        return ActivityCureBinding.inflate(layoutInflater)
    }

    override fun ActivityCureBinding.onViewCreated() {
        binding.tvLaunchCure.setOnDebouncedClickListener {
            val experience = binding.etCure.text?.toString().orEmpty().trim()
            if (experience.isEmpty()) {
                AppUtil.showToast("请输入倾诉内容")
                return@setOnDebouncedClickListener
            }
            setLaunchEnabled(false)
            Constants.experience = experience
            AIUtils.requestCreateText(
                Constants.selectPrompt,
                Constants.experience,
                Constants.selectCure,
                onSuccess = { result ->
                    Constants.selectOptional = result
                    LogUtils.d(Constants.TAG,"onSuccess=$result")
                },
                onError = { msg ->
                    AppUtil.showToast(msg)
                },
                onComplete = {
                    setLaunchEnabled(true)
                }
            )
            showLaunchDialog()
        }
        binding.vBack.setOnDebouncedClickListener {
            finish()
        }
        binding.vLongTouch.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startVoiceInput()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopVoiceInput()
                    view.performClick()
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    private fun showLaunchDialog() {
        if (launchDialog?.isShowing == true) return
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_cure_launch)
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(true)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.findViewById<View>(R.id.tvStartRitual)?.setOnDebouncedClickListener {
            startActivity(Intent(this@CureActivity, UploadPicActivity::class.java))
            dialog.dismiss()
        }
        dialog.setOnDismissListener {
            launchDialog = null
        }
        launchDialog = dialog
        dialog.show()
    }

    private fun setLaunchEnabled(enabled: Boolean) {
        binding.tvLaunchCure.isEnabled = enabled
        binding.tvLaunchCure.isClickable = enabled
        binding.tvLaunchCure.alpha = if (enabled) 1f else 0.6f
    }

    private fun startVoiceInput() {
        if (!hasAudioPermission()) {
            requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        val recognizer = ensureSpeechRecognizer()
        if (recognizer == null) {
            startVoiceInputByIntent()
            return
        }
        if (isListening) return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        isListening = true
        recognizer.startListening(intent)
    }

    private fun stopVoiceInput() {
        if (!isListening) return
        speechRecognizer?.stopListening()
        isListening = false
    }

    private fun startVoiceInputByIntent() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
        }
        try {
            speechResultLauncher.launch(intent)
        } catch (e: Exception) {
            LogUtils.d(Constants.TAG, "speech intent error=${e.message}")
            AppUtil.showToast("未检测到语音识别服务")
        }
    }

    private fun hasAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun ensureSpeechRecognizer(): SpeechRecognizer? {
        if (speechRecognizer != null) return speechRecognizer
        val recognizer = try {
            val service = resolveRecognitionService()
            if (service != null) {
                SpeechRecognizer.createSpeechRecognizer(this, service)
            } else {
                SpeechRecognizer.createSpeechRecognizer(this)
            }
        } catch (e: Exception) {
            LogUtils.d(Constants.TAG, "createSpeechRecognizer error=${e.message}")
            null
        } ?: return null
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                LogUtils.d(Constants.TAG, "speech error=$error")
                if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) {
                    speechRecognizer?.cancel()
                }
                AppUtil.showToast("语音识别失败($error)")
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val texts = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.filterNotNull()
                    .orEmpty()
                handleRecognizedTexts(texts)
            }

            override fun onPartialResults(partialResults: Bundle?) {}

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer = recognizer
        return recognizer
    }

    private fun resolveRecognitionService(): ComponentName? {
        val intent = Intent(RecognitionService.SERVICE_INTERFACE)
        val services = packageManager.queryIntentServices(intent, 0)
        if (services.isNullOrEmpty()) return null
        val google = services.firstOrNull {
            it.serviceInfo?.packageName?.contains("google", ignoreCase = true) == true
        } ?: services.first()
        val info = google.serviceInfo ?: return null
        return ComponentName(info.packageName, info.name)
    }

    private fun handleRecognizedTexts(texts: List<String>) {
        val text = texts.firstOrNull().orEmpty().trim()
        if (text.isEmpty()) return
        val current = binding.etCure.text?.toString().orEmpty()
        val merged = if (current.isBlank()) text else "$current\n$text"
        binding.etCure.setText(merged)
        binding.etCure.setSelection(merged.length)
    }
}