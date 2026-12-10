package com.smartparking.app;

import android.app.Application;

import com.smartparking.app.data.prefs.TokenStore;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        TokenStore.init(this);
    }
}
