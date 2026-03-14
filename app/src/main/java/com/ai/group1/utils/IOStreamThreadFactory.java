package com.ai.group1.utils;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * author: Sunday
 * scene:  IO操作线程池的线程工厂类
 * time :  2022.9.1
 */
public class IOStreamThreadFactory implements ThreadFactory {
    private final AtomicInteger threadCount = new AtomicInteger(1);

    @Override
    public Thread newThread(Runnable runnable) {
        String sceneName = "未知";
        if (runnable instanceof BaseRunnable){
            sceneName = ((BaseRunnable)runnable).getSceneName();
        }
        final Thread thread = new Thread(null, runnable, ("IOStreamThreadFactory-thread-" + sceneName + threadCount.getAndIncrement()), -512 * 1024); //new Thread(runnable);
        //thread.setName("IOStreamThreadFactory-thread-" + sceneName + threadCount.getAndIncrement());
        //# 设置非守护线程
        if (thread.isDaemon()) {
            thread.setDaemon(false);
        }
        // 设置线程优先级
        if (thread.getPriority() != Thread.NORM_PRIORITY) {
            thread.setPriority(Thread.NORM_PRIORITY);
        }
        return thread;
    }
}
