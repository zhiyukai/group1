package com.ai.group1.utils

import android.util.Log
import com.ai.group1.BuildConfig


object LogUtils {
    fun e(msg: String) {
        if (BuildConfig.DEBUG) {
            Log.e("LogUtils", msg)
        }
    }

    fun e(tag: String?, msg: String) {
        if (BuildConfig.DEBUG) {
            Log.e(tag, msg)
        }
    }

    fun e(tag: String?, tr: Throwable?) {
        if (BuildConfig.DEBUG) {
            Log.e(tag, Log.getStackTraceString(tr))
        }
    }

    fun e(tag: String?, msg: String?, tr: Throwable?) {
        if (BuildConfig.DEBUG) {
            Log.e(tag, msg, tr)
        }
    }

    fun d(tag: String?, msg: String) {
        if (BuildConfig.DEBUG) {
            Log.d(tag, msg)
        }
    }

    fun w(tag: String?, msg: String) {
        if (BuildConfig.DEBUG) {
            Log.w(tag, msg)
        }
    }

    fun w(tag: String?, msg: String?, tr: Throwable?) {
        if (BuildConfig.DEBUG) {
            Log.w(tag, msg, tr)
        }
    }

    fun w(tag: String?, tr: Throwable?) {
        if (BuildConfig.DEBUG) {
            Log.w(tag, tr)
        }
    }

    fun i(tag: String?, msg: String) {
        if (BuildConfig.DEBUG) {
            Log.i(tag, msg)
        }
    }

    fun v(tag: String?, msg: String) {
        if (BuildConfig.DEBUG) {
            Log.v(tag, msg)
        }
    }
}