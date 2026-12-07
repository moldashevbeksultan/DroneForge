package com.example.droneforge;

import android.app.Application;

import com.example.droneforge.utils.ThemeManager;

public class DroneForgeApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedMode(this);
    }
}
