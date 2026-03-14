package com.ai.group1.utils;

public class UIHelper {
    public static String getString(int strId) {
        return AppUtil.getContext().getResources().getString(strId);
    }
    public static String getString(int strId, Object... formatArgs) {
        try {
            return AppUtil.getContext().getResources().getString(strId, formatArgs);
        } catch (Exception e) {
            return "";
        }
    }
}
