package com.elbowroom.game;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** Darkness with round lamps in it, computed on a coarse grid and laid over the picture. */
public final class Lights {
    private final int w, h, night;
    private final float[] v;
    private final int[] p;
    private final Bitmap b;
    private float sx, sy;

    /** Grid of w x h cells; night is the colour of the dark. */
    public Lights(int w, int h, int night) {
        this.w = w;
        this.h = h;
        this.night = night & 0xFFFFFF;
        v = new float[w * h];
        p = new int[w * h];
        b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    }

    /** Starts a new picture of ww x hh units; base is how much can be seen without any lamp. */
    public void begin(float ww, float hh, float base) {
        sx = ww / w;
        sy = hh / h;
        java.util.Arrays.fill(v, base);
    }

    public void lamp(float x, float y, float r, float power) {
        int a0 = Math.max(0, (int) ((x - r) / sx)), a1 = Math.min(w - 1, (int) ((x + r) / sx)), b0 = Math.max(0, (int) ((y - r) / sy)), b1 = Math.min(h - 1, (int) ((y + r) / sy));
        float k = 1 / (r * r);
        for (int j = b0; j <= b1; j++) {
            float dy = (j + 0.5f) * sy - y;
            for (int i = a0; i <= a1; i++) {
                float dx = (i + 0.5f) * sx - x, d = 1 - (dx * dx + dy * dy) * k;
                if (d > 0) v[i + j * w] += d * d * power;
            }
        }
    }

    public void draw(Canvas c, float ww, float hh, int strength) {
        for (int k = 0; k < v.length; k++) p[k] = (int) ((1 - Math.min(1, v[k])) * strength) << 24 | night;
        b.setPixels(p, 0, w, 0, 0, w, h);
        Art.image(c, b, 0, 0, ww, hh);
    }
}
