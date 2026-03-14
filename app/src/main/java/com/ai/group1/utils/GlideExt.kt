package com.ai.group1.utils

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions

fun ImageView.loadUrl(
    url: String?,
    placeholderRes: Int? = null,
    errorRes: Int? = null
) {
    if (url.isNullOrBlank()) return
    val request = Glide.with(this).load(url)
    val options = RequestOptions()
    placeholderRes?.let { options.placeholder(it) }
    errorRes?.let { options.error(it) }
    request.apply(options).into(this)
}
