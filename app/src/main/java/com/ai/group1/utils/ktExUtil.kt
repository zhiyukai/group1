package com.ai.group1.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

// 创建 协程异常处理器 CoroutineExceptionHandler
val coroutineExceptionHandler = CoroutineExceptionHandler {
    coroutineContext, throwable ->
    LogUtils.i("LesparkCoroutineExceptionHandler", "协程上下文${coroutineContext} \n异常内容${throwable}")
}

fun Activity.doLaunch(block: suspend CoroutineScope.() -> Unit) : Job?{
    return if (this is FragmentActivity){
        this.lifecycleScope.launch(Dispatchers.Main + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
    }else{
        null
    }
}

fun Activity.doIOLaunch(block: suspend CoroutineScope.() -> Unit):Job?{
    if (this is FragmentActivity){
        return this.lifecycleScope.launch(Dispatchers.IO + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
    }else{
        return null
    }
}

fun Context.doLaunch(block: suspend CoroutineScope.() -> Unit) : Job?{
    when (this) {
        is FragmentActivity -> {
            return this.lifecycleScope.launch(Dispatchers.Main + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
        }

        is ContextWrapper -> {
            var context = this
            while (context is ContextWrapper){
                if (context is FragmentActivity){
                    return context.lifecycleScope.launch(Dispatchers.Main + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
                }else {
                    context = context.baseContext
                }
            }
            LogUtils.e("context can not do launch")
        }

        else -> {
            LogUtils.e("context can not do launch")
        }
    }
    return null
}

fun Context.doIOLaunch(block: suspend CoroutineScope.() -> Unit) : Job?{
    when (this) {
        is FragmentActivity -> {
            return this.lifecycleScope.launch(Dispatchers.IO + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
        }

        is ContextWrapper -> {
            var context = this
            while (context is ContextWrapper){
                if (context is FragmentActivity){
                    return context.lifecycleScope.launch(Dispatchers.IO + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
                }else {
                    context = context.baseContext
                }
            }
            LogUtils.e("context can not do launch")
        }

        else -> {
            LogUtils.e("context can not do launch")
            return null
        }
    }
    return null
}


fun Fragment.doLaunch(block: suspend CoroutineScope.() -> Unit) : Job?{
    if (this.view == null){
        return null
    }
    return this.viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Main + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
}

fun Fragment.doIOLaunch(block: suspend CoroutineScope.() -> Unit) : Job?{
    if (this.view == null){
        return null
    }
    return this.viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
}


suspend fun <T> withMainContext(block: suspend CoroutineScope.() -> T) : T{
    return withContext(Dispatchers.Main,block)
}

suspend fun <T>  withIOContext(block: suspend CoroutineScope.() -> T) : T{
    return withContext(Dispatchers.IO,block)
}


fun View.getActivity() : FragmentActivity?{
    when (this.context) {
        is FragmentActivity -> {
            return this.context as FragmentActivity
        }

        is ContextWrapper -> {
            var context = this.context
            while (context is ContextWrapper){
                if (context is FragmentActivity){
                    return context
                }else {
                    context = context.baseContext
                }
            }
            LogUtils.e("context can not do launch")
        }

        else -> {
            LogUtils.e("context can not do launch")
            return null
        }
    }

    return null
}

//不使用反射的代码如下:
//将inflate函数作为参数传递
fun <VB : ViewBinding> FragmentActivity.binding(inflate: (LayoutInflater) -> VB) = lazy {
    inflate(layoutInflater).also { binding ->
        setContentView(binding.root)
    }
}

fun <VB : ViewBinding> ViewGroup.inflate(inflate: (LayoutInflater, ViewGroup?, Boolean) -> VB) =
        inflate(LayoutInflater.from(context), this, true)

fun <VB : ViewBinding> ViewGroup.binding(
        inflate: (LayoutInflater, ViewGroup?, Boolean) -> VB,
        attachToParent: Boolean = true
) = lazy {
    inflate(LayoutInflater.from(context), if (attachToParent) this else null, attachToParent)
}


// 扩展函数，设置防抖点击监听器
fun View.setOnDebouncedClickListener(interval: Long = 2000L, onClick: (View) -> Unit) {
    var lastClickTime = 0L

    setOnClickListener {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime >= interval) {
            lastClickTime = currentTime
            onClick(it)
        }
    }
}

fun <T> CancellableContinuation<T>.resumeEx(value: T){
    if (this.isActive){
        this.resume(value)
    }
}

fun View.getActivityFromView() : FragmentActivity?{
    var context = this.context
    while (context is ContextWrapper) {
        if (context is FragmentActivity) {
            return context
        }
        context = context.baseContext
    }
    return null
}

// ========== String 扩展函数 ==========

/**
 * 判断字符串是否为纯数字（只包含0-9）
 * @return true 如果字符串只包含数字字符，false 否则
 */
fun String.isNumeric(): Boolean {
    if (this.isEmpty()) return false
    return this.all { it.isDigit() }
}

/**
 * 判断字符串是否为纯数字（只包含0-9）- 使用正则表达式
 * @return true 如果字符串只包含数字字符，false 否则
 */
fun String.isNumericRegex(): Boolean {
    if (this.isEmpty()) return false
    return this.matches(Regex("^[0-9]+$"))
}

/**
 * 判断字符串是否为整数（可包含正负号）
 * @return true 如果字符串是有效的整数，false 否则
 */
fun String.isInteger(): Boolean {
    if (this.isEmpty()) return false
    return try {
        this.toInt()
        true
    } catch (e: NumberFormatException) {
        false
    }
}

/**
 * 判断字符串是否为浮点数（可包含正负号和小数点）
 * @return true 如果字符串是有效的浮点数，false 否则
 */
fun String.isDouble(): Boolean {
    if (this.isEmpty()) return false
    return try {
        this.toDouble()
        true
    } catch (e: NumberFormatException) {
        false
    }
}

/**
 * 判断字符串是否为数字（整数或浮点数）
 * @return true 如果字符串是有效的数字，false 否则
 */
fun String.isNumber(): Boolean {
    return this.isInteger() || this.isDouble()
}

fun View.lifecycleScope() : LifecycleCoroutineScope? {
    return this.findViewTreeLifecycleOwner()?.lifecycleScope
}


/**
 * 需要在onAttachedToWindow后使用
 */
fun View.doLaunch(block: suspend CoroutineScope.() -> Unit) : Job?{
    return this.findViewTreeLifecycleOwner()?.lifecycleScope?.launch(Dispatchers.Main + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
}

/**
 * 需要在onAttachedToWindow后使用
 */
fun View.doIOLaunch(block: suspend CoroutineScope.() -> Unit) : Job?{
    return this.findViewTreeLifecycleOwner()?.lifecycleScope?.launch(Dispatchers.IO + coroutineExceptionHandler,CoroutineStart.DEFAULT,block)
}


fun CoroutineScope.countDown(
    total: Int,
    onTick: (Int) -> Unit,
    onFinish: () -> Unit
): Job {
    return launch(Dispatchers.IO) {
        for (i in total downTo 1) {
            withMainContext {
                onTick(i)
            }
            delay(1000)
        }
        withMainContext {
            onFinish()
        }
    }
}
// ========== Number 扩展函数 ==========

/**
 * 保留小数点1位（Float类型）
 * @return 格式化后的字符串，保留1位小数
 */
fun Float.formatOneDecimal(): String {
    return if (this.isNaN() || this.isInfinite()) {
        this.toString()
    } else {
        String.format("%.1f", this)
    }
}

/**
 * 保留小数点1位（Double类型）
 * @return 格式化后的字符串，保留1位小数
 */
fun Double.formatOneDecimal(): String {
    return if (this.isNaN() || this.isInfinite()) {
        this.toString()
    } else {
        String.format("%.1f", this)
    }
}

/**
 * 保留小数点1位（Int类型）
 * @return 格式化后的字符串，保留1位小数
 */
fun Int.formatOneDecimal(): String {
    return String.format("%.1f", this.toFloat())
}

/**
 * 保留小数点1位（Long类型）
 * @return 格式化后的字符串，保留1位小数
 */
fun Long.formatOneDecimal(): String {
    return String.format("%.1f", this.toFloat())
}

