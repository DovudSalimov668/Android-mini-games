package com.elbowroom.game;

import android.graphics.Canvas;

import java.util.Random;

/** Pooled particles and floating words. Nothing is allocated while a game is running. */
public final class Fx {
    private static final int N = 150, M = 14;
    private final float[] x = new float[N], y = new float[N], vx = new float[N], vy = new float[N],
            life = new float[N], max = new float[N], size = new float[N], grav = new float[N];
    private final int[] col = new int[N];
    private int next, nextWord;
    private final float[] wx = new float[M], wy = new float[M], wl = new float[M], wz = new float[M];
    private final String[] word = new String[M];
    private final int[] wc = new int[M];
    private final Random rnd = new Random(7);
    /** Screen shake left, in units. */
    public float shake;

    private void add(float px, float py, float pvx, float pvy, float l, float s, float g, int c) {
        int i = next;
        next = (next + 1) % N;
        x[i] = px; y[i] = py; vx[i] = pvx; vy[i] = pvy; life[i] = max[i] = l; size[i] = s; grav[i] = g; col[i] = c;
    }

    public void burst(float px, float py, int c, int count, float speed) {
        for (int i = 0; i < count; i++) {
            double a = rnd.nextFloat() * Math.PI * 2;
            float v = speed * (0.3f + rnd.nextFloat() * 0.7f);
            add(px, py, (float) Math.cos(a) * v, (float) Math.sin(a) * v, 0.35f + rnd.nextFloat() * 0.4f, 5 + rnd.nextFloat() * 8, 260, c);
        }
    }

    public void puff(float px, float py, int c) {
        add(px, py, rnd.nextFloat() * 40 - 20, rnd.nextFloat() * 40 - 30, 0.4f, 8 + rnd.nextFloat() * 6, 0, c);
    }

    public void confetti(float w) {
        add(rnd.nextFloat() * w, -20, rnd.nextFloat() * 80 - 40, 120 + rnd.nextFloat() * 120, 4.5f, 8 + rnd.nextFloat() * 7, 40,
                Art.COL[rnd.nextInt(4)]);
    }

    public void say(float px, float py, String s, float sz, int c) {
        int i = nextWord;
        nextWord = (nextWord + 1) % M;
        wx[i] = px; wy[i] = py; wl[i] = 0.9f; wz[i] = sz; word[i] = s; wc[i] = c;
    }

    public void update(float dt) {
        for (int i = 0; i < N; i++) {
            if (life[i] <= 0) continue;
            life[i] -= dt;
            vy[i] += grav[i] * dt;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
        }
        for (int i = 0; i < M; i++) {
            if (wl[i] <= 0) continue;
            wl[i] -= dt;
            wy[i] -= 42 * dt;
        }
        shake = Math.max(0, shake - dt * 45);
    }

    public void draw(Canvas c) {
        for (int i = 0; i < N; i++) {
            if (life[i] <= 0) continue;
            float k = life[i] / max[i];
            Art.circ(c, x[i], y[i], size[i] * (0.3f + 0.7f * k), col[i]);
        }
        for (int i = 0; i < M; i++) {
            if (wl[i] <= 0) continue;
            float in = Math.min(1, (0.9f - wl[i]) * 9);
            Art.otext(c, word[i], wx[i], wy[i], wz[i] * (0.5f + 0.5f * in) * (wl[i] < 0.15f ? wl[i] / 0.15f : 1) + 1, wc[i]);
        }
    }
}
