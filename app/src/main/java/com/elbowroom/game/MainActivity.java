package com.elbowroom.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class MainActivity extends Activity implements Shell.Host {
    private static final int SONGS = 7;
    private GameView view;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        prefs = getSharedPreferences("elbowroom", MODE_PRIVATE);
        Art.init(getAssets());
        Shell shell = new Shell(this, System.nanoTime());
        PackageManager pm = getPackageManager();
        shell.maxTouches = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_JAZZHAND) ? 10
                : pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_DISTINCT) ? 2 : 1;
        view = new GameView(this, shell);
        setContentView(view);
        Sfx.start(this);
    }

    // ---------------------------------------------------------------- what the game needs from the phone

    @Override
    public int get(String key, int fallback) {
        return prefs.getInt(key, fallback);
    }

    @Override
    public void put(String key, int value) {
        if (!prefs.contains(key) || prefs.getInt(key, 0) != value) prefs.edit().putInt(key, value).apply();
    }

    @Override
    public String text(String key, String fallback) {
        return prefs.getString(key, fallback);
    }

    @Override
    public void text(String key, String fallback, String value) {
        if (value.equals(fallback)) prefs.edit().remove(key).apply();
        else prefs.edit().putString(key, value).apply();
    }

    @Override
    public Bitmap preview(int id) {
        try {
            InputStream in = getAssets().open("thumb/" + id + ".webp");
            try {
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inPreferredConfig = Bitmap.Config.RGB_565;
                return BitmapFactory.decodeStream(in, null, o);
            } finally {
                in.close();
            }
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public void askName(final int player, String now) {
        final EditText field = new EditText(this);
        field.setText(Tr.t(now));
        field.selectAll();
        field.setSingleLine();
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        // Without this flag the keyboard would cover the whole landscape screen.
        field.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(10)});
        AlertDialog d = new AlertDialog.Builder(this).setTitle(Tr.t("What is your name?")).setView(field)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        view.shell.named(player, field.getText().toString());
                    }
                }).setNegativeButton(Tr.t("CANCEL"), null).create();
        d.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                immersive();
            }
        });
        if (d.getWindow() != null) d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        d.show();
    }

    @Override
    public void pickSongs() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try {
            startActivityForResult(i, SONGS);
        } catch (ActivityNotFoundException e) {
            // A phone without a file picker: the built-in music stays.
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != SONGS || result != RESULT_OK || data == null) return;
        List<Uri> picked = new ArrayList<>();
        ClipData many = data.getClipData();
        if (many != null) for (int k = 0; k < many.getItemCount(); k++) picked.add(many.getItemAt(k).getUri());
        else if (data.getData() != null) picked.add(data.getData());
        List<String> songs = new ArrayList<>();
        for (Uri u : picked) {
            try {
                // Keeps the permission after the app is closed.
                getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException e) {
                // Then the song works until the app is closed.
            }
            songs.add(u.toString());
        }
        view.shell.songs(songs);
    }

    // ---------------------------------------------------------------- life of the app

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
