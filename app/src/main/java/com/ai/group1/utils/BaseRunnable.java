package com.ai.group1.utils;

public abstract class BaseRunnable implements Runnable{

    /***创建任务的场景：Activity、Fragment、View、Dialog ext ***/
    private String sceneName;

    public BaseRunnable(String sceneName){
        this.sceneName = sceneName;
    }

    /**
     * 获取当前任务的场景
     * @return
     */
    public String getSceneName(){
        return sceneName;
    }
}
