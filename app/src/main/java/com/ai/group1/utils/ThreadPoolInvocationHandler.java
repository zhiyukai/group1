package com.ai.group1.utils;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * author: Sunday
 * scene:
 * time :
 */
public class ThreadPoolInvocationHandler implements InvocationHandler {

    private Object target;

    public ThreadPoolInvocationHandler(Object target){
        this.target = target;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        return method.invoke(target,args);
    }
}
