package com.ai.group1.utils;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

/**
 * author: Sunday
 * scene:
 * time :
 */
public class ThreadPoolFactory {

    public static IThreadPool newInstance(Object target){
        final InvocationHandler handler = new ThreadPoolInvocationHandler(target);
        return (IThreadPool) Proxy.newProxyInstance(target.getClass().getClassLoader()
                ,target.getClass().getInterfaces(), handler);
    }
}
