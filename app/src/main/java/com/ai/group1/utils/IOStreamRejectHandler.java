package com.ai.group1.utils;

import android.util.Log;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * author: Sunday
 * scene:
 * time :
 */
public class IOStreamRejectHandler implements RejectedExecutionHandler {

    private final String TAG = "IOStreamRejectHandle";

    @Override
    public void rejectedExecution(Runnable runnable, ThreadPoolExecutor executor) {
        //# 获取已经完成的任务数量
        final long complicateTaskCount = executor.getCompletedTaskCount();
        //# 获取当前活跃的线程数
        final long activeThreadCount = executor.getActiveCount();
        //# 获取线程工厂
        final ThreadFactory factory = executor.getThreadFactory();
        String sceneName = "未知";
        if (runnable instanceof BaseRunnable){
            sceneName = ((BaseRunnable)runnable).getSceneName();
        }
        final String logContent = "rejectedExecution: sceneName = " + sceneName
                + ",complicateTaskCount = " + complicateTaskCount
                + ",activeThreadCount = " + activeThreadCount
                + ",threadFactoryName = " + (null != factory ? factory.getClass().getSimpleName() : "未知");

        Log.e(TAG, logContent);

    }
}
