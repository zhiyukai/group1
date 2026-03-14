package com.ai.group1.utils

import android.os.AsyncTask
import android.os.Build
import android.os.Looper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

/**
 * scene : 线程池调度员
 * author: YChao
 * date  : 2024/3/6
 *
 * copy Tasks.java 中的方法到ThreadScheduler中
 */
object ThreadScheduler {


    @JvmStatic
    fun post2Thread(r: Runnable): Job {
        return LesparkGlobalScope.doIOLaunch {
            r.run()
        }
    }

    @JvmStatic
    fun post2MainThread(r: Runnable): Job {
        return LesparkGlobalScope.doLaunch {
            r.run()
        }
    }

    @JvmStatic
    fun postDelayed2Thread(r: Runnable, delayMillis: Long): Job {
        val job = LesparkGlobalScope.doIOLaunch {
            delay(delayMillis)
            r.run()
        }
        return job
    }


    @JvmStatic
    fun postDelayed2MainThread(r: Runnable, delayMillis: Long): Job {
        val job = LesparkGlobalScope.doLaunch {
            delay(delayMillis)
            r.run()
        }
        return job
    }

    @JvmStatic
    fun runTaskInThreadPool(task: Runnable?) {
        LesparkGlobalScope.doIOLaunch {
            task?.run()
        }
    }


    @JvmStatic
    fun <T> executeAsyncTask(asyncTask: AsyncTask<T, *, *>?, vararg params: T) {
        if (asyncTask == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) asyncTask.executeOnExecutor(
                ThreadPoolManager.commonThreadPool.executorService,
                *params
            )
            else {
                asyncTask.execute(*params)
            }
        } catch (e: Exception) {
            LogUtils.e("executeAsyncTask", e.toString())
        }
    }

    @JvmStatic
    val isMainThread: Boolean
        get() = Thread.currentThread() === Looper.getMainLooper().thread
}
