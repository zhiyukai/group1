package com.ai.group1.utils;


import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;

/**
 * author: Sunday
 * scene:
 * time :
 */
public interface IThreadPool {

    //# 创建线程池
    void createThreadPool();

    //# 关闭线程池
    void closeThreadPool();

    //# 添加任务到线程池(Runnable,Callable,FutureTask)
    void addTask(Runnable task);

    <T> void addTask(Callable<T> callable);
    <T> Future<T> addTask(Runnable task, T response);
    <T> Future<T> addTask(Callable<T> task,T response);

    //# 线程池移除任务
    void removeTask(Runnable task);

    //# 获取当前线程池中活跃线程数
    int getActiveThreadCount();

    //# 修改核心线程数
    void setCorePoolSize(int corePoolSize);

    //# 修改最大线程数
    void setMaximumPoolSize(int maximumPoolSize);

    //# 设置任务队列容量(可以通过修改LinkedBlockingQueue中的capacity，需要先取消掉final关键字)
    void setTaskQueueCapacity(int capacity);

    //# 获取当前的线程池对象
    Executor getExecutorService();
}
