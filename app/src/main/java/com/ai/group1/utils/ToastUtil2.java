package com.ai.group1.utils;

import android.content.Context;
import android.text.TextUtils;
import android.widget.Toast;

/**
 * @author lq
 * @since 2016/10/12 14:02
 */
public class ToastUtil2 {
    private static String oldMsg ;
    private static Toast toast = null ;
    private static long oneTime = 0 ;
    private static long twoTime = 0 ;

    public static void showToast(int resId) {
        showToast(AppUtil.getContext(), AppUtil.getContext().getString(resId));
    }
    public static void showToast(String message) {
        showToast(AppUtil.getContext(), message, Toast.LENGTH_SHORT);
    }

    public static void showToast(final Context context, final String message, final int duration){
        try {
            if (TextUtils.isEmpty(message)) {
                return;
            }

            ThreadScheduler.post2MainThread(new Runnable() {
                @Override
                public void run() {
                    if (toast == null) {
                        toast = Toast.makeText(AppUtil.getContext(), message, duration);
                        toast.show();
                        oneTime = System.currentTimeMillis();
                    } else {
                        twoTime = System.currentTimeMillis();
                        if (message.equals(oldMsg)) {
                            if (twoTime - oneTime > Toast.LENGTH_SHORT) {
                                toast.show();
                            }
                        } else {
                            oldMsg = message;
                            toast.setText(message);
                            toast.show();
                        }
                    }
                    oneTime = twoTime;
                }
            });
        } catch (Exception e) {

        }
    }

    public static void showToast(Context context, String message){
        try {
            showToast(context, message, Toast.LENGTH_SHORT);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
