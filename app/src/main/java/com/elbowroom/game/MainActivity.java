package com.elbowroom.game;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

public final class MainActivity extends Activity {
    private GameView view;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        final SharedPreferences prefs = getSharedPreferences("elbowroom", MODE_PRIVATE);
        Shell shell = new Shell(new Shell.Store() {
            @Override
            public int get(String key, int fallback) {
                return prefs.getInt(key, fallback);
            }

            @Override
            public void put(String key, int value) {
                if (prefs.getInt(key, Integer.MIN_VALUE) != value) prefs.edit().putInt(key, value).apply();
            }
        }, System.nanoTime());
        PackageManager pm = getPackageManager();
        shell.maxTouches = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_JAZZHAND) ? 10
                : pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_DISTINCT) ? 2 : 1;
        view = new GameView(this, shell);
        setContentView(view);
        Sfx.start(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        immersive();
        Sfx.resume();
        view.setRunning(true);
    }

    @Override
    protected void onPause() {
        view.shell.setPaused(true);
        view.setRunning(false);
        Sfx.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) Sfx.stop();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) immersive();
    }

    /** Hides the EMUI / Android navigation bar so that nobody presses Home with an elbow. */
    @SuppressWarnings("deprecation")
    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (!view.shell.back()) super.onBackPressed();
    }
}
