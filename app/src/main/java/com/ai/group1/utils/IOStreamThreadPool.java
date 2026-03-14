package com.ai.group1.utils;


import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class IOStreamThreadPool implements IThreadPool {

    /***任务队列最大容量***/
    private final int DEFAULT_QUEUE_CAPACITY = 1024;
    /***核心线程数***/
    private int corePoolSize;
    /***最大线程数***/
    private int maximumPoolSize;
    /***非核心线程等待任务时间***/
    private final int TIME_KEEP_ALIVE = 15;

    private ThreadPoolExecutor executor;


    @Override
    public void createThreadPool() {
        //# 创建线程工厂
        final ThreadFactory factory = new IOStreamThreadFactory();
        //# 任务队列
        final BlockingQueue<Runnable> queue = new LinkedBlockingDeque<>(DEFAULT_QUEUE_CAPACITY);
        //# 获取CPU核心线程数
        final int cpuCount = Runtime.getRuntime().availableProcessors();
        //# 核心线程数
        corePoolSize = cpuCount + 1;
        //# 最大线程数
        maximumPoolSize = cpuCount * 2 + 1;

        executor = new ThreadPoolExecutor(corePoolSize,
                maximumPoolSize,
                TIME_KEEP_ALIVE,
                TimeUnit.SECONDS,
                queue,
                factory,new IOStreamRejectHandler());
        executor.allowCoreThreadTimeOut(true);
    }

    @Override
    public void closeThreadPool() {
        if (null != executor && !executor.isShutdown()) {
            //# 暂停接收新任务，暂停执行老任务
            executor.shutdownNow();
        }
    }

    @Override
    public void addTask(Runnable task) {
        if (null != executor && task != null){
            executor.execute(task);
        }
    }

    @Override
    public <T> void addTask(Callable<T> callable) {
        final FutureTask<T> futureTask = new FutureTask<>(callable);
        if (null != executor && futureTask != null){
            executor.execute(futureTask);
        }
    }

    @Override
    public <T> Future<T> addTask(Runnable task, T response) {
        if (null != executor && task != null){
            return executor.submit(task,response);
        }
        return null;
    }

    @Override
    public <T> Future<T> addTask(Callable<T> task, T response) {
        if (null != executor && task != null){
            return executor.submit(task);
        }
        return null;
    }

    @Override
    public void removeTask(Runnable task) {
         if (null != executor && null != executor.getQueue()){
            executor.getQueue().remove(task);
        }
    }

    @Override
    public int getActiveThreadCount() {
        return null != executor ? executor.getActiveCount() : 0;
    }

    @Override
    public void setCorePoolSize(int corePoolSize) {
        if (null != executor){
            executor.setCorePoolSize(corePoolSize);
        }
    }

    @Override
    public void setMaximumPoolSize(int maximumPoolSize) {
        if (null != executor){
            executor.setMaximumPoolSize(maximumPoolSize);
        }
    }

    @Override
    public void setTaskQueueCapacity(int capacity) {
        // TODO: 2022/9/1 暂时不知道怎么处理，晚点加
    }

    @Override
    public Executor getExecutorService() {
        return executor;
    }
}
