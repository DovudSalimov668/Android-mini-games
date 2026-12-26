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
import android.hardware.input.InputManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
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
        android.app.ActivityManager.MemoryInfo m = new android.app.ActivityManager.MemoryInfo();
        ((android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(m);
        Shell.strong = m.totalMem > 3700000000L && Runtime.getRuntime().availableProcessors() >= 8;
        Shell shell = new Shell(this, System.nanoTime());
        PackageManager pm = getPackageManager();
        shell.maxTouches = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_JAZZHAND) ? 10
                : pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_DISTINCT) ? 2 : 1;
        view = new GameView(this, shell);
        setContentView(view);
        ((InputManager) getSystemService(INPUT_SERVICE)).registerInputDeviceListener(devices, null);
        Sfx.start(this);
        Voice.start(this);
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
            // The pictures of the School have words in them.
            InputStream in = getAssets().open((Tr.ru && id >= Games.LEARN ? "thumb/ru/" : "thumb/") + id + ".webp");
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
        Voice.quiet();
        super.onPause();
    }

    /** Notices when a controller is switched off. */
    private final InputManager.InputDeviceListener devices = new InputManager.InputDeviceListener() {
        @Override
        public void onInputDeviceAdded(int id) {}

        @Override
        public void onInputDeviceRemoved(int id) {
            cross.remove(id);
            view.shell.pads.gone(id);
        }

        @Override
        public void onInputDeviceChanged(int id) {}
    };

    @Override
    protected void onDestroy() {
        ((InputManager) getSystemService(INPUT_SERVICE)).unregisterInputDeviceListener(devices);
        if (isFinishing()) {
            Sfx.stop();
            Voice.stop();
        }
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

    // ---------------------------------------------------------------- game controllers

    /** Cross and triggers of each controller, as they arrive as keys or as axes. */
    private final android.util.SparseArray<float[]> cross = new android.util.SparseArray<float[]>();

    private float[] cross(int dev) {
        float[] q = cross.get(dev);
        if (q == null) cross.put(dev, q = new float[8]);
        return q;
    }

    private static int button(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_BUTTON_A: return Pads.A;
            case KeyEvent.KEYCODE_BUTTON_B: return Pads.B;
            case KeyEvent.KEYCODE_BUTTON_X: return Pads.X;
            case KeyEvent.KEYCODE_BUTTON_Y: return Pads.Y;
            case KeyEvent.KEYCODE_BUTTON_L1:
            case KeyEvent.KEYCODE_BUTTON_L2: return Pads.L;
            case KeyEvent.KEYCODE_BUTTON_R1:
            case KeyEvent.KEYCODE_BUTTON_R2: return Pads.R;
            case KeyEvent.KEYCODE_BUTTON_START: return Pads.START;
            case KeyEvent.KEYCODE_BUTTON_SELECT: return Pads.SELECT;
            default: return -1;
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int code = e.getKeyCode(), b = button(code), dev = e.getDeviceId();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (b >= 0) {
            if (e.getRepeatCount() == 0) view.shell.pads.key(dev, b, down);
            return true;
        }
        if (code >= KeyEvent.KEYCODE_DPAD_UP && code <= KeyEvent.KEYCODE_DPAD_RIGHT && e.isFromSource(InputDevice.SOURCE_GAMEPAD)) {
            float[] q = cross(dev);
            if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN) q[1] = !down ? 0 : code == KeyEvent.KEYCODE_DPAD_UP ? -1 : 1;
            else q[0] = !down ? 0 : code == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1;
            sticks(dev, q);
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent e) {
        if (!e.isFromSource(InputDevice.SOURCE_JOYSTICK) || e.getActionMasked() != MotionEvent.ACTION_MOVE) return super.dispatchGenericMotionEvent(e);
        int dev = e.getDeviceId();
        float[] q = cross(dev);
        q[2] = e.getAxisValue(MotionEvent.AXIS_X);
        q[3] = e.getAxisValue(MotionEvent.AXIS_Y);
        q[4] = e.getAxisValue(MotionEvent.AXIS_HAT_X);
        q[5] = e.getAxisValue(MotionEvent.AXIS_HAT_Y);
        sticks(dev, q);
        // Triggers of many controllers are only axes.
        for (int k = 0; k < 2; k++) {
            float v = Math.max(e.getAxisValue(k == 0 ? MotionEvent.AXIS_LTRIGGER : MotionEvent.AXIS_RTRIGGER), e.getAxisValue(k == 0 ? MotionEvent.AXIS_BRAKE : MotionEvent.AXIS_GAS));
            boolean on = v > (q[6 + k] > 0 ? 0.3f : 0.5f);
            if (on != q[6 + k] > 0) view.shell.pads.key(dev, k == 0 ? Pads.L : Pads.R, on);
            q[6 + k] = on ? 1 : 0;
        }
        view.shell.pads.axes(dev, x(q), y(q), e.getAxisValue(MotionEvent.AXIS_Z));
        return true;
    }

    private static float x(float[] q) {
        return q[0] != 0 ? q[0] : q[4] != 0 ? q[4] : q[2];
    }

    private static float y(float[] q) {
        return q[1] != 0 ? q[1] : q[5] != 0 ? q[5] : q[3];
    }

    private void sticks(int dev, float[] q) {
        view.shell.pads.axes(dev, x(q), y(q), 0);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (!view.shell.back()) super.onBackPressed();
    }
}
