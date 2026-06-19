package com.photoandvideoeditor;

import android.app.Application;
import android.os.StrictMode;

public class MyApplication extends Application {

    private static MyApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
    }

    public static MyApplication getInstance() {
        return instance;
    }
}
