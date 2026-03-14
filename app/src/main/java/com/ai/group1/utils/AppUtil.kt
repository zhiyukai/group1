package com.ai.group1.utils

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.Toast
import java.util.*

/**
 * @author xzq
 * @sine 2021/11/23
 */
object AppUtil {

    private var mContext: Context? = null
    private var mMainHandler: Handler? = null
    private var debug: Boolean = true
    private var channel: String = ""

    @JvmField
    var solarOaid: String? = ""

    @JvmField
    var SHUSHU_UPGRADE_SWITCH: Int = 0 //1表示使用click和APP_VIEW_SCREEN; 0表示不使用

    @JvmStatic
    fun setDebug(debug: Boolean) {
        this.debug = debug
    }

    @JvmStatic
    fun setChannel(channel: String) {
        this.channel = channel
    }

    @JvmStatic
    fun getChannel(): String {
        return channel
    }

    @JvmStatic
    fun isDebug(): Boolean {
        return debug
    }

    @JvmStatic
    fun isEmpty(collection: Collection<*>?): Boolean {
        return collection == null || collection.size == 0
    }

    @JvmStatic
    fun getListSize(collection: Collection<Any?>?): Int {
        return if (isEmpty(collection)) 0 else collection!!.size
    }

    fun isEmpty(map: MutableMap<*, *>?): Boolean {
        return map == null || map.size == 0
    }

    fun isEmpty(map: HashMap<*, *>?): Boolean {
        return map == null || map.size == 0
    }

    fun <T> nonEmptyList(list: List<T>?): List<T>? {
        return list ?: emptyList<Any>() as List<T>
    }

    @JvmStatic
    fun setContext(context: Context) {
        mContext = context
    }

    @JvmStatic
    fun getContext(): Context {
        return mContext!!
    }

    /**
     * 获取资源
     */
    @JvmStatic
    fun getResources(): Resources {
        return getContext().getResources()
    }

    /**
     * 获取文字
     */
    @JvmStatic
    fun getString(resId: Int): String {
        return getResources().getString(resId)
    }

    fun getString(strId: Int, vararg formatArgs: Any?): String {
        return try {
            getResources().getString(strId, *formatArgs)
        } catch (e: java.lang.Exception) {
            ""
        }
    }

    /**
     * 获取文字
     */
    @JvmStatic
    fun getColor(colorId: Int): Int {
        return getResources().getColor(colorId)
    }

    @JvmStatic
    fun showToast(str: String?) {
        if (TextUtils.isEmpty(str)) {
            return
        }
        showToast(str, Toast.LENGTH_SHORT)
    }

    @JvmStatic
    fun showToast(stringId: Int) {
        showToast(getString(stringId))
    }

    @JvmStatic
    fun isOnMainThread(): Boolean {
        return Looper.myLooper() == Looper.getMainLooper()
    }

    fun showToast(str: String?, duration: Int) {
        if (isOnMainThread()) {
            try {
                Toast.makeText(getContext(), str, duration).show()
            } catch (e: Exception) {
            }
        } else {
            post {
                try {
                    Toast.makeText(getContext(), str, duration).show()
                } catch (e: Exception) {
                }
            }
        }
    }

    /**
     * 获取主线程的handler
     */
    fun getMainHandler(): Handler {
        if (mMainHandler == null) {
            mMainHandler = Handler(Looper.getMainLooper())
        }
        return mMainHandler!!
    }

    /**
     * 在主线程执行runnable
     */
    fun post(runnable: () -> Unit) {
        runnable?.let {
            getMainHandler().post(runnable)
        }
    }

    fun postDelayed(runnable: Runnable?, time: Long) {
        runnable?.let {
            getMainHandler().postDelayed(runnable, time)
        }
    }

    /**
     * dip转换px
     */
    @JvmStatic
    fun dp2px(dip: Float): Int {
        val scale: Float = getContext().getResources().getDisplayMetrics().density
        return (dip * scale + 0.5f).toInt()
    }

    /**
     * dip转换px
     */
    @JvmStatic
    fun dp2px(context: Context, dip: Int): Int {
        val scale: Float = context.getResources().getDisplayMetrics().density
        return (dip * scale + 0.5f).toInt()
    }

    @JvmStatic
    fun dp2px(dip: Int): Int {
        val scale: Float = getContext().getResources().getDisplayMetrics().density
        return (dip * scale + 0.5f).toInt()
    }

    /**
     * pxz转换dip
     */
    @JvmStatic
    fun px2dp(px: Int): Int {
        val scale: Float = getContext().getResources().getDisplayMetrics().density
        return (px / scale + 0.5f).toInt()
    }

    @JvmStatic
    fun log(tag: String?, msg: String?) {
        if (debug) {
            Log.e(tag, msg ?: "null");
        }
    }

    @JvmStatic
    fun logE(tag: String?, msg: String?) {
        if (debug) {
            Log.e(tag, msg ?: "null");
        }
    }

    @JvmStatic
    fun logI(tag: String?, msg: String?) {
        if (debug) {
            Log.i(tag, msg ?: "null");
        }
    }

    @JvmStatic
    fun logV(tag: String?, msg: String?) {
        if (debug) {
            Log.v(tag, msg ?: "null");
        }
    }

    //点击事件
    fun addViewClick(listener: View.OnClickListener, vararg views: View) {
        for (view in views) {
            view.setOnClickListener(listener)
        }
    }

    @JvmStatic
    fun getProcessName(context: Context): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return Application.getProcessName()
        }
        var myPid = Process.myPid()
        var activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val processList = activityManager.getRunningAppProcesses()
        for (appProcess in processList) {
            if (appProcess.pid == myPid) {
                return appProcess.processName
            }
        }
        return ""
    }

    @JvmStatic
    fun getGPPackageName(): String {
        return "com.redwolfama.peonylespark.gp"
    }

    @JvmStatic
    fun getNormalPackageName(): String {
        return "com.redwolfama.peonylespark"
    }

    //得到底部导航栏的高度
    @JvmStatic
    fun getNavigationBarHeight(): Int {
        val resourceId = getResources().getIdentifier("navigation_bar_height", "dimen", "android")
        return getResources().getDimensionPixelSize(resourceId)
    }
}