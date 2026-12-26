package com.elbowroom.game;

import android.graphics.Canvas;

import java.util.Random;

/** Pooled particles, shock waves and floating words. Nothing is allocated while a game is running. */
public final class Fx {
    private static final int N = 260, M = 16, W = 10;
    private static final int DOT = 0, SPARK = 1, SMOKE = 2, STAR = 3, PAPER = 4, DROP = 5, FLASH = 6;
    private final float[] x = new float[N], y = new float[N], vx = new float[N], vy = new float[N], life = new float[N], max = new float[N], size = new float[N],
            grav = new float[N], rot = new float[N], spin = new float[N];
    private final int[] col = new int[N], kind = new int[N];
    private int next, nextWord, nextWave;
    private final float[] wx = new float[M], wy = new float[M], wl = new float[M], wz = new float[M];
    private final String[] word = new String[M];
    private final int[] wc = new int[M];
    private final float[] qx = new float[W], qy = new float[W], ql = new float[W], qr = new float[W];
    private final int[] qc = new int[W];
    private final Random rnd = new Random(7);
    /** Screen shake left, in units; camera punch 0..1; white flash 0..1; slow motion left, in seconds. */
    public float shake, punch, flash, slow;
    public int flashCol = Art.WHITE;

    private int add(int k, float px, float py, float pvx, float pvy, float l, float s, float g, int c) {
        int i = next;
        next = (next + 1) % N;
        kind[i] = k;
        x[i] = px;
        y[i] = py;
        vx[i] = pvx;
        vy[i] = pvy;
        life[i] = max[i] = l;
        size[i] = s;
        grav[i] = g;
        col[i] = c;
        rot[i] = rnd.nextFloat() * 6.28f;
        spin[i] = (rnd.nextFloat() - 0.5f) * 12;
        return i;
    }

    private float r(float a, float b) {
        return a + rnd.nextFloat() * (b - a);
    }

    /** Weak phones get every second particle. */
    private static int step() {
        return Art.lite ? 2 : 1;
    }

    /** Lumps, sparks and a shock wave: something was hit. */
    public void burst(float px, float py, int c, int count, float speed) {
        for (int i = 0; i < count; i += step()) {
            float a = r(0, 6.283f), v = speed * r(0.3f, 1), cs = (float) Math.cos(a), sn = (float) Math.sin(a);
            if (i % 3 == 0) add(SPARK, px, py, cs * v * 1.35f, sn * v * 1.35f, r(0.2f, 0.45f), r(4, 7), 60, Art.light(c, 0.55f));
            else add(DOT, px, py, cs * v, sn * v, r(0.35f, 0.75f), r(5, 12), 420, c);
        }
        if (count >= 8 && !Art.lite) {
            // a flash of light, and a little smoke that stays behind
            add(FLASH, px, py, 0, 0, 0.22f, 40 + count * 4, 0, Art.light(c, 0.35f));
            for (int i = 0; i < 3; i++) smoke(px + r(-10, 10), py + r(-10, 10), r(14, 24), Art.alpha(Art.shade(c, 0.35f), 0.35f));
        }
        if (count >= 10) wave(px, py, 34 + count * 3.4f, c);
    }

    public void wave(float px, float py, float radius, int c) {
        int i = nextWave;
        nextWave = (nextWave + 1) % W;
        qx[i] = px;
        qy[i] = py;
        qr[i] = radius;
        ql[i] = 1;
        qc[i] = c;
    }

    public void puff(float px, float py, int c) {
        add(SMOKE, px, py, r(-24, 24), r(-46, -8), r(0.35f, 0.6f), r(11, 19), 0, c);
    }

    public void smoke(float px, float py, float s, int c) {
        add(SMOKE, px, py, r(-20, 20), r(-60, -24), r(0.6f, 1.1f), s, 0, c);
    }

    public void stars(float px, float py, int c, int count) {
        for (int i = 0; i < count; i += step()) {
            float a = r(0, 6.283f), v = r(110, 330);
            add(STAR, px, py, (float) Math.cos(a) * v, (float) Math.sin(a) * v - 80, r(0.5f, 0.95f), r(8, 15), 460, c);
        }
    }

    public void splash(float px, float py, int c, int count) {
        for (int i = 0; i < count; i += step()) add(DROP, px + r(-12, 12), py, r(-170, 170), r(-430, -120), r(0.4f, 0.8f), r(4, 9), 980, c);
        wave(px, py, 60, c);
    }

    public void confetti(float w) {
        add(PAPER, r(0, w), -20, r(-40, 40), r(120, 240), 4.5f, r(8, 15), 30, Look.PAINT[rnd.nextInt(8)]);
    }

    public void party(float px, float py, int count) {
        for (int i = 0; i < count; i += step()) {
            float a = r(-2.6f, -0.54f), v = r(260, 720);
            add(PAPER, px, py, (float) Math.cos(a) * v, (float) Math.sin(a) * v, r(1, 1.9f), r(7, 13), 620, Look.PAINT[rnd.nextInt(8)]);
        }
    }

    public void say(float px, float py, String s, float sz, int c) {
        int i = nextWord;
        nextWord = (nextWord + 1) % M;
        wx[i] = px;
        wy[i] = py;
        wl[i] = 1;
        wz[i] = sz;
        word[i] = s;
        wc[i] = c;
    }

    public void update(float dt) {
        for (int i = 0; i < N; i++) {
            if (life[i] <= 0) continue;
            life[i] -= dt;
            vy[i] += grav[i] * dt;
            if (kind[i] == PAPER) {
                vx[i] *= 1 - 1.4f * dt;
                vy[i] = Math.min(vy[i], 190);
            } else if (kind[i] == SMOKE) vx[i] *= 1 - 2 * dt;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            rot[i] += spin[i] * dt;
        }
        for (int i = 0; i < M; i++) if (wl[i] > 0) {
            wl[i] -= dt;
            wy[i] -= (26 + 60 * Math.max(0, wl[i] - 0.6f)) * dt;
        }
        for (int i = 0; i < W; i++) if (ql[i] > 0) ql[i] -= dt * 2.6f;
        shake = Math.max(0, shake - dt * 45);
        punch = Math.max(0, punch - dt * 4.5f);
        flash = Math.max(0, flash - dt * 3.4f);
    }

    public void draw(Canvas c) {
        for (int i = 0; i < W; i++) if (ql[i] > 0) {
            float k = 1 - ql[i];
            Art.ring(c, qx[i], qy[i], 8 + qr[i] * (1 - (1 - k) * (1 - k)), 1.5f + 12 * ql[i], Art.alpha(Art.light(qc[i], 0.5f), ql[i] * 0.8f));
        }
        for (int i = 0; i < N; i++) {
            if (life[i] <= 0) continue;
            float k = life[i] / max[i], s = size[i];
            switch (kind[i]) {
                case FLASH:
                    Art.glow(c, x[i], y[i], s * (1.6f - 0.6f * k), Art.alpha(col[i], k * 0.9f));
                    break;
                case SPARK:
                    if (!Art.lite && s > 5) Art.glow(c, x[i], y[i], s * 2.2f, Art.alpha(col[i], k * 0.5f));
                    float v = (float) Math.sqrt(vx[i] * vx[i] + vy[i] * vy[i]) + 1, l = Math.min(34, v * 0.07f) * k;
                    Art.line(c, x[i], y[i], x[i] - vx[i] / v * l, y[i] - vy[i] / v * l, s * 0.6f * k + 1, Art.alpha(col[i], Math.min(1, k * 2)));
                    break;
                case SMOKE:
                    Art.glow(c, x[i], y[i], s * (2.1f - k), Art.alpha(col[i], k * 0.85f));
                    break;
                case STAR:
                    float q = s * Math.min(1, k * 2);
                    if (!Art.lite) Art.glow(c, x[i], y[i], q * 2, Art.alpha(col[i], 0.45f * k));
                    Art.star(c, x[i], y[i], q * 1.22f, rot[i], Art.shade(col[i], 0.45f));
                    Art.star(c, x[i], y[i], q, rot[i], col[i]);
                    Art.star(c, x[i] - q * 0.08f, y[i] - q * 0.1f, q * 0.5f, rot[i], Art.light(col[i], 0.6f));
                    break;
                case PAPER:
                    float f = (float) Math.cos(rot[i] * 2) * s * 0.6f;
                    Art.line(c, x[i] - f, y[i] - s * 0.4f, x[i] + f, y[i] + s * 0.4f, s * 0.55f, k < 0.2f ? Art.alpha(col[i], k * 5) : f > 0 ? col[i] : Art.shade(col[i], 0.25f));
                    break;
                case DROP:
                    Art.circ(c, x[i], y[i], s * (0.4f + 0.6f * k), Art.alpha(col[i], Math.min(1, k * 2.5f)));
                    Art.circ(c, x[i] - s * 0.25f, y[i] - s * 0.3f, s * 0.25f, 0xAAFFFFFF);
                    break;
                default:
                    Art.circ(c, x[i], y[i], s * (0.3f + 0.7f * k), col[i]);
                    if (s > 7) Art.circ(c, x[i] - s * 0.22f * k, y[i] - s * 0.25f * k, s * 0.24f * k, 0x88FFFFFF);
            }
        }
        for (int i = 0; i < M; i++) {
            if (wl[i] <= 0) continue;
            float in = Math.min(1, (1 - wl[i]) * 7), s = in < 1 ? in * (1.5f - 0.5f * in) : 1 + 0.25f * Math.max(0, wl[i] - 0.72f);
            Art.otext(c, word[i], wx[i], wy[i], wz[i] * s * (wl[i] < 0.15f ? wl[i] / 0.15f : 1) + 1, wc[i]);
        }
    }
}
