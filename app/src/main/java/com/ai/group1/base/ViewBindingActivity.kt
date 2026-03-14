package com.ai.group1.base

import android.os.Bundle
import androidx.viewbinding.ViewBinding

abstract class ViewBindingActivity<T : ViewBinding> : BaseActivity() {
    private var _binding: T? = null
    protected val binding: T
        get() = _binding!!

    abstract fun onCreateBinding(savedInstanceState: Bundle?): T

    abstract fun T.onViewCreated()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = onCreateBinding(savedInstanceState)
        setContentView(_binding!!.root)
        //MainApplication.getInstance().singleBus.register(this)
        _binding!!.onViewCreated()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            //MainApplication.getInstance().singleBus.unregister(this)
        } catch (e: Exception) {
            //LogUtils.e("ViewBindingActivity", "onDestroy: " + e.message)
        }
    }

    fun onDestroyView() {
        _binding = null
    }
}