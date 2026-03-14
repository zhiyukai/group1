package com.ai.group1.utils

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

object LesparkGlobalScope : CoroutineScope{

    override val coroutineContext: CoroutineContext
        get() = EmptyCoroutineContext


    // 创建 协程异常处理器 CoroutineExceptionHandler
    private val coroutineExceptionHandler = CoroutineExceptionHandler {
            coroutineContext, throwable ->
        LogUtils.i("LesparkCoroutineExceptionHandler", "协程上下文${coroutineContext} \n异常内容${throwable}")
    }


    @JvmStatic
    fun doLaunch(block: suspend CoroutineScope.() -> Unit) : Job{
        return launch(Dispatchers.Main + coroutineExceptionHandler, block = block)
    }

    fun doIOLaunch(block: suspend CoroutineScope.() -> Unit) : Job{
        return launch(Dispatchers.IO + coroutineExceptionHandler, block = block)
    }
    fun doIOLaunchWithReturn(block: suspend CoroutineScope.() -> Unit): Job{
        return launch(Dispatchers.IO +coroutineExceptionHandler, block = block)
    }
}