package com.ai.group1.utils;

import android.os.Looper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;


/**
 * author: Sunday
 * scene:  线程池的管理类
 * time :  2022.8.16
 */
public class ThreadPoolManager {

    //# 通用的thread pool
    public static IThreadPool commonThreadPool = createThreadPool(new IOStreamThreadPool());

    public static <T extends IThreadPool> IThreadPool createThreadPool(T target){
        final IThreadPool pool = ThreadPoolFactory.newInstance(target);
        pool.createThreadPool();
        return pool;
    }


    public static IThreadPool newInstance(Object target){
        final InvocationHandler handler = new ThreadPoolInvocationHandler(target);
        return (IThreadPool) Proxy.newProxyInstance(target.getClass().getClassLoader()
                ,target.getClass().getInterfaces(), handler);
    }
    /**
     * 查看当前线程是否是主线程
     * @return
     */
    public static boolean checkMainThread(){
        Thread thread = Thread.currentThread();
        return Looper.getMainLooper().getThread() == thread;
    }
}
