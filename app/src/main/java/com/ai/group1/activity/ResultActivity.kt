package com.ai.group1.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.ai.group1.MainActivity
import com.ai.group1.base.ViewBindingActivity
import com.ai.group1.databinding.ActivityResultBinding
import com.ai.group1.utils.setOnDebouncedClickListener

class ResultActivity: ViewBindingActivity<ActivityResultBinding>() {
    companion object {
        const val EXTRA_VIDEO_URL = "extra_video_url"
    }

    private var player: ExoPlayer? = null

    override fun onCreateBinding(savedInstanceState: Bundle?): ActivityResultBinding {
        return ActivityResultBinding.inflate(layoutInflater)
    }

    override fun ActivityResultBinding.onViewCreated() {
        binding.tvContinueCure.setOnDebouncedClickListener {
            startActivity(Intent(this@ResultActivity, UploadPicActivity::class.java))
            finish()
        }
        binding.tvBackEnergy.setOnDebouncedClickListener {
            val intent = Intent(this@ResultActivity, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        val videoUrl = intent.getStringExtra(EXTRA_VIDEO_URL)
        if (videoUrl.isNullOrBlank()) return
        setupPlayer()
        playVideo(videoUrl)
    }

    private fun setupPlayer() {
        if (player != null) return
        player = ExoPlayer.Builder(this).build()
        binding.playerView.player = player
    }

    private fun playVideo(url: String) {
        val mediaItem = MediaItem.fromUri(Uri.parse(url))
        val exoPlayer = player ?: return
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.playerView.player = null
        player?.release()
        player = null
    }
}