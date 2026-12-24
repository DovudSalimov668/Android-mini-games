package com.elbowroom.game;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.ArrayDeque;
import java.util.Locale;

/**
 * Says English words. The phone's own voice is used when an English one is installed; otherwise the
 * recordings inside the app. Neither needs the internet. Without {@link #start} it is silent.
 */
public final class Voice {
    private Voice() {}

    private static Context app;
    private static TextToSpeech tts;
    private static volatile boolean phone;
    private static MediaPlayer mp;
    private static final ArrayDeque<String> queue = new ArrayDeque<String>();
    /** The last thing said, for tests. */
    static String last;

    public static void start(Context c) {
        if (tts != null) return;
        app = c.getApplicationContext();
        try {
            tts = new TextToSpeech(app, new TextToSpeech.OnInitListener() {
                @Override
                public void onInit(int status) {
                    phone = status == TextToSpeech.SUCCESS && english();
                }
            });
        } catch (RuntimeException e) {
            tts = null;
        }
    }

    /** Is there an English voice that works without the internet? */
    private static boolean english() {
        try {
            if (tts == null || tts.setLanguage(Locale.US) < TextToSpeech.LANG_AVAILABLE) return false;
            android.speech.tts.Voice v = tts.getVoice();
            if (v == null || v.isNetworkConnectionRequired() || v.getFeatures() != null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) return false;
            tts.setSpeechRate(0.85f);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String id) {}

                @Override
                public void onDone(String id) {}

                @Override
                public void onError(String id) {
                    // from now on the recordings of the app
                    phone = false;
                }
            });
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static void stop() {
        quiet();
        phone = false;
        if (tts != null) tts.shutdown();
        tts = null;
    }

    /** Falls silent, as when the app goes to the background. */
    public static void quiet() {
        queue.clear();
        close();
        try {
            if (tts != null) tts.stop();
        } catch (RuntimeException e) {
            // Nothing was being said.
        }
    }

    private static void close() {
        MediaPlayer m = mp;
        mp = null;
        if (m != null) m.release();
    }

    /** File name of a recording: letters and digits, everything else becomes one underscore. */
    public static String file(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("'", "").replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    public static void say(String s) {
        last = s;
        if (app == null || Sfx.soundVol == 0) return;
        quiet();
        Sfx.hush(0.7f + s.length() * 0.08f);
        if (phone) {
            try {
                Bundle b = new Bundle();
                b.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, Math.min(1, Sfx.soundVol / 8f));
                if (tts.speak(s, TextToSpeech.QUEUE_FLUSH, b, "word") == TextToSpeech.SUCCESS) return;
            } catch (RuntimeException e) {
                phone = false;
            }
        }
        // a phrase without a recording is put together from its words
        if (!recording(s)) {
            for (String w : s.split(" ")) queue.add(w);
            next();
        }
    }

    private static void next() {
        while (!queue.isEmpty()) if (recording(queue.poll())) return;
    }

    private static boolean recording(String s) {
        try {
            close();
            AssetFileDescriptor f = app.getAssets().openFd("say/" + file(s) + ".ogg");
            MediaPlayer m = new MediaPlayer();
            mp = m;
            m.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            try {
                m.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
            } finally {
                f.close();
            }
            float v = Math.min(1, Sfx.soundVol / 8f);
            m.setVolume(v, v);
            m.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer q) {
                    if (q == mp) q.start();
                }
            });
            m.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer q) {
                    if (q == mp) next();
                }
            });
            m.prepareAsync();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
