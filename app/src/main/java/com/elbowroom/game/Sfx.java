package com.elbowroom.game;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;
import android.os.Vibrator;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Random;

/**
 * All sound is synthesised on first launch, saved as small WAV files in the cache folder and played
 * through SoundPool. Safe to call before (or without) {@link #start}: nothing happens.
 */
public final class Sfx {
    private Sfx() {}

    public static final int TAP = 0, POP = 1, BOING = 2, COIN = 3, HIT = 4, LOSE = 5, WIN = 6, TICK = 7, HONK = 8, SPLASH = 9,
            WHOOSH = 10, BOOM = 11, MOO = 12, DRUM = 13, HAT = 14, BUZZ = 15, CHOMP = 16, SQUEAK = 17, BELL = 18, CRASH = 19,
            CHOP = 20, N0 = 21, N1 = 22, N2 = 23, N3 = 24, COUNT = 25, GO = 26, FANFARE = 27, SONG_MENU = 28, SONG_GAME = 29;
    private static final int TOTAL = 30, RATE = 22050, VERSION = 1;
    private static final float[] VOL = {0.4f, 0.55f, 0.5f, 0.45f, 0.7f, 0.5f, 0.6f, 0.35f, 0.8f, 0.6f, 0.35f, 0.9f, 0.8f, 0.8f, 0.3f,
            0.5f, 0.7f, 0.5f, 0.45f, 0.7f, 0.55f, 0.6f, 0.6f, 0.6f, 0.6f, 0.5f, 0.7f, 0.7f, 0.3f, 0.26f};

    public static boolean sound = true, music = true, buzz = true;
    private static volatile SoundPool pool;
    private static final int[] ids = new int[TOTAL];
    private static final boolean[] ready = new boolean[TOTAL];
    private static final long[] lastAt = new long[TOTAL];
    private static Vibrator vib;
    private static int song = -1, stream;

    public static void start(Context context) {
        if (pool != null) return;
        final Context app = context.getApplicationContext();
        vib = (Vibrator) app.getSystemService(Context.VIBRATOR_SERVICE);
        final SoundPool p = new SoundPool.Builder().setMaxStreams(10).setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        p.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override
            public void onLoadComplete(SoundPool sp, int id, int status) {
                if (status != 0 || sp != pool) return;
                synchronized (ids) {
                    for (int i = 0; i < TOTAL; i++) if (ids[i] == id) {
                        ready[i] = true;
                        if (i == song) playSong(i);
                    }
                }
            }
        });
        pool = p;
        Thread th = new Thread("synth") {
            @Override
            public void run() {
                for (int i = 0; i < TOTAL; i++) {
                    try {
                        File f = new File(app.getCacheDir(), "s" + VERSION + "_" + i + ".wav");
                        if (!f.exists() || f.length() < 100) write(f, make(i));
                        if (pool != p) return;
                        // The lock keeps the "loaded" callback from overtaking this assignment.
                        synchronized (ids) {
                            ids[i] = p.load(f.getPath(), 1);
                        }
                    } catch (Exception e) {
                        // A full disk only costs us sound, never the game.
                    }
                }
            }
        };
        th.setPriority(Thread.MIN_PRIORITY);
        th.start();
    }

    public static void stop() {
        SoundPool p = pool;
        pool = null;
        for (int i = 0; i < TOTAL; i++) ready[i] = false;
        stream = 0;
        if (p != null) p.release();
    }

    public static void pause() {
        if (pool != null) pool.autoPause();
    }

    public static void resume() {
        if (pool != null) pool.autoResume();
    }

    public static void play(int id) {
        SoundPool p = pool;
        if (p == null || !sound || !ready[id]) return;
        long now = SystemClock.uptimeMillis();
        if (now - lastAt[id] < 35) return;
        lastAt[id] = now;
        p.play(ids[id], VOL[id], VOL[id], 1, 0, 1);
    }

    /** Switches the background tune; -1 for silence. */
    public static void tune(int id) {
        if (!music) id = -1;
        if (id == song) return;
        song = id;
        if (pool != null && stream != 0) pool.stop(stream);
        stream = 0;
        if (id >= 0 && pool != null && ready[id]) playSong(id);
    }

    private static void playSong(int id) {
        if (stream == 0) stream = pool.play(ids[id], VOL[id], VOL[id], 5, -1, 1);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(int ms) {
        try {
            if (buzz && vib != null && vib.hasVibrator()) vib.vibrate(ms);
        } catch (RuntimeException e) {
            // Some phones forbid vibration in battery-saver mode.
        }
    }

    // ---------------------------------------------------------------- synthesis

    private static float[] buf;
    private static final Random rnd = new Random(5);

    private static short[] make(int id) {
        switch (id) {
            case TAP: len(0.05f); tone(0, 0.05f, 620, 420, 0, 0.7f); break;
            case POP: len(0.09f); tone(0, 0.09f, 380, 980, 0, 0.8f); break;
            case BOING: len(0.24f); tone(0, 0.24f, 190, 520, 1, 0.8f); break;
            case COIN: len(0.24f); tone(0, 0.07f, 988, 988, 2, 0.4f); tone(0.07f, 0.17f, 1319, 1319, 2, 0.4f); break;
            case HIT: len(0.18f); noise(0, 0.1f, 0.35f, 0.7f); tone(0, 0.18f, 210, 70, 1, 0.8f); break;
            case LOSE: len(0.5f); tone(0, 0.16f, 392, 370, 1, 0.6f); tone(0.15f, 0.16f, 311, 293, 1, 0.6f); tone(0.3f, 0.2f, 233, 130, 1, 0.7f); break;
            case WIN: len(0.44f); tone(0, 0.1f, 523, 523, 2, 0.35f); tone(0.1f, 0.1f, 659, 659, 2, 0.35f); tone(0.2f, 0.24f, 784, 784, 2, 0.4f); break;
            case TICK: len(0.03f); tone(0, 0.03f, 1500, 1100, 0, 0.7f); break;
            case HONK: len(0.42f); tone(0, 0.42f, 330, 262, 3, 0.6f); tone(0, 0.42f, 349, 277, 3, 0.35f); break;
            case SPLASH: len(0.4f); noise(0, 0.4f, 0.16f, 0.9f); tone(0, 0.2f, 500, 160, 0, 0.35f); break;
            case WHOOSH: len(0.2f); noise(0, 0.2f, 0.3f, 0.6f); break;
            case BOOM: len(0.7f); noise(0, 0.7f, 0.07f, 1.4f); tone(0, 0.5f, 120, 34, 0, 0.9f); break;
            case MOO: len(0.8f); tone(0, 0.8f, 175, 128, 3, 0.45f); tone(0, 0.8f, 177, 130, 1, 0.5f); break;
            case DRUM: len(0.2f); tone(0, 0.2f, 170, 55, 0, 1); noise(0, 0.03f, 0.5f, 0.4f); break;
            case HAT: len(0.05f); noise(0, 0.05f, 0.95f, 0.5f); break;
            case BUZZ: len(0.26f); tone(0, 0.26f, 118, 108, 3, 0.5f); break;
            case CHOMP: len(0.2f); noise(0, 0.06f, 0.4f, 0.9f); tone(0, 0.07f, 300, 120, 1, 0.6f); noise(0.1f, 0.07f, 0.3f, 0.8f); break;
            case SQUEAK: len(0.16f); tone(0, 0.08f, 900, 1600, 0, 0.6f); tone(0.08f, 0.08f, 1600, 1100, 0, 0.6f); break;
            case BELL: len(0.5f); tone(0, 0.5f, 1175, 1175, 0, 0.5f); tone(0, 0.3f, 2637, 2637, 0, 0.22f); break;
            case CRASH: len(0.6f); noise(0, 0.6f, 0.8f, 0.6f); tone(0, 0.2f, 2300, 1900, 0, 0.3f); tone(0.09f, 0.2f, 2900, 2500, 0, 0.3f); break;
            case CHOP: len(0.1f); noise(0, 0.05f, 0.4f, 0.9f); tone(0, 0.1f, 260, 130, 1, 0.6f); break;
            case N0: len(0.32f); tone(0, 0.32f, 392, 392, 1, 0.8f); break;
            case N1: len(0.32f); tone(0, 0.32f, 494, 494, 1, 0.8f); break;
            case N2: len(0.32f); tone(0, 0.32f, 587, 587, 1, 0.8f); break;
            case N3: len(0.32f); tone(0, 0.32f, 784, 784, 1, 0.8f); break;
            case COUNT: len(0.14f); tone(0, 0.14f, 440, 440, 2, 0.45f); break;
            case GO: len(0.4f); tone(0, 0.4f, 880, 880, 2, 0.45f); break;
            case FANFARE: len(1.3f);
                float[] f = {523, 523, 523, 698, 880, 784, 880, 1047};
                float[] at = {0, 0.12f, 0.24f, 0.36f, 0.54f, 0.7f, 0.8f, 0.92f};
                for (int i = 0; i < 8; i++) tone(at[i], i == 7 ? 0.38f : 0.15f, f[i], f[i], 2, 0.35f);
                break;
            case SONG_MENU: song(104, new int[]{0, 9, 5, 7, 0, 4, 5, 7}, false); break;
            default: song(132, new int[]{9, 5, 0, 7, 9, 5, 2, 4}, true); break;
        }
        short[] out = new short[buf.length];
        float peak = 0.01f;
        for (float v : buf) peak = Math.max(peak, Math.abs(v));
        float k = 30000 / Math.max(peak, id >= SONG_MENU ? 0.01f : 0.8f);
        for (int i = 0; i < out.length; i++) out[i] = (short) (buf[i] * k);
        buf = null;
        return out;
    }

    private static void len(float s) {
        buf = new float[(int) (s * RATE)];
    }

    /** wave: 0 sine, 1 triangle, 2 square, 3 reedy pulse. */
    private static void tone(float at, float dur, float f0, float f1, int wave, float amp) {
        int o = (int) (at * RATE), m = (int) (dur * RATE);
        double ph = 0;
        for (int i = 0; i < m && o + i < buf.length; i++) {
            float q = (float) i / m;
            ph += (f0 + (f1 - f0) * q) / RATE;
            double p = ph - Math.floor(ph);
            double v = wave == 0 ? Math.sin(p * 2 * Math.PI) : wave == 1 ? 4 * Math.abs(p - 0.5) - 1 : wave == 2 ? p < 0.5 ? 1 : -1
                    : (p < 0.22 ? 1 : -0.3) + 0.4 * Math.sin(p * 6 * Math.PI);
            float env = Math.min(1, i / 60f) * (1 - q) * (wave == 3 ? 1.6f - q * 0.6f : 1);
            buf[o + i] += v * env * amp;
        }
    }

    private static void noise(float at, float dur, float bright, float amp) {
        int o = (int) (at * RATE), m = (int) (dur * RATE);
        float low = 0;
        for (int i = 0; i < m && o + i < buf.length; i++) {
            low += (rnd.nextFloat() * 2 - 1 - low) * bright;
            float q = 1 - (float) i / m;
            buf[o + i] += low * q * q * amp * (bright < 0.2f ? 2.2f : 1.2f);
        }
    }

    /** Eight bars of cheerful loop over the given chord roots (semitones above C). */
    private static void song(int bpm, int[] roots, boolean busy) {
        float beat = 60f / bpm;
        len(beat * 4 * roots.length);
        Random r = new Random(busy ? 21 : 8);
        int[] major = {0, 4, 7, 12}, minor = {0, 3, 7, 12}, pent = {0, 2, 4, 7, 9, 12, 14};
        int mel = 3;
        for (int b = 0; b < roots.length; b++) {
            int root = roots[b];
            int[] ch = root == 9 || root == 2 || root == 4 ? minor : major;
            for (int e = 0; e < 8; e++) {
                float at = (b * 4 + e * 0.5f) * beat;
                if (e % 2 == 0 || busy) tone(at, beat * 0.42f, hz(root - 24 + (e % 4 == 2 ? 12 : 0)), hz(root - 24 + (e % 4 == 2 ? 12 : 0)), 1, 0.55f);
                tone(at, beat * 0.3f, hz(root + ch[(e * (busy ? 3 : 1)) % 4]), hz(root + ch[(e * (busy ? 3 : 1)) % 4]), 2, 0.09f);
                if (r.nextInt(10) < (busy ? 6 : 5)) {
                    mel = Math.max(0, Math.min(6, mel + r.nextInt(5) - 2));
                    tone(at, beat * (r.nextInt(3) == 0 ? 0.9f : 0.45f), hz(12 + pent[mel]), hz(12 + pent[mel]), 0, 0.3f);
                }
                if (e % 4 == 0) tone(at, 0.13f, 150, 48, 0, 0.7f);
                if (e % 4 == 2) noise(at, 0.09f, 0.6f, 0.28f);
                noise(at, 0.03f, 0.95f, busy ? 0.16f : 0.09f);
            }
        }
    }

    private static float hz(int semi) {
        return (float) (261.63 * Math.pow(2, semi / 12.0));
    }

    private static void write(File f, short[] pcm) throws Exception {
        int n = pcm.length * 2;
        byte[] b = new byte[44 + n];
        put(b, 0, 0x46464952, 4);
        put(b, 4, 36 + n, 4);
        put(b, 8, 0x45564157, 4);
        put(b, 12, 0x20746d66, 4);
        put(b, 16, 16, 4);
        put(b, 20, 1, 2);
        put(b, 22, 1, 2);
        put(b, 24, RATE, 4);
        put(b, 28, RATE * 2, 4);
        put(b, 32, 2, 2);
        put(b, 34, 16, 2);
        put(b, 36, 0x61746164, 4);
        put(b, 40, n, 4);
        for (int i = 0; i < pcm.length; i++) put(b, 44 + i * 2, pcm[i], 2);
        File tmp = new File(f.getPath() + ".tmp");
        FileOutputStream o = new FileOutputStream(tmp);
        try {
            o.write(b);
        } finally {
            o.close();
        }
        tmp.renameTo(f);
    }

    private static void put(byte[] b, int at, int v, int bytes) {
        for (int i = 0; i < bytes; i++) b[at + i] = (byte) (v >> i * 8);
    }
}
